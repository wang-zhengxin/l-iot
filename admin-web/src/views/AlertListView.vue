<template>
  <div>
    <h2>Alerts</h2>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="rows">
      <el-table-column prop="alertCode" label="Alert Code" />
      <el-table-column prop="status" label="Status" />
      <el-table-column prop="message" label="Message" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listAlerts } from '../api/admin'
import type { AlertSummaryView } from '../types/admin'

const rows = ref<AlertSummaryView[]>([])
const loading = ref(true)
const error = ref('')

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
