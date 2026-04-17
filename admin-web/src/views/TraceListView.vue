<template>
  <div>
    <h2>Traces</h2>
    <el-table :data="rows">
      <el-table-column prop="traceId" label="Trace ID" />
      <el-table-column prop="eventType" label="Event Type" />
      <el-table-column prop="eventCode" label="Event Code" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listTraces } from '../api/admin'
import type { TraceSummaryView } from '../types/admin'

const rows = ref<TraceSummaryView[]>([])

onMounted(async () => {
  rows.value = await listTraces()
})
</script>
