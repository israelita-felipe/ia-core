# UC-056 - Login View

## Identificador
UC-056

## Objetivo
Permitir que um usuário não autenticado acesse a página de login, informe usuário e senha, e seja autenticado via JWT, com validação local de campos e redirecionamento para a página inicial após sucesso.

## Rastreabilidade
- Fonte: Novo CDU para revisão de segurança da camada view (ia-core-security-view)
- Artefato OpenSpec: change `2026-12-07-revisao-seguranca-ia-core`, task T-006
- Documento AUP: este arquivo
- RN vinculados: RN-VIEW-SEC-001
- TC vinculados: TC-CDU056

## Atores
- Usuário Final (não autenticado)

## Pré-condições
- Sistema ia-core em execução
- Endpoint de autenticação (`/authenticate`) disponível
- Página de login acessível (`/login`)

## Pós-condições
- Usuário autenticado com token JWT válido em `AuthenticationDetails`
- `SecurityContextHolder` populado com `UsernamePasswordAuthenticationToken`
- Usuário redirecionado para a página inicial (`/`)

## Fluxo principal
1. Usuário acessa a página de login (`/login`).
2. Sistema exibe o formulário com campos "Usuário" e "Senha".
3. Usuário preenche código de usuário e senha.
4. Usuário clica em "Entrar".
5. Sistema valida localmente que ambos os campos estão preenchidos (RN-VIEW-SEC-001).
6. Sistema envia `AuthenticationRequest` ao serviço de autenticação via Feign.
7. Serviço valida credenciais e retorna `JwtAuthenticationResponseDTO` (access token + refresh token).
8. Sistema armazena o token em `AuthenticationDetails` e no `SecurityContextHolder`.
9. Sistema redireciona o usuário para a página inicial (`/`).

## Fluxos alternativos
- **AF-1 (Campos vazios):** Se o usuário clicar em "Entrar" sem preencher usuário ou senha, o sistema exibe erro específico por campo e não envia a requisição.
- **AF-2 (Credenciais inválidas):** Se o serviço retornar 401, o sistema exibe "Usuário ou senha inválidos" no formulário de login.
- **AF-3 (Servidor indisponível):** Se houver falha de rede, o sistema exibe "Servidor indisponível. Tente novamente mais tarde."
- **AF-4 (Primeiro acesso / criar primeiro usuário):** Se `initializeSecurity()` retornar true (sem usuários), o sistema exibe fluxo de criação do primeiro usuário administrador.

## Fluxos de exceção
- **EX-1 (JWT expirado no login):** Não se aplica no login inicial (não há token prévio).
- **EX-2 (Erro de serialização do DTO):** Sistema exibe erro genérico e mantém o usuário na página de login.

## Regras de negócio
- RN-VIEW-SEC-001: Validação de campos obrigatórios no login.

## Casos de teste
- TC-CDU056: Cenários de login (válido, campos vazios, credenciais inválidas, falha de rede, primeiro acesso)

## Nível de confiança
🟢 CONFIRMED (extraído de código existente em `LoginView.java` e `LoginViewModel.java`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-view |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
