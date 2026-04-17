<template>
  <el-row :gutter="16">
    <el-col :span="12">
      <el-card>
        <div>Online Devices</div>
        <strong>{{ summary?.onlineStats.onlineCount ?? 0 }}</strong>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card>
        <div>Open Alerts</div>
        <strong>{{ summary?.alertStats.openAlerts ?? 0 }}</strong>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { fetchSummary } from '../api/admin'
import type { AnalyticsSummaryView } from '../types/admin'

const summary = ref<AnalyticsSummaryView | null>(null)

onMounted(async () => {
  summary.value = await fetchSummary()
})
</script>
