<template>
  <div>
    <h2>Devices</h2>
    <el-table :data="rows">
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

onMounted(async () => {
  rows.value = await listDevices()
})
</script>
