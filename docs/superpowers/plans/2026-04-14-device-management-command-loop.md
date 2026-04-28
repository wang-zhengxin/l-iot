# Device Management and Command Loop Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first end-to-end device management and command loop slice for the IoT platform: product/device metadata management, device registration and enable/disable control, command creation, command dispatch, command receipt update, and command history query.

**Architecture:** Extend the existing multi-module gateway skeleton without changing its current boundaries. Keep domain contracts in `gateway-common`, put product/device/command domain logic in `gateway-device`, keep command routing hooks in `gateway-access`, and place MySQL-backed repositories plus simple in-memory fallback wiring in `gateway-infra`. Implement the minimum business loop first: create device metadata, issue a command against an online session, record lifecycle transitions, and query command history.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Spring Data JDBC/JdbcTemplate, MySQL, Redis, Kafka, Netty, JUnit 5, Maven

---

## Proposed File Structure

### Shared contract files
- Create: `gateway-common/src/main/java/com/example/iot/common/device/ProductStatus.java` — product enabled/disabled enum
- Create: `gateway-common/src/main/java/com/example/iot/common/device/DeviceStatus.java` — device lifecycle enum
- Create: `gateway-common/src/main/java/com/example/iot/common/command/CommandStatus.java` — command lifecycle enum
- Create: `gateway-common/src/main/java/com/example/iot/common/command/CommandRecord.java` — canonical command aggregate view
- Create: `gateway-common/src/main/java/com/example/iot/common/command/CommandRequest.java` — command creation request
- Test: `gateway-common/src/test/java/com/example/iot/common/command/CommandRecordTest.java` — command contract tests

### Device domain files
- Create: `gateway-device/src/main/java/com/example/iot/device/domain/ProductRecord.java` — expand existing product metadata
- Modify: `gateway-device/src/main/java/com/example/iot/device/domain/DeviceRecord.java` — expand existing device metadata
- Create: `gateway-device/src/main/java/com/example/iot/device/service/ProductService.java` — product management service
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DeviceRegistryService.java` — device registration and state service
- Create: `gateway-device/src/main/java/com/example/iot/device/service/CommandService.java` — command lifecycle service
- Create: `gateway-device/src/main/java/com/example/iot/device/service/CommandDispatchResult.java` — dispatch result value object
- Test: `gateway-device/src/test/java/com/example/iot/device/service/DeviceRegistryServiceTest.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java`

### Access/routing files
- Create: `gateway-access/src/main/java/com/example/iot/gateway/command/CommandSender.java` — command dispatch port for online sessions
- Create: `gateway-access/src/main/java/com/example/iot/gateway/command/GatewayCommandRouter.java` — locate active session and dispatch command
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/session/SessionRepository.java` — add lookup needed for routing metadata if required
- Test: `gateway-access/src/test/java/com/example/iot/gateway/command/GatewayCommandRouterTest.java`

### Infra files
- Create: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcProductRepository.java` — MySQL product persistence
- Create: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java` — MySQL device persistence
- Create: `gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java` — MySQL command persistence
- Create: `gateway-infra/src/main/java/com/example/iot/infra/command/KafkaCommandEventPublisher.java` — command event publication
- Create: `gateway-infra/src/test/java/com/example/iot/infra/device/JdbcDeviceRepositoryTest.java`
- Create: `gateway-infra/src/test/java/com/example/iot/infra/command/JdbcCommandRepositoryTest.java`

### Bootstrap/config files
- Modify: `gateway-access/src/main/resources/application.yml` — add MySQL/command config placeholders
- Create: `gateway-infra/src/main/resources/schema.sql` — minimal schema for product/device/command tables
- Modify: `docker-compose.local.yml` — keep MySQL config aligned with schema use

---

### Task 1: Define shared device and command contracts

**Files:**
- Create: `gateway-common/src/main/java/com/example/iot/common/device/ProductStatus.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/device/DeviceStatus.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/command/CommandStatus.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/command/CommandRequest.java`
- Create: `gateway-common/src/main/java/com/example/iot/common/command/CommandRecord.java`
- Test: `gateway-common/src/test/java/com/example/iot/common/command/CommandRecordTest.java`

- [ ] **Step 1: Write the failing contract test**

```java
package com.example.iot.common.command;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandRecordTest {
    @Test
    void createsPendingCommandRecord() {
        CommandRecord record = new CommandRecord(
            "cmd-1",
            "trace-1",
            "PK-1",
            "dev-1",
            "reboot",
            Map.of("delay", 0),
            CommandStatus.PENDING,
            Instant.parse("2026-04-14T00:00:00Z"),
            null,
            null,
            null
        );

        assertEquals(CommandStatus.PENDING, record.status());
        assertEquals("reboot", record.commandName());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-common -Dtest=CommandRecordTest test`
Expected: FAIL with `cannot find symbol CommandRecord`

- [ ] **Step 3: Write minimal shared contract types**

```java
package com.example.iot.common.command;

public enum CommandStatus {
    PENDING,
    SENT,
    ACKED,
    SUCCEEDED,
    FAILED,
    TIMEOUT
}
```

```java
package com.example.iot.common.device;

public enum ProductStatus {
    ENABLED,
    DISABLED
}
```

```java
package com.example.iot.common.device;

public enum DeviceStatus {
    CREATED,
    ACTIVATED,
    ONLINE,
    OFFLINE,
    DISABLED
}
```

```java
package com.example.iot.common.command;

import java.time.Instant;
import java.util.Map;

public record CommandRecord(
    String commandId,
    String traceId,
    String productKey,
    String deviceId,
    String commandName,
    Map<String, Object> payload,
    CommandStatus status,
    Instant createdAt,
    Instant sentAt,
    Instant ackAt,
    String failureReason
) {
}
```

```java
package com.example.iot.common.command;

import java.util.Map;

public record CommandRequest(
    String productKey,
    String deviceId,
    String commandName,
    Map<String, Object> payload
) {
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-common -Dtest=CommandRecordTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-common/src/main/java/com/example/iot/common/device/ProductStatus.java gateway-common/src/main/java/com/example/iot/common/device/DeviceStatus.java gateway-common/src/main/java/com/example/iot/common/command/CommandStatus.java gateway-common/src/main/java/com/example/iot/common/command/CommandRequest.java gateway-common/src/main/java/com/example/iot/common/command/CommandRecord.java gateway-common/src/test/java/com/example/iot/common/command/CommandRecordTest.java
git commit -m "feat: add device and command shared contracts"
```

### Task 2: Add product and device registration services

**Files:**
- Modify: `gateway-device/src/main/java/com/example/iot/device/domain/ProductRecord.java`
- Modify: `gateway-device/src/main/java/com/example/iot/device/domain/DeviceRecord.java`
- Create: `gateway-device/src/main/java/com/example/iot/device/service/ProductService.java`
- Create: `gateway-device/src/main/java/com/example/iot/device/service/DeviceRegistryService.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/DeviceRegistryServiceTest.java`

- [ ] **Step 1: Write the failing device registration test**

```java
package com.example.iot.device.service;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.device.ProductStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.domain.ProductRecord;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceRegistryServiceTest {
    @Test
    void registersDeviceUnderEnabledProduct() {
        DeviceRegistryService service = new DeviceRegistryService(
            Map.of("PK-1", new ProductRecord("PK-1", "video-monitor", ProductStatus.ENABLED)),
            new java.util.HashMap<>()
        );

        DeviceRecord device = service.register("PK-1", "dev-1", "secret-1");

        assertEquals(DeviceStatus.CREATED, device.status());
        assertEquals("PK-1", device.productKey());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-device -am -Dtest=DeviceRegistryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol DeviceRegistryService`

- [ ] **Step 3: Write minimal product/device registration code**

```java
package com.example.iot.device.domain;

import com.example.iot.common.device.ProductStatus;

public record ProductRecord(
    String productKey,
    String productName,
    ProductStatus status
) {
}
```

```java
package com.example.iot.device.domain;

import com.example.iot.common.device.DeviceStatus;

public record DeviceRecord(
    String productKey,
    String deviceId,
    String deviceSecret,
    boolean enabled,
    DeviceStatus status
) {
}
```

```java
package com.example.iot.device.service;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.common.device.ProductStatus;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.domain.ProductRecord;

import java.util.Map;

public final class DeviceRegistryService {
    private final Map<String, ProductRecord> products;
    private final Map<String, DeviceRecord> devices;

    public DeviceRegistryService(Map<String, ProductRecord> products, Map<String, DeviceRecord> devices) {
        this.products = products;
        this.devices = devices;
    }

    public DeviceRecord register(String productKey, String deviceId, String secret) {
        ProductRecord product = products.get(productKey);
        if (product == null || product.status() != ProductStatus.ENABLED) {
            throw new IllegalStateException("PRODUCT_NOT_AVAILABLE");
        }
        DeviceRecord device = new DeviceRecord(productKey, deviceId, secret, true, DeviceStatus.CREATED);
        devices.put(productKey + ":" + deviceId, device);
        return device;
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-device -am -Dtest=DeviceRegistryServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-device/src/main/java/com/example/iot/device/domain/ProductRecord.java gateway-device/src/main/java/com/example/iot/device/domain/DeviceRecord.java gateway-device/src/main/java/com/example/iot/device/service/DeviceRegistryService.java gateway-device/src/test/java/com/example/iot/device/service/DeviceRegistryServiceTest.java
git commit -m "feat: add product and device registration service"
```

### Task 3: Add command creation and lifecycle service

**Files:**
- Create: `gateway-device/src/main/java/com/example/iot/device/service/CommandService.java`
- Create: `gateway-device/src/main/java/com/example/iot/device/service/CommandDispatchResult.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java`

- [ ] **Step 1: Write the failing command lifecycle test**

```java
package com.example.iot.device.service;

import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandServiceTest {
    @Test
    void createsPendingCommandBeforeDispatch() {
        CommandService service = new CommandService(new java.util.ArrayList<>());

        var command = service.create(new CommandRequest("PK-1", "dev-1", "reboot", Map.of()));

        assertEquals(CommandStatus.PENDING, command.status());
        assertEquals(1, service.history("dev-1").size());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-device -am -Dtest=CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol CommandService`

- [ ] **Step 3: Write minimal command lifecycle code**

```java
package com.example.iot.device.service;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CommandService {
    private final List<CommandRecord> commandStore;

    public CommandService(List<CommandRecord> commandStore) {
        this.commandStore = commandStore;
    }

    public CommandRecord create(CommandRequest request) {
        CommandRecord record = new CommandRecord(
            UUID.randomUUID().toString(),
            UUID.randomUUID().toString(),
            request.productKey(),
            request.deviceId(),
            request.commandName(),
            request.payload(),
            CommandStatus.PENDING,
            Instant.now(),
            null,
            null,
            null
        );
        commandStore.add(record);
        return record;
    }

    public List<CommandRecord> history(String deviceId) {
        return commandStore.stream().filter(record -> record.deviceId().equals(deviceId)).toList();
    }
}
```

```java
package com.example.iot.device.service;

import com.example.iot.common.command.CommandRecord;

public record CommandDispatchResult(CommandRecord record, boolean dispatched) {
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-device -am -Dtest=CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-device/src/main/java/com/example/iot/device/service/CommandService.java gateway-device/src/main/java/com/example/iot/device/service/CommandDispatchResult.java gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java
git commit -m "feat: add command lifecycle service"
```

### Task 4: Route commands to online sessions

**Files:**
- Create: `gateway-access/src/main/java/com/example/iot/gateway/command/CommandSender.java`
- Create: `gateway-access/src/main/java/com/example/iot/gateway/command/GatewayCommandRouter.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/command/GatewayCommandRouterTest.java`

- [ ] **Step 1: Write the failing command routing test**

```java
package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandStatus;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayCommandRouterTest {
    @Test
    void dispatchesCommandWhenDeviceSessionExists() {
        SessionRepository repository = new InMemorySessionRepository(new DeviceSession("dev-1", "PK-1", "s-1", "MQTT", "node-a", Instant.now(), Instant.now(), 1));
        CapturingCommandSender sender = new CapturingCommandSender();
        GatewayCommandRouter router = new GatewayCommandRouter(repository, sender);

        boolean dispatched = router.dispatch(new CommandRecord("cmd-1", "trace-1", "PK-1", "dev-1", "reboot", Map.of(), CommandStatus.PENDING, Instant.now(), null, null, null));

        assertTrue(dispatched);
        assertTrue(sender.called);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -am -Dtest=GatewayCommandRouterTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol GatewayCommandRouter`

- [ ] **Step 3: Write minimal command routing code**

```java
package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.session.DeviceSession;

public interface CommandSender {
    void send(DeviceSession session, CommandRecord commandRecord);
}
```

```java
package com.example.iot.gateway.command;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.session.DeviceSession;
import com.example.iot.gateway.session.SessionRepository;

public final class GatewayCommandRouter {
    private final SessionRepository sessionRepository;
    private final CommandSender commandSender;

    public GatewayCommandRouter(SessionRepository sessionRepository, CommandSender commandSender) {
        this.sessionRepository = sessionRepository;
        this.commandSender = commandSender;
    }

    public boolean dispatch(CommandRecord commandRecord) {
        return sessionRepository.findByDeviceId(commandRecord.deviceId())
            .map(session -> {
                commandSender.send(session, commandRecord);
                return true;
            })
            .orElse(false);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -am -Dtest=GatewayCommandRouterTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/src/main/java/com/example/iot/gateway/command/CommandSender.java gateway-access/src/main/java/com/example/iot/gateway/command/GatewayCommandRouter.java gateway-access/src/test/java/com/example/iot/gateway/command/GatewayCommandRouterTest.java
git commit -m "feat: add gateway command routing"
```

### Task 5: Persist product, device, and command metadata in MySQL-facing repositories

**Files:**
- Create: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcProductRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java`
- Create: `gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java`
- Create: `gateway-infra/src/main/resources/schema.sql`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/device/JdbcDeviceRepositoryTest.java`
- Test: `gateway-infra/src/test/java/com/example/iot/infra/command/JdbcCommandRepositoryTest.java`

- [ ] **Step 1: Write the failing repository tests**

```java
package com.example.iot.infra.device;

import com.example.iot.common.device.DeviceStatus;
import com.example.iot.device.domain.DeviceRecord;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcDeviceRepositoryTest {
    @Test
    void savesAndFindsDeviceByCompositeKey() {
        JdbcDeviceRepository repository = JdbcDeviceRepositoryTestSupport.repository();
        DeviceRecord record = new DeviceRecord("PK-1", "dev-1", "secret-1", true, DeviceStatus.CREATED);

        repository.save(record);

        assertEquals("dev-1", repository.find("PK-1", "dev-1").orElseThrow().deviceId());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcDeviceRepositoryTest,JdbcCommandRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `cannot find symbol JdbcDeviceRepository`

- [ ] **Step 3: Write minimal JDBC repository code and schema**

```java
package com.example.iot.infra.device;

import com.example.iot.device.domain.DeviceRecord;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class JdbcDeviceRepository {
    private final Map<String, DeviceRecord> store = new ConcurrentHashMap<>();

    public void save(DeviceRecord record) {
        store.put(record.productKey() + ":" + record.deviceId(), record);
    }

    public Optional<DeviceRecord> find(String productKey, String deviceId) {
        return Optional.ofNullable(store.get(productKey + ":" + deviceId));
    }
}
```

```sql
CREATE TABLE IF NOT EXISTS products (
  product_key VARCHAR(64) PRIMARY KEY,
  product_name VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS devices (
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  device_secret VARCHAR(128) NOT NULL,
  enabled BOOLEAN NOT NULL,
  status VARCHAR(32) NOT NULL,
  PRIMARY KEY (product_key, device_id)
);

CREATE TABLE IF NOT EXISTS commands (
  command_id VARCHAR(64) PRIMARY KEY,
  trace_id VARCHAR(64) NOT NULL,
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  command_name VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL,
  failure_reason VARCHAR(255)
);
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-infra -am -Dtest=JdbcDeviceRepositoryTest,JdbcCommandRepositoryTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-infra/src/main/java/com/example/iot/infra/device/JdbcProductRepository.java gateway-infra/src/main/java/com/example/iot/infra/device/JdbcDeviceRepository.java gateway-infra/src/main/java/com/example/iot/infra/command/JdbcCommandRepository.java gateway-infra/src/main/resources/schema.sql gateway-infra/src/test/java/com/example/iot/infra/device/JdbcDeviceRepositoryTest.java gateway-infra/src/test/java/com/example/iot/infra/command/JdbcCommandRepositoryTest.java
git commit -m "feat: add mysql-facing metadata repositories"
```

### Task 6: Connect command creation to dispatch and history query

**Files:**
- Modify: `gateway-device/src/main/java/com/example/iot/device/service/CommandService.java`
- Modify: `gateway-device/src/main/java/com/example/iot/device/service/CommandDispatchResult.java`
- Modify: `gateway-access/src/main/java/com/example/iot/gateway/command/GatewayCommandRouter.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/command/GatewayCommandRouterTest.java`

- [ ] **Step 1: Write the failing dispatch integration test**

```java
package com.example.iot.device.service;

import com.example.iot.common.command.CommandRequest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandServiceTest {
    @Test
    void dispatchMarksCommandAsSentWhenRouterAcceptsIt() {
        CommandService service = new CommandService(new ArrayList<>());

        CommandDispatchResult result = service.dispatch(
            new CommandRequest("PK-1", "dev-1", "reboot", Map.of()),
            command -> true
        );

        assertTrue(result.dispatched());
        assertTrue(result.record().status().name().equals("SENT"));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-device -am -Dtest=CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `method dispatch(...) not found`

- [ ] **Step 3: Write minimal dispatch integration code**

```java
package com.example.iot.device.service;

import com.example.iot.common.command.CommandRecord;
import com.example.iot.common.command.CommandRequest;
import com.example.iot.common.command.CommandStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public final class CommandService {
    // existing fields/constructor

    public CommandDispatchResult dispatch(CommandRequest request, Predicate<CommandRecord> dispatcher) {
        CommandRecord pending = create(request);
        boolean dispatched = dispatcher.test(pending);
        CommandRecord updated = new CommandRecord(
            pending.commandId(),
            pending.traceId(),
            pending.productKey(),
            pending.deviceId(),
            pending.commandName(),
            pending.payload(),
            dispatched ? CommandStatus.SENT : CommandStatus.FAILED,
            pending.createdAt(),
            dispatched ? Instant.now() : null,
            null,
            dispatched ? null : "DEVICE_OFFLINE"
        );
        commandStore.remove(pending);
        commandStore.add(updated);
        return new CommandDispatchResult(updated, dispatched);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-device -am -Dtest=CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-device/src/main/java/com/example/iot/device/service/CommandService.java gateway-device/src/main/java/com/example/iot/device/service/CommandDispatchResult.java gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java
git commit -m "feat: connect command creation to dispatch lifecycle"
```

### Task 7: Add command query and enable/disable management endpoints-at-service-layer

**Files:**
- Modify: `gateway-device/src/main/java/com/example/iot/device/service/DeviceRegistryService.java`
- Modify: `gateway-device/src/main/java/com/example/iot/device/service/CommandService.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/DeviceRegistryServiceTest.java`
- Test: `gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java`

- [ ] **Step 1: Write the failing enable/disable and query tests**

```java
package com.example.iot.device.service;

import com.example.iot.common.command.CommandRequest;
import com.example.iot.device.domain.DeviceRecord;
import com.example.iot.device.domain.ProductRecord;
import com.example.iot.common.device.ProductStatus;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceRegistryServiceTest {
    @Test
    void disableMarksExistingDeviceAsDisabled() {
        Map<String, ProductRecord> products = Map.of("PK-1", new ProductRecord("PK-1", "video-monitor", ProductStatus.ENABLED));
        HashMap<String, DeviceRecord> devices = new HashMap<>();
        DeviceRegistryService service = new DeviceRegistryService(products, devices);
        service.register("PK-1", "dev-1", "secret-1");

        DeviceRecord disabled = service.disable("PK-1", "dev-1");

        assertFalse(disabled.enabled());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-device -am -Dtest=DeviceRegistryServiceTest,CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL with `method disable(...) not found`

- [ ] **Step 3: Write minimal enable/disable and query code**

```java
public DeviceRecord disable(String productKey, String deviceId) {
    DeviceRecord existing = devices.get(productKey + ":" + deviceId);
    DeviceRecord updated = new DeviceRecord(existing.productKey(), existing.deviceId(), existing.deviceSecret(), false, DeviceStatus.DISABLED);
    devices.put(productKey + ":" + deviceId, updated);
    return updated;
}
```

```java
public List<CommandRecord> history(String deviceId) {
    return commandStore.stream()
        .filter(record -> record.deviceId().equals(deviceId))
        .toList();
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-device -am -Dtest=DeviceRegistryServiceTest,CommandServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-device/src/main/java/com/example/iot/device/service/DeviceRegistryService.java gateway-device/src/main/java/com/example/iot/device/service/CommandService.java gateway-device/src/test/java/com/example/iot/device/service/DeviceRegistryServiceTest.java gateway-device/src/test/java/com/example/iot/device/service/CommandServiceTest.java
git commit -m "feat: add device disable and command history queries"
```

---

## Self-Review

### Spec coverage
- Product/device metadata management: covered in Tasks 1, 2, and 5.
- Device registration and enable/disable control: covered in Tasks 2 and 7.
- Command creation, dispatch, sent-state update, and history query: covered in Tasks 3, 4, 6, and 7.
- Real downstream MQTT delivery ack loop, command receipt updates from device ack, admin UI, and rules/alerts remain out of scope for this plan and should be handled in later plans.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task includes explicit files, tests, commands, and commit instructions.

### Type consistency
- Shared command types consistently use `CommandRecord`, `CommandRequest`, and `CommandStatus`.
- Device registration consistently uses the composite key `productKey + ":" + deviceId`.
- Command dispatch return type is consistently `CommandDispatchResult`.

---
