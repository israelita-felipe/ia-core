# Proposal: Mascaramento de Campos Sensíveis Anotados com LGPD

## Why

A anotação `@LgpdPersonalData` marca campos pessoais em DTOs (`UserDTO.password`, `UserDTO.email`,
`ContatoMensagemDTO`, `MensagemDTO`, etc.), mas **nada no sistema usa essa marca para exibição**: o valor cru
aparece em grids, em respostas REST e nos JSONs de auditoria (`oldValue`/`newValue` do `LogOperation`).

### Evidências (causas raiz)

| # | Causa raiz | Evidência |
|---|------------|-----------|
| R1 | `@LgpdPersonalData` não possui política de exibição (só `description`, `category`, `storage`, `pseudonymized`, `specialCategory`). | `ia-core-security-model/.../annotations/LgpdPersonalData.java:30-62` |
| R2 | `ListView` renderiza todas as colunas com o valor bruto; nenhum renderer consulta anotações LGPD. | `ia-core-view/.../components/list/ListView.java:45-53` |
| R3 | Respostas REST serializam o DTO completo (Jackson padrão), sem mascaramento. | `ia-core-rest` controllers retornando `DTO`s |
| R4 | A trilha técnica grava `oldValue`/`newValue` como JSON integral do DTO. | `LogOperationService.toJson` → `JsonUtil.toJson` (`ia-core-service`), chamado em `LogOperationService.log(AuditContext)` |
| R5 | Não existe utilitário de mascaramento no projeto (o único "mask" encontrado é geração de TSID). | `grep -rn "Mask\|mascar"` em `ia-core-view`, `ia-core-service`, `ia-core-model`, `ia-core-security-*` |
| R6 | Nem todo DTO é anotado; o mascaramento deve ser opt-in por campo (`mask`), sem mudar o comportamento de quem não anota. | `LgpdAnnotationScanner` já lê as anotações por classe |

### Impacto

- Exposição desnecessária de dados pessoais em telas de listagem e em logs de auditoria, contra os princípios de
  minimização e segurança da LGPD (Art. 6º, 46).
- Auditores e operadores veem senhas, e-mails e telefones completos em grids e no histórico de operações.
- A anotação LGPD existente não entrega o valor de proteção que promete.

## What Changes

- **`@LgpdPersonalData.mask()`**: novo atributo do tipo `MaskType` (`NONE` default, `FULL`, `PARTIAL`, `EMAIL`,
  `DOCUMENT`, `LAST4`), retrocompatível (default `NONE`).
- **`LgpdMaskingService`**: algoritmo de mascaramento por tipo, null-safe, testado para cada estratégia.
- **`LgpdMaskingIntrospector`**: resolve metadados de campos anotados por classe (cache), incluindo herança e
  caminho aninhado (`user.email`).
- **Listagens Vaadin**: `LgpdGridMaskingConfigurer` aplicado em `ListView` mascara colunas de propriedade
  correspondentes a campos anotados.
- **Respostas REST de listagem**: `LgpdMaskingJacksonModule` aplica mascaramento na serialização, ativado apenas no
  contexto de listagem (respostas de detalhe/edição ficam completas, protegidas por autorização e auditoria de leitura).
- **Trilha de auditoria**: `JsonUtil` ganha variante de serialização com mascaramento Gson, usada pelo
  `LogOperationService`, para que `oldValue`/`newValue` nunca guardem o valor cru de campos marcados.
- **Testes e documentação**: testes por camada e atualização da documentação de segurança/LGPD.

## Impact

- **Camadas afetadas**: `ia-core-security-model` (anotação), `ia-core-security-service` (mascaramento),
  `ia-core-view` (grid), `ia-core-rest` (Jackson), `ia-core-service` (JsonUtil).
- **Compatibilidade**: total. Sem `mask` explícito (`NONE`), nenhum comportamento muda.
- **Fora de escopo**: criptografia em repouso, mascaramento em formulários de edição (o valor real é necessário
  para editar), controle de permissão para "revelar" o valor mascarado e mascaramento de dados persistidos.
