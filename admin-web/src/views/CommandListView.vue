<template>
  <div>
    <h2>Commands</h2>
    <el-table :data="rows">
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

onMounted(async () => {
  rows.value = await listCommands()
})
</script>
