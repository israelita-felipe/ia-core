# TC-CDU063 - CDU063-Substituicao-de-Strings-nas-Views-Vaadin

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-063

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-063 |
| Módulo | ia-core-security-view, ia-core-service-view, ia-core-quartz-view, ia-core-llm-view, ia-core-communication-view, ia-core-flyway-view |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-I18N-004 |

## Cenários de Teste

### TC-CDU063-001: View de login usa Translator para mensagens de erro

**Dado** que o módulo ia-core-security-view foi modificado
**Quando** o usuário tenta fazer login com campos vazios
**Então** a notificação de erro mostra mensagem traduzida

**Pré-condições:**
- Módulo ia-core-security-view compilado
- Arquivo translations_security_service_model_pt_BR.properties atualizado

**Passos:**
1. Acessar a página de login
2. Tentar fazer login sem preencher usuário e senha
3. Verificar que a notificação mostra mensagem do .properties

**Resultado Esperado:**
- Mensagem de erro traduzida em português
- Nenhuma string hardcoded na notificação

**Referência CDU:** UC-063
**Referência RN:** RN-I18N-004

---

### TC-CDU063-002: View de chat LLM usa Translator para placeholders e botões

**Dado** que o módulo ia-core-llm-view foi modificado
**Quando** a view de chat é renderizada
**Então** placeholders e textos de botões usam Translator

**Pré-condições:**
- Módulo ia-core-llm-view compilado
- Arquivo translations_llm_service_model_pt_BR.properties atualizado

**Passos:**
1. Acessar a view de chat
2. Verificar placeholder do campo de mensagem
3. Verificar texto dos botões "Enviar" e "Fechar"

**Resultado Esperado:**
- Placeholder traduzido
- Textos de botão traduzidos
- Nenhuma string hardcoded na view

**Referência CDU:** UC-063
**Referência RN:** RN-I18N-004

---

### TC-CDU063-003: View de acesso negado usa Translator

**Dado** que o módulo ia-core-security-view foi modificado
**Quando** o usuário tenta acessar uma rota sem permissão
**Então** a mensagem "Acesso não autorizado" vem do Translator

**Pré-condições:**
- Módulo ia-core-security-view compilado
- Arquivo translations_security_service_model_pt_BR.properties atualizado

**Passos:**
1. Tentar acessar rota sem permissão
2. Verificar que a mensagem vem do .properties

**Resultado Esperado:**
- Mensagem traduzida
- Nenhuma string hardcoded no CustomAccessDeniedError

**Referência CDU:** UC-063
**Referência RN:** RN-I18N-004
