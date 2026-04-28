<template>
  <div>
    <h2>Traces</h2>
    <el-space wrap>
      <el-select v-model="eventTypeFilter" clearable placeholder="Filter by event type" style="width: 180px">
        <el-option label="STATUS" value="STATUS" />
        <el-option label="MESSAGE" value="MESSAGE" />
      </el-select>
      <el-input v-model="keyword" clearable placeholder="Search trace, device or code" style="width: 260px" />
    </el-space>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="pagedRows" @row-click="openDetails">
      <el-table-column prop="traceId" label="Trace ID" min-width="220" />
      <el-table-column prop="deviceId" label="Device ID" min-width="140" />
      <el-table-column label="Event Type" min-width="120">
        <template #default="scope">
          <el-tag type="info">{{ scope.row.eventType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="eventCode" label="Event Code" min-width="180" />
    </el-table>
    <el-pagination
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="filteredRows.length"
      background
      layout="prev, pager, next, total"
    />

    <el-drawer v-model="drawerOpen" title="Trace Details" size="480px">
      <el-descriptions v-if="selectedRow" :column="1" border>
        <el-descriptions-item label="Trace ID">{{ selectedRow.traceId }}</el-descriptions-item>
        <el-descriptions-item label="Device ID">{{ selectedRow.deviceId }}</el-descriptions-item>
        <el-descriptions-item label="Event Type">
          <el-tag type="info">{{ selectedRow.eventType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Event Code">{{ selectedRow.eventCode }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { listTraces } from '../api/admin'
import type { TraceSummaryView } from '../types/admin'

const rows = ref<TraceSummaryView[]>([])
const loading = ref(true)
const error = ref('')
const eventTypeFilter = ref('')
const keyword = ref('')
const drawerOpen = ref(false)
const selectedRow = ref<TraceSummaryView | null>(null)
const currentPage = ref(1)
const pageSize = 5

const filteredRows = computed(() => {
  const normalizedKeyword = keyword.value.trim().toLowerCase()
  return rows.value.filter((row) => {
    const matchesType = !eventTypeFilter.value || row.eventType === eventTypeFilter.value
    const matchesKeyword = !normalizedKeyword
      || row.traceId.toLowerCase().includes(normalizedKeyword)
      || row.deviceId.toLowerCase().includes(normalizedKeyword)
      || row.eventCode.toLowerCase().includes(normalizedKeyword)
    return matchesType && matchesKeyword
  })
})

const pagedRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredRows.value.slice(start, start + pageSize)
})

watch([eventTypeFilter, keyword], () => {
  currentPage.value = 1
})

const openDetails = (row: TraceSummaryView) => {
  selectedRow.value = row
  drawerOpen.value = true
}

onMounted(async () => {
  try {
    rows.value = await listTraces()
  } catch (e) {
    error.value = 'Failed to load traces'
  } finally {
    loading.value = false
  }
})
</script>
