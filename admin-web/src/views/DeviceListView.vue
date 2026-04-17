<template>
  <div>
    <h2>Devices</h2>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="rows">
      <el-table-column prop="deviceId" label="Device ID" />
      <el-table-column prop="status" label="Status" />
      <el-table-column prop="enabled" label="Enabled" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listDevices } from '../api/admin'
import type { DeviceSummaryView } from '../types/admin'

const rows = ref<DeviceSummaryView[]>([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    rows.value = await listDevices()
  } catch (e) {
    error.value = 'Failed to load devices'
  } finally {
    loading.value = false
  }
})
</script>
