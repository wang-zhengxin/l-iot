<template>
  <div>
    <h2>Alerts</h2>
    <el-space wrap>
      <el-select v-model="statusFilter" clearable placeholder="Filter by status" style="width: 180px">
        <el-option label="OPEN" value="OPEN" />
        <el-option label="ACKED" value="ACKED" />
        <el-option label="CLOSED" value="CLOSED" />
      </el-select>
      <el-input v-model="keyword" clearable placeholder="Search alert, device or message" style="width: 280px" />
    </el-space>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="pagedRows" @row-click="openDetails">
      <el-table-column prop="alertId" label="Alert ID" min-width="220" />
      <el-table-column prop="deviceId" label="Device ID" min-width="140" />
      <el-table-column prop="alertCode" label="Alert Code" min-width="160" />
      <el-table-column label="Status" min-width="120">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'OPEN' ? 'danger' : 'info'">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="message" label="Message" min-width="240" />
    </el-table>
    <el-pagination
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="filteredRows.length"
      background
      layout="prev, pager, next, total"
    />

    <el-drawer v-model="drawerOpen" title="Alert Details" size="480px">
      <el-descriptions v-if="selectedRow" :column="1" border>
        <el-descriptions-item label="Alert ID">{{ selectedRow.alertId }}</el-descriptions-item>
        <el-descriptions-item label="Device ID">{{ selectedRow.deviceId }}</el-descriptions-item>
        <el-descriptions-item label="Alert Code">{{ selectedRow.alertCode }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="selectedRow.status === 'OPEN' ? 'danger' : 'info'">{{ selectedRow.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Message">{{ selectedRow.message }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { listAlerts } from '../api/admin'
import type { AlertSummaryView } from '../types/admin'

const route = useRoute()
const rows = ref<AlertSummaryView[]>([])
const loading = ref(true)
const error = ref('')
const statusFilter = ref('')
const keyword = ref('')
const drawerOpen = ref(false)
const selectedRow = ref<AlertSummaryView | null>(null)
const currentPage = ref(1)
const pageSize = 5

watch(
  () => route.query.status,
  (status) => {
    statusFilter.value = typeof status === 'string' ? status : ''
  },
  { immediate: true }
)

const filteredRows = computed(() => {
  const normalizedKeyword = keyword.value.trim().toLowerCase()
  return rows.value.filter((row) => {
    const matchesStatus = !statusFilter.value || row.status === statusFilter.value
    const matchesKeyword = !normalizedKeyword
      || row.alertId.toLowerCase().includes(normalizedKeyword)
      || row.deviceId.toLowerCase().includes(normalizedKeyword)
      || row.alertCode.toLowerCase().includes(normalizedKeyword)
      || row.message.toLowerCase().includes(normalizedKeyword)
    return matchesStatus && matchesKeyword
  })
})

const pagedRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredRows.value.slice(start, start + pageSize)
})

watch([statusFilter, keyword], () => {
  currentPage.value = 1
})

const openDetails = (row: AlertSummaryView) => {
  selectedRow.value = row
  drawerOpen.value = true
}

onMounted(async () => {
  try {
    rows.value = await listAlerts()
  } catch (e) {
    error.value = 'Failed to load alerts'
  } finally {
    loading.value = false
  }
})
</script>
