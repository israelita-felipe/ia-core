# UC-113 - Tradução de Campos na View de Detalhes do Log de Operação

## Identificador
UC-113

## Título
Tradução de Campos na View de Detalhes do Log de Operação

## Objetivo

Exibir na coluna "property" da `OperationItemDetailsListView` o label traduzido do campo auditado, resolvido a partir do DTO de origem registrado em `LogOperationDTO.type` usando `CAMPOS` (ADR-040) e o Translator do domínio (ADR-003), com fallback para o nome bruto quando não houver tradução.

## Rastreabilidade
- Artefato OpenSpec: change `ia-core-log-view-field-translation`
- RN vinculados: RN-AUDIT-003
- TC vinculados: TC-AUDIT-003
- Relacionado: UC-090 (Consolidação da Auditoria LGPD), RN-I18N-001 (Strings visíveis traduzidas)

## Atores
- Analista/auditor (consulta a view de detalhes do log de operação)
- Desenvolvedor (mantém o resolvedor de campos e os registros de DTO/Translator)

## Pré-condições
- `LogOperationDTO.type` contém o nome canônico do DTO auditado (ex.: `com.ia.core.security.service.model.user.UserDTO`) ou um identificador legado
- `LogOperationDetailsDTO.calculateDiff()` popula `OperationItemDetailsDTO` propagando `entityType`
- `OperationItemDetailsListView` possui a coluna "property" com chave `"property"` e injeta a função de tradução (`this::$`)

## Pós-condições
- A coluna "property" exibe o label localizado quando o DTO e a propriedade possuem tradução conhecida nos bundles `pt_BR`/`en`
- Para DTO não registrado, `type` legado, propriedade sem tradução, `translator` nulo/chave ou índice de lista (`"[0]"`), o nome bruto é exibido
- A quantidade de colunas da view permanece 3

## Fluxo principal
1. O auditor abre os detalhes de um `LogOperation`
2. `LogOperationDetailsDTO` propaga `type` (nome canônico do DTO) para cada `OperationItemDetailsDTO` criado por `calculateDiff()`
3. `OperationItemDetailsListView` renderiza a coluna "property" usando `FieldTranslatorResolver.resolve(item.getEntityType(), item.getProperty(), this::$)`
4. O resolvedor localiza o par DTO/Translator registrado, mapeia a propriedade para a chave de tradução (`CAMPOS` → `UserTranslator`/`RoleTranslator`/`PrivilegeTranslator`) e invoca a função de tradução recebida (ex.: `userName` → `user.userName` → `Nome do usuário`)
5. A view exibe o label traduzido

## Fluxos alternativos
- AF-1: `entityType` é `null` ou não está registrado — retorna `property` bruto
- AF-2: propriedade não possui entrada no mapa de `CAMPOS`/Translator — retorna `property` bruto
- AF-3: `LogOperation` de leitura de lista (`property = "[0]"`) — retorna `property` bruto
- AF-4: `type` legado (`"User"`, `"Usuario"`, `"Tipo"`) — retorna `property` bruto
- AF-5: `translator` nulo ou que devolve a própria chave — retorna `property` bruto

## Fluxos de exceção
- EX-1: falha na resolução de tradução — o fallback garante que a view não falha

## Regras de negócio
- RN-AUDIT-003: Exibição de campos traduzidos na view de detalhes do log

## Casos de teste
- TC-AUDIT-003: Tradução de campos na view de detalhes do log

## Nível de confiança
🟢 CONFIRMED (implementação e testes validados)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.1 |
| Módulo | ia-core-security-service-model, ia-core-security-view |
| Linked OpenSpec change | ia-core-log-view-field-translation |
