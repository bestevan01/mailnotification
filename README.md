# Mail Notification MSA

Spring Boot 3.x (Kotlin)와 Hexagonal Architecture 기반의 마이크로서비스 아키텍처 (MSA) 프로젝트입니다.  
`user-service`에서 GraphQL API를 통해 유저를 생성하면 RabbitMQ로 이벤트를 발행하고, `notification-service`가 이를 비동기 구독하여 환영 이메일 발송을 시뮬레이션합니다.

---

## 1. Tech Stack

| 구분                   | 기술 스택                                                            |
|:-----------------------|:---------------------------------------------------------------------|
| **Language / Runtime** | Kotlin 1.9.25, JDK 21                                                |
| **Framework**          | Spring Boot 3.5.16, Spring Data JPA, Spring for GraphQL, Spring AMQP |
| **Build Tool**         | Gradle 8.14.9 (Kotlin DSL, Multi-Module)                             |
| **Database**           | MariaDB 11 (Docker)                                                  |
| **Message Broker**     | RabbitMQ (Docker)                                                    |
| **Testing**            | JUnit 5, MockK, Spring GraphQL Test, H2 (테스트용)                   |

---

## 2. 아키텍처 및 데이터 흐름

### 시스템 흐름도

```text
[Client / GraphiQL]
        │  GraphQL Mutation (createUser)
        ▼
┌─────────────────────────────────────────┐
│            user-service (8080)          │
│  1. MariaDB 저장 (users 테이블)            │
│  2. 트랜잭션 커밋 (AFTER_COMMIT)           │
│  3. RabbitMQ 이벤트 발행                   │
└───────────────────┬─────────────────────┘
                    │  Exchange: user.exchange
                    │  Routing Key: user.created.v1
                    ▼
           [ RabbitMQ Broker ]
                    │  Queue: notification.user-created.queue
                    ▼
┌─────────────────────────────────────────┐
│        notification-service (8081)      │
│  1. 이벤트 수신 (@RabbitListener)          │
│  2. 이메일 발송 로그 출력 (시뮬레이션)          │
└─────────────────────────────────────────┘
```

### Hexagonal Architecture (Ports & Adapters)

두 서비스 모두 외부 인프라 (JPA, GraphQL, RabbitMQ 등)에 의존하지 않도록 포트와 어댑터로 계층을 분리했습니다. `user-service`는 순수 도메인 모델(`domain`)을 두고, `notification-service`는 도메인 계층 없이 application 포트와 어댑터로 구성했습니다.

```text
mailnotification/
├── user-service/
│   └── src/main/kotlin/online/applefarm/user/
│       ├── domain/model/          # 순수 도메인 모델 (User)
│       ├── application/
│       │   ├── port/in/           # Inbound Port (UserUseCase)
│       │   ├── port/out/          # Outbound Port (UserRepositoryPort, UserEventPublishPort)
│       │   └── service/           # 비즈니스 로직 (UserService)
│       └── adapter/
│           ├── in/graphql/        # GraphQL Controller
│           └── out/
│               ├── persistence/   # MariaDB JPA Adapter
│               └── messaging/     # RabbitMQ Publisher & Event Listener
└── notification-service/
    └── src/main/kotlin/online/applefarm/notification/
        ├── application/
        │   ├── port/in/           # Inbound Port (SendNotificationUseCase)
        │   ├── port/out/          # Outbound Port (EmailSendPort)
        │   └── service/           # 비즈니스 로직 (NotificationService)
        └── adapter/
            ├── in/messaging/      # RabbitMQ Consumer & Config
            └── out/email/         # 이메일 발송 시뮬레이션 어댑터
```

---

## 3. 실행 방법

### 1) 인프라 실행 (Docker)

**MariaDB (Port: 3307)**

```bash
docker run -d --name msa-mariadb \
  -p 3307:3306 \
  -e MARIADB_ROOT_PASSWORD=root_password \
  -e MARIADB_DATABASE=user_db \
  -e MARIADB_USER=msa_user \
  -e MARIADB_PASSWORD=msa_password \
  mariadb:11
```

**RabbitMQ (AMQP: 5672, Management UI: 15672)**

```bash
docker run -d --name msa-rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:4-management
```

### 2) 환경 변수 설정 (`.env`)

프로젝트 루트의 `.env.example`을 복사하여 `.env` 파일을 생성하고 DB 및 RabbitMQ 접속 정보를 입력합니다.

```bash
cp .env.example .env
```

```env
DB_URL=jdbc:mariadb://localhost:3307/user_db?useUnicode=true&characterEncoding=utf8mb4
DB_USERNAME=msa_user
DB_PASSWORD=msa_password

RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest
```

### 3) 서비스 실행

각 모듈을 별도의 터미널에서 실행합니다.

```bash
# 1. user-service 실행 (Port: 8080)
./gradlew :user-service:bootRun

# 2. notification-service 실행 (Port: 8081)
./gradlew :notification-service:bootRun
```

---

## 4. API 테스트 및 연동 확인

### GraphQL 테스트 (`http://localhost:8080/graphiql`)

**유저 생성 (Mutation)**

```graphql
mutation {
    createUser(input: { name: "홍길동", email: "hong@example.com" }) {
        userId
        name
        email
    }
}
```

![createUser 실행 화면](docs/screenshots/01-create-user.png)

**유저 단건 조회 (Query)**

```graphql
query {
    findUser(userId: "86c2a04e-0f7a-4154-aeec-565cfeae4d8e") {
        userId
        name
        email
    }
}
```

![findUser 실행 화면](docs/screenshots/02-find-user.png)

**유저 전체 조회 (Query)**

```graphql
query {
    findAllUsers {
        userId
        name
        email
    }
}
```

![findAllUsers 실행 화면](docs/screenshots/03-find-all-users.png)

### 연동 확인 로그 (`notification-service`)

유저 생성 요청 성공 시 `user-service`에서는 브로커 수신 확인 로그, `notification-service`에서는 이벤트 수신 및 이메일 발송 로그가 출력됩니다.

```text
# user-service (Publisher Confirm 확인 시)
INFO ... RabbitMqUserEventPublisher : Broker confirmed user created event. exchange=user.exchange, routingKey=user.created.v1, eventId=..., userId=...

# notification-service
INFO ... UserCreatedEventConsumer : Received user.created event. version=v1, eventId=..., userId=...
INFO ... EmailSendLogAdapter      : 이메일 발송 완료 - userId=..., name=홍길동, email=hong@example.com
```

![user-service Publisher Confirm 로그](docs/screenshots/04-user-service-confirm.png)

![notification-service 수신 및 이메일 발송 로그](docs/screenshots/05-notification-service-log.png)

![RabbitMQ Queue 확인](docs/screenshots/07-rabbitmq-queue.png)

---

## 5. 테스트 실행

MockK 기반 단위 테스트와 함께, `@DataJpaTest`(H2 인메모리 DB)와 `GraphQlTester` 기반 슬라이스 테스트도 포함되어 있습니다.

```bash
./gradlew test
```

![테스트 실행 결과](docs/screenshots/06-test-results.png)

---

## 6. 아키텍처 설계 포인트

### 1) 이벤트 스키마 버전 관리 (확장성)

* **Routing Key 버전 명시:** `TopicExchange(user.exchange)`와 `user.created.v1` 라우팅 키로 버전을 분리할 수 있는 기반을 마련했습니다. 현재 Consumer는 `x-event-version` 헤더를 로그로만 확인하며, 향후 `v2` 스키마를 병행 운영하려면 Consumer 측에 버전별 처리 분기가 별도로 필요합니다.
* **AMQP Header 메타데이터:** 메시지 본문 스펙 (`userId`, `name`, `email`)을 깔끔하게 유지하면서 헤더에 `x-event-version`, `x-event-id`,
  `x-occurred-at`을 포함해 추적성과 멱등성 처리 기반을 마련했습니다.

### 2) MQ 장애 복구 및 메시지 손실 방지 전략

현재 구현에서는 `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`을 적용하여 DB 트랜잭션이 롤백될 경우 잘못된 이벤트가 발행되는 문제를
방지했습니다. 또한 Publisher Confirms까지는 이미 적용되어 있습니다. `publisher-confirm-type: correlated`와 `mandatory`를 켜고 `CorrelationData`로 ACK/NACK/Returned를 확인하며, 브로커 수신 시에만 `Broker confirmed` 로그를 남깁니다. 다만 Confirm은 브로커 수신을 알리는 것일 뿐, 커밋 이후 발행 자체가 누락되는 것을 막아주지는 않습니다.

아래는 아직 적용되지 않은 나머지 설계입니다. 실제 프로덕션 환경에서 **RabbitMQ 브로커 장애, 네트워크 단절, Consumer 장애** 상황에서도 메시지 손실을 0으로 유지하기 위해 다음과 같은 단계별 복구 아키텍처를 적용할 수 있습니다.

1. **Producer 측 손실 방지 — Transactional Outbox Pattern**
    * **문제:** DB 커밋 직후 RabbitMQ가 다운되면 이벤트가 유실됩니다.
    * **해결:** 유저 저장과 동일한 DB 트랜잭션 내에서 `outbox_events` 테이블에 발행할 이벤트를 함께 저장합니다. 이후 별도의 Relay (Polling Publisher 또는 Debezium
      CDC)가 미발행 이벤트를 읽어 RabbitMQ로 전송하고, 브로커의 **Publisher Confirms (ACK)**를 받은 뒤에만 상태를 `PUBLISHED`로 갱신합니다.
2. **Broker 측 손실 방지 — Durable Queue & Persistent Message**
    * Queue를 `durable = true`로 선언했습니다 (현재 적용됨). 메시지의 `deliveryMode`는 코드에서 명시적으로 설정되어 있지 않아 프레임워크 기본값에 의존하므로, 브로커 재시작 시 복구를 확실히 보장하려면 `PERSISTENT`로 명시적으로 설정하는 것을 권장합니다.
    * 고가용성이 필요한 경우 RabbitMQ **Quorum Queue**를 사용해 다중 노드에 메시지를 복제합니다.
3. **Consumer 측 장애 복구 — Retry & Dead Letter Queue (DLQ)**
    * 일시적인 이메일 서버 오류 등에 대비해 Exponential Backoff 기반 재시도 정책을 적용합니다.
    * 최대 재시도 횟수를 초과한 메시지는 **DLX (Dead Letter Exchange) / DLQ**로 격리하여 정상 메시지 처리를 막지 않으면서 추후 원인 분석 및 재처리 (Replay)가 가능하도록
      구성합니다.
4. **중복 소비 방지 — 멱등성 (Idempotency) 보장**
    * 네트워크 지연으로 인한 최소 1회 전달 (At-least-once delivery) 시 중복 메일 발송을 막기 위해, Consumer에서 헤더의 `x-event-id`를 Redis 또는 DB에 기록하고
      이미 처리된 이벤트 ID는 건너뛰도록 설계합니다.
