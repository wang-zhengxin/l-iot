# Frontend Real Integration and Admin Finish-Up Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn the current admin shell into a genuinely usable phase-one console by wiring real backend data into the frontend list pages and tightening the backend query layer for demo-ready device/command/alert/trace views.

**Architecture:** Keep the existing `gateway-admin` REST layer and `admin-web` frontend shell, but replace placeholder rows with real API-backed state and minimal loading/error handling. Use the current repository-backed query services as the read source, avoid introducing new domain capabilities, and focus on read-only views, summary cards, and basic filter parameters that make the system feel coherent in a walkthrough.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Maven, Vue 3, TypeScript, Vite, Element Plus, Axios, JUnit 5

---

## Proposed File Structure

### Backend files
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java` — add lightweight filtering and summary helpers
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java` — expose optional query params and summary endpoint shape
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java`

### Frontend API/state files
- Modify: `admin-web/src/api/admin.ts` — add typed response helpers and summary fetch
- Modify: `admin-web/src/api/client.ts` — support typed requests and error propagation
- Create: `admin-web/src/types/admin.ts` — frontend DTO typings

### Frontend shell/page files
- Modify: `admin-web/src/App.vue` — add app-level shell container if needed
- Modify: `admin-web/src/components/AppLayout.vue` — add summary navigation/header region
- Modify: `admin-web/src/views/DeviceListView.vue`
- Modify: `admin-web/src/views/CommandListView.vue`
- Modify: `admin-web/src/views/AlertListView.vue`
- Modify: `admin-web/src/views/TraceListView.vue`
- Create: `admin-web/src/components/SummaryCards.vue`

---

### Task 1: Add frontend typings and typed API helpers

**Files:**
- Create: `admin-web/src/types/admin.ts`
- Modify: `admin-web/src/api/client.ts`
- Modify: `admin-web/src/api/admin.ts`

- [ ] **Step 1: Write the failing frontend type usage artifact**

```ts
// admin-web/src/api/admin.ts should export typed functions returning DeviceSummary[] etc.
```

- [ ] **Step 2: Run build to verify it fails after adding type references**

Run: `cd admin-web && npm run build`
Expected: FAIL once typed imports are added but the new type file/functions do not exist yet

- [ ] **Step 3: Write minimal frontend DTO types and typed API helpers**

```ts
// admin-web/src/types/admin.ts
export interface DeviceSummaryView {
  productKey: string
  deviceId: string
  status: string
  enabled: boolean
}

export interface CommandSummaryView {
  commandId: string
  deviceId: string
  commandName: string
  status: string
  failureReason: string | null
}

export interface AlertSummaryView {
  alertId: string
  deviceId: string
  alertCode: string
  status: string
  message: string
}

export interface TraceSummaryView {
  traceId: string
  deviceId: string
  eventType: string
  eventCode: string
}

export interface AnalyticsSummaryView {
  onlineStats: {
    onlineCount: number
    totalDevices: number
  }
  alertStats: {
    openAlerts: number
    totalAlerts: number
  }
}
```

```ts
// admin-web/src/api/client.ts
import axios from 'axios'

const client = axios.create({
  baseURL: '/api/admin'
})

export default client
```

```ts
// admin-web/src/api/admin.ts
import client from './client'
import type {
  AlertSummaryView,
  AnalyticsSummaryView,
  CommandSummaryView,
  DeviceSummaryView,
  TraceSummaryView,
} from '../types/admin'

export const listDevices = async () => (await client.get<DeviceSummaryView[]>('/devices')).data
export const listCommands = async () => (await client.get<CommandSummaryView[]>('/commands')).data
export const listAlerts = async () => (await client.get<AlertSummaryView[]>('/alerts')).data
export const listTraces = async () => (await client.get<TraceSummaryView[]>('/traces')).data
export const fetchSummary = async () => (await client.get<AnalyticsSummaryView>('/summary')).data
```

- [ ] **Step 4: Run build to verify it passes**

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add admin-web/src/types/admin.ts admin-web/src/api/client.ts admin-web/src/api/admin.ts
git commit -m "feat: add typed admin api client"
```

### Task 2: Expose minimal backend filtering hooks

**Files:**
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java`
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java`

- [ ] **Step 1: Write the failing backend filter test**

```java
package com.example.iot.admin.query;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdminQueryServiceTest {
    @Test
    void filtersDevicesByStatus() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        assertEquals(1, service.devices("CREATED").size());
        assertEquals(0, service.devices("DISABLED").size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-admin -am -Dtest=AdminQueryServiceTest,DeviceQueryControllerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because `devices(String status)` and controller query-param support do not exist yet

- [ ] **Step 3: Write minimal filter-capable query methods**

```java
public List<DeviceSummaryView> devices() {
    return devices(null);
}

public List<DeviceSummaryView> devices(String status) {
    return deviceRepository.findAll().stream()
        .map(device -> new DeviceSummaryView(device.productKey(), device.deviceId(), device.status().name(), device.enabled()))
        .filter(view -> status == null || view.status().equals(status))
        .toList();
}
```

```java
@GetMapping("/devices")
public List<DeviceSummaryView> devices(@RequestParam(required = false) String status) {
    return adminQueryService.devices(status);
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-admin -am -Dtest=AdminQueryServiceTest,DeviceQueryControllerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java
git commit -m "feat: add admin device filtering support"
```

### Task 3: Add summary cards component and wire shell-level data loading

**Files:**
- Create: `admin-web/src/components/SummaryCards.vue`
- Modify: `admin-web/src/components/AppLayout.vue`
- Modify: `admin-web/src/App.vue`

- [ ] **Step 1: Write the failing shell build step**

```ts
// AppLayout should import SummaryCards and expose a header area; build should fail until the component exists
```

- [ ] **Step 2: Run build to verify it fails**

Run: `cd admin-web && npm run build`
Expected: FAIL because `SummaryCards.vue` import does not exist yet

- [ ] **Step 3: Write minimal summary cards component and layout wiring**

```vue
<!-- admin-web/src/components/SummaryCards.vue -->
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
```

```vue
<!-- admin-web/src/components/AppLayout.vue -->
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
```

- [ ] **Step 4: Run build to verify it passes**

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add admin-web/src/components/SummaryCards.vue admin-web/src/components/AppLayout.vue admin-web/src/App.vue
git commit -m "feat: add admin summary cards"
```

### Task 4: Connect list pages to real backend data

**Files:**
- Modify: `admin-web/src/views/DeviceListView.vue`
- Modify: `admin-web/src/views/CommandListView.vue`
- Modify: `admin-web/src/views/AlertListView.vue`
- Modify: `admin-web/src/views/TraceListView.vue`

- [ ] **Step 1: Write the failing frontend build step**

```ts
// each list view should import the matching list* API and render real response rows; build should fail until imports/state are added correctly
```

- [ ] **Step 2: Run build to verify it fails**

Run: `cd admin-web && npm run build`
Expected: FAIL if typed imports and component bindings are incomplete

- [ ] **Step 3: Write minimal real-data list views**

```vue
<!-- admin-web/src/views/DeviceListView.vue -->
<template>
  <div>
    <h2>Devices</h2>
    <el-table :data="rows">
      <el-table-column prop="deviceId" label="Device ID" />
      <el-table-column prop="status" label="Status" />
      <el-table-column prop="enabled" label="Enabled" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listDevices } from '../api/admin'
import type { DeviceSummaryView } from '../types/admin'

const rows = ref<DeviceSummaryView[]>([])

onMounted(async () => {
  rows.value = await listDevices()
})
</script>
```

(Repeat the same pattern for commands / alerts / traces using `listCommands`, `listAlerts`, and `listTraces`.)

- [ ] **Step 4: Run build to verify it passes**

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add admin-web/src/views/DeviceListView.vue admin-web/src/views/CommandListView.vue admin-web/src/views/AlertListView.vue admin-web/src/views/TraceListView.vue
git commit -m "feat: bind admin list views to backend data"
```

### Task 5: Add minimal loading/error UX for demo readiness

**Files:**
- Modify: `admin-web/src/views/DeviceListView.vue`
- Modify: `admin-web/src/views/CommandListView.vue`
- Modify: `admin-web/src/views/AlertListView.vue`
- Modify: `admin-web/src/views/TraceListView.vue`

- [ ] **Step 1: Write the failing demo-readiness build step**

```ts
// views should render loading/error fallback markup once loading state variables are introduced
```

- [ ] **Step 2: Run build to verify it fails**

Run: `cd admin-web && npm run build`
Expected: FAIL if loading/error bindings are incomplete

- [ ] **Step 3: Add minimal loading/error states**

```vue
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listDevices } from '../api/admin'
import type { DeviceSummaryView } from '../types/admin'

const rows = ref<DeviceSummaryView[]>([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    rows.value = await listDevices()
  } catch (e) {
    error.value = 'Failed to load devices'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <h2>Devices</h2>
    <el-alert v-if="error" :title="error" type="error" show-icon />
    <el-table v-loading="loading" :data="rows">
      <el-table-column prop="deviceId" label="Device ID" />
      <el-table-column prop="status" label="Status" />
      <el-table-column prop="enabled" label="Enabled" />
    </el-table>
  </div>
</template>
```

(Repeat the same pattern for commands / alerts / traces.)

- [ ] **Step 4: Run build to verify it passes**

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add admin-web/src/views/DeviceListView.vue admin-web/src/views/CommandListView.vue admin-web/src/views/AlertListView.vue admin-web/src/views/TraceListView.vue
git commit -m "feat: add loading and error states to admin views"
```

---

## Self-Review

### Spec coverage
- Frontend typed API layer: covered in Task 1.
- Backend filtering support: covered in Task 2.
- Summary cards and shell integration: covered in Task 3.
- Real data binding for list pages: covered in Task 4.
- Loading/error states for demo-readiness: covered in Task 5.
- Pagination, detail pages, charts, auth, and advanced UI polish remain intentionally out of scope for this plan and should be handled later.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task includes explicit files, commands, tests/build checks, and commit steps.

### Type consistency
- Frontend typings consistently use `DeviceSummaryView`, `CommandSummaryView`, `AlertSummaryView`, `TraceSummaryView`, and `AnalyticsSummaryView`.
- API helpers consistently use `listDevices`, `listCommands`, `listAlerts`, `listTraces`, and `fetchSummary`.
- Backend query API remains anchored on `/api/admin/...` routes.

---
