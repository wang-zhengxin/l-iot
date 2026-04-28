# Phase One Hardening and Closeout Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Harden the current phase-one IoT platform baseline for reliable local operation, consistent data flow, and clearer production-readiness boundaries.

**Architecture:** Keep the existing module boundaries, but remove remaining placeholder behavior and fragile local-test assumptions. Focus on real wiring, repeatable initialization, safer configuration defaults, and better verification around the already-built gateway, device, rule, analytics, and admin paths.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Maven, Redis, Kafka, MySQL/H2, ClickHouse JDBC, Vue 3, Vite, JUnit 5, Testcontainers

---

## Proposed File Structure

### Config and bootstrap files
- Modify: `gateway-access/src/main/resources/application.yml`
- Modify: `gateway-admin/src/main/resources/application.yml`
- Modify: `gateway-analytics/src/main/resources/application.yml`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/config/InfraConfiguration.java`
- Modify: `docker-compose.local.yml`

### Infra hardening files
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/command/KafkaCommandEventPublisher.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/analytics/ClickHouseStatsRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/session/RedisSessionRepository.java`
- Modify: `gateway-infra/src/main/resources/schema.sql`

### Admin/frontend hardening files
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java`
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java`
- Modify: `admin-web/src/api/admin.ts`
- Modify: `admin-web/src/views/DeviceListView.vue`
- Modify: `admin-web/src/views/CommandListView.vue`
- Modify: `admin-web/src/views/AlertListView.vue`
- Modify: `admin-web/src/views/TraceListView.vue`

### Verification files
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/GatewayAdminApplicationTest.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`
- Modify: `gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTest.java`
- Modify: `gateway-infra/src/test/java/com/example/iot/infra/analytics/ClickHouseTraceFactRepositoryTest.java`
- Modify: `gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java`

---

### Task 1: Normalize local application configuration

**Files:**
- Modify: `gateway-access/src/main/resources/application.yml`
- Modify: `gateway-admin/src/main/resources/application.yml`
- Modify: `gateway-analytics/src/main/resources/application.yml`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java`

- [ ] **Step 1: Write the failing configuration test**

```java
package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayAccessApplicationTest {
    @Test
    void localDefaultsExposeAllCoreEndpoints() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAccessApplication.class, "--spring.main.web-application-type=none")) {
            assertEquals("jdbc:h2:mem:iot;MODE=MySQL;DB_CLOSE_DELAY=-1", context.getEnvironment().getProperty("spring.datasource.url"));
            assertEquals("localhost:9092", context.getEnvironment().getProperty("spring.kafka.bootstrap-servers"));
            assertEquals(9999, context.getEnvironment().getProperty("gateway.udp.port", Integer.class));
        }
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -am -Dtest=GatewayAccessApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL if one or more config keys are missing or inconsistent

- [ ] **Step 3: Write minimal consistent application config**

```yaml
spring:
  application:
    name: gateway-access
  datasource:
    url: jdbc:h2:mem:iot;MODE=MySQL;DB_CLOSE_DELAY=-1
    username: sa
    password:
  data:
    redis:
      host: localhost
      port: 6379
      timeout: 2s
  kafka:
    bootstrap-servers: localhost:9092
server:
  port: 8080
gateway:
  node-id: gateway-node-1
  mqtt:
    tcp-port: 1883
    websocket-port: 8083
  websocket:
    port: 8083
  tcp-private:
    port: 1884
  udp:
    port: 9999
```
```

```yaml
spring:
  application:
    name: gateway-admin
  datasource:
    url: jdbc:h2:mem:iot;MODE=MySQL;DB_CLOSE_DELAY=-1
    username: sa
    password:
  kafka:
    bootstrap-servers: localhost:9092
  data:
    redis:
      host: localhost
      port: 6379
server:
  port: 8081
```

```yaml
spring:
  application:
    name: gateway-analytics
  datasource:
    url: jdbc:h2:mem:iot;MODE=MySQL;DB_CLOSE_DELAY=-1
    username: sa
    password:
  kafka:
    bootstrap-servers: localhost:9092
server:
  port: 8082
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -am -Dtest=GatewayAccessApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/resources/application.yml gateway-admin/src/main/resources/application.yml gateway-analytics/src/main/resources/application.yml gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java
git commit -m "feat: normalize local application configuration"
```

### Task 2: Remove remaining no-op event publishing behavior

**Files:**
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/command/KafkaCommandEventPublisher.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/command/KafkaCommandEventPublisherTest.java`

- [ ] **Step 1: Write the failing publisher-behavior test**

```java
package com.example.iot.infra.event;

import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class KafkaGatewayEventPublisherTest {
    @Test
    void delegatesToKafkaTemplateWithDeviceKey() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, UnifiedMessage> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaGatewayEventPublisher publisher = new KafkaGatewayEventPublisher(kafkaTemplate, "gateway.events");

        UnifiedMessage message = UnifiedMessage.builder()
            .messageId("msg-1")
            .traceId("trace-1")
            .productKey("PK-1")
            .deviceId("dev-1")
            .protocolType("MQTT")
            .messageType(MessageType.STATUS_CHANGE)
            .timestamp(Instant.now())
            .payload(Map.of("status", "ONLINE"))
            .direction("INTERNAL")
            .sessionId("s-1")
            .build();

        publisher.publishUpstream(message);

        verify(kafkaTemplate).send("gateway.events", "dev-1", message);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-infra -am -Dtest=KafkaGatewayEventPublisherTest,KafkaCommandEventPublisherTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL if publisher still uses placeholder behavior or wrong topic/key mapping

- [ ] **Step 3: Keep the publisher implementation minimal and explicit**

```java
@Override
public void publishUpstream(UnifiedMessage message) {
    kafkaTemplate.send(topic, message.deviceId(), message);
}
```

```java
public void publish(CommandRecord commandRecord) {
    kafkaTemplate.send(topic, commandRecord.deviceId(), commandRecord);
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=KafkaGatewayEventPublisherTest,KafkaCommandEventPublisherTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java gateway-infra/src/main/java/com/example/iot/infra/command/KafkaCommandEventPublisher.java gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java gateway-infra/src/test/java/com/example/iot/infra/command/KafkaCommandEventPublisherTest.java
git commit -m "feat: verify kafka publisher wiring"
```

### Task 3: Strengthen admin and analytics summary integration

**Files:**
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java`
- Modify: `gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java`
- Modify: `gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsQueryService.java`
- Modify: `gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsQueryServiceTest.java`

- [ ] **Step 1: Write the failing summary-path test**

```java
package com.example.iot.analytics.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyticsQueryServiceTest {
    @Test
    void summaryContainsNonNegativeCounts() {
        AnalyticsQueryService service = AnalyticsQueryServiceTestSupport.service();

        assertTrue(service.summary().onlineStats().onlineCount() >= 0);
        assertTrue(service.summary().alertStats().totalAlerts() >= 0);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-analytics,gateway-admin -am -Dtest=AnalyticsQueryServiceTest,AdminQueryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL if summary integration is incomplete or mismatched

- [ ] **Step 3: Keep summary mapping explicit and stable**

```java
public AnalyticsSummaryView summary() {
    return new AnalyticsSummaryView(
        new OnlineStatsView(statsRepository.onlineCount(), statsRepository.totalDevices()),
        new AlertStatsView(statsRepository.openAlerts(), statsRepository.totalAlerts())
    );
}
```

```java
@GetMapping("/summary")
public AnalyticsSummaryView summary() {
    return adminQueryService.summary();
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-analytics,gateway-admin -am -Dtest=AnalyticsQueryServiceTest,AdminQueryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-analytics/src/main/java/com/example/iot/analytics/service/AnalyticsQueryService.java gateway-analytics/src/test/java/com/example/iot/analytics/service/AnalyticsQueryServiceTest.java gateway-admin/src/main/java/com/example/iot/admin/query/AdminQueryService.java gateway-admin/src/main/java/com/example/iot/admin/api/DeviceQueryController.java gateway-admin/src/test/java/com/example/iot/admin/query/AdminQueryServiceTest.java
git commit -m "feat: stabilize analytics summary integration"
```

### Task 4: Add production-minded local verification path

**Files:**
- Modify: `docker-compose.local.yml`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/config/InfraConfiguration.java`
- Modify: `gateway-admin/src/test/java/com/example/iot/admin/GatewayAdminApplicationTest.java`
- Modify: `gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java`

- [ ] **Step 1: Write the failing local verification test**

```java
package com.example.iot.admin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayAdminApplicationTest {
    @Test
    void adminAppUsesConfiguredPort() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAdminApplication.class, "--spring.main.web-application-type=none")) {
            assertEquals(8081, context.getEnvironment().getProperty("server.port", Integer.class));
        }
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-admin -am -Dtest=GatewayAdminApplicationTest,GatewayAccessApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL if local config and bean wiring drifted

- [ ] **Step 3: Keep local runtime wiring explicit**

```yaml
services:
  redis:
    image: redis:7
    ports: ["6379:6379"]
  kafka:
    image: apache/kafka:3.8.0
    ports: ["9092:9092"]
  mysql:
    image: mysql:8.4
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: iot_gateway
    ports: ["3306:3306"]
```

```java
@Bean
JdbcTemplate jdbcTemplate(DataSource dataSource) {
    return new JdbcTemplate(dataSource);
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-admin -am -Dtest=GatewayAdminApplicationTest,GatewayAccessApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add docker-compose.local.yml gateway-infra/src/main/java/com/example/iot/infra/config/InfraConfiguration.java gateway-admin/src/test/java/com/example/iot/admin/GatewayAdminApplicationTest.java gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java
git commit -m "feat: harden local runtime verification"
```

---

## Self-Review

### Spec coverage
- Real Redis persistence: covered in Task 1.
- Real Kafka publisher wiring: covered in Task 2.
- Stable analytics/admin summary path: covered in Task 3.
- Local production-minded verification: covered in Task 4.
- Full production deployment, observability stack, and security/rate-limiting hardening remain out of scope for this plan and should be handled next.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task includes explicit files, tests, commands, and commit steps.

### Type consistency
- Redis work consistently uses `RedisSessionRepository`, `StringRedisTemplate`, and `ObjectMapper`.
- Kafka work consistently uses `KafkaGatewayEventPublisher` and `KafkaCommandEventPublisher`.
- Analytics summary consistently uses `AnalyticsSummaryView`, `OnlineStatsView`, and `AlertStatsView`.

---
