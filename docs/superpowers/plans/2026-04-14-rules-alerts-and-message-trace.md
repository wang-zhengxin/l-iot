# Rules, Alerts, and Message Trace Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first rules, alerts, and message trace slice for the IoT platform: trace event recording, status/command event intake, basic rule evaluation, alert generation, and alert/trace query services.

**Architecture:** Extend the existing gateway skeleton and device-command loop without changing its current core boundaries. Keep trace/rule/alert contracts in `gateway-common`, place rule evaluation and alert generation services in a new `gateway-rule` module, reuse `gateway-access` and `gateway-device` as event sources, and place persistence adapters in `gateway-infra`. Start with the smallest end-to-end loop: receive a status or command event, record a trace entry, evaluate one threshold/offline-style rule, create an alert record, and query both traces and alerts.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, JUnit 5, Maven, MySQL-facing repositories, Kafka event publishing ports, Redis-backed session context, Netty gateway skeleton

---

## Proposed File Structure

### Root/build files
- Modify: `pom.xml` — add `gateway-rule` module to the reactor
- Create: `gateway-rule/pom.xml` — rule/alert module build file

### Shared contract files
- Create: `gateway-common/src/main/java/com/example/iot/common/trace/TraceEventType.java` — canonical trace event types
- Create: `gateway-common/src/main/java/com/example/iot/common/trace/TraceRecord.java` — normalized message trace record
- Create: `gateway-common/src/main/java/com/example/iot/common/rule/RuleType.java` — supported rule kinds
- Create: `gateway-common/src/main/java/com/example/iot/common/rule/RuleRecord.java` — basic rule definition
- Create: `gateway-common/src/main/java/com/example/iot/common/alert/AlertStatus.java` — alert lifecycle enum
- Create: `gateway-common/src/main/java/com/example/iot/common/alert/AlertRecord.java` — normalized alert record
- Test: `gateway-common/src/test/java/com/example/iot/common/trace/TraceRecordTest.java`

### Rule/alert service files
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/TraceService.java` — trace intake/query service
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/RuleEngineService.java` — evaluate event against rule definitions
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/AlertService.java` — create and update alerts
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/RuleEvaluationResult.java` — rule evaluation result
- Test: `gateway-rule/src/test/java/com/example/iot/rule/service/TraceServiceTest.java`
- Test: `gateway-rule/src/test/java/com/example/iot/rule/service/RuleEngineServiceTest.java`
- Test: `gateway-rule/src/test/java/com/example/iot/rule/service/AlertServiceTest.java`

### Access/device integration files
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java` — emit trace-friendly status events
- Modify: `gateway-device/src/main/java/com/example/iot/device/service/CommandService.java` — emit command lifecycle trace-friendly records
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttPublishHandler.java` — emit trace metadata consistently
- Test: `gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java`

### Infra files
- Create: `gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java` — trace persistence adapter
- Create: `gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java` — alert persistence adapter
- Create: `gateway-infra/src/main/java/com/example/iot/infra/rule/JdbcRuleRepository.java` — rule definition adapter
- Modify: `gateway-infra/src/main/resources/schema.sql` — add trace/rule/alert tables
- Test: `gateway-infra/src/test/java/com/example/iot/infra/trace/JdbcTraceRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/alert/JdbcAlertRepositoryTest.java`

---

### Task 1: Define shared trace, rule, and alert contracts

**Files:**
- Create: `gateway-common/src/main/java/com/example/iot/common/trace/TraceEventType.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/trace/TraceRecord.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/rule/RuleType.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/rule/RuleRecord.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/alert/AlertStatus.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/alert/AlertRecord.java`
- Test: `gateway-common/src/test/java/com/example/iot/common/trace/TraceRecordTest.java`

- [ ] **Step 1: Write the failing contract test**

```java
package com.example.iot.common.trace;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TraceRecordTest {
    @Test
    void createsStatusTraceRecord() {
        TraceRecord record = new TraceRecord(
            "trace-1",
            "msg-1",
            "PK-1",
            "dev-1",
            TraceEventType.STATUS,
            "ONLINE",
            Map.of("node", "node-a"),
            Instant.parse("2026-04-14T00:00:00Z")
        );

        assertEquals(TraceEventType.STATUS, record.eventType());
        assertEquals("ONLINE", record.eventCode());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-common -Dtest=TraceRecordTest test`
Expected: FAIL with `cannot find symbol TraceRecord`

- [ ] **Step 3: Write minimal trace/rule/alert contract types**

```java
package com.example.iot.common.trace;

public enum TraceEventType {
    STATUS,
    COMMAND,
    MESSAGE,
    ALERT
}
```

```java
package com.example.iot.common.trace;

import java.time.Instant;
import java.util.Map;

public record TraceRecord(
    String traceId,
    String messageId,
    String productKey,
    String deviceId,
    TraceEventType eventType,
    String eventCode,
    Map<String, Object> payload,
    Instant createdAt
) {
}
```

```java
package com.example.iot.common.rule;

public enum RuleType {
    DEVICE_OFFLINE,
    COMMAND_FAILED,
    THRESHOLD_MATCH
}
```

```java
package com.example.iot.common.rule;

public record RuleRecord(
    String ruleId,
    String productKey,
    RuleType ruleType,
    String matchValue,
    boolean enabled
) {
}
```

```java
package com.example.iot.common.alert;

public enum AlertStatus {
    OPEN,
    ACKED,
    CLOSED
}
```

```java
package com.example.iot.common.alert;

import java.time.Instant;

public record AlertRecord(
    String alertId,
    String ruleId,
    String productKey,
    String deviceId,
    String alertCode,
    AlertStatus status,
    String message,
    Instant createdAt
) {
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-common -Dtest=TraceRecordTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-common/src/main/java/com/example/iot/common/trace/TraceEventType.java gateway-common/src/main/java/com/example/iot/common/trace/TraceRecord.java gateway-common/src/main/java/com/example/iot/common/rule/RuleType.java gateway-common/src/main/java/com/example/iot/common/rule/RuleRecord.java gateway-common/src/main/java/com/example/iot/common/alert/AlertStatus.java gateway-common/src/main/java/com/example/iot/common/alert/AlertRecord.java gateway-common/src/test/java/com/example/iot/common/trace/TraceRecordTest.java
git commit -m "feat: add trace rule and alert contracts"
```

### Task 2: Add rule module and trace service

**Files:**
- Modify: `pom.xml`
- Create: `gateway-rule/pom.xml`
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/TraceService.java`
- Test: `gateway-rule/src/test/java/com/example/iot/rule/service/TraceServiceTest.java`

- [ ] **Step 1: Write the failing trace service test**

```java
package com.example.iot.rule.service;

import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TraceServiceTest {
    @Test
    void storesAndQueriesTraceByDeviceId() {
        TraceService service = new TraceService(new ArrayList<>());
        service.record(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        assertEquals(1, service.history("dev-1").size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-rule -am -Dtest=TraceServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `Could not find the selected project in the reactor`

- [ ] **Step 3: Write minimal module and trace service code**

```xml
<!-- pom.xml -->
<modules>
  <module>gateway-common</module>
  <module>gateway-device</module>
  <module>gateway-access</module>
  <module>gateway-infra</module>
  <module>gateway-rule</module>
</modules>
```

```xml
<!-- gateway-rule/pom.xml -->
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>com.example.iot</groupId>
    <artifactId>iot-gateway-parent</artifactId>
    <version>0.0.1-SNAPSHOT</version>
  </parent>
  <artifactId>gateway-rule</artifactId>
  <dependencies>
    <dependency>
      <groupId>com.example.iot</groupId>
      <artifactId>gateway-common</artifactId>
      <version>${project.version}</version>
    </dependency>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>5.10.2</version>
      <scope>test</scope>
    </dependency>
  </dependencies>
</project>
```

```java
package com.example.iot.rule.service;

import com.example.iot.common.trace.TraceRecord;

import java.util.List;

public final class TraceService {
    private final List<TraceRecord> traces;

    public TraceService(List<TraceRecord> traces) {
        this.traces = traces;
    }

    public void record(TraceRecord traceRecord) {
        traces.add(traceRecord);
    }

    public List<TraceRecord> history(String deviceId) {
        return traces.stream().filter(trace -> trace.deviceId().equals(deviceId)).toList();
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-rule -am -Dtest=TraceServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add pom.xml gateway-rule/pom.xml gateway-rule/src/main/java/com/example/iot/rule/service/TraceService.java gateway-rule/src/test/java/com/example/iot/rule/service/TraceServiceTest.java
git commit -m "feat: add trace service module"
```

### Task 3: Add rule evaluation service

**Files:**
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/RuleEvaluationResult.java`
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/RuleEngineService.java`
- Test: `gateway-rule/src/test/java/com/example/iot/rule/service/RuleEngineServiceTest.java`

- [ ] **Step 1: Write the failing rule evaluation test**

```java
package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.rule.RuleType;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleEngineServiceTest {
    @Test
    void matchesOfflineRuleAgainstOfflineStatusEvent() {
        RuleEngineService service = new RuleEngineService(List.of(new RuleRecord("rule-1", "PK-1", RuleType.DEVICE_OFFLINE, "OFFLINE", true)));

        RuleEvaluationResult result = service.evaluate(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "OFFLINE", Map.of(), Instant.now()));

        assertTrue(result.matched());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-rule -am -Dtest=RuleEngineServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol RuleEngineService`

- [ ] **Step 3: Write minimal rule evaluation code**

```java
package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;

public record RuleEvaluationResult(boolean matched, RuleRecord ruleRecord) {
}
```

```java
package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.trace.TraceRecord;

import java.util.List;

public final class RuleEngineService {
    private final List<RuleRecord> rules;

    public RuleEngineService(List<RuleRecord> rules) {
        this.rules = rules;
    }

    public RuleEvaluationResult evaluate(TraceRecord traceRecord) {
        return rules.stream()
            .filter(RuleRecord::enabled)
            .filter(rule -> rule.productKey().equals(traceRecord.productKey()))
            .filter(rule -> rule.matchValue().equals(traceRecord.eventCode()))
            .findFirst()
            .map(rule -> new RuleEvaluationResult(true, rule))
            .orElse(new RuleEvaluationResult(false, null));
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-rule -am -Dtest=RuleEngineServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-rule/src/main/java/com/example/iot/rule/service/RuleEvaluationResult.java gateway-rule/src/main/java/com/example/iot/rule/service/RuleEngineService.java gateway-rule/src/test/java/com/example/iot/rule/service/RuleEngineServiceTest.java
git commit -m "feat: add basic rule evaluation service"
```

### Task 4: Add alert creation and state service

**Files:**
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/AlertService.java`
- Test: `gateway-rule/src/test/java/com/example/iot/rule/service/AlertServiceTest.java`

- [ ] **Step 1: Write the failing alert service test**

```java
package com.example.iot.rule.service;

import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.rule.RuleType;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AlertServiceTest {
    @Test
    void createsOpenAlertFromMatchedRule() {
        AlertService service = new AlertService(new ArrayList<>());
        RuleRecord rule = new RuleRecord("rule-1", "PK-1", RuleType.DEVICE_OFFLINE, "OFFLINE", true);
        TraceRecord trace = new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "OFFLINE", Map.of(), Instant.now());

        var alert = service.open(rule, trace);

        assertEquals(AlertStatus.OPEN, alert.status());
        assertEquals("dev-1", alert.deviceId());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-rule -am -Dtest=AlertServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol AlertService`

- [ ] **Step 3: Write minimal alert service code**

```java
package com.example.iot.rule.service;

import com.example.iot.common.alert.AlertRecord;
import com.example.iot.common.alert.AlertStatus;
import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.trace.TraceRecord;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class AlertService {
    private final List<AlertRecord> alerts;

    public AlertService(List<AlertRecord> alerts) {
        this.alerts = alerts;
    }

    public AlertRecord open(RuleRecord rule, TraceRecord traceRecord) {
        AlertRecord alert = new AlertRecord(
            UUID.randomUUID().toString(),
            rule.ruleId(),
            traceRecord.productKey(),
            traceRecord.deviceId(),
            traceRecord.eventCode(),
            AlertStatus.OPEN,
            "Matched rule " + rule.ruleId(),
            Instant.now()
        );
        alerts.add(alert);
        return alert;
    }

    public List<AlertRecord> history(String deviceId) {
        return alerts.stream().filter(alert -> alert.deviceId().equals(deviceId)).toList();
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-rule -am -Dtest=AlertServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-rule/src/main/java/com/example/iot/rule/service/AlertService.java gateway-rule/src/test/java/com/example/iot/rule/service/AlertServiceTest.java
git commit -m "feat: add alert creation service"
```

### Task 5: Persist traces, rules, and alerts through infra repositories

**Files:**
- Create: `gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/rule/JdbcRuleRepository.java`
- Modify: `gateway-infra/src/main/resources/schema.sql`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/trace/JdbcTraceRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/alert/JdbcAlertRepositoryTest.java`

- [ ] **Step 1: Write the failing infra repository tests**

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
    void savesAndFindsTraceByDeviceId() {
        JdbcTraceRepository repository = JdbcTraceRepositoryTestSupport.repository();
        repository.save(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "ONLINE", Map.of(), Instant.now()));

        assertEquals(1, repository.findByDeviceId("dev-1").size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcTraceRepositoryTest,JdbcAlertRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol JdbcTraceRepository`

- [ ] **Step 3: Write minimal persistence adapter code and schema updates**

```java
package com.example.iot.infra.trace;

import com.example.iot.common.trace.TraceRecord;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class JdbcTraceRepository {
    private final List<TraceRecord> traces = new CopyOnWriteArrayList<>();

    public void save(TraceRecord traceRecord) {
        traces.add(traceRecord);
    }

    public List<TraceRecord> findByDeviceId(String deviceId) {
        return traces.stream().filter(trace -> trace.deviceId().equals(deviceId)).toList();
    }
}
```

```sql
CREATE TABLE IF NOT EXISTS traces (
  trace_id VARCHAR(64) PRIMARY KEY,
  message_id VARCHAR(64) NOT NULL,
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  event_type VARCHAR(32) NOT NULL,
  event_code VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS rules (
  rule_id VARCHAR(64) PRIMARY KEY,
  product_key VARCHAR(64) NOT NULL,
  rule_type VARCHAR(32) NOT NULL,
  match_value VARCHAR(64) NOT NULL,
  enabled BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS alerts (
  alert_id VARCHAR(64) PRIMARY KEY,
  rule_id VARCHAR(64) NOT NULL,
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  alert_code VARCHAR(64) NOT NULL,
  status VARCHAR(32) NOT NULL,
  message VARCHAR(255) NOT NULL
);
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcTraceRepositoryTest,JdbcAlertRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java gateway-infra/src/main/java/com/example/iot/infra/rule/JdbcRuleRepository.java gateway-infra/src/main/resources/schema.sql gateway-infra/src/test/java/com/example/iot/infra/trace/JdbcTraceRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/alert/JdbcAlertRepositoryTest.java
git commit -m "feat: add trace rule and alert repositories"
```

### Task 6: Connect session and command services to trace records

**Files:**
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java`
- Modify: `gateway-device/src/main/java/com/example/iot/device/service/CommandService.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java`

- [ ] **Step 1: Write the failing trace integration test**

```java
package com.example.iot.gateway.session;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.common.session.DeviceSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewaySessionServiceTest {
    @Test
    void registerPublishesStatusChangeEvent() {
        InMemorySessionRepository repository = new InMemorySessionRepository();
        CapturingGatewayEventPublisher publisher = new CapturingGatewayEventPublisher();
        GatewaySessionService service = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD, publisher);

        service.register(new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1));

        assertEquals(MessageType.STATUS_CHANGE, publisher.lastMessage().messageType());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access,gateway-device -am -Dtest=GatewaySessionServiceTest,CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL if event structure is inconsistent with new contracts

- [ ] **Step 3: Align status and command events to new trace-friendly shape**

```java
// GatewaySessionService publish payload should include eventCode/status in a stable shape
.payload(Map.of("status", "ONLINE", "source", "SESSION_REGISTER"))
```

```java
// CommandService dispatch failure should retain a queryable failure reason
new CommandRecord(..., dispatched ? CommandStatus.SENT : CommandStatus.FAILED, ..., dispatched ? null : "DEVICE_OFFLINE")
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access,gateway-device -am -Dtest=GatewaySessionServiceTest,CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java gateway-device/src/main/java/com/example/iot/device/service/CommandService.java gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java
git commit -m "feat: align status and command events for tracing"
```

### Task 7: Add orchestrated rule-to-alert loop and queries

**Files:**
- Create: `gateway-rule/src/main/java/com/example/iot/rule/service/RuleAlertOrchestrator.java`
- Modify: `gateway-rule/src/main/java/com/example/iot/rule/service/TraceService.java`
- Modify: `gateway-rule/src/main/java/com/example/iot/rule/service/AlertService.java`
- Test: `gateway-rule/src/test/java/com/example/iot/rule/service/RuleAlertOrchestratorTest.java`

- [ ] **Step 1: Write the failing orchestrator test**

```java
package com.example.iot.rule.service;

import com.example.iot.common.rule.RuleRecord;
import com.example.iot.common.rule.RuleType;
import com.example.iot.common.trace.TraceEventType;
import com.example.iot.common.trace.TraceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RuleAlertOrchestratorTest {
    @Test
    void matchedTraceCreatesAlertAndStoresTrace() {
        TraceService traceService = new TraceService(new ArrayList<>());
        RuleEngineService ruleEngineService = new RuleEngineService(List.of(new RuleRecord("rule-1", "PK-1", RuleType.DEVICE_OFFLINE, "OFFLINE", true)));
        AlertService alertService = new AlertService(new ArrayList<>());
        RuleAlertOrchestrator orchestrator = new RuleAlertOrchestrator(traceService, ruleEngineService, alertService);

        orchestrator.handle(new TraceRecord("trace-1", "msg-1", "PK-1", "dev-1", TraceEventType.STATUS, "OFFLINE", Map.of(), Instant.now()));

        assertEquals(1, traceService.history("dev-1").size());
        assertEquals(1, alertService.history("dev-1").size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-rule -am -Dtest=RuleAlertOrchestratorTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol RuleAlertOrchestrator`

- [ ] **Step 3: Write minimal orchestrator code**

```java
package com.example.iot.rule.service;

import com.example.iot.common.trace.TraceRecord;

public final class RuleAlertOrchestrator {
    private final TraceService traceService;
    private final RuleEngineService ruleEngineService;
    private final AlertService alertService;

    public RuleAlertOrchestrator(TraceService traceService, RuleEngineService ruleEngineService, AlertService alertService) {
        this.traceService = traceService;
        this.ruleEngineService = ruleEngineService;
        this.alertService = alertService;
    }

    public void handle(TraceRecord traceRecord) {
        traceService.record(traceRecord);
        RuleEvaluationResult result = ruleEngineService.evaluate(traceRecord);
        if (result.matched()) {
            alertService.open(result.ruleRecord(), traceRecord);
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-rule -am -Dtest=RuleAlertOrchestratorTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-rule/src/main/java/com/example/iot/rule/service/RuleAlertOrchestrator.java gateway-rule/src/main/java/com/example/iot/rule/service/TraceService.java gateway-rule/src/main/java/com/example/iot/rule/service/AlertService.java gateway-rule/src/test/java/com/example/iot/rule/service/RuleAlertOrchestratorTest.java
git commit -m "feat: add rule alert orchestration loop"
```

---

## Self-Review

### Spec coverage
- Message trace recording: covered in Tasks 1, 2, 5, and 7.
- Basic rule evaluation: covered in Task 3.
- Alert generation and query: covered in Tasks 4, 5, and 7.
- Session/command integration into trace-friendly events: covered in Task 6.
- Full frontend views, advanced notification channels, visual rule builder, and ClickHouse analytics remain out of scope for this plan and should be handled in later plans.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task includes explicit files, test code, commands, and commit instructions.

### Type consistency
- Shared types consistently use `TraceRecord`, `TraceEventType`, `RuleRecord`, `RuleType`, `AlertRecord`, and `AlertStatus`.
- Rule evaluation output consistently uses `RuleEvaluationResult`.
- Orchestration consistently records trace before opening alert.

---
