<template>
  <div>
    <h2>Traces</h2>
    <el-table :data="rows">
      <el-table-column prop="traceId" label="Trace ID" />
      <el-table-column prop="eventCode" label="Event Code" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
const rows = []
</script>
