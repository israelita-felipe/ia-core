# TC-CDU065 - CDU065-Suporte-a-Multiplos-Idiomas

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-065

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-065 |
| Módulo | ia-core-security-service-model, ia-core-quartz-service-model, ia-core-flyway-service-model, ia-core-communication-service-model, ia-core-llm-service-model |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-I18N-002 |

## Cenários de Teste

### TC-CDU065-001: Módulo possui ambos os arquivos .properties

**Dado** que o módulo ia-core-security-service-model foi modificado
**Quando** o diretório de recursos é listado
**Então** existem tanto translations_security_service_model_pt_BR.properties quanto translations_security_service_model_en.properties

**Pré-condições:**
- Módulo modificado compilado

**Passos:**
1. Listar arquivos .properties do módulo
2. Verificar existência de ambos os idiomas

**Resultado Esperado:**
- Ambos os arquivos existem
- Chaves consistentes entre os dois

**Referência CDU:** UC-065
**Referência RN:** RN-I18N-002
