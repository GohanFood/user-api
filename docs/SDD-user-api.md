# Software Design Document — UserAPI

| Metadata | Value |
|----------|-------|
| **Microsserviço** | UserAPI |
| **Domínio** | Buyer Context (Comprador) |
| **Responsabilidade** | CRUD de usuários e autenticação |
| **Versão** | 1.5 |
| **Status** | Draft |
| **Data** | 2026-07-10 |

---

## 1. Visão Geral

A **UserAPI** é o microsserviço responsável pelo gerenciamento de identidades dos compradores no sistema de delivery. Ela gerencia o ciclo de vida completo do usuário: registro, autenticação, atualização de perfil e exclusão de conta.

A UserAPI é a **fonte da verdade** para dados de identidade. Ela **não armazena** endereços ou métodos de pagamento — esses dados pertencem a AddressesAPI e PaymentMethodsAPI respectivamente. O relacionamento entre eles se dá através do `user_id`, conforme detalhado na seção 8.

---

## 2. Stack Tecnológica

| Componente | Escolha | Justificativa |
|-----------|---------|---------------|
| Runtime | Java 17 LTS | Suporte LTS consolidado, records, pattern matching |
| Framework | Spring Boot 3.4+ | Inversão de controle, ecossistema maduro |
| Build | Maven | Padrão da indústria Java, integração com IDEs |
| Autenticação | Spring Security + jjwt (0.12+) + BCrypt | Segurança robusta e padronizada |
| Validação | Jakarta Validation (Bean Validation 3.0) | Validação declarativa com annotations |
| ORM | Spring Data JPA / Hibernate 6 | Maturidade e produtividade |
| Migrations | Flyway | Versionamento de schemas |
| Banco de Dados | PostgreSQL 16 | Consistência, transações, índices |
| Testes | JUnit 5 + Mockito + Testcontainers + JaCoCo | Cobertura mínima de 90% |
| API Docs | SpringDoc OpenAPI 3 (Swagger) | Documentação automática |
| Rate Limiting | Bucket4j | Simples, sem infraestrutura extra |
| Container | Docker + Docker Compose | Portabilidade |

**Decisão:** UserAPI **não utiliza mensageria (Kafka)**. Não há eventos publicados nem consumidos. Também **não faz chamadas REST para outros serviços** — é um microsserviço puramente de autogestão de dados.

---

## 3. Arquitetura — Hexagonal (Ports & Adapters)

A UserAPI adota **Arquitetura Hexagonal (Ports & Adapters)** para manter o domínio isolado de frameworks e infraestrutura.

```
                          ┌────────────────────────────────────┐
                          │           Domínio (domain)         │
                          │    (entidades, value objects,      │
                          │     enums, exceções de negócio)    │
                          │                                    │
                          │  ┌──────────────────────────┐     │
                          │  │  User.java               │     │
                          │  │  UserStatus.java (enum)  │     │
                          │  │  UserRole.java (enum)    │     │
                          │  │  vo/Cpf.java             │     │
                          │  │  vo/Phone.java           │     │
                          │  │  exception/*             │     │
                          │  └──────────────────────────┘     │
                          │                                    │
                          │  ┌──────────────────────────┐     │
                          │  │  Portas (interfaces)     │     │
                          │  │                          │     │
                          │  │  UserRepository   (out)  │◄────│──┐
                          │  └──────────────────────────┘     │  │
                          └────────────────────────────────────┘  │
                                      │                          │
                    ┌─────────────────┼──────────────────────────┼──┘
                    │   Application   │                          │  │
                    │                 ▼                          │  │
                    │  ┌─────────────────────────────┐           │  │
                    │  │  Casos de Uso (use case)    │           │  │
                    │  │                             │           │  │
                    │  │  CreateUserService          │           │  │
                    │  │  GetUserService             │           │  │
                    │  │  AuthService                │           │  │
                    │  │  ...                        │           │  │
                    │  │                             │           │  │
                    │  │  DTOs: request/ response/   │           │  │
                    │  └─────────────────────────────┘           │  │
                    │                                            │  │
                    ├────────────────────────────────────────────┤  │
                    │   Adapters                                 │  │
                    │                                            │  │
                    │  ┌─────────────────────────────┐           │  │
                    │  │  adapter/in/                 │           │  │
                    │  │    web/                      │           │  │
                    │  │      UserController          │           │  │
                    │  │      AuthController          │           │  │
                    │  │    job/                      │           │  │
                    │  │      IdempotencyCleanupJob   │           │  │
                    │  └─────────────────────────────┘           │  │
                    │                                            │  │
                    │  ┌─────────────────────────────┐           │  │
                    │  │  adapter/out/               │           │  │
                    │  │    persistence/              │           │  │
                    │  │      entity/UserEntity      │           │  │
                    │  │      entity/IdempKeyEntity  │           │  │
                    │  │      jpa/UserJpaRepository  │           │  │
                    │  │      mapper/UserEntityMapper├───────────┼──┘
                    │  │      UserRepositoryJpa   ───┼───────────┼──┘
                    │  └─────────────────────────────┘           │
                    │                                            │
                    ├────────────────────────────────────────────┤
                    │  Config                          │
                    │  SecurityConfig, JwtConfig,      │
                    │  BeanConfig, TokenServiceConfig, │
                    │  RateLimitConditions,            │
                    │  OpenApiConfig                   │
                    ├────────────────────────────────────────────┤
                    │  Advice                          │
                    │  GlobalExceptionHandler          │
                    └────────────────────────────────────────────┘
```

### Princípios da Arquitetura Hexagonal neste projeto:

1. **Domínio puro (sem anotações Spring):** As entidades de domínio, value objects e enums não importam nada do Spring. São Java puro.

2. **Application (casos de uso):** Orquestra o domínio, contém as implementações dos casos de uso e os DTOs de entrada/saída. Depende apenas do domínio.

3. **Inversão de Dependência:** O domínio define apenas a porta de saída `UserRepository`. O `TokenService` (geração/validação de JWT) é um serviço de infraestrutura implementado em `adapter/out/security/JwtTokenService.java` e referenciado via `TokenServiceConfig.java` no pacote `config/`. Os adaptadores implementam as interfaces. O Spring só aparece nos adaptadores, config e advice.

4. **Adaptadores substituíveis:** Trocando o adaptador (ex: JPA → MongoDB), o domínio não é afetado.

---

## 4. Schema do Banco de Dados (DBML)

```dbml
Table users {
  id                serial        [pk, note: "auto-increment"]
  name              varchar(100)  [not null]
  email             varchar(255)  [not null, unique]
  cpf               varchar(20)   [not null, unique]
  password_hash     varchar(255)  [not null, note: "bcrypt hash"]
  phone             varchar(20)   [null]
  status            varchar(20)   [not null, default: 'active', note: "active | deleted"]
  last_login_at     timestamptz   [null]
  role              varchar(20)   [not null, default: 'customer', note: "customer | admin"]
  created_at        timestamptz   [not null, default: `now()`]
  updated_at        timestamptz   [null]
  deleted_at        timestamptz   [null]

  Indexes {
    (email) [unique, name: "idx_users_email"]
    (cpf) [unique, name: "idx_users_cpf"]
    (status) [name: "idx_users_status"]
  }
}

Table idempotency_keys {
  id                serial        [pk]
  key               varchar(255)  [not null, unique]
  response_code     integer       [not null]
  response_body     jsonb         [not null]
  created_at        timestamptz   [not null, default: `now()`]

  Indexes {
    (key) [unique, name: "idx_idempotency_key"]
  }

  note: "TTL de 1 hora — cleanup via @Scheduled a cada 5 minutos"
}
```

> **Nota sobre CPF:** O CPF é armazenado no banco **com formatação** (ex: `123.456.789-00`), garantindo consistência com o retorno da API. A `UNIQUE CONSTRAINT` na coluna `cpf` opera sobre o valor formatado. A validação de CPF (dígitos verificadores) ocorre no domínio antes da persistência.

> **Nota sobre telefone:** O telefone é armazenado e retornado **sempre com DDI** no formato `+5511999999999`. O input da API aceita apenas dígitos (ex: `11999999999`) e a formatação com `+55` ocorre no adaptador de entrada (controller ou service). O value object `Phone.java` valida o formato completo com DDI.

> **Nota sobre idempotency_keys:** O cleanup é feito via método `@Scheduled(fixedRate = 300000)` no próprio adaptador (`IdempotencyCleanupJob.java`), sem dependência de jobs externos.

### Mapeamento para JPA Entity:

```java
// Adaptador Outbound — dependência de infraestrutura, NÃO do domínio
@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, unique = true, length = 20)
    private String cpf;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(nullable = false, length = 20)
    private String role;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
```

---

## 5. Endpoints (Entradas Síncronas)

| Método | Rota | Auth | Descrição | Idempotente |
|--------|------|------|-----------|-------------|
| POST | `/api/v1/users` | ❌ | Registrar novo usuário | ✅ Key |
| POST | `/api/v1/auth/login` | ❌ | Autenticar e obter JWT | ❌ |
| POST | `/api/v1/auth/logout` | ✅ JWT | Logout (cliente descarta token) | ❌ |
| GET | `/api/v1/users/me` | ✅ JWT | Obter dados do próprio perfil | ✅ GET |
| PATCH | `/api/v1/users/me` | ✅ JWT | Atualizar dados do perfil | ❌ |
| PATCH | `/api/v1/users/me/password` | ✅ JWT | Alterar senha | ❌ |
| DELETE | `/api/v1/users/me` | ✅ JWT | Excluir conta (soft delete) | ✅ Key |
| GET | `/api/v1/users/:id` | ✅ JWT+Admin | Buscar usuário por ID (admin) | ✅ GET |

**Importante:** A UserAPI **não expõe endpoints** para acessar endereços ou métodos de pagamento. Cada microsserviço é responsável pelos seus próprios dados. O frontend chama cada API diretamente usando o `user_id` extraído do JWT.

> Contratos completos no arquivo [`api-contract.md`](./api-contract.md)

---

## 6. Eventos — UserAPI não utiliza mensageria

**Decisão:** UserAPI **não publica nem consome eventos**. Motivos:

| Fator | Análise |
|-------|---------|
| **Volume de eventos** | Criação/exclusão de usuários tem baixíssimo volume |
| **Tolerância a atraso** | Outros serviços podem consultar status do usuário via REST quando necessário |
| **Complexidade** | Adicionar Kafka só para operações de usuário é overengineering |
| **Acoplamento** | Zero eventos = zero acoplamento com outros serviços |

---

## 7. Consumers / Producers

Nenhum. UserAPI não produz nem consome eventos de mensageria.

---

## 8. Relacionamento com AddressesAPI e PaymentMethodsAPI

Em uma arquitetura de microsserviços, **cada serviço é dono do seu banco de dados**. A UserAPI gerencia apenas usuários. AddressesAPI e PaymentMethodsAPI são donas dos endereços e métodos de pagamento, respectivamente.

### Estratégia de Relacionamento

```
┌─────────────────────┐    ┌────────────────────────┐    ┌────────────────────────────┐
│   UserAPI (DB)      │    │  AddressesAPI (DB)     │    │  PaymentMethodsAPI (DB)   │
│                     │    │                        │    │                            │
│  users              │    │  addresses             │    │  payment_methods          │
│  ──────────         │    │  ────────────          │    │  ────────────────         │
│  id (PK) auto   ◄───┼────┤  id (PK) auto          │    │  id (PK) auto             │
│  name               │    │  user_id (INDEX)  ◄────┼────┤  user_id (INDEX)     ◄────┤
│  email              │    │  street                │    │  type                     │
│  cpf                │    │  number                │    │  last_four                │
│  password_hash      │    │  city                  │    │  holder_name              │
│  ...                │    │  ...                   │    │  ...                      │
└─────────────────────┘    └────────────────────────┘    └────────────────────────────┘

     FK FÍSICA                  FK LÓGICA (somente índice)      FK LÓGICA (somente índice)
     CONSTRAINT real             sem CONSTRAINT de FK             sem CONSTRAINT de FK
```

### Regras do Relacionamento:

1. **UserAPI não conhece** AddressesAPI ou PaymentMethodsAPI — não há chamadas entre eles
2. **AddressesAPI e PaymentMethodsAPI** armazenam `user_id` como coluna indexada (sem FK real para não acoplar bancos)
3. **Consistência**: Quando AddressesAPI ou PaymentMethodsAPI recebem um `user_id`, eles podem opcionalmente validar se o usuário existe chamando `GET /api/v1/users/:id` na UserAPI (REST síncrono)
4. **Soft delete**: Quando um usuário é deletado (soft), endereços e pagamentos ficam órfãos — isso é aceitável e intencional para preservar histórico de pedidos

### Fluxo do Frontend:

```
Frontend:
1. POST /auth/login ──► UserAPI ──► retorna JWT (contém user_id, ex: id=42)
2. GET  /addresses?userId=42        ──► AddressesAPI
3. GET  /payment-methods?userId=42  ──► PaymentMethodsAPI
4. GET  /users/me                   ──► UserAPI (apenas dados pessoais)
```

O `user_id` é extraído do JWT pelo frontend e passado como parâmetro para cada microsserviço.

---

## 9. Decisões de Arquitetura (ADRs)

### ADR-001: Soft Delete com dois estados (active | deleted)
- **Contexto:** Exclusão de contas de usuário
- **Decisão:** Usar `status = 'deleted'` + `deleted_at` em vez de remover o registro. Apenas dois estados: `active` e `deleted`.
- **Motivo:** Auditoria, histórico de pedidos, evitar inconsistências com outros serviços
- **Consequência:** Queries precisam sempre filtrar por `status = 'active'`

### ADR-002: BCrypt com força 12
- **Contexto:** Hash de senhas
- **Decisão:** Usar BCryptPasswordEncoder com força 12
- **Motivo:** Equilíbrio entre segurança e performance (≈250ms no servidor)
- **Consequência:** Login é ligeiramente mais lento, mas senhas mais seguras

### ADR-003: Sem mensageria (Kafka)
- **Contexto:** Notificar outros serviços sobre mudanças no usuário
- **Decisão:** Não utilizar Kafka ou qualquer mensageria. UserAPI é 100% síncrona.
- **Motivo:** Baixo volume de operações; evitar complexidade e acoplamento desnecessários
- **Consequência:** Outros serviços consultam UserAPI via REST quando precisam validar status do usuário

### ADR-004: Idempotência em Criação de Usuário
- **Contexto:** Evitar duplicidade em caso de retry ou timeout
- **Decisão:** Exigir header `Idempotency-Key` em POST /users
- **Motivo:** Garantir que mesmo com retries, o usuário seja criado uma única vez
- **Consequência:** Tabela `idempotency_keys` com TTL de 1 hora

### ADR-005: Senha nunca serializada
- **Contexto:** Proteção de dados sensíveis
- **Decisão:** O campo `password_hash` nunca é retornado em nenhuma resposta da API
- **Motivo:** Princípio de menor exposição de dados sensíveis
- **Consequência:** Login retorna apenas token + dados básicos

### ADR-006: ID auto-increment em vez de UUID
- **Contexto:** Identificador primário dos usuários
- **Decisão:** Usar `serial` (auto-increment) em vez de UUID
- **Motivo:** Performance em índices (4/8 bytes vs 16 bytes), melhor localidade em B-trees
- **Consequência:** IDs sequenciais expostos na API — aceitável para este domínio

### ADR-007: Código sem comentários
- **Contexto:** Documentação inline vs código autoexplicativo
- **Decisão:** O código fonte **não deve conter comentários** (exceto Javadoc público em interfaces de portas e DTOs). Nomes de classes, métodos e variáveis devem ser autoexplicativos.
- **Motivo:** Comentários envelhecem e se tornam inconsistentes com o código. Código limpo e expressivo é a documentação verdadeira.
- **Consequência:** Toda a documentação relevante reside no SDD, no `api-contract.md` e nos Gherkin specs. O `GlobalExceptionHandler` e outras classes de infraestrutura não têm comentários inline.

### ADR-008: Arquitetura Hexagonal (Ports & Adapters)
- **Contexto:** Organização do código da UserAPI
- **Decisão:** Adotar Ports & Adapters com domínio puro (sem dependências de framework)
- **Motivo:** Isolar regras de negócio de frameworks; facilitar testes unitários sem Spring
- **Consequência:** Mais arquivos e interfaces, maior testabilidade e baixo acoplamento

### ADR-009: Responsabilidade Única — Sem agregação
- **Contexto:** Necessidade de obter endereços e métodos de pagamento do comprador
- **Decisão:** UserAPI **não agrega** dados de outros microsserviços. Cada serviço é dono dos seus dados.
- **Motivo:** Violação do princípio de responsabilidade única; acoplamento desnecessário
- **Consequência:** Frontend chama cada API diretamente. AddressesAPI e PaymentMethodsAPI armazenam `user_id` como índice local.

### ADR-010: Validação em Duas Camadas (Domínio + Banco)
- **Contexto:** Garantir unicidade de e-mail e CPF
- **Decisão:** A validação de unicidade ocorre em duas camadas: (1) no **domínio**, consultando o repositório antes de criar/atualizar, lançando `EmailAlreadyExistsException` ou `CpfAlreadyExistsException`; (2) no **banco**, via `UNIQUE CONSTRAINT` nas colunas `email` e `cpf` como garantia final.
- **Motivo:** A camada de domínio oferece mensagens de erro claras e evita chamadas desnecessárias ao banco. A constraint no banco é a segurança contra race conditions.
- **Consequência:** O adaptador `UserRepositoryJpa` captura `DataIntegrityViolationException` e traduz para as exceções de domínio.

### ADR-011: Promoção para Admin via Banco Direto
- **Contexto:** Necessidade de elevar um usuário a administrador
- **Decisão:** Não existe endpoint para promover usuário a admin. A alteração da role é feita diretamente no banco de dados (via query SQL ou seed).
- **Motivo:** Apenas operadores do sistema com acesso ao banco podem promover. Evita risco de escalada de privilégio via API.
- **Consequência:** O primeiro admin deve ser criado via seed no Flyway.

### ADR-012: Logout Stateless (sem blacklist)
- **Contexto:** Necessidade de logout do usuário
- **Decisão:** `POST /api/v1/auth/logout` retorna 200 e o cliente descarta o token. Não há blacklist nem revogação. O JWT continua válido até expirar.
- **Motivo:** JWT é stateless por design. Blacklist exigiria Redis ou banco, adicionando complexidade para benefício marginal.
- **Consequência:** Token JWT permanece válido até expiração (24h). Cliente é responsável por descartá-lo.

### ADR-013: Telefone com DDI (+55)
- **Contexto:** Formato de telefone armazenado e retornado pela API
- **Decisão:** O telefone é armazenado e retornado **sempre com DDI** no formato `+5511999999999`. O input da API aceita apenas dígitos (ex: `11999999999`) e o sistema adiciona o prefixo `+55`.
- **Motivo:** Padronização internacional; preparação para expansão futura.
- **Consequência:** Campo `phone` no banco armazena o valor completo com DDI. A validação de telefone (10 ou 11 dígitos) ocorre no value object `Phone.java`.

### ADR-014: Códigos de Erro Consistentes (400 vs 422)
- **Contexto:** Definição de quando retornar 400 vs 422
- **Decisão:** 
  - **400 (BAD_REQUEST):** Erros estruturais — campos obrigatórios ausentes, tipos inválidos, JSON mal formatado, falha no Jakarta Validation (`@NotBlank`, `@Email`, `@Size`).
  - **422 (UNPROCESSABLE_ENTITY):** Erros semânticos de negócio — CPF inválido (dígitos verificadores), senha fraca (não atende política de senha).
- **Motivo:** Separação clara entre validação de contrato (400) e validação de regra de negócio (422).
- **Consequência:** Jakarta Validation gera 400 via `MethodArgumentNotValidException`. `Cpf.java` e `PasswordValidator.java` geram 422 via `InvalidCpfException` e `WeakPasswordException` respectivamente.

---

## 10. Segurança

### Autenticação e Autorização
- **Senhas:** BCryptPasswordEncoder (Spring Security), força 12
- **Password Policy:** Mínimo 8 caracteres, pelo menos 1 letra maiúscula, 1 número e 1 caractere especial. Validado por `PasswordValidator` no domínio, que lança `WeakPasswordException`.
- **PasswordValidator:** Classe do domínio com método `void validate(String password)` que verifica a política. É chamada pelo `AuthService` (no cadastro) e pelo `UpdateUserService` (na alteração de senha).
- **JWT:** jjwt 0.12+, algoritmo HS256, expiração 24h, secret em `application.yml`
- **Claims do JWT:**
  ```json
  {
    "id": 1,
    "role": "customer",
    "iat": 1688928000,
    "exp": 1689014400
  }
  ```
  - `id`: ID do usuário (auto-increment)
  - `role`: `customer` ou `admin`
  - `iat`: issued at (timestamp)
  - `exp`: expiration (timestamp, 24h)
- **CORS:** `WebMvcConfigurer` permitindo origens conhecidas do frontend
- **CSRF:** Desabilitado (API REST com JWT, sem sessão)

### Rate Limiting (Bucket4j)

**O que é Bucket4j?** Biblioteca Java que implementa o algoritmo **Token Bucket** para limitar taxa de requisições. Cada "balde" tem capacidade máxima de tokens e uma taxa de reabastecimento.

**Por que Bucket4j e não Spring Cloud Gateway + Redis?**

| Cenário | Bucket4j | Spring Cloud Gateway + Redis |
|---------|----------|------------------------------|
| **Infraestrutura** | Zero — roda na JVM | Requer Gateway + Redis |
| **Single instance** | ✅ Perfeito | ❌ Overkill |
| **Múltiplas instâncias** | ❌ Cada instância conta separado | ✅ Compartilhado via Redis |
| **Complexidade** | Baixa | Alta |
| **Indicado para** | Serviços individuais | Malha completa de microsserviços |

**Recomendação:** Bucket4j agora. Se o sistema crescer, migra-se para Spring Cloud Gateway + Redis.

**Configuração:**

```yaml
bucket4j:
  filters:
    - cache-name: rate-limit-buckets
      filter-method: servlet
      rate-limits:
        - execute-condition: "@authController.isLoginEndpoint()"
          expression: "getRemoteAddr()"
          bandwidths:
            - capacity: 10
              time: 1
              unit: minutes
              refill-speed: greedy
        - execute-condition: "@rateLimitConditions.isCreateUserEndpoint()"
          expression: "getRemoteAddr()"
          bandwidths:
            - capacity: 5
              time: 1
              unit: minutes
              refill-speed: greedy
        - execute-condition: "@rateLimitConditions.isChangePasswordEndpoint()"
          expression: "getRemoteAddr()"
          bandwidths:
            - capacity: 5
              time: 1
              unit: minutes
              refill-speed: greedy
        - execute-condition: "@rateLimitConditions.isDeleteUserEndpoint()"
          expression: "getRemoteAddr()"
          bandwidths:
            - capacity: 3
              time: 1
              unit: minutes
              refill-speed: greedy
        - execute-condition: "@rateLimitConditions.isAdminSearchEndpoint()"
          expression: "getRemoteAddr()"
          bandwidths:
            - capacity: 50
              time: 1
              unit: minutes
              refill-speed: greedy
        - execute-condition: "@rateLimitConditions.isDefaultEndpoint()"
          expression: "getRemoteAddr()"
          bandwidths:
            - capacity: 100
              time: 1
              unit: minutes
              refill-speed: greedy
```

**Resumo dos limites por endpoint:**

| Endpoint | Limite | Estratégia | Notas |
|----------|--------|------------|-------|
| POST `/api/v1/auth/login` | 10 req/min | IP + email | Previne brute force |
| POST `/api/v1/users` | 5 req/min | IP | Previne criação em massa |
| PATCH `/api/v1/users/me/password` | 5 req/min | IP | Previne brute force de senha |
| DELETE `/api/v1/users/me` | 3 req/min | IP | Previne deleção acidental |
| GET `/api/v1/users/:id` (admin) | 50 req/min | IP | Admin |
| Demais endpoints | 100 req/min | IP | Padrão |

**Headers informados:** `X-RateLimit-Limit`, `X-RateLimit-Remaining`, `X-RateLimit-Reset`

### Campos sensíveis
- `@JsonIgnore` em `passwordHash` — NUNCA serializado
- Histórico de senhas não é armazenado

### Headers de segurança
- `SecurityFilterChain` configurado com:
  - `X-Content-Type-Options: nosniff`
  - `X-Frame-Options: DENY`
  - `Content-Security-Policy` restritivo

---

## 11. Dependências com Outros Microsserviços

| Microsserviço | Tipo | Descrição |
|---------------|------|-----------|
| **AddressesAPI** | Indireta (user_id) | AddressesAPI armazena `user_id` como índice. Consulta UserAPI via REST se precisar validar existência. |
| **PaymentMethodsAPI** | Indireta (user_id) | PaymentMethodsAPI armazena `user_id` como índice. Consulta UserAPI via REST se precisar validar existência. |
| **CartAPI** | REST (inbound) | CartAPI consulta UserAPI para validar se usuário existe e está ativo. |
| **CheckoutAPI** | REST (inbound) | CheckoutAPI consulta UserAPI para validar status do usuário no checkout. |

**Nota:** UserAPI **não depende** de nenhum outro microsserviço para funcionar. Todas as dependências são inbound (outros serviços chamam a UserAPI).

---

## 12. Cobertura de Testes (≥ 90%)

### Meta: 90% de cobertura mínima (linhas + branches)

### Estratégia de Testes

| Camada | Tipo de Teste | Ferramenta | O que testar |
|--------|---------------|------------|--------------|
| **Domínio (domain)** | Unitário | JUnit 5 | Value objects, validações (Cpf, Password), regras de negócio puras |
| **Application (service)** | Unitário | JUnit 5 + Mockito | Casos de uso, orquestração, exceções de aplicação |
| **Adapters in (controllers)** | Unitário | JUnit 5 + MockMvc | Serialização JSON, validação Jakarta, códigos HTTP |
| **Adapters out (persistence)** | Integração | Testcontainers | Queries SQL, migrações Flyway, constraints únicas, mapeamento |
| **End-to-End** | Integração | Testcontainers | Fluxo completo: controller → service → repository |

### Pipeline de Qualidade (JaCoCo)

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.12</version>
    <executions>
        <execution>
            <goals><goal>check</goal></goals>
            <configuration>
                <rules>
                    <rule>
                        <element>BUNDLE</element>
                        <limits>
                            <limit>
                                <counter>LINE</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.90</minimum>
                            </limit>
                            <limit>
                                <counter>BRANCH</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.85</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

### Regras para garantir 90%

1. Toda classe do domínio deve ter teste unitário correspondente
2. Todo controller endpoint deve ter teste de contrato (happy path + erros)
3. Todo repositório deve ter teste de integração com Testcontainers
4. Toda branch condicional (if/else) deve ser coberta
5. Build bloqueia se cobertura < 90%

---

## 13. Estrutura de Diretórios Proposta

```
user-api/
├── specs/
│   └── users.feature                                ← Gherkin specs
├── docs/
│   ├── SDD-user-api.md                              ← Este documento
│   └── api-contract.md                              ← Contrato de API
├── src/
│   ├── main/
│   │   ├── java/com/delivery/user/
│   │   │   ├── UserApplication.java                 ← @SpringBootApplication
│   │   │   │
│   │   │   ├── domain/                              ← ❗ NÚCLEO PURO (sem Spring)
│   │   │   │   └── user/
│   │   │   │       ├── User.java                    ← Entidade de domínio
│   │   │   │       │   Campos: id, name, email, cpf (Cpf), phone (Phone),
│   │   │   │       │   passwordHash, status (UserStatus), role (UserRole),
│   │   │   │       │   lastLoginAt, createdAt, updatedAt, deletedAt
│   │   │   │       │   Valida no construtor: name (3-100 chars, not blank),
│   │   │   │       │   email (not blank), passwordHash (not blank)
│   │   │   │       ├── UserStatus.java              ← Enum: ACTIVE, DELETED
│   │   │   │       ├── UserRole.java                ← Enum: CUSTOMER, ADMIN
│   │   │   │       ├── vo/
│   │   │   │       │   ├── Cpf.java                 ← Value object: valida dígitos, armazena formatado
│   │   │   │       │   └── Phone.java               ← Value object: valida 10-11 dígitos com DDI
│   │   │   │       ├── validation/
│   │   │   │       │   └── PasswordValidator.java   ← Valida política de senha (8+ chars, maiúscula, número, especial)
│   │   │   │       └── exception/
│   │   │   │           ├── InvalidCpfException.java
│   │   │   │           ├── WeakPasswordException.java
│   │   │   │           └── UserNotFoundException.java
│   │   │   │
│   │   │   ├── port/                                ← Portas de saída (interfaces)
│   │   │   │   └── UserRepository.java              ← Output port (interface do domínio)
│   │   │   │
│   │   │   ├── application/                         ← Casos de uso + DTOs
│   │   │   │   ├── usecase/
│   │   │   │   │   ├── CreateUserUseCase.java       ← Input port (interface)
│   │   │   │   │   ├── GetUserUseCase.java
│   │   │   │   │   ├── UpdateUserUseCase.java
│   │   │   │   │   ├── DeleteUserUseCase.java
│   │   │   │   │   └── AuthenticateUserUseCase.java
│   │   │   │   ├── service/
│   │   │   │   │   ├── CreateUserService.java       ← Implementação
│   │   │   │   │   ├── GetUserService.java
│   │   │   │   │   ├── UpdateUserService.java
│   │   │   │   │   ├── DeleteUserService.java
│   │   │   │   │   └── AuthService.java
│   │   │   │   ├── dto/
│   │   │   │   │   ├── request/
│   │   │   │   │   │   ├── CreateUserRequest.java   ← Jakarta: @NotBlank, @Email, @Size(min=3), @Pattern(CPF)
│   │   │   │   │   │   ├── LoginRequest.java        ← Jakarta: @NotBlank @Email
│   │   │   │   │   │   ├── UpdateUserRequest.java   ← Jakarta: validações opcionais
│   │   │   │   │   │   └── ChangePasswordRequest.java ← Jakarta: @NotBlank ambos os campos
│   │   │   │   │   └── response/
│   │   │   │   │       ├── UserResponse.java
│   │   │   │   │       ├── AuthResponse.java
│   │   │   │   │       └── ErrorResponse.java
│   │   │   │   └── exception/
│   │   │   │       ├── EmailAlreadyExistsException.java
│   │   │   │       ├── CpfAlreadyExistsException.java
│   │   │   │       └── InvalidCredentialsException.java
│   │   │   │
│   │   │   ├── adapter/
│   │   │   │   ├── in/                              ← Adaptadores de entrada
│   │   │   │   │   ├── web/
│   │   │   │   │   │   ├── UserController.java
│   │   │   │   │   │   └── AuthController.java
│   │   │   │   │   └── job/
│   │   │   │   │       └── IdempotencyCleanupJob.java  ← @Scheduled
│   │   │   │   └── out/                             ← Adaptadores de saída
│   │   │   │       ├── persistence/
│   │   │   │       │   ├── entity/
│   │   │   │       │   │   ├── UserEntity.java         ← JPA @Entity
│   │   │   │       │   │   └── IdempotencyKeyEntity.java
│   │   │   │       │   ├── jpa/
│   │   │   │       │   │   ├── UserJpaRepository.java  ← Spring Data
│   │   │   │       │   │   └── IdempotencyKeyJpaRepository.java
│   │   │   │       │   ├── mapper/
│   │   │   │       │   │   └── UserEntityMapper.java   ← Domain ←→ Entity
│   │   │   │       │   └── UserRepositoryJpa.java      ← Adaptador → implementa UserRepository
│   │   │   │       └── security/
│   │   │   │           └── JwtTokenService.java        ← Implementação do JWT (jjwt)
│   │   │   │
│   │   │   ├── config/                              ← Configurações globais
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── JwtConfig.java
│   │   │   │   ├── BeanConfig.java
│   │   │   │   ├── TokenServiceConfig.java              ← Bean JwtTokenService
│   │   │   │   ├── RateLimitConditions.java             ← Bean com métodos para Bucket4j
│   │   │   │   └── OpenApiConfig.java
│   │   │   │
│   │   │   └── advice/                              ← Cross-cutting
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       └── ErrorResponse.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── db/migration/
│   │           ├── V1__create_users_table.sql
│   │           └── V2__create_idempotency_keys_table.sql
│   └── test/
│       └── java/com/delivery/user/
│           ├── domain/
│           │   └── user/
│           │       ├── UserTest.java
│           │       ├── vo/
│           │       │   ├── CpfTest.java
│           │       │   └── PhoneTest.java
│           │       └── validation/
│           │           └── PasswordValidatorTest.java
│           ├── application/
│           │   └── service/
│           │       ├── CreateUserServiceTest.java
│           │       ├── GetUserServiceTest.java
│           │       ├── UpdateUserServiceTest.java
│           │       ├── DeleteUserServiceTest.java
│           │       └── AuthServiceTest.java
│           ├── adapter/
│           │   ├── in/
│           │   │   └── web/
│           │   │       ├── UserControllerTest.java
│           │   │       ├── AuthControllerTest.java
│           │   │       └── IdempotencyCleanupJobTest.java
│           │   └── out/
│           │       ├── persistence/
│           │       │   ├── UserRepositoryJpaTest.java
│           │       │   └── UserEntityMapperTest.java
│           │       └── security/
│           │           └── JwtTokenServiceTest.java
│           └── integration/
│               └── UserApiIntegrationTest.java
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── .env.example
└── README.md
```

---

## 14. Quality Gates (Verificação)

| Gate | Critério | Status |
|------|----------|--------|
| Gherkin Coverage | Todo P1 scenario tem happy + sad path | ✅ |
| DBML Mapping | Tabela `users` com todos os campos (id auto-increment, cpf, unique indexes) | ✅ |
| API Coverage | Todo endpoint documentado com request/response | ✅ |
| Error Handling | Todo endpoint tem ao menos 1 erro documentado | ✅ |
| Auth | Todos os endpoints classificados (public/private/admin) | ✅ |
| Responsabilidade Única | UserAPI não agrega dados de outros serviços | ✅ |
| Sem Mensageria | Zero eventos publicados ou consumidos | ✅ |
| Test Coverage | Meta de 90% com JaCoCo configurado | ✅ |
| Hexagonal | Domínio puro (+ application separado) sem dependência de Spring | ✅ |
| Estrutura de Diretórios | Adapter in/out, config, advice separados por responsabilidade | ✅ |

---

## 15. Próximos Passos

1. ✅ Especificações Gherkin — `specs/users.feature`
2. ✅ Contrato de API — `docs/api-contract.md`
3. ✅ SDD — `docs/SDD-user-api.md` (v1.4)
4. ⬜ Setup do projeto Maven (pom.xml, dependências)
5. ⬜ Implementação do domínio puro (entidades, value objects, exceções)
6. ⬜ Implementação dos casos de uso (application layer)
7. ⬜ Implementação dos adaptadores (in/web, out/persistence)
8. ⬜ Testes unitários com cobertura ≥ 90%
9. ⬜ Testes de integração com Testcontainers
10. ⬜ CI/CD pipeline (GitHub Actions + JaCoCo)
11. ⬜ Dockerfile + docker-compose.yml

---

*Documento gerado com Don Cheli SDD Framework — Versão 1.5*
