<template>
  <el-container>
    <el-aside width="220px">
      <el-menu router>
        <el-menu-item index="/devices">Devices</el-menu-item>
        <el-menu-item index="/commands">Commands</el-menu-item>
        <el-menu-item index="/alerts">Alerts</el-menu-item>
        <el-menu-item index="/traces">Traces</el-menu-item>
      </el-menu>
    </el-aside>
    <el-main>
      <summary-cards />
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import SummaryCards from './SummaryCards.vue'
</script>
