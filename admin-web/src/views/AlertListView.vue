<template>
  <div>
    <h2>Alerts</h2>
    <el-table :data="rows">
      <el-table-column prop="alertCode" label="Alert Code" />
      <el-table-column prop="status" label="Status" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
const rows = []
</script>
