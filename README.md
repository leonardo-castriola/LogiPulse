# LogiPulse — Gestão de Entregas e Monitoramento de SLA

![Java 25](https://img.shields.io/badge/Java-25-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 4.2.1](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Angular 22](https://img.shields.io/badge/Angular-22-DD0031?style=flat-square&logo=angular&logoColor=white)
![Native Federation](https://img.shields.io/badge/Microfrontends-Native%20Federation-7C3AED?style=flat-square)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3-FF6600?style=flat-square&logo=rabbitmq&logoColor=white)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Prometheus](https://img.shields.io/badge/Prometheus-Observability-E6522C?style=flat-square&logo=prometheus&logoColor=white)
![Grafana](https://img.shields.io/badge/Grafana-Dashboards-F46800?style=flat-square&logo=grafana&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white)

Plataforma corporativa de gestão logística e acompanhamento de SLA em tempo real. Construída com arquitetura distribuída combinando **Microsserviços (Java 25 + Spring Boot 4 + DDD)**, **Microfrontends (Angular 22 + Native Federation)**, mensageria assíncrona (**RabbitMQ**), observabilidade (**Prometheus + Grafana**) e infraestrutura como código (**Docker, Kubernetes e Terraform para Azure**).

---

## 🎯 Visão de Negócio

O **LogiPulse** resolve o acompanhamento do ciclo de vida de remessas desde o despacho até a entrega final:

- **Cadastro e ciclo de vida de remessas:** transições de status validadas por regras de domínio (`CRIADA` → `COLETADA` → `EM_TRANSITO` / `ATRASADA` → `ENTREGUE`).
- **Cálculo assíncrono de SLA e alertas:** eventos publicados via RabbitMQ avaliam se a entrega está **no prazo**, **em risco de atraso** ou **violada**.
- **Painel operacional:** indicadores consolidados (KPIs) e alertas críticos em um microfrontend independente.
- **Observabilidade técnica:** métricas de latência, taxa de erros HTTP, saúde da JVM e consumo de filas em tempo real.

---

## 🏗️ Arquitetura

```mermaid
flowchart LR
    User(["Usuário"]) --> Shell["mfe-shell<br/>Angular Host · 4200"]
    Shell --> MfeRem["mfe-remessas<br/>Remote 1 · 4201"]
    Shell --> MfeDash["mfe-dashboard-sla<br/>Remote 2 · 4202"]

    MfeRem --> GW["api-gateway<br/>Spring Cloud Gateway · 8080"]
    MfeDash --> GW

    GW --> RemSvc["remessas-service<br/>Java 25 · Spring Boot · 8081"]
    GW --> SlaSvc["sla-notificacoes-service<br/>Java 25 · Spring Boot · 8082"]

    RemSvc --> DbRem[("PostgreSQL<br/>logipulse_remessas")]
    SlaSvc --> DbSla[("PostgreSQL<br/>logipulse_sla")]
    RemSvc -->|StatusRemessaAlteradoEvent| MQ(("RabbitMQ"))
    MQ --> SlaSvc

    GW -. "/actuator/prometheus" .-> Prom["Prometheus · 9090"]
    RemSvc -. "/actuator/prometheus" .-> Prom
    SlaSvc -. "/actuator/prometheus" .-> Prom
    Prom --> Graf["Grafana · 3000"]
```

### Componentes

| Camada | Serviço | Porta | Responsabilidade |
| :--- | :--- | :---: | :--- |
| **Gateway** | `api-gateway` | `8080` | Roteamento centralizado (Spring Cloud Gateway WebMVC) e CORS global para os microfrontends. |
| **Back-end** | `remessas-service` | `8081` | Gestão de remessas (DDD), validação de transições de status e publicação de eventos no RabbitMQ. |
| **Back-end** | `sla-notificacoes-service` | `8082` | Consumo de `StatusRemessaAlteradoEvent`, cálculo de SLA (`NO_PRAZO`, `EM_RISCO`, `VIOLADO`) e persistência de alertas. |
| **Front-end** | `mfe-shell` | `4200` | Aplicação Host com barra de navegação responsiva e carregamento dinâmico dos remotes via Native Federation. |
| **Front-end** | `mfe-remessas` | `4201` | Gestão de remessas (listagem, cadastro e avanço de status) usando Angular Signals e `HttpClient`. |
| **Front-end** | `mfe-dashboard-sla` | `4202` | Dashboard de KPIs e tabela de alertas de SLA calculados em tempo real com Signals (`computed`). |
| **Mensageria** | `rabbitmq` | `5672` / `15672` | Broker de eventos assíncronos entre `remessas-service` e `sla-notificacoes-service`. |
| **Dados** | `postgres-remessas` / `postgres-sla` | `5433` / `5434` | Bancos PostgreSQL 16 isolados por microsserviço (`logipulse_remessas` e `logipulse_sla`). |
| **Observabilidade** | `prometheus` / `grafana` | `9090` / `3000` | Coleta de métricas (`/actuator/prometheus`) dos 3 serviços back-end e visualização em dashboards. |

---

## 📁 Estrutura do Monorepo

```text
LogiPulse/
├── backend/
│   ├── api-gateway/
│   ├── remessas-service/
│   └── sla-notificacoes-service/
├── frontend/
│   └── logipulse-mfe/
│       └── projects/
│           ├── mfe-shell/
│           ├── mfe-remessas/
│           └── mfe-dashboard-sla/
├── infra/
│   ├── docker/
│   ├── k8s/
│   ├── terraform-azure/
│   └── observability/
├── .github/workflows/
├── docker-compose.yml
└── README.md
```

---

## 🛠️ Stack Tecnológica

- **Back-end:** Java 25, Spring Boot 4.2.1, Spring Cloud Gateway (Server WebMVC), Spring Security / OAuth2 Resource Server (JWT), Resilience4j Circuit Breaker, Spring Data JPA, Flyway, Spring Boot Actuator + Micrometer, Springdoc OpenAPI (Swagger UI), Domain-Driven Design (DDD), JUnit 5, Testcontainers.
- **Front-end:** Angular 22 (Standalone Components e Signals), TypeScript, SCSS, Microfrontends (`@angular-architects/native-federation`), Concurrently, Vitest.
- **Mensageria & Dados:** RabbitMQ, PostgreSQL 16 (padrão *database per service*).
- **Observabilidade:** Prometheus e Grafana (com datasource pré-provisionado).
- **DevOps & Cloud:** Docker, Docker Compose, Kubernetes, Terraform (Azure), GitHub Actions (CI/CD).

---

## 🚀 Como executar localmente

### Pré-requisitos

- **Docker** e **Docker Compose** (Docker Desktop em execução)
- **Java 25** (os serviços incluem Maven Wrapper)
- **Node.js** (LTS) e **npm**

### 1. Subir a infraestrutura (Docker)

Na raiz do projeto (`LogiPulse/`):

```bash
docker compose up -d
docker compose ps
```

Verifique o Prometheus em `http://localhost:9090/targets` — os alvos `api-gateway`, `remessas-service` e `sla-notificacoes-service` ficarão **`UP`** assim que os serviços back-end forem iniciados.

### 2. Executar e testar os microsserviços Back-end

Abra 3 terminais (um para cada serviço):

```bash
# Terminal 1 — remessas-service (porta 8081)
cd backend/remessas-service
./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
./mvnw clean test        # Windows: .\mvnw.cmd clean test

# Terminal 2 — sla-notificacoes-service (porta 8082)
cd backend/sla-notificacoes-service
./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
./mvnw clean test        # Windows: .\mvnw.cmd clean test

# Terminal 3 — api-gateway (porta 8080 — ponto único de entrada)
cd backend/api-gateway
./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
./mvnw clean test        # Windows: .\mvnw.cmd clean test
```

#### Teste rápido dos endpoints via Gateway
- `GET http://localhost:8080/api/v1/remessas`
- `GET http://localhost:8080/api/v1/alertas-sla`
- `GET http://localhost:8080/actuator/health`
- `GET http://localhost:8080/actuator/mappings`

### 3. Executar os Microfrontends (Angular + Native Federation)

Dentro de `frontend/logipulse-mfe/`, instale as dependências (apenas na primeira vez) e suba os 3 microfrontends de uma só vez:

```bash
cd frontend/logipulse-mfe
npm install
npm run start:all
```

*(Para encerrar os 3 servidores juntos, pressione `Ctrl + C`. Também é possível subir individualmente com `npm run start:shell`, `npm run start:remessas` e `npm run start:sla`.)*

Acesse a aplicação pelo **Host (`mfe-shell`)** em **`http://localhost:4200`**:
- `/remessas` → Gestão de Remessas (`mfe-remessas`)
- `/dashboard-sla` → Dashboard de SLA & Alertas (`mfe-dashboard-sla`)

### Serviços disponíveis localmente

| Serviço | Endereço / Porta | Credenciais padrão (dev) |
| :--- | :--- | :--- |
| `mfe-shell` (Aplicação Web — Host) | http://localhost:4200 | — |
| `mfe-remessas` (Remote 1) | http://localhost:4201 | — |
| `mfe-dashboard-sla` (Remote 2) | http://localhost:4202 | — |
| `api-gateway` (Ponto de entrada API) | http://localhost:8080 | — |
| `api-gateway` (Health / Rotas / Métricas) | http://localhost:8080/actuator/health · `/actuator/mappings` · `/actuator/prometheus` | — |
| `remessas-service` (API) | http://localhost:8081 *(via Gateway: `http://localhost:8080/api/v1/remessas`)* | — |
| `remessas-service` (Swagger UI) | http://localhost:8081/swagger-ui.html | — |
| `remessas-service` (Health / Métricas) | http://localhost:8081/actuator/health · `/actuator/prometheus` | — |
| `sla-notificacoes-service` (API) | http://localhost:8082 *(via Gateway: `http://localhost:8080/api/v1/alertas-sla`)* | — |
| `sla-notificacoes-service` (Swagger UI) | http://localhost:8082/swagger-ui.html | — |
| `sla-notificacoes-service` (Health / Métricas) | http://localhost:8082/actuator/health · `/actuator/prometheus` | — |
| RabbitMQ Management | http://localhost:15672 | `logipulse` / `logipulse_dev_password` |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3000 | `admin` / `admin_dev_password` |
| PostgreSQL (Remessas) | `localhost:5433` (`logipulse_remessas`) | `logipulse` / `logipulse_dev_password` |
| PostgreSQL (SLA) | `localhost:5434` (`logipulse_sla`) | `logipulse` / `logipulse_dev_password` |

---

## 🔄 Fluxo de Teste End-to-End

1. Acesse **`http://localhost:4200`** (redireciona automaticamente para `/remessas`).
2. Cadastre uma nova remessa (ex.: `LP-RJ2026B`) ou altere o status de uma remessa existente no seletor **Avançar Status**.
3. O `remessas-service` valida a transição de domínio, persiste em `logipulse_remessas` e publica `StatusRemessaAlteradoEvent` no **RabbitMQ**.
4. O `sla-notificacoes-service` consome o evento da fila `sla.status-remessa-alterado.queue`, calcula o status de SLA (`NO_PRAZO`, `EM_RISCO` ou `VIOLADO`) e grava o alerta em `logipulse_sla`.
5. Clique em **Dashboard SLA** na barra superior para visualizar os KPIs atualizados e o novo alerta na tabela.

> **Dica (dados de demonstração):** para popular rapidamente 30 remessas (25 no prazo, 3 em risco e 2 violadas), execute:
> ```powershell
> .\scripts\seed-remessas.ps1                          # ambiente local (http://localhost:8080)
> .\scripts\seed-remessas.ps1 -BaseUrl https://...     # ambiente em nuvem
> ```

---

## 📦 O que já está implementado

### `api-gateway`

- **Roteamento (Spring Cloud Gateway Server WebMVC):** ponto único de entrada na porta `8080` com URIs parametrizadas via variáveis de ambiente (`REMESSAS_SERVICE_URL`, `SLA_SERVICE_URL`):
  - `/api/v1/remessas/**` → `http://localhost:8081` (`remessas-service`)
  - `/api/v1/alertas-sla/**` → `http://localhost:8082` (`sla-notificacoes-service`)
- **Resiliência (Resilience4j Circuit Breaker):** circuitos `remessasCircuitBreaker` e `slaCircuitBreaker` com fallback estruturado em RFC 7807 (`503 Service Unavailable` via `FallbackController`).
- **Segurança (Spring Security + OAuth2 JWT):** Resource Server JWT configurável via `LOGIPULSE_SECURITY_ENABLED` (`false` por padrão em dev local; `true` em produção exigindo token válido em `/api/**`).
- **CORS (`CorsConfig`):** `CorsConfigurationSource` integrado ao Spring Security liberando os microfrontends Angular (`4200`, `4201`, `4202`).
- **Observabilidade:** Spring Boot Actuator (`health`, `info`, `prometheus`, `mappings`) integrado ao scrape do Prometheus (`infra/observability/prometheus.yml`).

### `remessas-service`

- **Domínio (DDD):** entidade `Remessa`, value object `CodigoRastreio`, máquina de estados `StatusRemessa` (`CRIADA` → `COLETADA` → `EM_TRANSITO` / `ATRASADA` → `ENTREGUE`), evento `StatusRemessaAlteradoEvent`, porta `EventPublisher`, exceção `TransicaoStatusInvalidaException` e contrato `RemessaRepository`.
- **Aplicação:** casos de uso `CriarRemessaUseCase` e `AtualizarStatusRemessaUseCase` (`@Transactional`, com publicação de evento somente após o *commit* no banco) e DTOs validados (`Jakarta Validation`), incluindo o indicador `atrasada` em `RemessaResponse`.
- **Mensageria (RabbitMQ):** `RabbitMQConfig` (`JacksonJsonMessageConverter`) e `RabbitMQEventPublisher` publicando `StatusRemessaAlteradoEvent` (com `eventId` UUID para idempotência) em JSON na exchange `logipulse.remessas.exchange` (`TopicExchange`), routing key `remessa.status.alterado`, fila `sla.status-remessa-alterado.queue` e **DLQ** (`logipulse.remessas.dlx` → `sla.status-remessa-alterado.dlq`).
- **Infraestrutura:** persistência com Spring Data JPA + PostgreSQL + **Flyway** (`V1__create_remessas_table.sql`, `ddl-auto: validate`), parâmetros `${ENV_VAR:default}` e tratamento global de erros com RFC 7807 (`ProblemDetail`, `400` com erros por campo e `422 Unprocessable Content`).
- **Testes:** testes unitários das regras de domínio (`RemessaTest`) e teste de inicialização de contexto Spring Boot (`RemessasServiceApplicationTests`).

#### Endpoints REST (`/api/v1/remessas`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/v1/remessas` | Cria uma nova remessa |
| `GET` | `/api/v1/remessas` | Lista todas as remessas |
| `GET` | `/api/v1/remessas/{id}` | Busca uma remessa por UUID |
| `GET` | `/api/v1/remessas/rastreio/{codigo}` | Busca uma remessa pelo código de rastreio (`LP-XXXXXX`) |
| `PATCH` | `/api/v1/remessas/{id}/status` | Atualiza o status validando as transições de domínio |

### `sla-notificacoes-service`

- **Domínio:** entidade `AlertaSla`, enum `StatusSla` (`NO_PRAZO`, `EM_RISCO`, `VIOLADO`), evento `StatusRemessaAlteradoEvent` e contrato `AlertaSlaRepository`.
- **Aplicação:** caso de uso `ProcessarEventoSlaUseCase` (`@Transactional`) com **idempotência por `eventId`** (evitando duplicação em entregas *at-least-once* do RabbitMQ).
- **Mensageria (RabbitMQ):** `StatusRemessaConsumer` (`@RabbitListener`) consumindo `sla.status-remessa-alterado.queue` (com **DLQ** `sla.status-remessa-alterado.dlq`) e desserialização JSON via `JacksonJsonMessageConverter`.
- **Infraestrutura:** persistência com Spring Data JPA + PostgreSQL dedicado (`logipulse_sla`) + **Flyway** (`V1__create_alertas_sla_table.sql` e `V2__add_event_id_to_alertas_sla.sql`, `ddl-auto: validate`), parâmetros `${ENV_VAR:default}`, Actuator + Prometheus e Swagger UI.
- **Testes:** testes unitários das regras de avaliação de SLA (`AlertaSlaTest`) e teste de contexto Spring Boot (`SlaNotificacoesServiceApplicationTests`).

#### Endpoints REST (`/api/v1/alertas-sla`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/v1/alertas-sla` | Lista todos os alertas de SLA gerados |

### Microfrontends (`frontend/logipulse-mfe`)

- **`mfe-shell` (Host — porta `4200`):** barra de navegação corporativa responsiva **LogiPulse** e carregamento dinâmico de rotas remotas via `@angular-architects/native-federation` (`/remessas` e `/dashboard-sla`).
- **`mfe-remessas` (Remote 1 — porta `4201`):** listagem, cadastro de remessas e alteração de status via API Gateway (`environment.ts`) com atualização reativa via Angular Signals, exibição de erros `ProblemDetail` e layout responsivo (cards em telas mobile).
- **`mfe-dashboard-sla` (Remote 2 — porta `4202`):** painel operacional responsivo com KPIs (`NO PRAZO`, `EM RISCO`, `VIOLADO`) e tabela de alertas de SLA alimentada pelos eventos processados via RabbitMQ (`environment.ts`).

### DevOps, Observabilidade & Cloud (`infra/` e `.github/`)

- **CI/CD (`.github/workflows/ci.yml`):** pipeline GitHub Actions rodando testes Maven (Java 25) dos 3 microsserviços e testes/build Angular (Node 22) dos 3 microfrontends.
- **Docker (`infra/docker/`):** Dockerfiles multi-stage reutilizáveis (`Dockerfile.backend` com Java 25 Temurin e `Dockerfile.frontend` com Node 22 + Nginx).
- **Observabilidade (`infra/observability/`):** Prometheus configurado para os 3 serviços e dashboard Grafana pré-provisionado (`logipulse-overview.json` com status `UP`, req/s, latência p95 e JVM Heap).
- **Kubernetes (`infra/k8s/`):** namespace `logipulse`, Deployments com probes `/actuator/health` e Services para `api-gateway`, `remessas-service` e `sla-notificacoes-service`.
- **Terraform Azure (`infra/terraform-azure/`):** provisionamento declarativo de Resource Group, ACR, AKS e Azure Database for PostgreSQL Flexible Server (`logipulse_remessas` e `logipulse_sla`).

---

## 🧪 Testes Automatizados

### Back-end (JUnit 5 + MockMvc + Testcontainers PostgreSQL)

| Serviço | Suítes de Teste | Escopo |
| :--- | :--- | :--- |
| `remessas-service` | `RemessaTest`, `RemessaControllerTest`, `RemessaRepositoryImplTest`, `RemessasServiceApplicationTests` | Regras de domínio DDD, camada HTTP/validação/422 via MockMvc, persistência real com Testcontainers (PostgreSQL 16) e contexto Spring. |
| `sla-notificacoes-service` | `AlertaSlaTest`, `ProcessarEventoSlaUseCaseTest`, `AlertaSlaControllerTest`, `AlertaSlaRepositoryImplTest`, `SlaNotificacoesServiceApplicationTests` | Regras de cálculo de SLA, idempotência por `eventId`, camada HTTP via MockMvc, persistência real com Flyway + Testcontainers (PostgreSQL 16) e contexto Spring. |
| `api-gateway` | `FallbackControllerTest`, `GatewaySecurityTest`, `ApiGatewayApplicationTests` | Fallback `503 ProblemDetail` do Circuit Breaker, proteção OAuth2 JWT (`401` sem token) e contexto Spring Cloud Gateway WebMVC. |

```bash
# Execute dentro da pasta de cada serviço (backend/remessas-service, backend/sla-notificacoes-service ou backend/api-gateway)
./mvnw clean test        # Linux / macOS
.\mvnw.cmd clean test    # Windows (PowerShell / CMD)
```

*(Os testes de persistência usam **Testcontainers** com `postgres:16-alpine` automaticamente; os testes `@SpringBootTest` de contexto requerem `docker compose up -d`.)*

### Front-end (Vitest + Angular TestBed + `HttpTestingController`)

| Projeto | Suítes de Teste | Escopo |
| :--- | :--- | :--- |
| `mfe-shell` | `app.spec.ts` | Renderização do Host e marca `LogiPulse`. |
| `mfe-remessas` | `app.spec.ts`, `remessas-list.component.spec.ts` | Listagem, atualização imediata de status via `PATCH`, exibição de erro `ProblemDetail` (`422`) e tratamento de falhas HTTP. |
| `mfe-dashboard-sla` | `app.spec.ts`, `dashboard-sla.component.spec.ts` | Cálculo reativo de KPIs (`NO_PRAZO`, `EM_RISCO`, `VIOLADO`), estado vazio e tratamento de falhas HTTP. |

```bash
cd frontend/logipulse-mfe

npx ng test mfe-shell --watch=false
npx ng test mfe-remessas --watch=false
npx ng test mfe-dashboard-sla --watch=false
```

---

## 👤 Autor

**Leonardo Castriola** — [GitHub](https://github.com/leonardo-castriola)
