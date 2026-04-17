<template>
  <div>
    <h2>Traces</h2>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="rows">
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
const loading = ref(true)
const error = ref('')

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
