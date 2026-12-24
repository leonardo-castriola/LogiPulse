# LogiPulse — Gestão de Entregas e Monitoramento de SLA

Plataforma corporativa de gestão logística e acompanhamento de SLA em tempo real. Construída com arquitetura distribuída combinando **Microsserviços (Java 25 + Spring Boot + DDD)**, **Microfrontends (Angular)**, mensageria assíncrona (**RabbitMQ**), observabilidade (**Prometheus + Grafana**) e infraestrutura como código (**Docker, Kubernetes e Terraform para Azure**).

---

## 🎯 Visão de Negócio

O **LogiPulse** resolve o acompanhamento do ciclo de vida de remessas desde o despacho até a entrega final:

- **Cadastro e ciclo de vida de remessas:** transições de status validadas por regras de domínio (`Criada` → `Coletada` → `Em Trânsito` → `Entregue` / `Atrasada`).
- **Cálculo assíncrono de SLA e alertas:** eventos publicados via RabbitMQ avaliam se a entrega está **no prazo**, **em risco de atraso** ou **violada**.
- **Painel operacional:** indicadores consolidados e alertas críticos em um microfrontend independente.
- **Observabilidade técnica:** métricas de latência, taxa de erros HTTP, saúde da JVM e consumo de filas em tempo real.

---

## 🏗️ Arquitetura

```mermaid
flowchart LR
    User(["Usuário"]) --> Shell["mfe-shell<br/>Angular Host"]
    Shell --> MfeRem["mfe-remessas<br/>Remote 1"]
    Shell --> MfeDash["mfe-dashboard-sla<br/>Remote 2"]

    MfeRem --> GW["api-gateway<br/>Spring Cloud Gateway"]
    MfeDash --> GW

    GW --> RemSvc["remessas-service<br/>Java 25 · Spring Boot · DDD"]
    GW --> SlaSvc["sla-notificacoes-service<br/>Java 25 · Spring Boot"]

    RemSvc --> DbRem[("PostgreSQL<br/>remessas")]
    SlaSvc --> DbSla[("PostgreSQL<br/>sla")]
    RemSvc -->|Eventos| MQ(("RabbitMQ"))
    MQ --> SlaSvc

    GW -. "/actuator/prometheus" .-> Prom["Prometheus"]
    RemSvc -. "/actuator/prometheus" .-> Prom
    SlaSvc -. "/actuator/prometheus" .-> Prom
    Prom --> Graf["Grafana"]
```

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

- **Back-end:** Java 25, Spring Boot 4, Spring Cloud Gateway, Spring Data JPA, Spring Boot Actuator + Micrometer, Springdoc OpenAPI (Swagger UI), Domain-Driven Design (DDD), JUnit 5.
- **Front-end:** Angular 22, TypeScript, Signals, Microfrontends (`@angular-architects/native-federation`), Vitest.
- **Mensageria & Dados:** RabbitMQ, PostgreSQL 16 (padrão *database per service*).
- **Observabilidade:** Prometheus e Grafana (com datasource pré-provisionado).
- **DevOps & Cloud:** Docker, Docker Compose, Kubernetes, Terraform (Azure), GitHub Actions (CI/CD).

---

## 🚀 Como executar localmente

### 1. Subir a infraestrutura

**Pré-requisito:** Docker Desktop em execução.

```bash
docker compose up -d
docker compose ps
```

### 2. Executar e testar os microsserviços

**Pré-requisito:** Java 25 instalado (os serviços incluem Maven Wrapper).

```bash
# api-gateway (porta 8080 — ponto único de entrada)
cd backend/api-gateway
./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
./mvnw clean test        # Windows: .\mvnw.cmd clean test

# remessas-service (porta 8081)
cd backend/remessas-service
./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
./mvnw clean test        # Windows: .\mvnw.cmd clean test

# sla-notificacoes-service (porta 8082)
cd backend/sla-notificacoes-service
./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
./mvnw clean test        # Windows: .\mvnw.cmd clean test
```

### 3. Executar os microfrontends (Angular Native Federation)

**Pré-requisito:** Node.js e npm instalados.

```bash
cd frontend/logipulse-mfe
npm install

# Abra 3 terminais dentro de frontend/logipulse-mfe/:
npx ng serve mfe-remessas       # http://localhost:4201
npx ng serve mfe-dashboard-sla  # http://localhost:4202
npx ng serve mfe-shell          # http://localhost:4200 (acesse por aqui)
```

### Serviços disponíveis localmente

| Serviço | Endereço / Porta | Credenciais padrão (dev) |
| --- | --- | --- |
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

## 📦 O que já está implementado

### `api-gateway`

- **Roteamento (Spring Cloud Gateway Server WebMVC):** ponto único de entrada na porta `8080` com rotas configuradas em `application.yml`:
  - `/api/v1/remessas/**` → `http://localhost:8081` (`remessas-service`)
  - `/api/v1/alertas-sla/**` → `http://localhost:8082` (`sla-notificacoes-service`)
- **CORS (`CorsConfig`):** configurado para os microfrontends Angular (`http://localhost:4200`, `http://localhost:4201` e `http://localhost:4202`).
- **Observabilidade:** Spring Boot Actuator (`health`, `info`, `prometheus`, `mappings`) integrado ao scrape do Prometheus (`infra/observability/prometheus.yml`).

### `remessas-service`

- **Domínio (DDD):** entidade `Remessa`, value object `CodigoRastreio`, máquina de estados `StatusRemessa` (`CRIADA` → `COLETADA` → `EM_TRANSITO` / `ATRASADA` → `ENTREGUE`), evento `StatusRemessaAlteradoEvent`, porta `EventPublisher`, exceção `TransicaoStatusInvalidaException` e contrato `RemessaRepository`.
- **Aplicação:** casos de uso `CriarRemessaUseCase` e `AtualizarStatusRemessaUseCase` (com publicação de evento ao alterar status) e DTOs validados (`Jakarta Validation`).
- **Mensageria (RabbitMQ):** `RabbitMQConfig` e `RabbitMQEventPublisher` publicando `StatusRemessaAlteradoEvent` em JSON na exchange `logipulse.remessas.exchange` (`TopicExchange`), routing key `remessa.status.alterado` e fila `sla.status-remessa-alterado.queue`.
- **Infraestrutura:** persistência com Spring Data JPA + PostgreSQL (`RemessaEntity`, `RemessaPersistenceMapper`, `RemessaRepositoryImpl`) e tratamento global de erros com RFC 7807 (`ProblemDetail`).
- **Testes:** testes unitários das regras de domínio (`RemessaTest`) e teste de inicialização de contexto Spring Boot (`RemessasServiceApplicationTests`).

#### Endpoints REST (`/api/v1/remessas`)

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/api/v1/remessas` | Cria uma nova remessa |
| `GET` | `/api/v1/remessas` | Lista todas as remessas |
| `GET` | `/api/v1/remessas/{id}` | Busca uma remessa por UUID |
| `PATCH` | `/api/v1/remessas/{id}/status` | Atualiza o status validando as transições de domínio |

### `sla-notificacoes-service`

- **Domínio:** entidade `AlertaSla`, enum `StatusSla` (`NO_PRAZO`, `EM_RISCO`, `VIOLADO`), evento `StatusRemessaAlteradoEvent` e contrato `AlertaSlaRepository`.
- **Aplicação:** caso de uso `ProcessarEventoSlaUseCase` para avaliação de SLA e geração de alertas a partir das mudanças de status.
- **Mensageria (RabbitMQ):** `StatusRemessaConsumer` (`@RabbitListener`) consumindo `sla.status-remessa-alterado.queue` com desserialização JSON (`RabbitMQConfig`).
- **Infraestrutura:** persistência com Spring Data JPA + PostgreSQL dedicado (`logipulse_sla`), Actuator + Prometheus e Swagger UI.

#### Endpoints REST (`/api/v1/alertas-sla`)

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/v1/alertas-sla` | Lista todos os alertas de SLA gerados |

### Microfrontends (`frontend/logipulse-mfe`)

- **`mfe-shell` (Host — porta `4200`):** barra de navegação corporativa LogiPulse e carregamento dinâmico de rotas remotas via `@angular-architects/native-federation` (`/remessas` e `/dashboard-sla`).
- **`mfe-remessas` (Remote 1 — porta `4201`):** listagem, cadastro de remessas e alteração de status via API Gateway (`http://localhost:8080/api/v1/remessas`) com estado reativo via Angular Signals e exibição de erros de domínio (`ProblemDetail`).
- **`mfe-dashboard-sla` (Remote 2 — porta `4202`):** painel operacional com KPIs (`NO PRAZO`, `EM RISCO`, `VIOLADO`) e tabela de alertas de SLA alimentada pelos eventos processados via RabbitMQ (`http://localhost:8080/api/v1/alertas-sla`).

---

## 👤 Autor

**Leonardo Castriola** — [GitHub](https://github.com/leonardo-castriola)
