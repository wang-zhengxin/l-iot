<template>
  <div>
    <h2>Devices</h2>
    <el-table :data="rows">
      <el-table-column prop="deviceId" label="Device ID" />
      <el-table-column prop="status" label="Status" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
const rows = []
</script>
