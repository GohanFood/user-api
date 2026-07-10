# API Contract — UserAPI v1

| Field | Value |
|-------|-------|
| **Stack** | Java 17 + Spring Boot 3 + Hexagonal Architecture |
| **Protocol** | REST over HTTP |
| **Base URL** | `http://user-api.delivery.internal/api/v1` |
| **Version** | v1 (via URL path) |
| **Format** | JSON (application/json) |

---

## Endpoints

### POST /api/v1/users
**Purpose:** Criar nova conta de usuário (registro)
**Auth required:** No
**Rate Limit:** 5 req/min por IP
**Idempotency:** Required — header `Idempotency-Key` (UUID), TTL 1 hour

**Request:**
```json
{
  "name": "string — 3 a 100 caracteres",
  "email": "string — formato e-mail válido",
  "cpf": "string — formato XXX.XXX.XXX-XX",
  "password": "string — 8+ chars, 1 maiúscula, 1 número, 1 especial",
  "phone": "string — opcional, apenas dígitos (ex: 11999999999). O sistema adiciona prefixo +55 automaticamente."
}
```

**Response 201:**
```json
{
  "id": 1,
  "name": "Maria Silva",
  "email": "maria@email.com",
  "cpf": "123.456.789-00",
  "phone": "+5511999999999",
  "created_at": "2026-07-09T17:00:00Z",
  "updated_at": null
}
```

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 400 | INVALID_INPUT | Campos obrigatórios ausentes ou formato inválido (inclui e-mail mal formatado) |
| 409 | EMAIL_ALREADY_EXISTS | Já existe usuário com este e-mail |
| 409 | CPF_ALREADY_EXISTS | Já existe usuário com este CPF |
| 422 | WEAK_PASSWORD | Senha não atende requisitos mínimos |
| 422 | INVALID_CPF | CPF inválido (falha no dígito verificador) |

---

### POST /api/v1/auth/login
**Purpose:** Autenticar usuário e obter token JWT
**Auth required:** No
**Rate Limit:** 10 req/min por IP + email
**Idempotency:** Not required

**Request:**
```json
{
  "email": "string",
  "password": "string"
}
```

**Response 200:**
```json
{
  "token": "jwt_string",
  "expires_in": 86400,
  "last_login_at": "2026-07-10T12:00:00Z",
  "user": {
    "id": 1,
    "name": "Maria Silva",
    "email": "maria@email.com"
  }
}
```

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 401 | INVALID_CREDENTIALS | E-mail ou senha incorretos |
| 401 | USER_DELETED | Conta deletada |
| 429 | TOO_MANY_ATTEMPTS | Muitas tentativas de login (rate limit) |

---

### POST /api/v1/auth/logout
**Purpose:** Realizar logout (cliente descarta o token)
**Auth required:** Yes — Bearer JWT
**Rate Limit:** 30 req/min por usuário
**Idempotency:** Not required

**Response 200:**
```json
{
  "message": "Logout successful"
}
```

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 401 | UNAUTHORIZED | Token ausente ou inválido |

---

### GET /api/v1/users/me
**Purpose:** Obter dados do próprio perfil (apenas dados pessoais do usuário)
**Auth required:** Yes — Bearer JWT
**Rate Limit:** 100 req/min por usuário

**Response 200:**
```json
{
  "id": 1,
  "name": "Maria Silva",
  "email": "maria@email.com",
  "cpf": "123.456.789-00",
  "phone": "+5511999999999",
  "created_at": "2026-07-09T17:00:00Z",
  "updated_at": null
}
```

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 401 | UNAUTHORIZED | Token ausente, inválido ou expirado |
| 404 | USER_NOT_FOUND | Usuário não encontrado (deleted) |

---

### PATCH /api/v1/users/me
**Purpose:** Atualizar dados do perfil
**Auth required:** Yes — Bearer JWT
**Rate Limit:** 30 req/min por usuário
**Idempotency:** Not required

**Request:**
```json
{
  "name": "string — opcional, 3 a 100 caracteres",
  "phone": "string — opcional, apenas dígitos (com +55 automático)",
  "email": "string — opcional, formato e-mail válido"
}
```

> **Nota:** CPF não é atualizável por este endpoint. Se incluído no request, será ignorado.

**Response 200:**
```json
{
  "id": 1,
  "name": "Maria Souza",
  "email": "maria@email.com",
  "cpf": "123.456.789-00",
  "phone": "+5511988888888",
  "created_at": "2026-07-09T17:00:00Z",
  "updated_at": "2026-07-09T19:00:00Z"
}
```

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 400 | INVALID_INPUT | Formato de campo inválido |
| 401 | UNAUTHORIZED | Token ausente ou inválido |
| 409 | EMAIL_ALREADY_EXISTS | Novo e-mail já está em uso |

---

### PATCH /api/v1/users/me/password
**Purpose:** Alterar senha do usuário
**Auth required:** Yes — Bearer JWT
**Rate Limit:** 5 req/min por usuário
**Idempotency:** Not required

**Request:**
```json
{
  "current_password": "string — senha atual",
  "new_password": "string — 8+ chars, 1 maiúscula, 1 número, 1 especial"
}
```

**Response 200:**
```json
{
  "message": "Password updated successfully"
}
```

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 400 | INVALID_INPUT | Nova senha não atende requisitos |
| 401 | INVALID_CURRENT_PASSWORD | Senha atual incorreta |
| 401 | UNAUTHORIZED | Token ausente ou inválido |

---

### DELETE /api/v1/users/me
**Purpose:** Excluir conta (soft delete)
**Auth required:** Yes — Bearer JWT
**Rate Limit:** 3 req/min por usuário
**Idempotency:** Required — header `Idempotency-Key`

**Response 204:** No content

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 401 | UNAUTHORIZED | Token ausente ou inválido |

---

### GET /api/v1/users/:id (Admin)
**Purpose:** Buscar qualquer usuário por ID (uso administrativo interno)
**Auth required:** Yes — Bearer JWT + role `admin`
**Rate Limit:** 50 req/min por admin

**Response 200:**
```json
{
  "id": 1,
  "name": "Maria Silva",
  "email": "maria@email.com",
  "cpf": "123.456.789-00",
  "phone": "+5511999999999",
  "status": "active",
  "role": "customer",
  "created_at": "2026-07-09T17:00:00Z",
  "updated_at": "2026-07-09T18:00:00Z",
  "deleted_at": null
}
```

**Error responses:**
| Status | Code | Meaning |
|--------|------|---------|
| 401 | UNAUTHORIZED | Token ausente ou inválido |
| 403 | FORBIDDEN | Usuário não é admin |
| 404 | USER_NOT_FOUND | Usuário não encontrado |

---

## Cross-Cutting Concerns

### Auth (Spring Security + JWT)
- **Mechanism:** JWT (HS256) via `SecurityFilterChain` + `JwtAuthenticationFilter`
- **Token lifetime:** 24 horas (configurável via `application.yml`: `jwt.expiration-hours`)
- **Secret:** `JWT_SECRET` em variável de ambiente ou `application-secret.yml`
- **Password hashing:** `BCryptPasswordEncoder` (Spring Security), força 12
- **Claims do JWT:**
  ```json
  {
    "id": 1,
    "role": "customer",
    "iat": 1688928000,
    "exp": 1689014400
  }
  ```
- **Admin scope:** Verificado via claim `role: admin` no JWT + `@PreAuthorize("hasRole('ADMIN')")`

### Rate Limiting (Bucket4j)
| Endpoint | Limit | Strategy | Notas |
|----------|-------|----------|-------|
| POST /api/v1/auth/login | 10 req/min por IP + email | Token bucket | Previne brute force |
| POST /api/v1/users | 5 req/min por IP | Token bucket | Previne criação em massa |
| PATCH /api/v1/users/me/password | 5 req/min por usuário | Token bucket | Previne brute force de senha |
| DELETE /api/v1/users/me | 3 req/min por usuário | Token bucket | Previne deleção acidental |
| GET /api/v1/users/:id (admin) | 50 req/min por admin | Token bucket | Admin |
| Demais endpoints | 100 req/min por usuário | Token bucket | Padrão |

**Headers:** `X-RateLimit-Limit`, `X-RateLimit-Remaining`, `X-RateLimit-Reset`

### Error Envelope
```json
{
  "error": {
    "code": "EMAIL_ALREADY_EXISTS",
    "message": "Já existe um usuário cadastrado com este e-mail",
    "trace_id": "uuid — correlation ID for logging",
    "details": {}
  }
}
```

### Breaking Change Policy
- **Breaking:** Remover campos, alterar tipos, remover endpoints → major version bump
- **Non-breaking:** Adicionar campos opcionais, novos endpoints → compatible within v1
