# Mini NMS

Учебный стенд мониторинга телеком-оборудования (NMS), собранный в один монорепозиторий из четырёх
ранее независимых проектов: backend с реестром устройств и пороговыми правилами, poller с опросом
устройств и публикацией метрик, эмулятор виртуальных устройств и веб-консоль оператора.

## Состав стенда

| Каталог | Исходный репозиторий | Перенесённая ветка | Стек | Адрес |
| --- | --- | --- | --- | --- |
| [`backend/`](backend/) | `RiazanovDaniilhsse/Mini_NMS_Backend` | `main` | Java 17, Spring Boot 3.3.5, Spring Data JPA, Flyway, PostgreSQL, Swagger UI | http://localhost:8080 (Swagger UI: `/swagger-ui/index.html`) |
| [`poller/`](poller/) | `DmitryGavelya/NMS-poller` | `feature/emulator-http-integration` | Java 21, Spring Boot 4, WebFlux, Kafka | http://localhost:8082 (`/actuator/health`) |
| [`emulator/`](emulator/) | `eisakhanov/emulator` | `main` | Java 21, Spring Boot, SNMP v2c агенты | http://localhost:8085 (`/api/emulator/devices`), SNMP UDP 1161–1166 |
| [`console/`](console/) | `DmitryGavelya/nms-console` | `main` | Node.js 20+, без внешних зависимостей | http://127.0.0.1:8090 |

Инфраструктура для backend (PostgreSQL 15 на порту `5433`, ZooKeeper и Kafka на порту `9092`)
описана в [`backend/docker-compose.yaml`](backend/docker-compose.yaml).

## Требования

- JDK 17 — для `backend/`;
- JDK 21 — для `emulator/` и `poller/`;
- Maven 3.9+ (для `poller/` есть собственный wrapper `mvnw` / `mvnw.cmd`);
- Node.js 20+ — для `console/`;
- Docker Compose — только для PostgreSQL и Kafka.

## Быстрый старт (локальный стенд)

Каждый сервис запускается из своего каталога, как и в исходных репозиториях.

1. PostgreSQL и Kafka (из каталога `backend/`):

   ```bash
   docker compose up -d postgres zookeeper kafka
   ```

2. Backend, с JDK 17 (из каталога `backend/`):

   ```bash
   mvn -Dmaven.test.skip=true spring-boot:run
   ```

3. Эмулятор, с JDK 21, в HTTP-режиме (из каталога `emulator/`):

   ```bash
   mvn spring-boot:run -Dspring-boot.run.arguments=--emulator.snmp.enabled=false
   ```

4. Poller, с JDK 21 (из каталога `poller/`). Параметр сопоставляет устройство с ID `1` в backend
   устройству с ID `101` в эмуляторе — подставьте свои ID:

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.arguments=--nms.poller.emulator.device-ids.1=101
   ```

   В PowerShell wrapper запускается так: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--nms.poller.emulator.device-ids.1=101"`.

5. Консоль, с Node.js 20+ (из каталога `console/`):

   ```bash
   npm start
   ```

Деморежим консоли не требует ни одного из остальных сервисов:

```bash
cd console
npm start        # PowerShell: $env:NMS_MODE = 'demo'; npm start
```

Подробности по переменным окружения консоли (`HOST`, `PORT`, `NMS_BACKEND_URL`, `DEVICE_EMULATOR_URL`,
`NMS_POLLER_URL`) и по данным на вкладках — в [`console/README.md`](console/README.md).
Описание типов метрик и сценариев эмулятора — в [`emulator/docs/metrics-and-thresholds.md`](emulator/docs/metrics-and-thresholds.md)
и [`emulator/README.md`](emulator/README.md).

## Как сохранена история

Монорепозиторий собран не копированием файлов: каждый исходный репозиторий перенесён
subtree-merge'ом (`git merge -s ours` + `git read-tree --prefix=<каталог>/`), поэтому

- исходные коммиты стали вторым родителем merge-коммита — все они достижимы, ни один SHA не изменён;
- авторство, даты и сообщения коммитов сохранены (проверка: `git log --follow -- poller/pom.xml`);
- содержимое каталога побайтово совпадает с вершиной исходной ветки.

Дополнительно сохранены все остальные ветки исходных репозиториев — в виде веток `import/*`.
В них файлы лежат «плоско» (без префикса каталога) — это следствие сохранения исходных SHA:

| Ветка монорепозитория | Исходная ветка |
| --- | --- |
| `import/backend/main` | `Mini_NMS_Backend: main` |
| `import/backend/PortAndPoller` | `Mini_NMS_Backend: PortAndPoller` |
| `import/poller/main` | `NMS-poller: main` (только LICENSE и README) |
| `import/poller/feature/poller-core` | `NMS-poller: feature/poller-core` |
| `import/poller/feature/typed-metrics-poll-queue` | `NMS-poller: feature/typed-metrics-poll-queue` |
| `import/poller/feature/backend-sync-poll-intervals` | `NMS-poller: feature/backend-sync-poll-intervals` |
| `import/poller/feature/emulator-http-integration` | `NMS-poller: feature/emulator-http-integration` |
| `import/console/main` | `nms-console: main` |
| `import/emulator/main` | `emulator: main` |

Ветка `NMS-poller: main` содержит только `LICENSE` и `README.md`; весь код poller живёт в
`feature/*`, поэтому в каталог `poller/` перенесена самая полная ветка `feature/emulator-http-integration`
(именно её рекомендует [`console/README.md`](console/README.md)). Остальные ветки poller сохранены
через `import/*`.

### Обновление из исходных репозиториев

Удалённые репозитории подключены как `upstream-backend`, `upstream-poller`, `upstream-console`,
`upstream-emulator`. Это только источники для `git fetch`: push в них отключён (`no_push`),
чтобы случайная отправка не ушла в чужой репозиторий.

```bash
git fetch upstream-backend
git merge -X subtree=backend/ upstream-backend/main
```

### Проверка целостности переноса

```bash
git fsck --full
# деревья каталогов должны совпадать с вершинами исходных веток
git rev-parse upstream-backend/main^{tree};   git rev-parse HEAD:backend
git rev-parse upstream-emulator/main^{tree};  git rev-parse HEAD:emulator
git rev-parse upstream-poller/feature/emulator-http-integration^{tree}; git rev-parse HEAD:poller
git rev-parse upstream-console/main^{tree};   git rev-parse HEAD:console
```

Файл `poller/mvnw.cmd` в upstream закоммичен с CRLF, поэтому в корневом `.gitattributes` для
Windows-скриптов отключена EOL-конвертация (`-text`) — иначе блоб перестал бы совпадать с оригиналом.

## Лицензии

`poller/LICENSE` (Apache 2.0) перенесён вместе с проектом. Остальные проекты собственного файла
лицензии не содержат.
