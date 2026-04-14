<template>
  <div>
    <h2>Commands</h2>
    <el-table :data="rows">
      <el-table-column prop="commandId" label="Command ID" />
      <el-table-column prop="status" label="Status" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
const rows = []
</script>
