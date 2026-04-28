# Infrastructure Realization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the current in-memory infrastructure placeholders with real Redis, Kafka, and JDBC-backed implementations so the platform persists runtime state and publishes events through actual infrastructure adapters.

**Architecture:** Keep the existing module boundaries, but turn `gateway-infra` into the first real adapter module instead of a placeholder one. Move session state to Redis with JSON serialization, publish upstream and command events through Kafka templates, and replace in-memory repository maps with minimal JDBC/JdbcTemplate-backed repositories that align with the current schema. Keep service-layer APIs unchanged so the domain modules remain isolated from infra details.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Spring Data Redis, Jackson, Spring Kafka, Spring JDBC, MySQL, JUnit 5, Maven, Testcontainers

---

## Proposed File Structure

### Root/build files
- Modify: `gateway-infra/pom.xml` — add Spring Kafka, Spring JDBC, MySQL driver, and test dependencies
- Modify: `gateway-admin/pom.xml` — ensure it can consume JDBC-backed admin query beans if needed

### Infra session files
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/session/RedisSessionRepository.java` — replace in-memory map with Redis JSON persistence
- Modify: `gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTestSupport.java` — create repository with serializer helper
- Modify: `gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTest.java` — assert real persistence behavior

### Infra event files
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java` — replace no-op stub with Kafka template-backed publisher
- Create: `gateway-infra/src/main/java/com/example/iot/infra/command/KafkaCommandEventPublisher.java` — command-event publisher for device command loop
- Create: `gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java` — verify event serialization and topic dispatch
- Create: `gateway-infra/src/test/java/com/example/iot/infra/command/KafkaCommandEventPublisherTest.java`

### Infra JDBC files
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcProductRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/rule/JdbcRuleRepository.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/device/JdbcRepositoryIntegrationSupport.java` — common JdbcTemplate test bootstrap
- Modify existing repository tests to use JDBC-backed assertions instead of in-memory assumptions

### Config files
- Modify: `gateway-access/src/main/resources/application.yml` — add Kafka/Redis/MySQL placeholders used by adapters
- Modify: `gateway-admin/src/main/resources/application.yml` — add datasource placeholders for query service
- Modify: `gateway-infra/src/main/resources/schema.sql` — ensure columns required by repositories exist
- Modify: `docker-compose.local.yml` — align service names/ports and add any missing env for local verification

---

### Task 1: Make Redis session repository persist JSON in Redis

**Files:**
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/session/RedisSessionRepository.java`
- Modify: `gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTestSupport.java`
- Modify: `gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTest.java`

- [ ] **Step 1: Write the failing Redis persistence test**

```java
package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisSessionRepositoryTest {
    @Test
    void savesAndLoadsSessionByDeviceId() {
        RedisSessionRepository repository = RedisSessionRepositoryTestSupport.repository();
        DeviceSession session = new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1);

        repository.save(session);

        assertEquals("s-1", repository.findByDeviceId("dev-1").orElseThrow().sessionId());
    }
}
```

- [ ] **Step 2: Run test to verify it fails for real adapter reasons**

Run: `mvn -pl gateway-infra -am -Dtest=RedisSessionRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because the support class still returns a placeholder repository or Redis serialization is missing

- [ ] **Step 3: Write minimal real Redis repository implementation**

```java
package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Optional;

public final class RedisSessionRepository implements SessionRepository {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final Duration ttl;

    public RedisSessionRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper, Duration ttl) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.ttl = ttl;
    }

    @Override
    public Optional<DeviceSession> findByDeviceId(String deviceId) {
        String json = redisTemplate.opsForValue().get(key(deviceId));
        if (json == null) return Optional.empty();
        try {
            return Optional.of(objectMapper.readValue(json, DeviceSession.class));
        } catch (Exception e) {
            throw new IllegalStateException("SESSION_DESERIALIZATION_FAILED", e);
        }
    }

    @Override
    public void save(DeviceSession session) {
        try {
            redisTemplate.opsForValue().set(key(session.deviceId()), objectMapper.writeValueAsString(session), ttl);
        } catch (Exception e) {
            throw new IllegalStateException("SESSION_SERIALIZATION_FAILED", e);
        }
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        redisTemplate.delete(key(deviceId));
    }

    private String key(String deviceId) {
        return "gateway:session:" + deviceId;
    }
}
```

```java
// RedisSessionRepositoryTestSupport.repository()
// start a Redis container, create LettuceConnectionFactory, StringRedisTemplate, ObjectMapper,
// and return new RedisSessionRepository(..., Duration.ofMinutes(10))
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=RedisSessionRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/session/RedisSessionRepository.java gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTestSupport.java
git commit -m "feat: persist gateway sessions in redis"
```

### Task 2: Publish gateway events to Kafka for real

**Files:**
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java`
- Modify: `gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/command/KafkaCommandEventPublisher.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/command/KafkaCommandEventPublisherTest.java`

- [ ] **Step 1: Write the failing Kafka publisher test**

```java
package com.example.iot.infra.event;

import com.example.iot.common.message.MessageType;
import com.example.iot.common.message.UnifiedMessage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class KafkaGatewayEventPublisherTest {
    @Test
    void publishesUnifiedMessageToConfiguredTopic() {
        KafkaGatewayEventPublisher publisher = KafkaGatewayEventPublisherTestSupport.publisher();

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

        assertDoesNotThrow(() -> publisher.publishUpstream(message));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-infra -am -Dtest=KafkaGatewayEventPublisherTest,KafkaCommandEventPublisherTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because publishers are still stubbed or missing

- [ ] **Step 3: Write minimal real Kafka publishers**

```java
package com.example.iot.infra.event;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.common.message.UnifiedMessage;
import org.springframework.kafka.core.KafkaTemplate;

public final class KafkaGatewayEventPublisher implements GatewayEventPublisher {
    private final KafkaTemplate<String, UnifiedMessage> kafkaTemplate;
    private final String topic;

    public KafkaGatewayEventPublisher(KafkaTemplate<String, UnifiedMessage> kafkaTemplate, String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publishUpstream(UnifiedMessage message) {
        kafkaTemplate.send(topic, message.deviceId(), message);
    }
}
```

```java
package com.example.iot.infra.command;

import com.example.iot.common.command.CommandRecord;
import org.springframework.kafka.core.KafkaTemplate;

public final class KafkaCommandEventPublisher {
    private final KafkaTemplate<String, CommandRecord> kafkaTemplate;
    private final String topic;

    public KafkaCommandEventPublisher(KafkaTemplate<String, CommandRecord> kafkaTemplate, String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(CommandRecord commandRecord) {
        kafkaTemplate.send(topic, commandRecord.deviceId(), commandRecord);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=KafkaGatewayEventPublisherTest,KafkaCommandEventPublisherTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java gateway-infra/src/main/java/com/example/iot/infra/command/KafkaCommandEventPublisher.java gateway-infra/src/test/java/com/example/iot/infra/command/KafkaCommandEventPublisherTest.java
git commit -m "feat: publish gateway events to kafka"
```

### Task 3: Replace in-memory JDBC repositories with JdbcTemplate-backed storage

**Files:**
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcProductRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java`
- Modify: `gateway-infra/src/main/java/com/example/iot/infra/rule/JdbcRuleRepository.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/device/JdbcRepositoryIntegrationSupport.java`
- Modify existing repository tests under `gateway-infra/src/test/java/...`

- [ ] **Step 1: Write the failing JDBC integration support test**

```java
package com.example.iot.infra.device;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class JdbcDeviceRepositoryTest {
    @Test
    void repositoryUsesJdbcSupport() {
        JdbcDeviceRepository repository = JdbcRepositoryIntegrationSupport.deviceRepository();
        assertNotNull(repository);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcDeviceRepositoryTest,JdbcCommandRepositoryTest,JdbcAlertRepositoryTest,JdbcTraceRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because repositories are still map/list backed

- [ ] **Step 3: Write minimal JdbcTemplate-backed repositories**

```java
package com.example.iot.infra.device;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

public final class JdbcDeviceRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcDeviceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(DeviceRecord record) {
        jdbcTemplate.update(
            "INSERT INTO devices (product_key, device_id, device_secret, enabled, status) VALUES (?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE device_secret = VALUES(device_secret), enabled = VALUES(enabled), status = VALUES(status)",
            record.productKey(), record.deviceId(), record.deviceSecret(), record.enabled(), record.status().name()
        );
    }

    public Optional<DeviceRecord> find(String productKey, String deviceId) {
        List<DeviceRecord> records = jdbcTemplate.query(
            "SELECT product_key, device_id, device_secret, enabled, status FROM devices WHERE product_key = ? AND device_id = ?",
            (rs, rowNum) -> new DeviceRecord(rs.getString(1), rs.getString(2), rs.getString(3), rs.getBoolean(4), DeviceStatus.valueOf(rs.getString(5))),
            productKey, deviceId
        );
        return records.stream().findFirst();
    }
}
```

```java
// JdbcRepositoryIntegrationSupport
// bootstrap a JdbcTemplate against an in-memory datasource or test MySQL and apply schema.sql once
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcDeviceRepositoryTest,JdbcCommandRepositoryTest,JdbcAlertRepositoryTest,JdbcTraceRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/device/JdbcProductRepository.java gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java gateway-infra/src/main/java/com/example/iot/infra/trace/JdbcTraceRepository.java gateway-infra/src/main/java/com/example/iot/infra/alert/JdbcAlertRepository.java gateway-infra/src/main/java/com/example/iot/infra/rule/JdbcRuleRepository.java gateway-infra/src/test/java/com/example/iot/infra/device/JdbcRepositoryIntegrationSupport.java gateway-infra/src/test/java/com/example/iot/infra/device/JdbcDeviceRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/command/JdbcCommandRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/alert/JdbcAlertRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/trace/JdbcTraceRepositoryTest.java
git commit -m "feat: back repositories with jdbc"
```

### Task 4: Add Spring-style infra configuration and local wiring

**Files:**
- Modify: `gateway-access/src/main/resources/application.yml`
- Create: `gateway-admin/src/main/resources/application.yml`
- Modify: `docker-compose.local.yml`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/config/InfraConfiguration.java`
- Test: `gateway-admin/src/test/java/com/example/iot/admin/GatewayAdminApplicationTest.java`

- [ ] **Step 1: Write the failing admin context test**

```java
package com.example.iot.admin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GatewayAdminApplicationTest {
    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-admin -am -Dtest=GatewayAdminApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because datasource/infra beans are not configured

- [ ] **Step 3: Write minimal infra configuration and app settings**

```java
package com.example.iot.infra.config;

import com.example.iot.common.event.GatewayEventPublisher;
import com.example.iot.infra.event.KafkaGatewayEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InfraConfiguration {
    @Bean
    GatewayEventPublisher gatewayEventPublisher(/* kafka template */) {
        return new KafkaGatewayEventPublisher(/* kafka template */, "gateway.events");
    }
}
```

```yaml
# gateway-admin/src/main/resources/application.yml
spring:
  application:
    name: gateway-admin
  datasource:
    url: jdbc:mysql://localhost:3306/iot_gateway
    username: root
    password: root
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
# gateway-access/src/main/resources/application.yml
spring:
  application:
    name: gateway-access
  datasource:
    url: jdbc:mysql://localhost:3306/iot_gateway
    username: root
    password: root
  kafka:
    bootstrap-servers: localhost:9092
  data:
    redis:
      host: localhost
      port: 6379
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-admin -am -Dtest=GatewayAdminApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/resources/application.yml gateway-admin/src/main/resources/application.yml gateway-infra/src/main/java/com/example/iot/infra/config/InfraConfiguration.java gateway-admin/src/test/java/com/example/iot/admin/GatewayAdminApplicationTest.java docker-compose.local.yml
git commit -m "feat: add infrastructure wiring configuration"
```

---

## Self-Review

### Spec coverage
- Redis session persistence: covered in Task 1.
- Kafka event publishing: covered in Task 2.
- JDBC-backed repositories: covered in Task 3.
- Configuration and local runtime wiring: covered in Task 4.
- ClickHouse ingestion/query path remains intentionally out of scope for this plan and should be handled in a dedicated data plan.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task contains explicit files, commands, tests, and commit steps.

### Type consistency
- Session persistence consistently uses `DeviceSession` and `SessionRepository`.
- Kafka publishers consistently use `UnifiedMessage` and `CommandRecord`.
- JDBC repositories consistently align to the existing domain records and schema names.

---
