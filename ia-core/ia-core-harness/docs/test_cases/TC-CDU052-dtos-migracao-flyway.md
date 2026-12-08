# TC-CDU052 - DTOs de Migracao Flyway

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-052-DTOs-de-Migracao-Flyway

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-052-DTOs-de-Migracao-Flyway |
| Modulo | ia-core-flyway-service-model |
| Versao | 1.0 |
| Status | Proposed |

## Cenarios de Teste

### TC-CDU052-001: Fluxo Principal - Resultado de Migracao via DTO

**Cenario:** Verificar a conversao de resultado de migracao Flyway para MigrationResult DTO.

**Pre-condicoes:**
- Modulo ia-core-flyway-service-model compilado
- Entidades MigrationHistory e SchemaVersion definidas em ia-core-flyway-model
- Flyway configurado na aplicacao

**Passos:**
1. Executar uma migracao Flyway de validacao
2. Converter o resultado para MigrationResult DTO via mapper
3. Verificar que os campos (versao, descricao, status) foram mapeados
4. Converter o DTO de volta para entidade de validacao
5. Verificar consistencia entre DTO e resultado de migracao

**Resultado Esperado:**
- A conversao DTO<->Entidade e realizada sem erros
- MigrationResult contem dados consistentes da migracao
- ValidationResult disponível para consultas de esquema

**Referencia CDU:** UC-052-DTOs-de-Migracao-Flyway
**Regra de negocio:** RN-MAPPER

### TC-CDU052-002: Fluxo de Excecao - Falha de Migracao

**Cenario:** Verificar o tratamento de falhas de migracao Flyway.

**Pre-condicoes:**
- Modulo ia-core-flyway-service-model em execucao

**Passos:**
1. Tentar executar uma migracao com script SQL invalido
2. Capturar o resultado via MigrationResult DTO
3. Verificar que o sistema trata a falha adequadamente

**Resultado Esperado:**
- MigrationResult contem status de falha com mensagem de erro
- Nenhuma migracao parcial e aplicada ao banco
- Sistema permanece em estado consistente

**Referencia CDU:** UC-052-DTOs-de-Migracao-Flyway
**Regra de negocio:** RN-MAPPER
