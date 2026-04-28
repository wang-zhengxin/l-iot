<template>
  <div>
    <h2>Commands</h2>
    <el-space wrap>
      <el-select v-model="statusFilter" clearable placeholder="Filter by status" style="width: 180px">
        <el-option label="PENDING" value="PENDING" />
        <el-option label="SENT" value="SENT" />
        <el-option label="ACKED" value="ACKED" />
        <el-option label="SUCCEEDED" value="SUCCEEDED" />
        <el-option label="FAILED" value="FAILED" />
        <el-option label="TIMEOUT" value="TIMEOUT" />
      </el-select>
      <el-input v-model="keyword" clearable placeholder="Search command, device or reason" style="width: 280px" />
    </el-space>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="pagedRows" @row-click="openDetails">
      <el-table-column prop="commandId" label="Command ID" min-width="220" />
      <el-table-column prop="deviceId" label="Device ID" min-width="140" />
      <el-table-column prop="commandName" label="Command" min-width="160" />
      <el-table-column label="Status" min-width="120">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="failureReason" label="Failure Reason" min-width="220" />
    </el-table>
    <el-pagination
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="filteredRows.length"
      background
      layout="prev, pager, next, total"
    />

    <el-drawer v-model="drawerOpen" title="Command Details" size="480px">
      <el-descriptions v-if="selectedRow" :column="1" border>
        <el-descriptions-item label="Command ID">{{ selectedRow.commandId }}</el-descriptions-item>
        <el-descriptions-item label="Device ID">{{ selectedRow.deviceId }}</el-descriptions-item>
        <el-descriptions-item label="Command">{{ selectedRow.commandName }}</el-descriptions-item>
        <el-descriptions-item label="Status">
          <el-tag :type="statusTagType(selectedRow.status)">{{ selectedRow.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Failure Reason">{{ selectedRow.failureReason || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { listCommands } from '../api/admin'
import type { CommandSummaryView } from '../types/admin'

const rows = ref<CommandSummaryView[]>([])
const loading = ref(true)
const error = ref('')
const statusFilter = ref('')
const keyword = ref('')
const drawerOpen = ref(false)
const selectedRow = ref<CommandSummaryView | null>(null)
const currentPage = ref(1)
const pageSize = 5

const filteredRows = computed(() => {
  const normalizedKeyword = keyword.value.trim().toLowerCase()
  return rows.value.filter((row) => {
    const matchesStatus = !statusFilter.value || row.status === statusFilter.value
    const matchesKeyword = !normalizedKeyword
      || row.commandId.toLowerCase().includes(normalizedKeyword)
      || row.deviceId.toLowerCase().includes(normalizedKeyword)
      || row.commandName.toLowerCase().includes(normalizedKeyword)
      || (row.failureReason ?? '').toLowerCase().includes(normalizedKeyword)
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

const statusTagType = (status: string) => {
  if (status === 'SUCCEEDED' || status === 'ACKED') {
    return 'success'
  }
  if (status === 'FAILED' || status === 'TIMEOUT') {
    return 'danger'
  }
  return 'info'
}

const openDetails = (row: CommandSummaryView) => {
  selectedRow.value = row
  drawerOpen.value = true
}

onMounted(async () => {
  try {
    rows.value = await listCommands()
  } catch (e) {
    error.value = 'Failed to load commands'
  } finally {
    loading.value = false
  }
})
</script>
