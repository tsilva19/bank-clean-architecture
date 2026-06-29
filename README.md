# 🏦 Banco Spring — Clean Architecture com Spring Boot

> *"O mesmo sistema bancário do banco-ejb, agora com Spring Boot e Clean Architecture!"*

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-green?style=for-the-badge&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=for-the-badge&logo=postgresql)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-orange?style=for-the-badge&logo=rabbitmq)
![Docker](https://img.shields.io/badge/Docker-🐳-blue?style=for-the-badge&logo=docker)

---

## 📖 O que é esse projeto?

Refatoração do [banco-ejb](../banco-ejb) para **Spring Boot 3** seguindo o modelo de **Clean Architecture**. O mesmo sistema bancário (contas, boletos, filas, agendamentos) — mas com separação clara de responsabilidades em camadas independentes.

### O que você vai aprender aqui:
- ✅ **Clean Architecture** — Domain, Application, Infrastructure, Web
- ✅ **Ports & Adapters** — domínio isolado, sem dependência de framework
- ✅ `@Async` — processamento assíncrono (equivalente ao `@Asynchronous` do EJB)
- ✅ `@Scheduled` — tarefas agendadas (equivalente ao `@Schedule` do EJB)
- ✅ `@RabbitListener` — consumidor de fila (equivalente ao `@MessageDriven` do EJB)
- ✅ **Spring Data JPA** — persistência com PostgreSQL
- ✅ **RabbitMQ** — mensageria (equivalente ao JMS/Artemis do WildFly)

---

## 🏗️ Arquitetura

```
┌─────────────────────────────────────────────────────────────┐
│                        Cliente (Postman)                     │
└──────────────────────────┬──────────────────────────────────┘
                           │ HTTP
                           ▼
┌─────────────────────────────────────────────────────────────┐
│  web/  ContaController  /api/contas  /api/contas/{id}/boletos│
└──────┬─────────────────────────────────────────────────────-┘
       │ chama porta de entrada (interface)
       ▼
┌─────────────────────────────────────────────────────────────┐
│  application/  GerenciarContaUseCaseImpl                     │
│                GerenciarBoletoUseCaseImpl  (@Async)          │
└──────┬──────────────────────────┬───────────────────────────┘
       │ usa porta de saída       │ usa porta de saída
       ▼ (interface)              ▼ (interface)
┌──────────────────┐   ┌─────────────────────┐
│  infrastructure/ │   │   infrastructure/   │
│  persistence/    │   │   messaging/        │
│  ConteAdapter    │   │   BoletoMsgAdapter  │
│  BoletoAdapter   │   │   (RabbitTemplate)  │
└──────┬───────────┘   └──────────┬──────────┘
       │                          │ publica
       ▼                          ▼
┌──────────────────┐   ┌─────────────────────┐
│    PostgreSQL    │   │      RabbitMQ       │
│    (Docker)      │   │  boleto.queue       │
└──────────────────┘   └──────────┬──────────┘
                                  │ consome
                        ┌─────────▼──────────┐
                        │  BoletoMsgConsumer │
                        │  @RabbitListener   │
                        └─────────┬──────────┘
                                  │ chama @Async
                        ┌─────────▼──────────┐
                        │  GerenciarBoleto   │
                        │  UseCaseImpl       │
                        └────────────────────┘

        ▲ a cada 5 min / hora / meia-noite
┌───────┴────────────┐
│   BoletoScheduler  │
│   @Scheduled       │
└────────────────────┘
```

---

## 🗂️ Estrutura de arquivos

```
banco-spring/
├── src/main/java/br/com/banco/
│   │
│   ├── BancoApplication.java              ← @SpringBootApplication + @EnableAsync + @EnableScheduling
│   │
│   ├── domain/                            ← Regras de negócio puras (ZERO dependência de framework)
│   │   ├── model/
│   │   │   ├── Conta.java                 ← Entidade de domínio com métodos creditar/debitar
│   │   │   ├── Boleto.java                ← Entidade de domínio com ciclo de vida
│   │   │   └── enums/
│   │   │       ├── TipoConta.java
│   │   │       └── StatusBoleto.java
│   │   ├── exception/
│   │   │   ├── ContaNaoEncontradaException.java
│   │   │   ├── BoletoNaoEncontradoException.java
│   │   │   └── SaldoInsuficienteException.java
│   │   └── port/
│   │       ├── in/                        ← O que o sistema faz (interfaces de entrada)
│   │       │   ├── GerenciarContaUseCase.java
│   │       │   └── GerenciarBoletoUseCase.java
│   │       └── out/                       ← O que o sistema precisa (interfaces de saída)
│   │           ├── ContaRepositoryPort.java
│   │           ├── BoletoRepositoryPort.java
│   │           └── BoletoMessagePort.java
│   │
│   ├── application/                       ← Orquestração dos use cases
│   │   └── usecase/
│   │       ├── GerenciarContaUseCaseImpl.java    ← @Service @Transactional
│   │       └── GerenciarBoletoUseCaseImpl.java   ← @Service @Async
│   │
│   ├── infrastructure/                    ← Detalhes técnicos (JPA, RabbitMQ, Scheduler)
│   │   ├── persistence/
│   │   │   ├── entity/
│   │   │   │   ├── ContaJpaEntity.java    ← @Entity (separada do domínio!)
│   │   │   │   └── BoletoJpaEntity.java
│   │   │   ├── repository/
│   │   │   │   ├── ContaJpaRepository.java     ← Spring Data JPA
│   │   │   │   └── BoletoJpaRepository.java
│   │   │   ├── mapper/
│   │   │   │   ├── ContaPersistenceMapper.java  ← Entity ↔ Domain
│   │   │   │   └── BoletoPersistenceMapper.java
│   │   │   └── adapter/
│   │   │       ├── ContaPersistenceAdapter.java  ← implementa ContaRepositoryPort
│   │   │       └── BoletoPersistenceAdapter.java ← implementa BoletoRepositoryPort
│   │   ├── messaging/
│   │   │   ├── config/
│   │   │   │   └── RabbitMQConfig.java    ← Exchange, Queue, Binding, Converter
│   │   │   ├── producer/
│   │   │   │   └── BoletoMessageAdapter.java  ← implementa BoletoMessagePort
│   │   │   └── consumer/
│   │   │       └── BoletoMessageConsumer.java ← @RabbitListener
│   │   └── scheduler/
│   │       └── BoletoScheduler.java       ← @Scheduled (vencidos, erros, health check)
│   │
│   └── web/                               ← Adaptadores de entrada REST
│       ├── controller/
│       │   └── ContaController.java       ← @RestController (mesmos endpoints do EJB)
│       ├── dto/
│       │   ├── request/
│       │   │   ├── CriarContaRequest.java      ← record com @Valid
│       │   │   └── EmitirBoletoRequest.java
│       │   └── response/
│       │       ├── ContaResponse.java          ← record (imutável)
│       │       └── BoletoResponse.java
│       ├── mapper/
│       │   ├── ContaWebMapper.java        ← Domain → Response DTO
│       │   └── BoletoWebMapper.java
│       └── exception/
│           └── GlobalExceptionHandler.java ← @RestControllerAdvice
│
└── src/main/resources/
    └── application.yml                    ← PostgreSQL + RabbitMQ + Async config
```

---

## 🚀 Como rodar o projeto

### Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker

### 1️⃣ Sobe o PostgreSQL e o RabbitMQ

```bash
docker compose up -d
docker compose ps
```

### 2️⃣ Roda a aplicação

```bash
mvn spring-boot:run
```

A aplicação sobe na porta **8080**. Aguarde:
```
Started BancoApplication in X.XXX seconds
[Scheduler] HEALTH [2026-...] | Contas: 0 | Pendentes: 0
```

### 3️⃣ Painel do RabbitMQ (opcional)

Acesse: `http://localhost:15672` — usuário `guest` / senha `guest`

---

## 🧪 Testando a API

Os endpoints são idênticos ao projeto EJB.

### Criar uma conta

```bash
curl -X POST http://localhost:8080/api/contas \
  -H "Content-Type: application/json" \
  -d '{
    "titular": "João Silva",
    "numeroConta": "12345-6",
    "agencia": "0001",
    "tipo": "CORRENTE"
  }'
```

**Resposta (201 Created):**
```json
{
  "id": 1,
  "titular": "João Silva",
  "saldo": 0.00,
  "tipo": "CORRENTE",
  "ativa": true
}
```

### Creditar saldo

```bash
curl -X PUT "http://localhost:8080/api/contas/1/creditar?valor=1000"
```

### Emitir boleto

```bash
curl -X POST http://localhost:8080/api/contas/1/boletos \
  -H "Content-Type: application/json" \
  -d '{
    "valor": "150.00",
    "vencimento": "2026-12-31",
    "beneficiario": "Empresa ABC"
  }'
```

### Processar via @Async

```bash
curl -X POST http://localhost:8080/api/contas/1/boletos/1/processar
```

**Resposta imediata (202 Accepted):**
```json
{
  "mensagem": "Boleto enviado para processamento",
  "boletoId": 1,
  "status": "PROCESSANDO"
}
```

> ⚡ O `202 Accepted` retorna **na hora**! O `@Async` processa em background numa thread separada.

### Publicar na fila RabbitMQ

```bash
curl -X POST http://localhost:8080/api/contas/1/boletos/1/publicar
```

**Observe no log as threads trabalhando:**
```
[BoletoController]   REST recebe → publica na fila
[BoletoMsgConsumer]  [Thread: org.springframework.amqp...] Mensagem recebida: 1
[BoletoUseCase]      [Thread: task-2] Iniciando boleto 1
[BoletoUseCase]      [Thread: task-2] Boleto 1 finalizado: PAGO
```

---

## 🔗 Endpoints disponíveis

| Método | URL | Descrição |
|--------|-----|-----------|
| `GET` | `/api/contas` | Lista todas as contas |
| `GET` | `/api/contas/{id}` | Busca conta por ID |
| `POST` | `/api/contas` | Cria nova conta |
| `DELETE` | `/api/contas/{id}` | Desativa conta |
| `PUT` | `/api/contas/{id}/creditar?valor=X` | Credita valor |
| `PUT` | `/api/contas/{id}/debitar?valor=X` | Debita valor |
| `POST` | `/api/contas/{id}/boletos` | Emite boleto |
| `GET` | `/api/contas/{id}/boletos` | Lista boletos da conta |
| `GET` | `/api/contas/{id}/boletos/{bid}` | Busca boleto |
| `POST` | `/api/contas/{id}/boletos/{bid}/processar` | Processa via @Async |
| `POST` | `/api/contas/{id}/boletos/{bid}/publicar` | Publica na fila RabbitMQ |

---

## 🧅 Clean Architecture — As 4 camadas

```
┌────────────────────────────────────────────────┐
│                    web/                         │  ← Camada mais externa
│       Controllers, DTOs, Mappers Web            │    Fala com o mundo externo (HTTP)
├────────────────────────────────────────────────┤
│               infrastructure/                   │
│   JPA Entities, Repositories, RabbitMQ,         │    Detalhes técnicos
│   Scheduler, Adapters                           │    (banco, fila, agendamento)
├────────────────────────────────────────────────┤
│               application/                      │
│         Use Cases (GerenciarConta,              │    Orquestra o domínio
│         GerenciarBoleto)                        │
├────────────────────────────────────────────────┤
│                 domain/                         │  ← Camada mais interna
│      Conta, Boleto, Ports, Exceptions           │    Regras de negócio PURAS
│      (ZERO anotação de framework aqui!)         │    Independente de tudo
└────────────────────────────────────────────────┘
```

**A regra de ouro:** as dependências apontam sempre para dentro.
- `web` conhece `application`, mas `domain` não conhece `web`
- `infrastructure` implementa as interfaces do `domain`, mas `domain` não depende de `infrastructure`

---

## 🔄 EJB vs Spring Boot — Comparativo

| Conceito | EJB (banco-ejb) | Spring Boot (banco-spring) |
|----------|----------------|---------------------------|
| Bean de serviço | `@Stateless` | `@Service` |
| Execução assíncrona | `@Asynchronous` | `@Async` + `@EnableAsync` |
| Agendamento | `@Schedule` | `@Scheduled` + `@EnableScheduling` |
| Consumidor de fila | `@MessageDriven` | `@RabbitListener` |
| Produtor de fila | `@Resource` + `JMSContext` | `RabbitTemplate` |
| Broker de mensagens | JMS / Artemis (WildFly) | RabbitMQ (Docker) |
| Transação | `@TransactionAttribute` | `@Transactional` |
| Persistência | `@PersistenceContext EntityManager` | Spring Data JPA |
| Injeção de dependência | `@Inject` | `@Autowired` / construtor |
| Config de banco | `persistence.xml` | `application.yml` |
| Servidor | WildFly 39 | Tomcat embutido |
| Deploy | `.war` no WildFly | `.jar` autossuficiente |

---

## 🐳 Docker Compose

```bash
docker compose up -d     # Sobe PostgreSQL + RabbitMQ
docker compose down      # Para (mantém dados)
docker compose down -v   # Para e apaga os dados
```

**PostgreSQL:**
```
Host: localhost  |  Porta: 5432
Banco: ejbdb     |  Usuário: ejbuser  |  Senha: ejbpass
```

**RabbitMQ:**
```
AMQP:  localhost:5672   (guest/guest)
Admin: localhost:15672  (guest/guest)
```

---

## 🤓 Por que Clean Architecture aqui?

**Por que separar `ContaJpaEntity` de `Conta` (domínio)?**
Para que o domínio não dependa do JPA. Se amanhã trocar PostgreSQL por MongoDB, só a `infrastructure` muda — o domínio e os use cases ficam intocados.

**Por que usar interfaces (Ports) no domínio?**
Para inverter a dependência. O use case depende da interface `ContaRepositoryPort`, não da implementação JPA. Isso facilita trocar a implementação e escrever testes com mocks simples.

**Por que RabbitMQ em vez de JMS?**
No Spring Boot, o ecossistema Spring AMQP com RabbitMQ é mais natural e comum. O conceito é o mesmo: produtor publica, consumidor consome de forma assíncrona e desacoplada.

**Por que `record` nos DTOs?**
Records são imutáveis, já têm `equals`, `hashCode` e `toString` automáticos, e deixam o código muito mais limpo do que classes com getters/setters para objetos que só carregam dados.

---

## 📝 Licença

MIT — use à vontade para estudar, modificar e compartilhar!

---

<div align="center">

**Feito com ☕ muito café e Clean Architecture**

*Baseado no [banco-ejb](../banco-ejb) — veja os dois projetos para comparar EJB com Spring Boot!*

</div>
