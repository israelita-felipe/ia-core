# TC-CDU056 - CDU031-Login-View

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-056-Login-View

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-056-Login-View |
| Módulo | ia-core-security-view |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-VIEW-SEC-001 |

## Cenários de Teste

### TC-CDU056-001: Fluxo Principal - Login com credenciais válidas

**Cenário:** Login bem-sucedido com usuário e senha corretos

**Dado** que o sistema ia-core está em execução
**E** o endpoint `/authenticate` está disponível
**E** existe um usuário cadastrado com credenciais válidas

**Quando** o usuário acessa a página de login (`/login`)
**E** preenche o campo "Usuário" com um código de usuário válido
**E** preenche o campo "Senha" com a senha correta
**E** clica no botão "Entrar"

**Então** o sistema valida localmente os campos (não estão vazios)
**E** a requisição de autenticação é enviada ao servidor
**E** o token JWT é armazenado em `AuthenticationDetails`
**E** o `SecurityContextHolder` é populado
**E** o usuário é redirecionado para a página inicial (`/`)

**Pré-condições:**
- Sistema ia-core em execução
- Endpoint `/authenticate` disponível
- Usuário cadastrado com credenciais válidas

**Passos:**
1. Acessar a página de login (`/login`).
2. Preencher o campo "Usuário" com um código de usuário válido.
3. Preencher o campo "Senha" com a senha correta.
4. Clicar no botão "Entrar".

**Resultado Esperado:**
- Sistema valida localmente os campos (não estão vazios).
- Requisição de autenticação é enviada ao servidor.
- Token JWT é armazenado em `AuthenticationDetails`.
- `SecurityContextHolder` é populado.
- Usuário é redirecionado para a página inicial (`/`).

**Referência CDU:** UC-056-Login-View
**Referência RN:** RN-VIEW-SEC-001

---

### TC-CDU056-002: Fluxo Alternativo AF-1 - Campos vazios

**Cenário:** Sistema não envia requisição quando campos estão vazios

**Dado** que o sistema ia-core está em execução
**E** a página de login está aberta

**Quando** o usuário acessa a página de login (`/login`)
**E** deixa o campo "Usuário" vazio
**E** deixa o campo "Senha" vazio
**E** clica no botão "Entrar"

**Então** o sistema exibe erro específico no campo "Usuário" (obrigatório)
**E** o sistema exibe erro específico no campo "Senha" (obrigatório)
**E** nenhuma requisição é enviada ao servidor de autenticação
**E** o usuário permanece na página de login

**Pré-condições:**
- Sistema ia-core em execução
- Página de login aberta

**Passos:**
1. Acessar a página de login (`/login`).
2. Deixar o campo "Usuário" vazio.
3. Deixar o campo "Senha" vazio.
4. Clicar no botão "Entrar".

**Resultado Esperado:**
- Sistema exibe erro específico no campo "Usuário" (obrigatório).
- Sistema exibe erro específico no campo "Senha" (obrigatório).
- Nenhuma requisição é enviada ao servidor.
- Usuário permanece na página de login.

**Referência CDU:** UC-056-Login-View
**Referência RN:** RN-VIEW-SEC-001 (critério: validação local antes do envio)

---

### TC-CDU056-003: Fluxo Alternativo AF-2 - Credenciais inválidas (401)

**Cenário:** Tratamento de credenciais inválidas

**Dado** que o sistema ia-core está em execução
**E** o usuário ou senha estão incorretos

**Quando** o usuário acessa a página de login (`/login`)
**E** preenche usuário e senha incorretos
**E** clica no botão "Entrar"

**Então** o servidor retorna HTTP 401
**E** o sistema exibe mensagem "Usuário ou senha inválidos" no formulário
**E** o usuário permanece na página de login
**E** nenhum token é armazenado

**Pré-condições:**
- Sistema ia-core em execução
- Usuário ou senha incorretos

**Passos:**
1. Acessar a página de login (`/login`).
2. Preencher usuário e senha incorretos.
3. Clicar no botão "Entrar".

**Resultado Esperado:**
- Servidor retorna HTTP 401.
- Sistema exibe mensagem "Usuário ou senha inválidos" no formulário de login.
- Usuário permanece na página de login.
- Nenhum token é armazenado.

**Referência CDU:** UC-056-Login-View
**Referência RN:** RN-VIEW-SEC-001 (critério: mensagem específica para 401)

---

### TC-CDU056-004: Fluxo Alternativo AF-3 - Falha de rede

**Cenário:** Tratamento de servidor indisponível

**Dado** que o servidor de autenticação está indisponível (rede fora do ar)

**Quando** o usuário acessa a página de login (`/login`)
**E** preenche usuário e senha
**E** clica no botão "Entrar"

**Então** a falha de rede é capturada
**E** o sistema exibe "Servidor indisponível. Tente novamente mais tarde."
**E** o usuário permanece na página de login
**E** nenhum token é armazenado

**Pré-condições:**
- Servidor de autenticação indisponível (rede fora do ar)

**Passos:**
1. Acessar a página de login (`/login`).
2. Preencher usuário e senha.
3. Clicar no botão "Entrar".

**Resultado Esperado:**
- Falha de rede é capturada.
- Sistema exibe "Servidor indisponível. Tente novamente mais tarde."
- Usuário permanece na página de login.
- Nenhum token é armazenado.

**Referência CDU:** UC-056-Login-View
**Referência RN:** RN-VIEW-SEC-001 (critério: mensagem para falha de rede)

---

### TC-CDU056-005: Fluxo Alternativo AF-4 - Primeiro acesso (criar primeiro usuário)

**Cenário:** Fluxo de criação do primeiro usuário quando o sistema não está inicializado

**Dado** que o sistema não tem nenhum usuário cadastrado (`initializeSecurity()` retorna true)

**Quando** o usuário acessa a página de login (`/login`)
**E** o sistema detecta que não há usuários e exibe fluxo de primeiro acesso
**E** o usuário preenche código de usuário e senha para o primeiro administrador
**E** clica em "Criar Primeiro Usuário"

**Então** o primeiro usuário é criado com todos os privilégios do sistema
**E** o usuário é autenticado automaticamente
**E** o redirecionamento para a página inicial ocorre

**Pré-condições:**
- Sistema sem nenhum usuário cadastrado (`initializeSecurity()` retorna true)

**Passos:**
1. Acessar a página de login (`/login`).
2. Sistema detecta que não há usuários e exibe fluxo de criação do primeiro usuário administrador.
3. Preencher código de usuário e senha para o primeiro administrador.
4. Clicar em "Criar Primeiro Usuário".

**Resultado Esperado:**
- Primeiro usuário é criado com todos os privilégios do sistema.
- Usuário é autenticado automaticamente.
- Redirecionamento para a página inicial.

**Referência CDU:** UC-056-Login-View
