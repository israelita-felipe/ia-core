# Relatório de Cobertura de Testes - ia-core

- Change: `ia-core-test-coverage`
- Data: 2026-12-22
- Gate: `jacoco:check` vinculado ao `verify`, com piso `coverage.minimum = 0.85` por módulo (alvo ADR-012)
- Comando: `./mvnw clean install` (23 checks JaCoCo aprovados no reactor)

## Antes e depois por módulo

| Módulo | Antes | Depois |
|---|---:|---:|
| `ia-core-quartz-view` | 0,0% | **98,1%** |
| `ia-core-security-view` | 3,9% | **91,5%** |
| `ia-core-security-service` | 33,6% | **96,2%** |
| `ia-core-communication-view` | 4,6% | **95,6%** |
| `ia-core-communication-service` | 6,1% | **99,4%** |
| `ia-core-llm-view` | 31,5% | **100%** |
| `ia-core-llm-service` | 63,5% | **91,9%** |
| `ia-core-service` | 39,2% | **94,6%** |

Todos os módulos acima da meta de 85%.

## Bugs reais encontrados e corrigidos pelos testes

1. `RoleDTO.getUsers()/getPrivileges()` retornavam `Collection` não modificável onde o Vaadin exige `Set` (editor de papéis nunca abria).
2. `Map.of` com valores nulos em `getContext()` de `MensagemDTO`/`ModeloMensagemDTO` (NPE na sidebar de variáveis).
3. `MensagemFormViewModel.processarVariaveis` passava contexto vazio (nenhuma variável substituída).
4. `ContatoMensagemFormView` fazia binding de `GrupoContatoDTO` em `TextField` (ClassCastException).
5. `TwitterXService` tratava todo tweet bem-sucedido como falha.
6. `EncryptionException.determineErrorCode` retornava `ENCRYPTION_EXCEPTION` em vez de `ENCRYPTION`.
7. `AgenteDTO` sem a propriedade `tipoAgente` usada pelo binder do formulário.
8. `PageViewModelConfig.createFormViewModelConfig` devolvia config genérica, causando ClassCastException nos editores de Agente/Ontologia.
9. `LlmConfigurationProvider` validava `security.protected-paths` como booleano.
10. `OpenlletReasonerService` consultava o reasoner em ontologia inconsistente em vez de reportar a inconsistência.
11. `DefaultOwlService.addAxioms` carregava axiomas Manchester sem cabeçalho e no manager errado.

## Observações documentadas (não corrigidas por serem semântica compartilhada)

- `ServiceException.getMessage()` devolve `""` quando não há erros acumulados, descartando a mensagem do construtor (comportamento guardado por teste existente).
- `ConfigurationProvider.aplicar`/`ConfigPropertyUtils.aplicarConfiguracao` usam `List.indexOf`, mas `AbstractBaseEntityDTO.equals` compara apenas `id` (configurações padrão têm id nulo).
- `OperationTypeStrategy.defaultStrategy` classifica inserção persistida como `UPDATE`.

## Exclusões do cálculo

Código gerado (`*MapperImpl`), `*Translator`, `*Application`, enums, `*DTO$CAMPOS` e código gerado pelo Lombok (`lombok.addLombokGeneratedAnnotation = true`).
