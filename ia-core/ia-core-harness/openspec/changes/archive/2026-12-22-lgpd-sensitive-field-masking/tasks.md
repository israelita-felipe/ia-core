# Tasks: Mascaramento de Campos Sensíveis Anotados com LGPD

> Cada task é atômica e verificável. A referência AIUP ao final de cada linha aponta para os documentos canônicos
> que a task atualiza ou cobre.

## Fase 1: Anotação e núcleo de mascaramento

- [x] T-010 Adicionar `MaskType` (`NONE`, `FULL`, `PARTIAL`, `EMAIL`, `DOCUMENT`, `LAST4`) e o atributo `mask()` default `NONE` em `@LgpdPersonalData`, com Javadoc de cada valor e nota de retrocompatibilidade. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-011 Criar `LgpdMaskingService.mask(MaskType, String)` em `ia-core-security-service/src/main/java/com/ia/core/security/service/lgpd/masking/` com os algoritmos `FULL`, `PARTIAL`, `EMAIL`, `DOCUMENT` e `LAST4`, retornando `null` para `null`, caindo para `FULL` em valores curtos e sem lançar exceção; testes cobrindo cada tipo e borda. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-012 Criar `LgpdMaskingIntrospector` que resolve `Map<String, MaskType>` por classe (classe + superclasses, cache `ConcurrentHashMap`) e caminho aninhado de bean (`contato.email`), com testes de herança, aninhamento e cache. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-013 Criar `LgpdMaskingContext` (escopo de request/ThreadLocal) com `activate()`, `isActive()`, `deactivate()` e limpeza garantida, para restringir o mascaramento REST a listagens; testes de ativação/limpeza. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)

**Gate 1:** `MaskType` compilando com todos os usos existentes intactos; serviço e introspector com testes verdes.

## Fase 2: Listagens Vaadin

- [x] T-020 Criar `LgpdMaskingRenderer` (Renderer de célula que delega ao `TextRenderer` com o valor mascarado) em `ia-core-view/src/main/java/com/ia/core/view/components/list/`. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-021 Criar `LgpdGridMaskingConfigurer.configure(Grid<?> grid, Class<?> beanType)` e chamá-lo em `ListView.configureColumns()` após o ajuste de largura/resize. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-022 Criar teste de grid provando que coluna anotada exibe valor mascarado, coluna não anotada permanece integral e o valor completo não é renderizado no DOM. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-023 Criar teste de grid com campo herdado de superclasse e com caminho aninhado (`contato.email`) mascarados. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)

**Gate 2:** Grid mascara somente o que é anotado, sem vazar o valor completo para o cliente.

## Fase 3: Respostas REST

- [x] T-030 Criar `LgpdMaskingJsonSerializer` e `LgpdMaskingJacksonModule` (`BeanSerializerModifier` que troca o serializer de propriedades anotadas com `mask != NONE`). [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-031 Registrar o módulo na configuração Spring e ativar `LgpdMaskingContext` no boundary de `ListSecuredBaseService.findAll` (com `finally` de limpeza). [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-032 Criar testes MockMvc: listagem com campos mascarados, detalhe completo, requisição de escrita inalterada. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-033 Criar teste de regressão provando que um valor mascarado reenviado por um cliente não sobrescreve o valor real persistido. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)

**Gate 3:** REST de listagem mascarado, detalhe/edição e escrita preservados.

## Fase 4: Trilha de auditoria

- [x] T-040 Criar `LgpdMaskingTypeAdapterFactory` (Gson) que envolve o adapter delegado, mapeia o objeto para `JsonObject` e substitui apenas os campos anotados pelo valor mascarado, mantendo a desserialização intacta. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-041 Adicionar `JsonUtil.toMaskedJson(Object)` em `ia-core-service` e usá-lo em `LogOperationService.toJson`, sem alterar `toJson`. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-042 Criar testes provando que `oldValue`/`newValue` mascaram apenas campos anotados e preservam os demais, incluindo DTO aninhado e campo herdado. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)

**Gate 4:** Nenhum campo `mask != NONE` aparece cru nos JSONs de auditoria.

## Fase 5: Documentação e fechamento

- [x] T-050 Atualizar o Javadoc de `@LgpdPersonalData` e a documentação de segurança/LGPD com a tabela de `MaskType`, pontos de aplicação e limitações (tipos não-string, formulários, persistência). [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-051 Atualizar RN-VIEW-001 e TC-CDU085 com os critérios de mascaramento adotados (opt-in, listagem/log mascarados, detalhe/edição completos). [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)
- [x] T-052 Executar `./mvnw -DskipTests compile` e os testes dos módulos afetados, registrando a evidência no `state.json` ao concluir a change. [UC-085](docs/use_cases/UC-085-melhorias-visuais.md) [RN-VIEW-001](docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md) [TC-CDU085](docs/test_cases/TC-CDU085-melhorias-visuais.md)

**Gate 5 (Definition of Done):** todas as fases concluídas, build do reactor verde, documentação atualizada e
nenhum comportamento alterado para DTOs sem `mask`.
