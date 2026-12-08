# RN-VIEW-SEC-001

## Visão Geral
Define as regras de validação para o formulário de login e alteração de senha na camada view de segurança, garantindo que campos obrigatórios sejam preenchidos localmente antes de qualquer chamada ao servidor e que mensagens de erro sejam específicas por campo.

## Referência
- **CDU**: UC-056 (Login View), UC-060 (Recuperação de Senha View)
- **Service**: ia-core-security-view / com.ia.core.security.view.components.login.LoginView
- **Módulo**: ia-core-security-view
- **Regra**: VIEW-SEC-001

## Regra

### VIEW-SEC-001 - Validação de formulário de login e senha
- **Nome**: Validação de formulário de login e senha
- **Descrição**: Garante que os campos de usuário e senha sejam validados localmente na view antes de qualquer chamada ao servidor, e que mensagens de erro sejam específicas por campo. A senha deve ter no mínimo 8 caracteres (consistente com RN do service).
- **Severidade**: ERRO
- **Referência CDU**: UC-056-Login-View, UC-060-Recuperacao-de-Senha-View

## Critérios
- O campo "Usuário" (userCode) é obrigatório e não pode estar em branco.
- O campo "Senha" é obrigatório e não pode estar em branco.
- A senha deve ter no mínimo 8 caracteres (alinhado com @Size(min=8) em UserDTO e SenhaMinimaCaracteresRN003).
- A validação local ocorre antes do envio da requisição de autenticação.
- Mensagens de erro são exibidas específicas por campo (não genéricas).
- Em caso de credenciais inválidas (401), exibe "Usuário ou senha inválidos".
- Em caso de falha de rede, exibe "Servidor indisponível. Tente novamente mais tarde."

## Padrão de implementação
A validação é implementada em `LoginView.java` e `UserPasswordChangeFormView.java` utilizando Bean Validation (`jakarta.validation.constraints.NotBlank`, `jakarta.validation.constraints.Size`) e `com.vaadin.flow.component.login.LoginForm.setErrorMessage()` para mensagens específicas por campo.

## Referências
- Classe: `com.ia.core.security.view.components.login.LoginView`
- Classe: `com.ia.core.security.view.user.form.UserPasswordChangeFormView`
- DTO: `com.ia.core.security.model.authentication.AuthenticationRequest`
- DTO: `com.ia.core.security.service.model.user.UserPasswordChangeDTO`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-seguranca-ia-core |
