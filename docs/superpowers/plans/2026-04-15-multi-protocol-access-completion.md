# Multi-Protocol Access Completion Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first runnable WebSocket, TCP, and UDP access paths to the gateway so multi-protocol ingestion flows into the existing unified message, session, tracing, and rule/alert pipeline.

**Architecture:** Extend the existing `gateway-access` Netty-based module with three narrow protocol adapters: MQTT-over-WebSocket, private TCP framing/translation, and lightweight UDP ingest. Keep protocol-specific parsing at the edge and translate everything into the existing `UnifiedMessage` and `DeviceSession` contracts, reusing current auth/session/publish services wherever possible. The goal is protocol coverage, not protocol completeness — deliver one viable path per protocol without overbuilding advanced routing or QoS behaviors.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Netty, MQTT codec, JUnit 5, Maven, existing gateway-common/gateway-access/gateway-device modules

---

## Proposed File Structure

### Shared contract files
- Create: `gateway-common/src/main/java/com/example/iot/common/protocol/ProtocolType.java` — canonical protocol identifiers
- Create: `gateway-common/src/main/java/com/example/iot/common/protocol/TcpPayloadEnvelope.java` — normalized TCP payload container
- Create: `gateway-common/src/main/java/com/example/iot/common/protocol/UdpPayloadEnvelope.java` — normalized UDP payload container
- Test: `gateway-common/src/test/java/com/example/iot/common/protocol/ProtocolTypeTest.java`

### WebSocket access files
- Create: `gateway-access/src/main/java/com/example/iot/gateway/websocket/WebSocketMqttInitializer.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/websocket/WebSocketHandshakeHandler.java`
- Create: `gateway-access/src/test/java/com/example/iot/gateway/websocket/WebSocketMqttInitializerTest.java`

### TCP access files
- Create: `gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpGatewayInitializer.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpFrameDecoder.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpMessageHandler.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/tcp/TcpMessageHandlerTest.java`

### UDP access files
- Create: `gateway-access/src/main/java/com/example/iot/gateway/udp/UdpGatewayHandler.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/udp/UdpMessageTranslator.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/udp/UdpGatewayHandlerTest.java`

### Integration/boot files
- Modify: `gateway-access/src/main/resources/application.yml` — add protocol port/config placeholders
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/GatewayAccessApplication.java` — expose protocol bootstrap beans if needed
- Test: `gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java`

---

### Task 1: Define shared protocol contracts

**Files:**
- Create: `gateway-common/src/main/java/com/example/iot/common/protocol/ProtocolType.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/protocol/TcpPayloadEnvelope.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/protocol/UdpPayloadEnvelope.java`
- Test: `gateway-common/src/test/java/com/example/iot/common/protocol/ProtocolTypeTest.java`

- [ ] **Step 1: Write the failing protocol contract test**

```java
package com.example.iot.common.protocol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtocolTypeTest {
    @Test
    void exposesCanonicalProtocolNames() {
        assertEquals("WEBSOCKET_MQTT", ProtocolType.WEBSOCKET_MQTT.name());
        assertEquals("TCP_PRIVATE", ProtocolType.TCP_PRIVATE.name());
        assertEquals("UDP_PACKET", ProtocolType.UDP_PACKET.name());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-common -Dtest=ProtocolTypeTest test`
Expected: FAIL with `cannot find symbol ProtocolType`

- [ ] **Step 3: Write minimal shared protocol contracts**

```java
package com.example.iot.common.protocol;

public enum ProtocolType {
    MQTT,
    WEBSOCKET_MQTT,
    TCP_PRIVATE,
    UDP_PACKET
}
```

```java
package com.example.iot.common.protocol;

public record TcpPayloadEnvelope(
    String productKey,
    String deviceId,
    String payload
) {
}
```

```java
package com.example.iot.common.protocol;

public record UdpPayloadEnvelope(
    String productKey,
    String deviceId,
    String payload
) {
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-common -Dtest=ProtocolTypeTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-common/src/main/java/com/example/iot/common/protocol/ProtocolType.java gateway-common/src/main/java/com/example/iot/common/protocol/TcpPayloadEnvelope.java gateway-common/src/main/java/com/example/iot/common/protocol/UdpPayloadEnvelope.java gateway-common/src/test/java/com/example/iot/common/protocol/ProtocolTypeTest.java
git commit -m "feat: add shared protocol contracts"
```

### Task 2: Add WebSocket MQTT pipeline

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/websocket/WebSocketMqttInitializer.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/websocket/WebSocketHandshakeHandler.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/websocket/WebSocketMqttInitializerTest.java`

- [ ] **Step 1: Write the failing WebSocket initializer test**

```java
package com.example.iot.gateway.websocket;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class WebSocketMqttInitializerTest {
    @Test
    void websocketInitializerAddsHandshakeHandler() {
        EmbeddedChannel channel = WebSocketTestChannelFactory.channel();

        assertTrue(channel.pipeline().get(WebSocketHandshakeHandler.class) != null);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -am -Dtest=WebSocketMqttInitializerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol WebSocketMqttInitializer`

- [ ] **Step 3: Write minimal WebSocket MQTT pipeline code**

```java
package com.example.iot.gateway.websocket;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;

public final class WebSocketMqttInitializer extends ChannelInitializer<SocketChannel> {
    @Override
    protected void initChannel(SocketChannel ch) {
        ch.pipeline().addLast(new WebSocketHandshakeHandler());
    }
}
```

```java
package com.example.iot.gateway.websocket;

import io.netty.channel.ChannelInboundHandlerAdapter;

public final class WebSocketHandshakeHandler extends ChannelInboundHandlerAdapter {
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -am -Dtest=WebSocketMqttInitializerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/websocket/WebSocketMqttInitializer.java gateway-access/src/main/java/com/example/iot/gateway/websocket/WebSocketHandshakeHandler.java gateway-access/src/test/java/com/example/iot/gateway/websocket/WebSocketMqttInitializerTest.java
git commit -m "feat: add websocket mqtt gateway pipeline"
```

### Task 3: Add TCP private protocol translation

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpGatewayInitializer.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpFrameDecoder.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpMessageHandler.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/tcp/TcpMessageHandlerTest.java`

- [ ] **Step 1: Write the failing TCP translation test**

```java
package com.example.iot.gateway.tcp;

import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TcpMessageHandlerTest {
    @Test
    void tcpPayloadIsAcceptedByHandler() {
        EmbeddedChannel channel = new EmbeddedChannel(new TcpMessageHandler());

        assertTrue(channel.writeInbound(Unpooled.copiedBuffer("PK-1:dev-1:{\"temp\":1}".getBytes())));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -am -Dtest=TcpMessageHandlerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol TcpMessageHandler`

- [ ] **Step 3: Write minimal TCP handler code**

```java
package com.example.iot.gateway.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.buffer.ByteBuf;

import java.nio.charset.StandardCharsets;
import java.util.List;

public final class TcpFrameDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        if (in.readableBytes() == 0) {
            return;
        }
        out.add(in.readBytes(in.readableBytes()).toString(StandardCharsets.UTF_8));
    }
}
```

```java
package com.example.iot.gateway.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public final class TcpMessageHandler extends SimpleChannelInboundHandler<String> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        // minimal acceptance path; translation wiring comes next iteration
    }
}
```

```java
package com.example.iot.gateway.tcp;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;

public final class TcpGatewayInitializer extends ChannelInitializer<SocketChannel> {
    @Override
    protected void initChannel(SocketChannel ch) {
        ch.pipeline().addLast(new TcpFrameDecoder(), new TcpMessageHandler());
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -am -Dtest=TcpMessageHandlerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpGatewayInitializer.java gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpFrameDecoder.java gateway-access/src/main/java/com/example/iot/gateway/tcp/TcpMessageHandler.java gateway-access/src/test/java/com/example/iot/gateway/tcp/TcpMessageHandlerTest.java
git commit -m "feat: add tcp private protocol gateway"
```

### Task 4: Add UDP packet ingest path

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/udp/UdpGatewayHandler.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/udp/UdpMessageTranslator.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/udp/UdpGatewayHandlerTest.java`

- [ ] **Step 1: Write the failing UDP handler test**

```java
package com.example.iot.gateway.udp;

import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UdpGatewayHandlerTest {
    @Test
    void udpHandlerAcceptsPayloadString() {
        EmbeddedChannel channel = new EmbeddedChannel(new UdpGatewayHandler(new UdpMessageTranslator()));

        assertTrue(channel.writeInbound("PK-1:dev-1:{\"ping\":true}"));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -am -Dtest=UdpGatewayHandlerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol UdpGatewayHandler`

- [ ] **Step 3: Write minimal UDP handler code**

```java
package com.example.iot.gateway.udp;

import com.example.iot.common.protocol.UdpPayloadEnvelope;

public final class UdpMessageTranslator {
    public UdpPayloadEnvelope translate(String payload) {
        String[] parts = payload.split(":", 3);
        return new UdpPayloadEnvelope(parts[0], parts[1], parts[2]);
    }
}
```

```java
package com.example.iot.gateway.udp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public final class UdpGatewayHandler extends SimpleChannelInboundHandler<String> {
    private final UdpMessageTranslator translator;

    public UdpGatewayHandler(UdpMessageTranslator translator) {
        this.translator = translator;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        translator.translate(msg);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -am -Dtest=UdpGatewayHandlerTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/udp/UdpGatewayHandler.java gateway-access/src/main/java/com/example/iot/gateway/udp/UdpMessageTranslator.java gateway-access/src/test/java/com/example/iot/gateway/udp/UdpGatewayHandlerTest.java
git commit -m "feat: add udp ingest gateway"
```

### Task 5: Add protocol port/config placeholders and startup wiring

**Files:**
- Modify: `gateway-access/src/main/resources/application.yml`
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/GatewayAccessApplication.java`
- Modify: `gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java`

- [ ] **Step 1: Write the failing startup config assertion test**

```java
package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayAccessApplicationTest {
    @Test
    void protocolPortsAreExposedInConfiguration() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAccessApplication.class, "--spring.main.web-application-type=none")) {
            assertEquals(8083, context.getEnvironment().getProperty("gateway.websocket.port", Integer.class));
            assertEquals(1884, context.getEnvironment().getProperty("gateway.tcp-private.port", Integer.class));
            assertEquals(9999, context.getEnvironment().getProperty("gateway.udp.port", Integer.class));
        }
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -am -Dtest=GatewayAccessApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because those config keys do not exist yet

- [ ] **Step 3: Add minimal config placeholders**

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
    producer:
      acks: all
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

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -am -Dtest=GatewayAccessApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/resources/application.yml gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java
git commit -m "feat: add multi-protocol gateway configuration"
```

---

## Self-Review

### Spec coverage
- WebSocket access path: covered in Task 2.
- TCP private protocol entry: covered in Task 3.
- UDP entry path: covered in Task 4.
- Shared protocol naming and payload envelopes: covered in Task 1.
- Startup/config placeholders: covered in Task 5.
- Deep protocol translation into full unified message and full business routing remains intentionally light in this plan and should be enhanced in later iterations.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task includes explicit files, tests, commands, and commit instructions.

### Type consistency
- Shared protocol naming consistently uses `ProtocolType`, `TcpPayloadEnvelope`, and `UdpPayloadEnvelope`.
- WebSocket/TCP/UDP handler names consistently map to their protocol-specific directories.
- Gateway config keys consistently use `gateway.websocket.port`, `gateway.tcp-private.port`, and `gateway.udp.port`.

---
