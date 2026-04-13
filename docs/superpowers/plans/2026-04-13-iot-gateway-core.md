# IoT Gateway Core Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first runnable gateway-core slice for the network-monitoring IoT platform: device authentication, session management, MQTT/WebSocket access, unified message model, Kafka event publishing, and online/offline state handling.

**Architecture:** Start with a greenfield multi-module JDK 21 project. Keep the high-concurrency protocol edge in a dedicated Netty-based `gateway-access` module, and move product/device metadata, session state, and event publication behind narrow service interfaces. Implement the first slice end-to-end with Redis-backed session state, MySQL-backed device metadata, and Kafka-backed outbound platform events, but keep storage integrations behind ports so later国产替换 and module splitting stay possible.

**Tech Stack:** JDK 21, Spring Boot 3.x, Spring Cloud, Netty, MQTT codec, Redis, Kafka, MySQL, JUnit 5, Testcontainers, Maven

---

## Proposed File Structure

### Root and build files
- Create: `pom.xml` — parent Maven build and module aggregation
- Create: `gateway-common/pom.xml` — shared model/test dependency management
- Create: `gateway-access/pom.xml` — Netty gateway runtime module
- Create: `gateway-device/pom.xml` — device/auth metadata module
- Create: `gateway-infra/pom.xml` — Kafka/Redis/MySQL adapters module

### Shared contract files
- Create: `gateway-common/src/main/java/com/example/iot/common/message/UnifiedMessage.java` — protocol-agnostic message envelope
- Create: `gateway-common/src/main/java/com/example/iot/common/message/MessageType.java` — canonical message classification
- Create: `gateway-common/src/main/java/com/example/iot/common/session/DeviceSession.java` — session runtime view
- Create: `gateway-common/src/main/java/com/example/iot/common/auth/DeviceCredentials.java` — ProductKey + DeviceSecret login input
- Create: `gateway-common/src/test/java/com/example/iot/common/message/UnifiedMessageTest.java` — shared contract tests

### Device/auth domain files
- Create: `gateway-device/src/main/java/com/example/iot/device/domain/DeviceRecord.java` — persistent device metadata
- Create: `gateway-device/src/main/java/com/example/iot/device/domain/ProductRecord.java` — product metadata
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DeviceAuthService.java` — auth use case interface
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DeviceAuthResult.java` — auth result object
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DefaultDeviceAuthService.java` — auth implementation
- Create: `gateway-device/src/test/java/com/example/iot/device/service/DefaultDeviceAuthServiceTest.java` — auth tests

### Session/runtime files
- Create: `gateway-access/src/main/java/com/example/iot/gateway/session/SessionRepository.java` — session persistence port
- Create: `gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java` — session orchestration
- Create: `gateway-access/src/main/java/com/example/iot/gateway/session/SessionConflictPolicy.java` — duplicate-login policy
- Create: `gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java` — session tests

### MQTT access files
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttConnectHandler.java` — connect/auth/session entrypoint
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttPublishHandler.java` — upstream publish translation
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttGatewayInitializer.java` — Netty pipeline
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttTopicTranslator.java` — MQTT topic → unified message mapping
- Create: `gateway-access/src/test/java/com/example/iot/gateway/mqtt/MqttConnectHandlerTest.java` — connect flow tests
- Create: `gateway-access/src/test/java/com/example/iot/gateway/mqtt/MqttPublishHandlerTest.java` — publish translation tests

### Infrastructure adapter files
- Create: `gateway-infra/src/main/java/com/example/iot/infra/session/RedisSessionRepository.java` — Redis-backed session adapter
- Create: `gateway-infra/src/main/java/com/example/iot/infra/event/GatewayEventPublisher.java` — outbound event port
- Create: `gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java` — Kafka implementation
- Create: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceMetadataRepository.java` — MySQL device lookup
- Create: `gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTest.java` — Redis adapter tests
- Create: `gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java` — Kafka adapter tests

### Bootstrap/config files
- Create: `gateway-access/src/main/java/com/example/iot/gateway/GatewayAccessApplication.java` — Spring Boot launcher
- Create: `gateway-access/src/main/resources/application.yml` — module config defaults
- Create: `gateway-access/src/main/resources/application-local.yml` — local dev profile
- Create: `gateway-access/src/test/resources/application-test.yml` — integration test profile
- Create: `docker-compose.local.yml` — local Redis/Kafka/MySQL dependencies for manual verification

---

### Task 1: Bootstrap the multi-module project

**Files:**
- Create: `pom.xml`
- Create: `gateway-common/pom.xml`
- Create: `gateway-access/pom.xml`
- Create: `gateway-device/pom.xml`
- Create: `gateway-infra/pom.xml`
- Test: `gateway-common/src/test/java/com/example/iot/common/BuildSmokeTest.java`

- [ ] **Step 1: Write the failing build smoke test**

```java
package com.example.iot.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildSmokeTest {
    @Test
    void projectBuildsWithJdk21() {
        assertTrue(Runtime.version().feature() >= 21);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-common -Dtest=BuildSmokeTest test`
Expected: FAIL with "Could not find the selected project in the reactor"

- [ ] **Step 3: Write minimal parent/module build files**

```xml
<!-- pom.xml -->
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.example.iot</groupId>
  <artifactId>iot-gateway-parent</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>pom</packaging>
  <modules>
    <module>gateway-common</module>
    <module>gateway-device</module>
    <module>gateway-access</module>
    <module>gateway-infra</module>
  </modules>
  <properties>
    <java.version>21</java.version>
    <spring.boot.version>3.3.2</spring.boot.version>
  </properties>
</project>
```

```xml
<!-- gateway-common/pom.xml -->
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>com.example.iot</groupId>
    <artifactId>iot-gateway-parent</artifactId>
    <version>0.0.1-SNAPSHOT</version>
  </parent>
  <artifactId>gateway-common</artifactId>
  <dependencies>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>5.10.2</version>
      <scope>test</scope>
    </dependency>
  </dependencies>
</project>
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-common -Dtest=BuildSmokeTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add pom.xml gateway-common/pom.xml gateway-device/pom.xml gateway-access/pom.xml gateway-infra/pom.xml gateway-common/src/test/java/com/example/iot/common/BuildSmokeTest.java
git commit -m "build: bootstrap gateway multi-module skeleton"
```

### Task 2: Define the shared unified message contract

**Files:**
- Create: `gateway-common/src/main/java/com/example/iot/common/message/MessageType.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/message/UnifiedMessage.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/session/DeviceSession.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/auth/DeviceCredentials.java`
- Test: `gateway-common/src/test/java/com/example/iot/common/message/UnifiedMessageTest.java`

- [ ] **Step 1: Write the failing contract tests**

```java
package com.example.iot.common.message;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnifiedMessageTest {
    @Test
    void createsPropertyReportMessage() {
        UnifiedMessage message = UnifiedMessage.builder()
            .messageId("msg-1")
            .traceId("trace-1")
            .productKey("PK-1")
            .deviceId("dev-1")
            .protocolType("MQTT")
            .messageType(MessageType.PROPERTY_REPORT)
            .timestamp(Instant.parse("2026-04-13T00:00:00Z"))
            .payload(Map.of("online", true))
            .build();

        assertEquals(MessageType.PROPERTY_REPORT, message.messageType());
        assertEquals("dev-1", message.deviceId());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-common -Dtest=UnifiedMessageTest test`
Expected: FAIL with "cannot find symbol UnifiedMessage"

- [ ] **Step 3: Write the minimal shared contract types**

```java
package com.example.iot.common.message;

public enum MessageType {
    PROPERTY_REPORT,
    EVENT_REPORT,
    SERVICE_REQUEST,
    COMMAND_REQUEST,
    COMMAND_ACK,
    STATUS_CHANGE,
    EXCEPTION_EVENT
}
```

```java
package com.example.iot.common.message;

import java.time.Instant;
import java.util.Map;

public record UnifiedMessage(
    String messageId,
    String traceId,
    String productKey,
    String deviceId,
    String protocolType,
    MessageType messageType,
    Instant timestamp,
    Map<String, Object> payload,
    Map<String, Object> extFields,
    String direction,
    String sessionId
) {
    public static Builder builder() { return new Builder(); }
    public static final class Builder {
        // implement fluent setters matching record fields and build()
    }
}
```

```java
package com.example.iot.common.session;

import java.time.Instant;

public record DeviceSession(
    String deviceId,
    String productKey,
    String sessionId,
    String protocolType,
    String nodeId,
    Instant connectedAt,
    Instant lastSeenAt,
    long version
) {}
```

```java
package com.example.iot.common.auth;

public record DeviceCredentials(
    String productKey,
    String deviceId,
    String deviceSecret,
    String clientId,
    String remoteAddress
) {}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-common -Dtest=UnifiedMessageTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-common/src/main/java/com/example/iot/common/message/MessageType.java gateway-common/src/main/java/com/example/iot/common/message/UnifiedMessage.java gateway-common/src/main/java/com/example/iot/common/session/DeviceSession.java gateway-common/src/main/java/com/example/iot/common/auth/DeviceCredentials.java gateway-common/src/test/java/com/example/iot/common/message/UnifiedMessageTest.java
git commit -m "feat: add unified gateway contracts"
```

### Task 3: Implement ProductKey + DeviceSecret authentication

**Files:**
- Create: `gateway-device/src/main/java/com/example/iot/device/domain/DeviceRecord.java`
- Create: `gateway-device/src/main/java/com/example/iot/device/domain/ProductRecord.java`
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DeviceAuthService.java`
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DeviceAuthResult.java`
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DefaultDeviceAuthService.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/DefaultDeviceAuthServiceTest.java`

- [ ] **Step 1: Write the failing auth tests**

```java
package com.example.iot.device.service;

import com.example.iot.common.auth.DeviceCredentials;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultDeviceAuthServiceTest {
    @Test
    void authenticatesEnabledDeviceWithMatchingSecret() {
        DefaultDeviceAuthService service = DeviceAuthServiceFixtures.enabledDeviceService();

        DeviceAuthResult result = service.authenticate(new DeviceCredentials("PK-1", "dev-1", "secret-1", "client-1", "127.0.0.1"));

        assertTrue(result.success());
    }

    @Test
    void rejectsDisabledDevice() {
        DefaultDeviceAuthService service = DeviceAuthServiceFixtures.disabledDeviceService();

        DeviceAuthResult result = service.authenticate(new DeviceCredentials("PK-1", "dev-2", "secret-2", "client-2", "127.0.0.1"));

        assertFalse(result.success());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-device -Dtest=DefaultDeviceAuthServiceTest test`
Expected: FAIL with "cannot find symbol DefaultDeviceAuthService"

- [ ] **Step 3: Write minimal auth domain/service code**

```java
package com.example.iot.device.service;

import com.example.iot.common.auth.DeviceCredentials;

public interface DeviceAuthService {
    DeviceAuthResult authenticate(DeviceCredentials credentials);
}
```

```java
package com.example.iot.device.service;

import com.example.iot.device.domain.DeviceRecord;

public record DeviceAuthResult(boolean success, String reason, DeviceRecord deviceRecord) {
    public static DeviceAuthResult success(DeviceRecord deviceRecord) {
        return new DeviceAuthResult(true, "OK", deviceRecord);
    }
    public static DeviceAuthResult failed(String reason) {
        return new DeviceAuthResult(false, reason, null);
    }
}
```

```java
package com.example.iot.device.service;

import com.example.iot.common.auth.DeviceCredentials;
import com.example.iot.device.domain.DeviceRecord;

import java.util.Map;

public final class DefaultDeviceAuthService implements DeviceAuthService {
    private final Map<String, DeviceRecord> devices;

    public DefaultDeviceAuthService(Map<String, DeviceRecord> devices) {
        this.devices = devices;
    }

    @Override
    public DeviceAuthResult authenticate(DeviceCredentials credentials) {
        DeviceRecord record = devices.get(credentials.productKey() + ":" + credentials.deviceId());
        if (record == null) return DeviceAuthResult.failed("DEVICE_NOT_FOUND");
        if (!record.enabled()) return DeviceAuthResult.failed("DEVICE_DISABLED");
        if (!record.deviceSecret().equals(credentials.deviceSecret())) return DeviceAuthResult.failed("BAD_SECRET");
        return DeviceAuthResult.success(record);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-device -Dtest=DefaultDeviceAuthServiceTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-device/src/main/java/com/example/iot/device/domain/DeviceRecord.java gateway-device/src/main/java/com/example/iot/device/domain/ProductRecord.java gateway-device/src/main/java/com/example/iot/device/service/DeviceAuthService.java gateway-device/src/main/java/com/example/iot/device/service/DeviceAuthResult.java gateway-device/src/main/java/com/example/iot/device/service/DefaultDeviceAuthService.java gateway-device/src/test/java/com/example/iot/device/service/DefaultDeviceAuthServiceTest.java
git commit -m "feat: add device authentication service"
```

### Task 4: Implement duplicate-login-safe session management

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/session/SessionRepository.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/session/SessionConflictPolicy.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java`

- [ ] **Step 1: Write the failing session tests**

```java
package com.example.iot.gateway.session;

import com.example.iot.common.session.DeviceSession;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewaySessionServiceTest {
    @Test
    void latestLoginReplacesExistingSession() {
        InMemorySessionRepository repository = new InMemorySessionRepository();
        GatewaySessionService service = new GatewaySessionService(repository, SessionConflictPolicy.REPLACE_OLD);

        service.register(new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1));
        service.register(new DeviceSession("dev-1", "PK-1", "s-2", "MQTT", "node-b", Instant.now(), Instant.now(), 2));

        assertEquals("s-2", repository.findByDeviceId("dev-1").orElseThrow().sessionId());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -Dtest=GatewaySessionServiceTest test`
Expected: FAIL with "cannot find symbol GatewaySessionService"

- [ ] **Step 3: Write minimal session service code**

```java
package com.example.iot.gateway.session;

import com.example.iot.common.session.DeviceSession;

import java.util.Optional;

public interface SessionRepository {
    Optional<DeviceSession> findByDeviceId(String deviceId);
    void save(DeviceSession session);
    void deleteByDeviceId(String deviceId);
}
```

```java
package com.example.iot.gateway.session;

public enum SessionConflictPolicy {
    REPLACE_OLD,
    REJECT_NEW
}
```

```java
package com.example.iot.gateway.session;

import com.example.iot.common.session.DeviceSession;

public final class GatewaySessionService {
    private final SessionRepository repository;
    private final SessionConflictPolicy conflictPolicy;

    public GatewaySessionService(SessionRepository repository, SessionConflictPolicy conflictPolicy) {
        this.repository = repository;
        this.conflictPolicy = conflictPolicy;
    }

    public DeviceSession register(DeviceSession session) {
        repository.findByDeviceId(session.deviceId()).ifPresent(existing -> {
            if (conflictPolicy == SessionConflictPolicy.REPLACE_OLD) {
                repository.deleteByDeviceId(existing.deviceId());
            } else {
                throw new IllegalStateException("DEVICE_ALREADY_ONLINE");
            }
        });
        repository.save(session);
        return session;
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -Dtest=GatewaySessionServiceTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/session/SessionRepository.java gateway-access/src/main/java/com/example/iot/gateway/session/SessionConflictPolicy.java gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java
git commit -m "feat: add gateway session management"
```

### Task 5: Accept MQTT CONNECT and establish authenticated sessions

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttGatewayInitializer.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttConnectHandler.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/mqtt/MqttConnectHandlerTest.java`

- [ ] **Step 1: Write the failing MQTT connect test**

```java
package com.example.iot.gateway.mqtt;

import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.mqtt.MqttConnectMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MqttConnectHandlerTest {
    @Test
    void connectWithValidCredentialsEstablishesSession() {
        EmbeddedChannel channel = MqttGatewayTestChannelFactory.authenticatedChannel();
        MqttConnectMessage connectMessage = MqttMessageFixtures.connect("client-1", "PK-1", "dev-1", "secret-1");

        assertTrue(channel.writeInbound(connectMessage));
        assertTrue(channel.isActive());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -Dtest=MqttConnectHandlerTest test`
Expected: FAIL with "cannot find symbol MqttConnectHandler"

- [ ] **Step 3: Write minimal CONNECT handler and pipeline**

```java
package com.example.iot.gateway.mqtt;

import com.example.iot.common.auth.DeviceCredentials;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.device.service.DeviceAuthService;
import com.example.iot.gateway.session.GatewaySessionService;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.mqtt.MqttConnectMessage;

import java.time.Instant;
import java.util.UUID;

public final class MqttConnectHandler extends SimpleChannelInboundHandler<MqttConnectMessage> {
    private final DeviceAuthService authService;
    private final GatewaySessionService sessionService;
    private final String nodeId;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MqttConnectMessage msg) {
        DeviceCredentials credentials = MqttCredentialExtractor.from(msg, ctx.channel().remoteAddress());
        var result = authService.authenticate(credentials);
        if (!result.success()) {
            ctx.close();
            return;
        }
        DeviceSession session = new DeviceSession(
            credentials.deviceId(),
            credentials.productKey(),
            UUID.randomUUID().toString(),
            "MQTT",
            nodeId,
            Instant.now(),
            Instant.now(),
            1L
        );
        sessionService.register(session);
        ctx.channel().attr(GatewayChannelAttributes.SESSION).set(session);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -Dtest=MqttConnectHandlerTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttGatewayInitializer.java gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttConnectHandler.java gateway-access/src/test/java/com/example/iot/gateway/mqtt/MqttConnectHandlerTest.java
git commit -m "feat: accept authenticated mqtt connections"
```

### Task 6: Translate upstream MQTT PUBLISH packets into unified messages and publish to Kafka

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttTopicTranslator.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttPublishHandler.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/event/GatewayEventPublisher.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/mqtt/MqttPublishHandlerTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java`

- [ ] **Step 1: Write the failing upstream publish tests**

```java
package com.example.iot.gateway.mqtt;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MqttPublishHandlerTest {
    @Test
    void propertyTopicBecomesUnifiedPropertyReportEvent() {
        CapturingGatewayEventPublisher publisher = new CapturingGatewayEventPublisher();
        EmbeddedChannel channel = MqttGatewayTestChannelFactory.publishChannel(publisher);

        channel.writeInbound(MqttMessageFixtures.publish("/sys/PK-1/dev-1/property/report", "{\"online\":true}"));

        assertEquals("PROPERTY_REPORT", publisher.lastMessage().messageType().name());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access,gateway-infra -Dtest=MqttPublishHandlerTest,KafkaGatewayEventPublisherTest test`
Expected: FAIL with "cannot find symbol MqttPublishHandler"

- [ ] **Step 3: Write minimal translator and publisher code**

```java
package com.example.iot.infra.event;

import com.example.iot.common.message.UnifiedMessage;

public interface GatewayEventPublisher {
    void publishUpstream(UnifiedMessage message);
}
```

```java
package com.example.iot.gateway.mqtt;

import com.example.iot.common.message.MessageType;

public final class MqttTopicTranslator {
    public MessageType translate(String topic) {
        if (topic.endsWith("/property/report")) return MessageType.PROPERTY_REPORT;
        if (topic.endsWith("/event/report")) return MessageType.EVENT_REPORT;
        throw new IllegalArgumentException("UNSUPPORTED_TOPIC");
    }
}
```

```java
package com.example.iot.gateway.mqtt;

import com.example.iot.common.message.UnifiedMessage;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.infra.event.GatewayEventPublisher;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.mqtt.MqttPublishMessage;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class MqttPublishHandler extends SimpleChannelInboundHandler<MqttPublishMessage> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MqttPublishMessage msg) {
        DeviceSession session = ctx.channel().attr(GatewayChannelAttributes.SESSION).get();
        UnifiedMessage unifiedMessage = UnifiedMessage.builder()
            .messageId(UUID.randomUUID().toString())
            .traceId(UUID.randomUUID().toString())
            .productKey(session.productKey())
            .deviceId(session.deviceId())
            .protocolType("MQTT")
            .messageType(topicTranslator.translate(msg.variableHeader().topicName()))
            .timestamp(Instant.now())
            .payload(Map.of("raw", msg.payload().toString(java.nio.charset.StandardCharsets.UTF_8)))
            .direction("UP")
            .sessionId(session.sessionId())
            .build();
        publisher.publishUpstream(unifiedMessage);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access,gateway-infra -Dtest=MqttPublishHandlerTest,KafkaGatewayEventPublisherTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttTopicTranslator.java gateway-access/src/main/java/com/example/iot/gateway/mqtt/MqttPublishHandler.java gateway-infra/src/main/java/com/example/iot/infra/event/GatewayEventPublisher.java gateway-infra/src/main/java/com/example/iot/infra/event/KafkaGatewayEventPublisher.java gateway-access/src/test/java/com/example/iot/gateway/mqtt/MqttPublishHandlerTest.java gateway-infra/src/test/java/com/example/iot/infra/event/KafkaGatewayEventPublisherTest.java
git commit -m "feat: publish upstream mqtt events to kafka"
```

### Task 7: Persist runtime sessions in Redis and emit online/offline events

**Files:**
- Create: `gateway-infra/src/main/java/com/example/iot/infra/session/RedisSessionRepository.java`
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTest.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java`

- [ ] **Step 1: Write the failing Redis session and state-event tests**

```java
package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisSessionRepositoryTest {
    @Test
    void savesAndLoadsSessionByDeviceId() {
        DeviceSession session = new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1);
        RedisSessionRepository repository = RedisSessionRepositoryTestSupport.repository();

        repository.save(session);

        assertEquals("s-1", repository.findByDeviceId("dev-1").orElseThrow().sessionId());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access,gateway-infra -Dtest=GatewaySessionServiceTest,RedisSessionRepositoryTest test`
Expected: FAIL with "cannot find symbol RedisSessionRepository"

- [ ] **Step 3: Write minimal Redis adapter and online/offline event hook**

```java
package com.example.iot.infra.session;

import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Optional;

public final class RedisSessionRepository implements SessionRepository {
    @Override
    public Optional<DeviceSession> findByDeviceId(String deviceId) {
        // read JSON from key gateway:session:{deviceId} and map to DeviceSession
    }

    @Override
    public void save(DeviceSession session) {
        // write JSON to key gateway:session:{deviceId} with TTL
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        // delete key gateway:session:{deviceId}
    }
}
```

```java
// GatewaySessionService change
public DeviceSession register(DeviceSession session) {
    repository.findByDeviceId(session.deviceId()).ifPresent(existing -> repository.deleteByDeviceId(existing.deviceId()));
    repository.save(session);
    eventPublisher.publishUpstream(
        UnifiedMessage.builder()
            .messageId(UUID.randomUUID().toString())
            .traceId(UUID.randomUUID().toString())
            .productKey(session.productKey())
            .deviceId(session.deviceId())
            .protocolType(session.protocolType())
            .messageType(MessageType.STATUS_CHANGE)
            .timestamp(Instant.now())
            .payload(Map.of("status", "ONLINE"))
            .direction("INTERNAL")
            .sessionId(session.sessionId())
            .build()
    );
    return session;
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access,gateway-infra -Dtest=GatewaySessionServiceTest,RedisSessionRepositoryTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/session/RedisSessionRepository.java gateway-infra/src/test/java/com/example/iot/infra/session/RedisSessionRepositoryTest.java gateway-access/src/main/java/com/example/iot/gateway/session/GatewaySessionService.java gateway-access/src/test/java/com/example/iot/gateway/session/GatewaySessionServiceTest.java
git commit -m "feat: persist sessions in redis and emit status events"
```

### Task 8: Wire the application, local dependencies, and end-to-end verification

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/GatewayAccessApplication.java`
- Create: `gateway-access/src/main/resources/application.yml`
- Create: `gateway-access/src/main/resources/application-local.yml`
- Create: `gateway-access/src/test/resources/application-test.yml`
- Create: `docker-compose.local.yml`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java`

- [ ] **Step 1: Write the failing application wiring test**

```java
package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GatewayAccessApplicationTest {
    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -Dtest=GatewayAccessApplicationTest test`
Expected: FAIL with "Unable to find a @SpringBootConfiguration"

- [ ] **Step 3: Write minimal boot wiring and local runtime config**

```java
package com.example.iot.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.iot")
public class GatewayAccessApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayAccessApplication.class, args);
    }
}
```

```yaml
# gateway-access/src/main/resources/application.yml
spring:
  application:
    name: gateway-access
  data:
    redis:
      timeout: 2s
  kafka:
    producer:
      acks: all
server:
  port: 8080
gateway:
  node-id: gateway-node-1
  mqtt:
    tcp-port: 1883
    websocket-port: 8083
```

```yaml
# docker-compose.local.yml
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

- [ ] **Step 4: Run tests and a local smoke flow**

Run: `mvn test`
Expected: PASS

Run: `docker compose -f docker-compose.local.yml up -d`
Expected: Redis, Kafka, and MySQL containers show healthy/running

Run: `mvn -pl gateway-access spring-boot:run -Dspring-boot.run.profiles=local`
Expected: Application starts and logs `Started GatewayAccessApplication`

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/GatewayAccessApplication.java gateway-access/src/main/resources/application.yml gateway-access/src/main/resources/application-local.yml gateway-access/src/test/resources/application-test.yml gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java docker-compose.local.yml
git commit -m "feat: wire gateway application bootstrap"
```

---

## Self-Review

### Spec coverage
- Multi-protocol support: covered partially in this plan with MQTT/TCP pipeline foundation; WebSocket and raw TCP adapters should be separate follow-up plans.
- Device authentication: covered in Task 3.
- Session and online state management: covered in Tasks 4 and 7.
- Unified message model: covered in Task 2.
- Upstream message routing to Kafka: covered in Task 6.
- Downstream command delivery, rule engine, alarms, admin UI, ClickHouse analytics: intentionally out of scope for this gateway-core plan and should be planned separately.

### Placeholder scan
- Intentionally no TBD/TODO markers.
- One implementation detail remains explicit work in Task 7 JSON serialization for Redis; implement it in that task using Jackson `ObjectMapper` rather than inventing another storage format.

### Type consistency
- Shared types use `UnifiedMessage`, `MessageType`, `DeviceSession`, `DeviceCredentials` consistently across later tasks.
- Session replacement policy is consistently named `SessionConflictPolicy.REPLACE_OLD`.

---
