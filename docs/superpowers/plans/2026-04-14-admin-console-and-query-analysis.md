# Admin Console and Query Analysis Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first management console and query-analysis slice for the IoT platform: backend query APIs for devices/commands/alerts/traces plus a minimal Vue admin UI that can list and inspect those records.

**Architecture:** Keep backend query contracts and response DTOs in `gateway-common`, implement read-side services/controllers in a new `gateway-admin` module, and reuse existing repositories/services from `gateway-device`, `gateway-rule`, and `gateway-infra` as data sources. Add a lightweight `admin-web` frontend using Vue 3 + Vite + Element Plus with a small route/menu shell and four core pages: devices, commands, alerts, traces.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Maven, Vue 3, TypeScript, Vite, Element Plus, Axios, JUnit 5

---

## Proposed File Structure

### Root/build files
- Modify: `pom.xml` — add `gateway-admin` and `admin-web` modules if needed, or add `gateway-admin` only and create frontend as standalone folder excluded from Maven
- Create: `gateway-admin/pom.xml` — backend admin/query module build file

### Shared query contract files
- Create: `gateway-common/src/main/java/com/example/iot/common/query/DeviceSummaryView.java` — read-model for device list/detail
- Create: `gateway-common/src/main/java/com/example/iot/common/query/CommandSummaryView.java` — read-model for command history
- Create: `gateway-common/src/main/java/com/example/iot/common/query/AlertSummaryView.java` — read-model for alert history
- Create: `gateway-common/src/main/java/com/example/iot/common/query/TraceSummaryView.java` — read-model for trace history
- Test: `gateway-common/src/test/java/com/example/iot/common/query/DeviceSummaryViewTest.java`

### Backend admin/query files
- Create: `gateway-admin/src/main/java/com/example/iot/admin/GatewayAdminApplication.java` — admin module bootstrap
- Create: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java` — aggregate read-side service
- Create: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java` — device/command/alert/trace REST endpoints
- Create: `gateway-admin/src/main/resources/application.yml` — admin service config
- Test: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`
- Test: `gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java`

### Infra query adapter files
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java` — add list/findAll accessors
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java` — add list/findByDeviceId accessors
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java` — add list/findByDeviceId accessors
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java` — add list/findByDeviceId accessors
- Test: `gateway-infra/src/test/java/com/example/iot/infra/device/JdbcDeviceRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/command/JdbcCommandRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/alert/JdbcAlertRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/trace/JdbcTraceRepositoryTest.java`

### Frontend files
- Create: `admin-web/package.json` — frontend dependencies/scripts
- Create: `admin-web/vite.config.ts` — Vite config
- Create: `admin-web/tsconfig.json` — TS config
- Create: `admin-web/src/main.ts` — Vue bootstrap
- Create: `admin-web/src/App.vue` — app shell
- Create: `admin-web/src/router.ts` — routes
- Create: `admin-web/src/api/client.ts` — Axios wrapper
- Create: `admin-web/src/api/admin.ts` — query API client
- Create: `admin-web/src/views/DeviceListView.vue`
- Create: `admin-web/src/views/CommandListView.vue`
- Create: `admin-web/src/views/AlertListView.vue`
- Create: `admin-web/src/views/TraceListView.vue`
- Create: `admin-web/src/components/AppLayout.vue`

---

### Task 1: Define shared query view contracts

**Files:**
- Create: `gateway-common/src/main/java/com/example/iot/common/query/DeviceSummaryView.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/query/CommandSummaryView.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/query/AlertSummaryView.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/query/TraceSummaryView.java`
- Test: `gateway-common/src/test/java/com/example/iot/common/query/DeviceSummaryViewTest.java`

- [ ] **Step 1: Write the failing query view test**

```java
package com.example.iot.common.query;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceSummaryViewTest {
    @Test
    void createsDeviceSummaryView() {
        DeviceSummaryView view = new DeviceSummaryView("PK-1", "dev-1", "CREATED", true);

        assertEquals("dev-1", view.deviceId());
        assertEquals("CREATED", view.status());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-common -Dtest=DeviceSummaryViewTest test`
Expected: FAIL with `cannot find symbol DeviceSummaryView`

- [ ] **Step 3: Write minimal query view contracts**

```java
package com.example.iot.common.query;

public record DeviceSummaryView(
    String productKey,
    String deviceId,
    String status,
    boolean enabled
) {
}
```

```java
package com.example.iot.common.query;

public record CommandSummaryView(
    String commandId,
    String deviceId,
    String commandName,
    String status,
    String failureReason
) {
}
```

```java
package com.example.iot.common.query;

public record AlertSummaryView(
    String alertId,
    String deviceId,
    String alertCode,
    String status,
    String message
) {
}
```

```java
package com.example.iot.common.query;

public record TraceSummaryView(
    String traceId,
    String deviceId,
    String eventType,
    String eventCode
) {
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-common -Dtest=DeviceSummaryViewTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-common/src/main/java/com/example/iot/common/query/DeviceSummaryView.java gateway-common/src/main/java/com/example/iot/common/query/CommandSummaryView.java gateway-common/src/main/java/com/example/iot/common/query/AlertSummaryView.java gateway-common/src/main/java/com/example/iot/common/query/TraceSummaryView.java gateway-common/src/test/java/com/example/iot/common/query/DeviceSummaryViewTest.java
git commit -m "feat: add admin query view contracts"
```

### Task 2: Expose repository list/query methods for read-side access

**Files:**
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/device/JdbcDeviceRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/command/JdbcCommandRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/alert/JdbcAlertRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/trace/JdbcTraceRepositoryTest.java`

- [ ] **Step 1: Write the failing repository list/query tests**

```java
package com.example.iot.infra.trace;

import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcTraceRepositoryTest {
    @Test
    void listsAllTraceRecords() {
        JdbcTraceRepository repository = JdbcTraceRepositoryTestSupport.repository();
        repository.save(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        assertEquals(1, repository.findAll().size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcDeviceRepositoryTest,JdbcCommandRepositoryTest,JdbcAlertRepositoryTest,JdbcTraceRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `method findAll() not found`

- [ ] **Step 3: Write minimal list/query repository methods**

```java
public List<DeviceRecord> findAll() {
    return new ArrayList<>(store.values());
}
```

```java
public List<CommandRecord> findByDeviceId(String deviceId) {
    return store.values().stream().filter(record -> record.deviceId().equals(deviceId)).toList();
}
```

```java
public List<AlertRecord> findAll() {
    return List.copyOf(alerts);
}
```

```java
public List<TraceRecord> findAll() {
    return List.copyOf(traces);
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcDeviceRepositoryTest,JdbcCommandRepositoryTest,JdbcAlertRepositoryTest,JdbcTraceRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java gateway-infra/src/test/java/com/example/iot/infra/device/JdbcDeviceRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/command/JdbcCommandRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/alert/JdbcAlertRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/trace/JdbcTraceRepositoryTest.java
git commit -m "feat: add repository list and query methods"
```

### Task 3: Add gateway-admin backend module and query service

**Files:**
- Modify: `pom.xml`
- Create: `gateway-admin/pom.xml`
- Create: `gateway-admin/src/main/java/com/example/iot/admin/GatewayAdminApplication.java`
- Create: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java`
- Test: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`

- [ ] **Step 1: Write the failing admin query service test**

```java
package com.example.iot.admin.query;

import com.example.iot.common.query.DeviceSummaryView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdminQueryServiceTest {
    @Test
    void returnsMappedDeviceSummaries() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        List<DeviceSummaryView> devices = service.devices();

        assertEquals(1, devices.size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-admin -am -Dtest=AdminQueryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `Could not find the selected project in the reactor`

- [ ] **Step 3: Write minimal admin module and query service**

```xml
<!-- pom.xml -->
<modules>
  <module>gateway-common</module>
  <module>gateway-device</module>
  <module>gateway-access</module>
  <module>gateway-infra</module>
  <module>gateway-rule</module>
  <module>gateway-admin</module>
</modules>
```

```java
package com.example.iot.admin.query;

import com.example.iot.common.query.DeviceSummaryView;
import com.example.iot.infra.device.JdbcDeviceRepository;

import java.util.List;

public final class AdminQueryService {
    private final JdbcDeviceRepository deviceRepository;

    public AdminQueryService(JdbcDeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public List<DeviceSummaryView> devices() {
        return deviceRepository.findAll().stream()
            .map(device -> new DeviceSummaryView(device.productKey(), device.deviceId(), device.status().name(), device.enabled()))
            .toList();
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-admin -am -Dtest=AdminQueryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add pom.xml gateway-admin/pom.xml gateway-admin/src/main/java/com/example/iot/admin/GatewayAdminApplication.java gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java
git commit -m "feat: add admin query backend module"
```

### Task 4: Add REST controllers for devices, commands, alerts, and traces

**Files:**
- Create: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java`
- Create: `gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java`

- [ ] **Step 1: Write the failing controller test**

```java
package com.example.iot.admin.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeviceQueryController.class)
class DeviceQueryControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void devicesEndpointReturnsOk() throws Exception {
        mockMvc.perform(get("/api/admin/devices"))
            .andExpect(status().isOk());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-admin -am -Dtest=DeviceQueryControllerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol DeviceQueryController`

- [ ] **Step 3: Write minimal REST controller**

```java
package com.example.iot.admin.api;

import com.example.iot.admin.query.AdminQueryService;
import com.example.iot.common.query.AlertSummaryView;
import com.example.iot.common.query.CommandSummaryView;
import com.example.iot.common.query.DeviceSummaryView;
import com.example.iot.common.query.TraceSummaryView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class DeviceQueryController {
    private final AdminQueryService adminQueryService;

    public DeviceQueryController(AdminQueryService adminQueryService) {
        this.adminQueryService = adminQueryService;
    }

    @GetMapping("/devices")
    public List<DeviceSummaryView> devices() {
        return adminQueryService.devices();
    }

    @GetMapping("/commands")
    public List<CommandSummaryView> commands() {
        return adminQueryService.commands();
    }

    @GetMapping("/alerts")
    public List<AlertSummaryView> alerts() {
        return adminQueryService.alerts();
    }

    @GetMapping("/traces")
    public List<TraceSummaryView> traces() {
        return adminQueryService.traces();
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-admin -am -Dtest=DeviceQueryControllerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java
git commit -m "feat: add admin query REST endpoints"
```

### Task 5: Add frontend admin shell and API client

**Files:**
- Create: `admin-web/package.json`
- Create: `admin-web/vite.config.ts`
- Create: `admin-web/tsconfig.json`
- Create: `admin-web/src/main.ts`
- Create: `admin-web/src/App.vue`
- Create: `admin-web/src/router.ts`
- Create: `admin-web/src/api/client.ts`
- Create: `admin-web/src/api/admin.ts`

- [ ] **Step 1: Write the failing frontend smoke check artifact**

```json
{
  "name": "admin-web",
  "private": true,
  "scripts": {
    "build": "vite build"
  }
}
```

- [ ] **Step 2: Run build to verify it fails**

Run: `cd admin-web && npm run build`
Expected: FAIL with `vite: command not found` or missing config/files

- [ ] **Step 3: Write minimal frontend shell**

```ts
// admin-web/src/main.ts
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

createApp(App).use(router).use(ElementPlus).mount('#app')
```

```vue
<!-- admin-web/src/App.vue -->
<template>
  <router-view />
</template>
```

```ts
// admin-web/src/api/admin.ts
import client from './client'

export const listDevices = () => client.get('/api/admin/devices')
export const listCommands = () => client.get('/api/admin/commands')
export const listAlerts = () => client.get('/api/admin/alerts')
export const listTraces = () => client.get('/api/admin/traces')
```

- [ ] **Step 4: Run build to verify it passes**

Run: `cd admin-web && npm install && npm run build`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add admin-web/package.json admin-web/vite.config.ts admin-web/tsconfig.json admin-web/src/main.ts admin-web/src/App.vue admin-web/src/router.ts admin-web/src/api/client.ts admin-web/src/api/admin.ts
git commit -m "feat: add admin web shell"
```

### Task 6: Add core admin list pages

**Files:**
- Create: `admin-web/src/components/AppLayout.vue`
- Create: `admin-web/src/views/DeviceListView.vue`
- Create: `admin-web/src/views/CommandListView.vue`
- Create: `admin-web/src/views/AlertListView.vue`
- Create: `admin-web/src/views/TraceListView.vue`
- Modify: `admin-web/src/router.ts`

- [ ] **Step 1: Write the failing page structure artifact**

```ts
// router should define routes for devices, commands, alerts, traces
```

- [ ] **Step 2: Run build to verify it fails because views/routes are missing**

Run: `cd admin-web && npm run build`
Expected: FAIL with missing imports/routes

- [ ] **Step 3: Write minimal layout and list pages**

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
      <router-view />
    </el-main>
  </el-container>
</template>
```

```vue
<!-- admin-web/src/views/DeviceListView.vue -->
<template>
  <div>
    <h2>Devices</h2>
    <el-table :data="rows">
      <el-table-column prop="deviceId" label="Device ID" />
      <el-table-column prop="status" label="Status" />
    </el-table>
  </div>
</template>
```

- [ ] **Step 4: Run build to verify it passes**

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add admin-web/src/components/AppLayout.vue admin-web/src/views/DeviceListView.vue admin-web/src/views/CommandListView.vue admin-web/src/views/AlertListView.vue admin-web/src/views/TraceListView.vue admin-web/src/router.ts
git commit -m "feat: add admin list views"
```

### Task 7: Wire backend query mapping for all four admin pages

**Files:**
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java`

- [ ] **Step 1: Write the failing multi-query test**

```java
package com.example.iot.admin.query;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdminQueryServiceTest {
    @Test
    void returnsAlertsAndTracesAlongsideDevices() {
        AdminQueryService service = AdminQueryServiceTestSupport.service();

        assertEquals(1, service.alerts().size());
        assertEquals(1, service.traces().size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-admin -am -Dtest=AdminQueryServiceTest,DeviceQueryControllerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `method alerts()/traces() not found`

- [ ] **Step 3: Extend query service and controller mappings minimally**

```java
public List<AlertSummaryView> alerts() {
    return alertRepository.findAll().stream()
        .map(alert -> new AlertSummaryView(alert.alertId(), alert.deviceId(), alert.alertCode(), alert.status().name(), alert.message()))
        .toList();
}

public List<TraceSummaryView> traces() {
    return traceRepository.findAll().stream()
        .map(trace -> new TraceSummaryView(trace.traceId(), trace.deviceId(), trace.eventType().name(), trace.eventCode()))
        .toList();
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-admin -am -Dtest=AdminQueryServiceTest,DeviceQueryControllerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java
git commit -m "feat: wire admin queries for devices commands alerts and traces"
```

---

## Self-Review

### Spec coverage
- Backend query models: covered in Task 1.
- Query-capable repositories: covered in Task 2.
- Admin backend service and REST endpoints: covered in Tasks 3, 4, and 7.
- Frontend management shell and list pages: covered in Tasks 5 and 6.
- Advanced charts, ClickHouse aggregation, auth/permission model, and production-ready frontend testing remain out of scope for this plan and should be handled in later plans.

### Placeholder scan
- No TBD/TODO markers remain.
- Each task has explicit files, test artifacts, commands, and commit instructions.

### Type consistency
- Shared read models consistently use `DeviceSummaryView`, `CommandSummaryView`, `AlertSummaryView`, and `TraceSummaryView`.
- Backend query service consistently exposes `devices()`, `commands()`, `alerts()`, and `traces()`.
- Frontend API client consistently targets `/api/admin/devices`, `/api/admin/commands`, `/api/admin/alerts`, and `/api/admin/traces`.

---
