<template>
  <div>
    <h2>Devices</h2>
    <el-space wrap>
      <el-select v-model="statusFilter" clearable placeholder="Filter by status" style="width: 180px">
        <el-option label="ONLINE" value="ONLINE" />
        <el-option label="OFFLINE" value="OFFLINE" />
        <el-option label="CREATED" value="CREATED" />
        <el-option label="ACTIVATED" value="ACTIVATED" />
        <el-option label="DISABLED" value="DISABLED" />
      </el-select>
      <el-input v-model="keyword" clearable placeholder="Search product or device" style="width: 240px" />
    </el-space>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="pagedRows" @row-click="openDetails">
      <el-table-column prop="productKey" label="Product Key" min-width="140" />
      <el-table-column prop="deviceId" label="Device ID" min-width="140" />
      <el-table-column label="Status" min-width="120">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Enabled" min-width="120">
        <template #default="scope">
          <el-tag :type="scope.row.enabled ? 'success' : 'info'">
            {{ scope.row.enabled ? 'YES' : 'NO' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="filteredRows.length"
      background
      layout="prev, pager, next, total"
    />

    <el-drawer v-model="drawerOpen" title="Device Details" size="420px">
      <template v-if="selectedRow">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="Product Key">{{ selectedRow.productKey }}</el-descriptions-item>
          <el-descriptions-item label="Device ID">{{ selectedRow.deviceId }}</el-descriptions-item>
          <el-descriptions-item label="Status">
            <el-tag :type="statusTagType(selectedRow.status)">{{ selectedRow.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="Enabled">
            <el-tag :type="selectedRow.enabled ? 'success' : 'info'">
              {{ selectedRow.enabled ? 'YES' : 'NO' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <el-form label-position="top" @submit.prevent="submitCommand">
          <el-form-item label="Command Name">
            <el-input v-model="commandName" placeholder="REBOOT" />
          </el-form-item>
          <el-form-item label="Payload JSON">
            <el-input
              v-model="payloadJson"
              type="textarea"
              :rows="5"
              placeholder='{"mode":"safe"}'
            />
          </el-form-item>
          <el-alert v-if="commandError" :title="commandError" type="error" show-icon />
          <el-alert v-if="commandSuccess" :title="commandSuccess" type="success" show-icon />
          <el-button type="primary" :loading="submittingCommand" @click="submitCommand">
            Send Command
          </el-button>
        </el-form>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createCommand, listDevices } from '../api/admin'
import type { DeviceSummaryView } from '../types/admin'

const route = useRoute()
const router = useRouter()
const rows = ref<DeviceSummaryView[]>([])
const loading = ref(true)
const error = ref('')
const statusFilter = ref('')
const keyword = ref('')
const drawerOpen = ref(false)
const selectedRow = ref<DeviceSummaryView | null>(null)
const currentPage = ref(1)
const commandName = ref('')
const payloadJson = ref('{}')
const submittingCommand = ref(false)
const commandError = ref('')
const commandSuccess = ref('')
const pageSize = 5

watch(
  () => route.query.status,
  (status) => {
    statusFilter.value = typeof status === 'string' ? status : ''
  },
  { immediate: true }
)

const filteredRows = computed(() => {
  const normalizedKeyword = keyword.value.trim().toLowerCase()
  return rows.value.filter((row) => {
    const matchesStatus = !statusFilter.value || row.status === statusFilter.value
    const matchesKeyword = !normalizedKeyword
      || row.productKey.toLowerCase().includes(normalizedKeyword)
      || row.deviceId.toLowerCase().includes(normalizedKeyword)
    return matchesStatus && matchesKeyword
  })
})

const pagedRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredRows.value.slice(start, start + pageSize)
})

watch([statusFilter, keyword], () => {
  currentPage.value = 1
})

const statusTagType = (status: string) => {
  if (status === 'ONLINE') {
    return 'success'
  }
  if (status === 'OFFLINE') {
    return 'danger'
  }
  return 'info'
}

const openDetails = (row: DeviceSummaryView) => {
  selectedRow.value = row
  drawerOpen.value = true
  commandName.value = ''
  payloadJson.value = '{}'
  commandError.value = ''
  commandSuccess.value = ''
}

const submitCommand = async () => {
  if (!selectedRow.value) {
    return
  }
  const normalizedCommandName = commandName.value.trim()
  if (!normalizedCommandName) {
    commandError.value = 'Command name is required'
    commandSuccess.value = ''
    return
  }

  let payload: Record<string, unknown>
  try {
    const parsed = JSON.parse(payloadJson.value || '{}') as unknown
    if (parsed === null || Array.isArray(parsed) || typeof parsed !== 'object') {
      commandError.value = 'Payload JSON must be an object'
      commandSuccess.value = ''
      return
    }
    payload = parsed as Record<string, unknown>
  } catch {
    commandError.value = 'Payload JSON is invalid'
    commandSuccess.value = ''
    return
  }

  submittingCommand.value = true
  commandError.value = ''
  commandSuccess.value = ''
  try {
    const command = await createCommand({
      productKey: selectedRow.value.productKey,
      deviceId: selectedRow.value.deviceId,
      commandName: normalizedCommandName,
      payload,
    })
    commandSuccess.value = `Command ${command.commandId} accepted`
    await router.push('/commands')
  } catch {
    commandError.value = 'Failed to send command'
  } finally {
    submittingCommand.value = false
  }
}

onMounted(async () => {
  try {
    rows.value = await listDevices()
  } catch {
    error.value = 'Failed to load devices'
  } finally {
    loading.value = false
  }
})
</script>
