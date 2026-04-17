<template>
  <div>
    <h2>Alerts</h2>
    <el-table :data="rows">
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

onMounted(async () => {
  rows.value = await listAlerts()
})
</script>
