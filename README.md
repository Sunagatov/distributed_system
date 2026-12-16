<div align="center">
  <h1>Distributed System</h1>
  <p><strong>🧩 Trace registration, fraud checks and notification delivery across Java microservices.</strong></p>
  <p>
    <a href="#architecture">🏗️ Architecture</a> ·
    <a href="#local-setup">🚀 Local setup</a> ·
    <a href="#api-entry-points">📖 API</a> ·
    <a href="https://github.com/Sunagatov/distributed_system/issues">🐛 Issues</a>
  </p>
  <p>
    <a href="pom.xml"><img alt="Java" src="https://img.shields.io/badge/Java-B45309?style=flat-square"></a>
    <a href="amqp"><img alt="RabbitMQ" src="https://img.shields.io/badge/RabbitMQ-106C70?style=flat-square"></a>
  </p>
  <p>
    <a href="https://github.com/Sunagatov/distributed_system/releases/latest"><img src="https://img.shields.io/github/v/release/Sunagatov/distributed_system?style=flat-square&amp;logo=github&amp;label=Release" alt="Latest release"></a>
    <a href="#release-files"><img src="https://img.shields.io/badge/GHCR-Linux%20AMD64-2563A5?style=flat-square&amp;logo=docker&amp;logoColor=white" alt="Linux AMD64 container packages"></a>
  </p>
  <p>
    <a href="https://buymeacoffee.com/lucky_1uck">
      <img src="https://img.shields.io/badge/Support_the_project-FFDD00?style=for-the-badge&amp;logo=buymeacoffee&amp;logoColor=black" alt="Support the project" width="260" height="40">
    </a>
  </p>
</div>

<a name="release-files"></a>

## 📦 Release downloads

[Release notes and files](https://github.com/Sunagatov/distributed_system/releases/latest) · [Image digests](https://github.com/Sunagatov/distributed_system/releases/download/v2026.12.15/images.lock.json) · [SHA256SUMS](https://github.com/Sunagatov/distributed_system/releases/download/v2026.12.15/SHA256SUMS)

Download [compose.release.yaml](https://github.com/Sunagatov/distributed_system/releases/download/v2026.12.15/compose.release.yaml) and [release-init.sql](https://github.com/Sunagatov/distributed_system/releases/download/v2026.12.15/release-init.sql) into one directory. Set `DEMO_PASSWORD` to a fresh, disposable value. The release stack starts the four services and their dependencies with loopback-only ports.

```sh
docker compose -f compose.release.yaml pull
docker compose -f compose.release.yaml up -d
```

**Linux AMD64 images** · [Customer](https://github.com/users/Sunagatov/packages/container/package/distributed-system-customer) · [Fraud](https://github.com/users/Sunagatov/packages/container/package/distributed-system-fraud) · [Notifications](https://github.com/users/Sunagatov/packages/container/package/distributed-system-notification) · [Eureka](https://github.com/users/Sunagatov/packages/container/package/distributed-system-eureka-server)

## 🔀 Follow the service boundaries

| Flow | Start here | Follow the call |
| --- | --- | --- |
| Register a customer | [Customer controller](customer/src/main/java/com/zufarscode/customer/CustomerController.java) | [Customer service](customer/src/main/java/com/zufarscode/customer/CustomerService.java) saves the registration and invokes [the fraud client](clients/src/main/java/com/zufarscode/clients/fraud/FraudClient.java) |
| Check a customer | [Fraud controller](fraud/src/main/java/com/zufarscode/fraud/FraudController.java) | [Fraud service](fraud/src/main/java/com/zufarscode/fraud/FraudCheckService.java) handles the decision |
| Deliver a notification | [HTTP endpoint](notification/src/main/java/com/zufarscode/notification/NotificationController.java) or [RabbitMQ consumer](notification/src/main/java/com/zufarscode/notification/rabbitmq/NotificationConsumer.java) | Exercise delivery separately from registration |

A successful registration alone does not prove that a notification was sent. Check the two paths independently.

## Architecture

The customer service stores a registration, then calls the fraud service through
an OpenFeign client. Notification delivery has a REST interface and a RabbitMQ
consumer. Eureka provides service discovery, and the infrastructure configuration
includes Zipkin tracing.

| Module | Role | Configured HTTP port |
| --- | --- | --- |
| [customer](customer) | Customer registration | `8080` |
| [fraud](fraud) | Fraud-check service | `8081` |
| [notification](notification) | Notification persistence and consumption | `8082` |
| [eureka-server](eureka-server) | Service registry | `8761` |
| [clients](clients) | Shared Feign clients and request/response types | — |
| [amqp](amqp) | RabbitMQ configuration and message producer | — |

## Stack

Java 17 · Spring Boot 2.7 · Spring Cloud · OpenFeign · PostgreSQL · RabbitMQ · Maven

## Local setup

1. Install JDK 17, Maven and Docker Compose if using the supplied infrastructure.
2. Review [docker-compose.yml](docker-compose.yml): it defines PostgreSQL, pgAdmin, RabbitMQ and Zipkin, not the Java applications.
3. Copy [.env.example](.env.example) to `.env`. Choose a dedicated local database username, a fresh unique database password and a separate pgAdmin password. Keep `.env` private; it is ignored by Git. Compose reads it automatically. Export the same `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` in your shell or IDE before starting the Java applications (Spring does not read `.env` itself). No database credentials have checked-in defaults. Validate Compose with `docker compose config --quiet` to avoid printing resolved secrets.
4. Create the `customer`, `fraud` and `notification` PostgreSQL databases with that account and align each module's datasource URL if needed.
5. Build the Maven reactor:

   ```bash
   mvn clean install
   ```

6. Start `EurekaServerApplication`, `FraudApplication`, `NotificationApplication` and `CustomerApplication` from your IDE, with the required infrastructure available.

The service configurations use Hibernate `create-drop`. Use disposable local
databases: their mapped schemas are created and dropped with the applications.

Changing environment variables does not rotate credentials in an existing
PostgreSQL volume or pgAdmin installation. If you used the former checked-in
passwords, change them in the actual services (for PostgreSQL, use the interactive
`psql` `\password` command) and update your private environment. Treat historical
credentials as exposed: they remain in Git history. Do not reuse them elsewhere.

## API entry points

- `POST /api/v1/customers`: register a customer.
- `GET /api/v1/fraud-check/{customerId}`: request a fraud decision.
- `POST /api/v1/notification`: submit a notification.

The customer-registration code currently calls fraud checking but does not
publish a notification. The separate notification path should not be mistaken
for a completed registration-to-message flow.
