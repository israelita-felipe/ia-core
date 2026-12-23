# Spec: Mascaramento de Campos Sensíveis Anotados com LGPD

## Resumo Executivo

Dá semântica de exibição à anotação `@LgpdPersonalData` existente: um atributo `mask` (`MaskType`) define como o
valor deve ser mascarado em listagens Vaadin, respostas REST de listagem e JSONs da trilha de auditoria. O default
`NONE` mantém o comportamento atual, portanto a adoção é incremental e sem quebra.

## Escopo

### Incluído

- `MaskType` (`NONE`, `FULL`, `PARTIAL`, `EMAIL`, `DOCUMENT`, `LAST4`) e atributo `mask` em `@LgpdPersonalData`.
- `LgpdMaskingService` (algoritmo por tipo, null-safe).
- `LgpdMaskingIntrospector` (metadados por classe com cache, herança e caminho aninhado).
- `LgpdGridMaskingConfigurer` + `LgpdMaskingRenderer` aplicados em `ListView`.
- `LgpdMaskingJacksonModule` + `LgpdMaskingContext` para respostas REST de listagem.
- `LgpdMaskingTypeAdapterFactory` + `JsonUtil.toMaskedJson` para a trilha de auditoria.
- Testes unitários por camada e testes de regressão de escrita (valor mascarado não persiste).
- Documentação da anotação e do comportamento de mascaramento.

### Não Incluído

- Criptografia/anonimização em repouso.
- Mascaramento em formulários de edição ou em filtros de busca.
- Permissão de "revelar" valor mascarado.
- Mascaramento de tipos não-string (registrado como extensão futura).
- Alterações de esquema de banco.

## Requisitos

### REQ-MASK-001 - Anotação retrocompatível

- `@LgpdPersonalData` ganha `mask()` com default `MaskType.NONE`.
- Nenhum DTO existente muda de comportamento sem adoção explícita.

### REQ-MASK-002 - Algoritmos de mascaramento

- Cada `MaskType` tem semântica determinística e documentada.
- `null` retorna `null`; valor curto demais cai para `FULL`; nunca lança exceção para entrada de usuário.

### REQ-MASK-003 - Listagens Vaadin

- Colunas de propriedade cujo campo está anotado com `mask != NONE` exibem o valor mascarado.
- Colunas sem metadado permanecem inalteradas.
- O valor completo não trafega para o DOM.

### REQ-MASK-004 - Respostas REST de listagem

- Respostas de listagem mascaram campos anotados.
- Respostas de detalhe/edição permanecem completas.
- Requisições de escrita não são afetadas.

### REQ-MASK-005 - Trilha de auditoria

- `oldValue`/`newValue` do `LogOperation` mascaram campos anotados.
- Campos não anotados permanecem íntegros no JSON.

### REQ-MASK-006 - Metadados e herança

- Campos herdados de superclasse e caminhos aninhados (`contato.email`) são resolvidos.
- A resolução é cacheada por classe.

### REQ-MASK-007 - Integridade de escrita

- Um valor mascarado recebido em uma operação de escrita não substitui o valor real persistido.

### REQ-MASK-008 - Documentação

- Javadoc da anotação e documentação de segurança descrevem cada `MaskType`, onde o mascaramento se aplica e o que
  não é coberto.

## Arquitetura

```
@LgpdPersonalData(mask=EMAIL)
        │
        ▼
LgpdMaskingIntrospector (cache por classe)
        │
        ├── ListView ── LgpdGridMaskingConfigurer ── LgpdMaskingRenderer
        ├── REST listagem ── LgpdMaskingJacksonModule (LgpdMaskingContext ativo)
        └── LogOperation JSON ── JsonUtil.toMaskedJson ── LgpdMaskingTypeAdapterFactory
                                   │
                                   ▼
                    LgpdMaskingService.mask(MaskType, String)
```

## Regras de Negócio

| ID | Descrição | Vínculo |
|----|-----------|---------|
| RN-VIEW-001 | Identidade visual consistente e tratamento seguro de dados nas views | `docs/business-rules/RN-VIEW-001-MelhoriasVisuais.md` |
| RN-MASK-001 | Default `NONE`: sem adoção explícita não há mudança de comportamento | Derivada de REQ-MASK-001 |
| RN-MASK-002 | Mascaramento apenas na exibição; o dado persistido e o de edição permanecem reais | Derivada de REQ-MASK-003/004/007 |
| RN-MASK-003 | Todo campo `@LgpdPersonalData(mask != NONE)` é mascarado em listagem e log | Derivada de REQ-MASK-003/005 |
| RN-MASK-004 | Metadados de mascaramento são resolvidos por classe com cache | Derivada de REQ-MASK-006 |

## Dependências

- `ia-core-security-model` (anotação e enums)
- `ia-core-security-service` (serviço e introspector)
- `ia-core-view` (Vaadin Grid)
- `ia-core-rest` / Spring Boot Jackson
- `ia-core-service` (`JsonUtil`/Gson)
- JUnit 5 + Mockito; Vaadin browserless testing quando disponível

## Critérios de Aceite

- [ ] Anotação com `mask` compila e mantém todos os usos existentes sem alteração.
- [ ] Cada `MaskType` coberto por testes de exemplo e casos de borda.
- [ ] Grid mascara colunas anotadas e não mascara as demais.
- [ ] REST de listagem mascara; detalhe/edição não; escrita não é afetada.
- [ ] JSON de auditoria mascara apenas os campos anotados.
- [ ] Herança e caminho aninhado cobertos por teste.
- [ ] Build do reactor verde.
