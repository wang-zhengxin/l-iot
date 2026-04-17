<template>
  <div>
    <h2>Commands</h2>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="rows">
      <el-table-column prop="commandId" label="Command ID" />
      <el-table-column prop="commandName" label="Command" />
      <el-table-column prop="status" label="Status" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listCommands } from '../api/admin'
import type { CommandSummaryView } from '../types/admin'

const rows = ref<CommandSummaryView[]>([])
const loading = ref(true)
const error = ref('')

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
