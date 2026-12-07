# TC-CDU062 - CDU062-Substituicao-de-Strings-na-Camada-Service

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-062

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-062 |
| Módulo | ia-core-security-service, ia-core-service |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-I18N-001 |

## Cenários de Teste

### TC-CDU062-001: Substituição de exceção de configuração de segurança

**Dado** que o módulo ia-core-security-service foi modificado
**Quando** uma exceção é lançada em `SecurityConfigurationProvider.validar()`
**Então** a mensagem vem de `getTranslator().getTranslation()`

**Pré-condições:**
- Módulo ia-core-security-service compilado
- Arquivo translations_security_service_model_pt_BR.properties atualizado

**Passos:**
1. Executar teste que dispara exceção de JWT secret muito curto
2. Verificar que a mensagem vem do .properties
3. Verificar que a mesma exceção em inglês vem do arquivo _en.properties

**Resultado Esperado:**
- Mensagem em português vem do arquivo pt_BR
- Mensagem em inglês vem do arquivo en
- Nenhuma string hardcoded na exceção

**Referência CDU:** UC-062
**Referência RN:** RN-I18N-001

---

### TC-CDU062-002: Substituição de exceção de validação genérica

**Dado** que o módulo ia-core-service foi modificado
**Quando** uma exceção é lançada em `ConfigurationValidator` ou `AbstractBaseService`
**Então** a mensagem vem de `getTranslator().getTranslation()`

**Pré-condições:**
- Módulo ia-core-service compilado
- Arquivo translations_service_model_pt_BR.properties atualizado

**Passos:**
1. Executar teste que dispara exceção de configuração nula
2. Verificar que a mensagem vem do .properties
3. Verificar consistência entre pt_BR e en

**Resultado Esperado:**
- Mensagem traduzida em ambos os idiomas
- Nenhuma string hardcoded na exceção

**Referência CDU:** UC-062
**Referência RN:** RN-I18N-001
