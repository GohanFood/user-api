@draft
Feature: Gestão de Usuários (UserAPI)

  Como um comprador do sistema de delivery
  Quero gerenciar minha conta de usuário
  Para poder realizar pedidos e acompanhar entregas

  Context:
    Given o microsserviço UserAPI está operacional
    And o banco de dados de usuários está acessível

  # ============================================================
  # P1 - Funcionalidades Críticas (Happy + Sad Paths)
  # ============================================================

  @P1
  Scenario: Criar conta de usuário com sucesso
    Given que um novo usuário fornece dados válidos:
      | nome       | email                | cpf             | senha      | telefone      |
      | Maria Silva| maria@email.com      | 123.456.789-00 | Str0ng!@#  | 11999999999   |
    And o header "Idempotency-Key" é informado com um UUID válido
    When o sistema processa a criação do usuário
    Then o sistema retorna status 201
    And o corpo da resposta contém os dados do usuário (sem a senha)
    And um ID numérico auto-incrementado é atribuído ao usuário
    And o CPF é retornado no formato XXX.XXX.XXX-XX
    And a data de criação é registrada

  @P1
  Scenario: Tentar criar conta com e-mail duplicado
    Given que existe um usuário com e-mail "maria@email.com"
    When um novo usuário tenta cadastrar com o mesmo e-mail "maria@email.com"
    Then o sistema retorna status 409
    And a resposta contém o erro "EMAIL_ALREADY_EXISTS"
    And a mensagem indica que o e-mail já está em uso

  @P1
  Scenario: Tentar criar conta com CPF duplicado
    Given que existe um usuário com CPF "123.456.789-00"
    When um novo usuário tenta cadastrar com o mesmo CPF "123.456.789-00"
    Then o sistema retorna status 409
    And a resposta contém o erro "CPF_ALREADY_EXISTS"
    And a mensagem indica que o CPF já está cadastrado

  @P1
  Scenario: Tentar criar conta com CPF inválido
    Given que um novo usuário fornece CPF "111.111.111-11"
    When o sistema valida o CPF
    Then o sistema retorna status 422
    And a resposta contém o erro "INVALID_CPF"
    And a mensagem indica que o CPF é inválido

  @P1
  Scenario: Tentar criar conta com senha fraca
    Given que um novo usuário fornece dados com senha "123"
    When o sistema valida a senha
    Then o sistema retorna status 422
    And a resposta contém o erro "WEAK_PASSWORD"
    And a mensagem indica os requisitos mínimos (8+ chars, maiúscula, número, especial)

  @P1
  Scenario: Tentar criar conta com e-mail inválido
    Given que um novo usuário fornece e-mail "invalido"
    When o sistema valida o formato do e-mail
    Then o sistema retorna status 400
    And a resposta contém o erro "INVALID_INPUT"
    And a mensagem indica que o formato do e-mail é inválido

  @P1
  Scenario: Autenticar usuário com credenciais válidas
    Given que existe um usuário com e-mail "maria@email.com" e senha "Str0ng!@#"
    When o usuário autentica com e-mail e senha corretos
    Then o sistema retorna status 200
    And a resposta contém um token JWT válido
    And o token tem expiração de 24 horas
    And a resposta contém os dados básicos do usuário
    And o campo "last_login_at" é atualizado com a data/hora do login
    And o campo "last_login_at" é retornado na resposta

  @P1
  Scenario: Tentar autenticar com senha incorreta
    Given que existe um usuário com e-mail "maria@email.com"
    When o usuário tenta autenticar com senha "senha_errada"
    Then o sistema retorna status 401
    And a resposta contém o erro "INVALID_CREDENTIALS"

  @P1
  Scenario: Obter perfil do comprador (apenas dados pessoais)
    Given que existe um usuário autenticado com token JWT válido
    When o usuário solicita seu perfil via GET /api/v1/users/me
    Then o sistema retorna status 200
    And a resposta contém os dados pessoais (id, nome, e-mail, CPF, telefone)
    And a resposta NÃO contém a senha

  @P1
  Scenario: Tentar acessar perfil sem token
    Given que não há token de autenticação
    When uma requisição GET é feita para /api/v1/users/me
    Then o sistema retorna status 401
    And a resposta contém o erro "UNAUTHORIZED"

  # ============================================================
  # P2 - Funcionalidades Secundárias
  # ============================================================

  @P2
  Scenario: Atualizar dados do usuário
    Given que existe um usuário autenticado
    When o usuário atualiza seu nome para "Maria Souza" e telefone para "11988888888"
    Then o sistema retorna status 200
    And os dados do usuário são atualizados
    And a data de atualização é registrada

  @P2
  Scenario: Tentar atualizar e-mail para um já existente
    Given que existe um usuário autenticado com id 1
    And existe outro usuário com e-mail "outro@email.com"
    When o usuário de id 1 tenta atualizar seu e-mail para "outro@email.com"
    Then o sistema retorna status 409
    And a resposta contém o erro "EMAIL_ALREADY_EXISTS"

  @P2
  Scenario: Excluir conta de usuário
    Given que existe um usuário autenticado
    And o header "Idempotency-Key" é informado com um UUID válido
    When o usuário solicita exclusão de sua conta
    Then o sistema retorna status 204
    And o usuário é marcado como "deleted" (soft delete)
    And o registro permanece no banco para auditoria

  @P2
  Scenario: Alterar senha com sucesso
    Given que existe um usuário autenticado
    When o usuário fornece senha antiga correta e nova senha válida
    Then o sistema retorna status 200
    And a senha é atualizada no banco

  @P2
  Scenario: Tentar alterar senha com senha antiga incorreta
    Given que existe um usuário autenticado
    When o usuário fornece senha antiga incorreta
    Then o sistema retorna status 401
    And a resposta contém o erro "INVALID_CURRENT_PASSWORD"

  @P2
  Scenario: Tentar autenticar com conta deletada
    Given que existe um usuário com status "deleted"
    When o usuário tenta autenticar com credenciais válidas
    Then o sistema retorna status 401
    And a resposta contém o erro "USER_DELETED"

  # ============================================================
  # P3+ - Funcionalidades Futuras / Nicho
  # ============================================================

  @P3
  Scenario: Buscar usuário por ID (admin)
    Given que existe um administrador autenticado
    When o admin busca um usuário por ID
    Then o sistema retorna status 200 com os dados do usuário (incluindo status e role)

  @P3
  Scenario: Reenviar mesma Idempotency-Key na criação de usuário
    Given que um usuário foi criado com sucesso usando uma Idempotency-Key
    When o mesmo request é reenviado com a mesma Idempotency-Key
    Then o sistema retorna status 201 (ou 200)
    And o mesmo usuário é retornado (sem duplicidade)
    And nenhum novo registro é criado no banco

  @P3
  Scenario: Logout do usuário
    Given que existe um usuário autenticado
    When o usuário faz logout
    Then o sistema retorna status 200
    And a resposta contém a mensagem "Logout successful"

  @P3
  Scenario: Tentar atualizar CPF via PATCH /users/me
    Given que existe um usuário autenticado
    When o usuário tenta atualizar seu CPF para um novo valor
    Then o sistema retorna status 200
    And o CPF permanece inalterado (mesmo valor anterior)

  @P3
  Scenario: Buscar usuário por ID inexistente (admin)
    Given que existe um administrador autenticado
    When o admin busca um usuário com ID inexistente
    Then o sistema retorna status 404
    And a resposta contém o erro "USER_NOT_FOUND"

  @P3
  Scenario: Tentar buscar usuário sem role de admin
    Given que existe um usuário comum autenticado
    When o usuário tenta acessar GET /api/v1/users/:id
    Then o sistema retorna status 403
    And a resposta contém o erro "FORBIDDEN"
