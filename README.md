# UserAPI

Microsserviço de gerenciamento de identidades dos compradores no sistema de delivery.

## Stack

- Java 17 + Spring Boot 3.4
- PostgreSQL 16
- Arquitetura Hexagonal (Ports & Adapters)

## Pré-requisitos

- Docker e Docker Compose
- Java 17 (para desenvolvimento)
- Maven (para build)

## Executando

### Com Docker Compose

```bash
docker-compose up -d
```

A API estará disponível em `http://localhost:8080`.

### Desenvolvimento

1. Inicie o banco PostgreSQL: `docker-compose up -d postgres`
2. Execute a aplicação: `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`

## Endpoints

| Método | Rota | Auth | Descrição |
|--------|------|------|-----------|
| POST | `/api/v1/users` | ❌ | Registrar novo usuário |
| POST | `/api/v1/auth/login` | ❌ | Autenticar e obter JWT |
| POST | `/api/v1/auth/logout` | ✅ JWT | Logout |
| GET | `/api/v1/users/me` | ✅ JWT | Obter perfil |
| PATCH | `/api/v1/users/me` | ✅ JWT | Atualizar perfil |
| PATCH | `/api/v1/users/me/password` | ✅ JWT | Alterar senha |
| DELETE | `/api/v1/users/me` | ✅ JWT | Excluir conta |
| GET | `/api/v1/users/:id` | ✅ JWT+Admin | Buscar usuário por ID |

## Documentação da API

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Testes

```bash
./mvnw test
```

## Cobertura

```bash
./mvnw verify
```

Relatório: `target/site/jacoco/index.html`

## Admin

Para criar o primeiro administrador, execute diretamente no banco:

```sql
INSERT INTO users (name, email, cpf, password_hash, role, created_at)
VALUES ('Admin', 'admin@delivery.com', '000.000.000-00',
        '$2a$12$...', 'admin', NOW());
```

O hash BCrypt pode ser gerado com ferramentas online ou via código.
