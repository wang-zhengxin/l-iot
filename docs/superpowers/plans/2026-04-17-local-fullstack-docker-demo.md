# Local Full-Stack Docker Orchestration and Demo Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the current phase-one platform runnable as a local full-stack Docker demo, including backend services, frontend hosting, infrastructure services, and a repeatable demo path.

**Architecture:** Keep the current modules intact and add containerization around them instead of changing business logic. Build `gateway-access` and `gateway-admin` as Dockerized Spring Boot services, serve `admin-web` through an nginx container after Vite build output is generated, and extend Docker Compose so Redis, Kafka, MySQL, backend services, and frontend all boot together on known ports. Use environment variables and profile-aligned config so local Docker startup stays close to the existing local runtime assumptions.

**Tech Stack:** JDK 21, Spring Boot 3.3.x, Maven, Docker, Docker Compose, nginx, Vue 3, Vite

---

## Proposed File Structure

### Container/build files
- Create: `gateway-access/Dockerfile` — build and run gateway-access container
- Create: `gateway-admin/Dockerfile` — build and run gateway-admin container
- Create: `admin-web/Dockerfile` — multi-stage frontend build and nginx serve
- Create: `admin-web/nginx.conf` — frontend reverse proxy/static config

### Config files
- Modify: `gateway-access/src/main/resources/application.yml` — make datasource/kafka/redis configurable through environment
- Modify: `gateway-admin/src/main/resources/application.yml` — same for admin service
- Create: `gateway-access/src/main/resources/application-docker.yml` — docker runtime overrides if needed
- Create: `gateway-admin/src/main/resources/application-docker.yml`
- Modify: `docker-compose.local.yml` — orchestrate full stack containers

### Verification files
- Create: `gateway-access/src/test/java/com/example/iot/gateway/ContainerConfigTest.java` — verify docker profile config resolution
- Create: `gateway-admin/src/test/java/com/example/iot/admin/ContainerConfigTest.java`
- Create: `admin-web/README.local-demo.txt` — minimal run/check instructions artifact used as verification note

---

### Task 1: Containerize gateway-access

**Files:**
- Create: `gateway-access/Dockerfile`
- Modify: `gateway-access/src/main/resources/application.yml`
- Create: `gateway-access/src/main/resources/application-docker.yml`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/ContainerConfigTest.java`

- [ ] **Step 1: Write the failing gateway-access config test**

```java
package com.example.iot.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContainerConfigTest {
    @Test
    void dockerProfileUsesContainerHosts() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAccessApplication.class, "--spring.profiles.active=docker", "--spring.main.web-application-type=none")) {
            assertEquals("mysql", context.getEnvironment().getProperty("spring.datasource.host"));
            assertEquals("kafka:9092", context.getEnvironment().getProperty("spring.kafka.bootstrap-servers"));
        }
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-access -am -Dtest=ContainerConfigTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because docker profile/config keys do not exist yet

- [ ] **Step 3: Write minimal docker-aware gateway-access config and Dockerfile**

```yaml
# gateway-access/src/main/resources/application.yml
spring:
  application:
    name: gateway-access
  datasource:
    host: localhost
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
```

```yaml
# gateway-access/src/main/resources/application-docker.yml
spring:
  datasource:
    host: mysql
    url: jdbc:mysql://mysql:3306/iot_gateway
    username: root
    password: root
  data:
    redis:
      host: redis
      port: 6379
  kafka:
    bootstrap-servers: kafka:9092
```

```dockerfile
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY gateway-common ./gateway-common
COPY gateway-device ./gateway-device
COPY gateway-access ./gateway-access
RUN mvn -pl gateway-access -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/gateway-access/target/gateway-access-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar", "--spring.profiles.active=docker"]
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-access -am -Dtest=ContainerConfigTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-access/Dockerfile gateway-access/src/main/resources/application.yml gateway-access/src/main/resources/application-docker.yml gateway-access/src/test/java/com/example/iot/gateway/ContainerConfigTest.java
git commit -m "feat: containerize gateway access service"
```

### Task 2: Containerize gateway-admin

**Files:**
- Create: `gateway-admin/Dockerfile`
- Modify: `gateway-admin/src/main/resources/application.yml`
- Create: `gateway-admin/src/main/resources/application-docker.yml`
- Test: `gateway-admin/src/test/java/com/example/iot/admin/ContainerConfigTest.java`

- [ ] **Step 1: Write the failing gateway-admin config test**

```java
package com.example.iot.admin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContainerConfigTest {
    @Test
    void dockerProfileUsesContainerHosts() {
        try (ConfigurableApplicationContext context = SpringApplication.run(GatewayAdminApplication.class, "--spring.profiles.active=docker", "--spring.main.web-application-type=none")) {
            assertEquals("mysql", context.getEnvironment().getProperty("spring.datasource.host"));
            assertEquals("redis", context.getEnvironment().getProperty("spring.data.redis.host"));
        }
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -pl gateway-admin -am -Dtest=ContainerConfigTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: FAIL because docker profile/config keys do not exist yet

- [ ] **Step 3: Write minimal docker-aware admin config and Dockerfile**

```yaml
# gateway-admin/src/main/resources/application.yml
spring:
  application:
    name: gateway-admin
  datasource:
    host: localhost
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
# gateway-admin/src/main/resources/application-docker.yml
spring:
  datasource:
    host: mysql
    url: jdbc:mysql://mysql:3306/iot_gateway
    username: root
    password: root
  kafka:
    bootstrap-servers: kafka:9092
  data:
    redis:
      host: redis
      port: 6379
```

```dockerfile
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY gateway-common ./gateway-common
COPY gateway-access ./gateway-access
COPY gateway-device ./gateway-device
COPY gateway-infra ./gateway-infra
COPY gateway-admin ./gateway-admin
RUN mvn -pl gateway-admin -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/gateway-admin/target/gateway-admin-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar", "--spring.profiles.active=docker"]
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -pl gateway-admin -am -Dtest=ContainerConfigTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add gateway-admin/Dockerfile gateway-admin/src/main/resources/application.yml gateway-admin/src/main/resources/application-docker.yml gateway-admin/src/test/java/com/example/iot/admin/ContainerConfigTest.java
git commit -m "feat: containerize gateway admin service"
```

### Task 3: Containerize admin-web with nginx

**Files:**
- Create: `admin-web/Dockerfile`
- Create: `admin-web/nginx.conf`
- Test: `admin-web/README.local-demo.txt`

- [ ] **Step 1: Write the failing frontend container artifact note**

```text
admin-web should be buildable into static assets and served from nginx
```

- [ ] **Step 2: Run frontend build to verify baseline passes before containerizing**

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 3: Write minimal frontend Dockerfile and nginx config**

```dockerfile
FROM node:20 AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
```

```nginx
server {
  listen 80;
  server_name _;
  root /usr/share/nginx/html;
  index index.html;

  location / {
    try_files $uri /index.html;
  }
}
```

```text
# admin-web/README.local-demo.txt
Open http://localhost:8088 after docker compose starts.
```

- [ ] **Step 4: Run frontend build to verify it still passes**

Run: `cd admin-web && npm run build`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add admin-web/Dockerfile admin-web/nginx.conf admin-web/README.local-demo.txt
git commit -m "feat: containerize admin web"
```

### Task 4: Build a full local demo compose stack

**Files:**
- Modify: `docker-compose.local.yml`
- Test: `gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java`
- Test: `gateway-admin/src/test/java/com/example/iot/admin/GatewayAdminApplicationTest.java`

- [ ] **Step 1: Write the failing orchestration expectation note**

```text
compose should include redis, kafka, mysql, gateway-access, gateway-admin, admin-web
```

- [ ] **Step 2: Verify current compose is insufficient**

Run: `cat docker-compose.local.yml`
Expected: It only defines infrastructure services, not app containers

- [ ] **Step 3: Write minimal full-stack compose**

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

  gateway-access:
    build:
      context: .
      dockerfile: gateway-access/Dockerfile
    depends_on: [redis, kafka, mysql]
    ports: ["8080:8080"]

  gateway-admin:
    build:
      context: .
      dockerfile: gateway-admin/Dockerfile
    depends_on: [redis, kafka, mysql]
    ports: ["8081:8081"]

  admin-web:
    build:
      context: ./admin-web
      dockerfile: Dockerfile
    depends_on: [gateway-admin]
    ports: ["8088:80"]
```

- [ ] **Step 4: Verify config tests still pass**

Run: `mvn -pl gateway-access,gateway-admin -am -Dtest=GatewayAccessApplicationTest,GatewayAdminApplicationTest -Dsurefire.failIfNoSpecifiedTests=false test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add docker-compose.local.yml gateway-access/src/test/java/com/example/iot/gateway/GatewayAccessApplicationTest.java gateway-admin/src/test/java/com/example/iot/admin/GatewayAdminApplicationTest.java
git commit -m "feat: add full local demo compose stack"
```

### Task 5: Verify end-to-end local demo path

**Files:**
- Modify: `admin-web/README.local-demo.txt`

- [ ] **Step 1: Start full stack locally**

Run: `docker compose -f docker-compose.local.yml up -d --build`
Expected: redis, kafka, mysql, gateway-access, gateway-admin, and admin-web all start successfully

- [ ] **Step 2: Verify backend services are reachable**

Run: `curl -s http://localhost:8081/api/admin/devices`
Expected: HTTP 200 with JSON array

Run: `curl -s http://localhost:8080/actuator/health`
Expected: HTTP 200 or a predictable health payload if actuator is present

- [ ] **Step 3: Verify frontend is reachable**

Run: `curl -I http://localhost:8088`
Expected: HTTP 200

- [ ] **Step 4: Write final local demo instructions**

```text
# admin-web/README.local-demo.txt
1. Run: docker compose -f docker-compose.local.yml up -d --build
2. Open: http://localhost:8088
3. Admin API: http://localhost:8081/api/admin/devices
4. Gateway service: http://localhost:8080
```

- [ ] **Step 5: Commit**

```bash
git add admin-web/README.local-demo.txt
git commit -m "feat: document local full-stack demo flow"
```

---

## Self-Review

### Spec coverage
- Backend service containerization: covered in Tasks 1 and 2.
- Frontend containerization: covered in Task 3.
- Full local compose stack: covered in Task 4.
- End-to-end local demo verification: covered in Task 5.
- Production deployment, CI image publishing, Kubernetes manifests, and TLS/reverse-proxy hardening remain intentionally out of scope for this plan.

### Placeholder scan
- No TBD/TODO markers remain.
- Every task includes explicit files, commands, tests or verification steps, and commit instructions.

### Type consistency
- Containerized backend services consistently use `application-docker.yml` and `docker` Spring profile.
- Full-stack compose consistently exposes `gateway-access` on 8080, `gateway-admin` on 8081, and `admin-web` on 8088.
- Demo instructions consistently reference those same ports.

---
