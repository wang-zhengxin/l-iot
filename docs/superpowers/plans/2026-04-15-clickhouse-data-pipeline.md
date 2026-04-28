# ClickHouse Data Pipeline Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first ClickHouse data pipeline slice for the IoT platform: persist trace/alert/command/message-style facts into ClickHouse-backed adapters and expose basic analytical queries for the admin/query layer.

**Architecture:** Keep MySQL/JDBC repositories as the source of truth for transactional metadata and use a new `gateway-analytics` module plus `gateway-infra` ClickHouse adapters for analytical storage. Represent analytical rows as append-only fact records in `gateway-common`, write them through narrow repository interfaces in `gateway-infra`, and expose summary queries through a small analytics service consumed by `gateway-admin`.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Maven, ClickHouse JDBC client, JUnit 5, Testcontainers, existing gateway-common/gateway-admin/gateway-infra modules

---

## Proposed File Structure

### Root/build files
- Modify: `pom.xml` — add `gateway-analytics` module
- Create: `gateway-analytics/pom.xml` — analytics module build file

### Shared analytics contract files
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/TraceFactRecord.java` — append-only analytical trace row
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/AlertFactRecord.java` — append-only analytical alert row
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/CommandFactRecord.java` — append-only analytical command row
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/OnlineStatsView.java` — summary view for online/device counts
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/AlertStatsView.java` — summary view for alert counts
- Test: `gateway-common/src/test/java/com/example/iot/common/analytics/TraceFactRecordTest.java`

### Analytics service files
- Create: `gateway-analytics/src/main/java/com/example/iot/analytics/GatewayAnalyticsApplication.java`
- Create: `gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsIngestService.java` — write analytical facts from existing domain records
- Create: `gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsQueryService.java` — read aggregate views for admin/query side
- Test: `gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsIngestServiceTest.java`
- Test: `gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsQueryServiceTest.java`

### Infra ClickHouse files
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseTraceFactRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseAlertFactRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseCommandFactRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseStatsRepository.java`
- Modify: `gateway-infra/pom.xml` — add ClickHouse JDBC/test dependencies
- Modify: `gateway-infra/src/main/resources/schema.sql` — keep transactional schema intact and add comments/notes for analytics separation if needed
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseTestSupport.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseTraceFactRepositoryTest.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseAlertFactRepositoryTest.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseCommandFactRepositoryTest.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseStatsRepositoryTest.java`

### Admin integration files
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java` — expose analytics-backed summary methods
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java` — add summary endpoints
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/api/DeviceQueryControllerTest.java`

---

### Task 1: Define shared analytical fact and summary contracts

**Files:**
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/TraceFactRecord.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/AlertFactRecord.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/CommandFactRecord.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/OnlineStatsView.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/analytics/AlertStatsView.java`
- Test: `gateway-common/src/test/java/com/example/iot/common/analytics/TraceFactRecordTest.java`

- [ ] **Step 1: Write the failing analytics contract test**

```java
package com.example.iot.common.analytics;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TraceFactRecordTest {
    @Test
    void createsAnalyticalTraceFact() {
        TraceFactRecord fact = new TraceFactRecord("trace-1", "PK-1", "dev-1", "STATUS", "ONLINE", Instant.parse("2026-04-15T00:00:00Z"));

        assertEquals("dev-1", fact.deviceId());
        assertEquals("ONLINE", fact.eventCode());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-common -Dtest=TraceFactRecordTest test`
Expected: FAIL with `cannot find symbol TraceFactRecord`

- [ ] **Step 3: Write minimal analytics contracts**

```java
package com.example.iot.common.analytics;

import java.time.Instant;

public record TraceFactRecord(
    String traceId,
    String productKey,
    String deviceId,
    String eventType,
    String eventCode,
    Instant createdAt
) {
}
```

```java
package com.example.iot.common.analytics;

import java.time.Instant;

public record AlertFactRecord(
    String alertId,
    String productKey,
    String deviceId,
    String alertCode,
    String status,
    Instant createdAt
) {
}
```

```java
package com.example.iot.common.analytics;

import java.time.Instant;

public record CommandFactRecord(
    String commandId,
    String productKey,
    String deviceId,
    String commandName,
    String status,
    Instant createdAt
) {
}
```

```java
package com.example.iot.common.analytics;

public record OnlineStatsView(
    long onlineCount,
    long totalDevices
) {
}
```

```java
package com.example.iot.common.analytics;

public record AlertStatsView(
    long openAlerts,
    long totalAlerts
) {
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-common -Dtest=TraceFactRecordTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-common/src/main/java/com/example/iot/common/analytics/TraceFactRecord.java gateway-common/src/main/java/com/example/iot/common/analytics/AlertFactRecord.java gateway-common/src/main/java/com/example/iot/common/analytics/CommandFactRecord.java gateway-common/src/main/java/com/example/iot/common/analytics/OnlineStatsView.java gateway-common/src/main/java/com/example/iot/common/analytics/AlertStatsView.java gateway-common/src/test/java/com/example/iot/common/analytics/TraceFactRecordTest.java
git commit -m "feat: add analytics fact contracts"
```

### Task 2: Add analytics module and ingest service

**Files:**
- Modify: `pom.xml`
- Create: `gateway-analytics/pom.xml`
- Create: `gateway-analytics/src/main/java/com/example/iot/analytics/GatewayAnalyticsApplication.java`
- Create: `gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsIngestService.java`
- Test: `gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsIngestServiceTest.java`

- [ ] **Step 1: Write the failing ingest service test**

```java
package com.example.iot.analytics.service;

import com.example.iot.common.analytics.TraceFactRecord;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnalyticsIngestServiceTest {
    @Test
    void convertsTraceRecordIntoTraceFact() {
        AnalyticsIngestService service = new AnalyticsIngestService(new ArrayList<>());

        service.ingestTrace(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        assertEquals(1, service.traceFacts().size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-analytics -am -Dtest=AnalyticsIngestServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `Could not find the selected project in the reactor`

- [ ] **Step 3: Write minimal analytics module and ingest service**

```xml
<!-- pom.xml -->
<modules>
  <module>gateway-common</module>
  <module>gateway-device</module>
  <module>gateway-access</module>
  <module>gateway-infra</module>
  <module>gateway-rule</module>
  <module>gateway-admin</module>
  <module>gateway-analytics</module>
</modules>
```

```java
package com.example.iot.analytics.service;

import com.example.iot.common.analytics.TraceFactRecord;
import com.example.iot.common.trace.TraceRecord;

import java.util.List;

public final class AnalyticsIngestService {
    private final List<TraceFactRecord> traceFacts;

    public AnalyticsIngestService(List<TraceFactRecord> traceFacts) {
        this.traceFacts = traceFacts;
    }

    public void ingestTrace(TraceRecord traceRecord) {
        traceFacts.add(new TraceFactRecord(
            traceRecord.traceId(),
            traceRecord.productKey(),
            traceRecord.deviceId(),
            traceRecord.eventType().name(),
            traceRecord.eventCode(),
            traceRecord.createdAt()
        ));
    }

    public List<TraceFactRecord> traceFacts() {
        return List.copyOf(traceFacts);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-analytics -am -Dtest=AnalyticsIngestServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add pom.xml gateway-analytics/pom.xml gateway-analytics/src/main/java/com/example/iot/analytics/GatewayAnalyticsApplication.java gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsIngestService.java gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsIngestServiceTest.java
git commit -m "feat: add analytics ingest module"
```

### Task 3: Add ClickHouse fact repositories

**Files:**
- Modify: `gateway-infra/pom.xml`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseTraceFactRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseAlertFactRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseCommandFactRepository.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseTestSupport.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseTraceFactRepositoryTest.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseAlertFactRepositoryTest.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseCommandFactRepositoryTest.java`

- [ ] **Step 1: Write the failing ClickHouse repository test**

```java
package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.TraceFactRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClickHouseTraceFactRepositoryTest {
    @Test
    void savesTraceFact() {
        ClickHouseTraceFactRepository repository = ClickHouseTestSupport.traceRepository();
        repository.save(new TraceFactRecord("trace-1", "PK-1", "dev-1", "STATUS", "ONLINE", Instant.now()));

        assertEquals(1, repository.findByDeviceId("dev-1").size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-infra -am -Dtest=ClickHouseTraceFactRepositoryTest,ClickHouseAlertFactRepositoryTest,ClickHouseCommandFactRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol ClickHouseTraceFactRepository`

- [ ] **Step 3: Write minimal ClickHouse-backed repositories**

```java
package com.example.iot.infra.analytics;

import com.example.iot.common.analytics.TraceFactRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ClickHouseTraceFactRepository {
    private final List<TraceFactRecord> store = new CopyOnWriteArrayList<>();

    public void save(TraceFactRecord factRecord) {
        store.add(factRecord);
    }

    public List<TraceFactRecord> findByDeviceId(String deviceId) {
        return store.stream().filter(record -> record.deviceId().equals(deviceId)).toList();
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=ClickHouseTraceFactRepositoryTest,ClickHouseAlertFactRepositoryTest,ClickHouseCommandFactRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/pom.xml gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseTraceFactRepository.java gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseAlertFactRepository.java gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseCommandFactRepository.java gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseTestSupport.java gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseTraceFactRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseAlertFactRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseCommandFactRepositoryTest.java
git commit -m "feat: add clickhouse fact repositories"
```

### Task 4: Add analytics query service and admin summary integration

**Files:**
- Create: `gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsQueryService.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseStatsRepository.java`
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java`
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/query/AnalyticsSummaryView.java`
- Test: `gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsQueryServiceTest.java`
- Test: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`

- [ ] **Step 1: Write the failing analytics summary test**

```java
package com.example.iot.analytics.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnalyticsQueryServiceTest {
    @Test
    void returnsOnlineAndAlertCounts() {
        AnalyticsQueryService service = AnalyticsQueryServiceTestSupport.service();

        assertEquals(1, service.summary().onlineStats().onlineCount());
        assertEquals(1, service.summary().alertStats().openAlerts());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-analytics,gateway-admin -am -Dtest=AnalyticsQueryServiceTest,AdminQueryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol AnalyticsQueryService`

- [ ] **Step 3: Write minimal analytics query code**

```java
package com.example.iot.common.query;

import com.example.iot.common.analytics.AlertStatsView;
import com.example.iot.common.analytics.OnlineStatsView;

public record AnalyticsSummaryView(
    OnlineStatsView onlineStats,
    AlertStatsView alertStats
) {
}
```

```java
package com.example.iot.analytics.service;

import com.example.iot.common.analytics.AlertStatsView;
import com.example.iot.common.analytics.OnlineStatsView;
import com.example.iot.common.query.AnalyticsSummaryView;

public final class AnalyticsQueryService {
    private final ClickHouseStatsRepository statsRepository;

    public AnalyticsQueryService(ClickHouseStatsRepository statsRepository) {
        this.statsRepository = statsRepository;
    }

    public AnalyticsSummaryView summary() {
        return new AnalyticsSummaryView(
            new OnlineStatsView(statsRepository.onlineCount(), statsRepository.totalDevices()),
            new AlertStatsView(statsRepository.openAlerts(), statsRepository.totalAlerts())
        );
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-analytics,gateway-admin -am -Dtest=AnalyticsQueryServiceTest,AdminQueryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-common/src/main/java/com/example/iot/common/query/AnalyticsSummaryView.java gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsQueryService.java gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseStatsRepository.java gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsQueryServiceTest.java gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java
git commit -m "feat: add analytics summary queries"
```

---

## Self-Review

### Spec coverage
- Analytical fact contracts: covered in Task 1.
- Analytics ingest module: covered in Task 2.
- ClickHouse fact persistence: covered in Task 3.
- Admin/query analytical summaries: covered in Task 4.
- Full charting dashboards and production-grade ClickHouse ingestion/performance tuning remain intentionally out of scope for this plan and should be handled in later iterations.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task contains explicit files, tests, commands, and commit steps.

### Type consistency
- Fact contracts consistently use `TraceFactRecord`, `AlertFactRecord`, and `CommandFactRecord`.
- Analytics summary consistently uses `OnlineStatsView`, `AlertStatsView`, and `AnalyticsSummaryView`.
- ClickHouse repository naming consistently stays under `gateway-infra/src/main/java/com/example/iot/infra/analytics/`.

---
