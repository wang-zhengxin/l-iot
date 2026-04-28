<template>
  <el-row :gutter="16">
    <el-col :span="12">
      <el-card class="summary-card" @click="openOnlineDevices">
        <div>Online Devices</div>
        <strong>{{ summary?.onlineStats.onlineCount ?? 0 }} / {{ summary?.onlineStats.totalDevices ?? 0 }}</strong>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card class="summary-card" @click="openAlerts">
        <div>Open Alerts</div>
        <strong>{{ summary?.alertStats.openAlerts ?? 0 }} / {{ summary?.alertStats.totalAlerts ?? 0 }}</strong>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchSummary } from '../api/admin'
import type { AnalyticsSummaryView } from '../types/admin'

const router = useRouter()
const summary = ref<AnalyticsSummaryView | null>(null)

const openOnlineDevices = () => {
  router.push({ path: '/devices', query: { status: 'ONLINE' } })
}

const openAlerts = () => {
  router.push({ path: '/alerts', query: { status: 'OPEN' } })
}

onMounted(async () => {
  summary.value = await fetchSummary()
})
</script>

<style scoped>
.summary-card {
  cursor: pointer;
}
</style>
