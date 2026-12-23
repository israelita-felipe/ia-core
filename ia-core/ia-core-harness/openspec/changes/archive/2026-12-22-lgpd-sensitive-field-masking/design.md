# Design: Mascaramento de Campos Sensíveis Anotados com LGPD

## Context (Estado Atual)

| Componente | Estado atual |
|------------|--------------|
| `@LgpdPersonalData` | Marca campo/tipo/parâmetro/método com `description`, `specialCategory`, `category`, `storage`, `pseudonymized` |
| `LgpdAnnotationScanner` | Varre classe + superclasses por `@LgpdPersonalData`/`@LgpdLegalBasis` com cache `ConcurrentHashMap` |
| `ListView` | `Grid<T>`; `configureColumns()` itera colunas para largura/resize; sem renderer de mascaramento |
| `DesignSystemApplier` | Aplica classes de design system às views base |
| REST | Controllers retornam DTOs serializados por Jackson |
| `LogOperationService` | Serializa `oldValue`/`newValue` com `JsonUtil.toJson` (Gson) |
| `JsonUtil` | Gson estático com adapters de data/hora |

## Goals / Non-Goals

**Goals**

1. Dar semântica de exibição à marcação LGPD existente, sem criar um segundo vocabulário.
2. Mascarar em todos os pontos de saída onde o dado pode ser exposto indevidamente.
3. Ser opt-in por campo e retrocompatível.
4. Manter o mascaramento testável e barato (metadados cacheados).

**Non-Goals**

- Criptografar ou anonimizar dados em repouso.
- Mascarar formulários de edição.
- Implementar fluxo de "revelar valor" com permissão (pode ser uma change futura).
- Alterar a semântica do `LgpdAnnotationScanner` de detecção de dados pessoais.

## Decisions

### D-01: Estender `@LgpdPersonalData` em vez de criar `@LgpdSensitive`

```java
@LgpdPersonalData(
    description = "E-mail do usuario",
    category = Category.CONTACT,
    mask = MaskType.EMAIL
)
private String email;
```

**Rationale**: a anotação já é a fonte única de "isto é dado pessoal", já é lida pelo scanner, já está aplicada
nos DTOs e não exige anotar o mesmo campo duas vezes. O default `NONE` preserva todos os usos existentes.

**Alternativa rejeitada**: nova `@LgpdSensitive` acoplada a `@LgpdPersonalData` no mesmo campo - duplica marcação e
abre espaço para divergência entre as duas.

### D-02: Semântica de `MaskType`

| Tipo | Entrada | Saída | Uso típico |
|------|---------|-------|------------|
| `NONE` | `joao@x.com` | `joao@x.com` | default, sem mudança |
| `FULL` | `joao@x.com` | `**********` | senha, token, segredo |
| `PARTIAL` | `João Silva` | `Jo****va` (2 primeiros + 2 últimos) | nome |
| `EMAIL` | `joao@x.com` | `j***@x.com` | e-mail |
| `DOCUMENT` | `12345678901` | `***.***.***-01` | CPF/CNPJ |
| `LAST4` | `4111111111111234` | `************1234` | cartão, telefone |

Regras transversais:

- `null` → `null`; vazio/branco → `""` (ou `null` para `null`), sem exceção.
- Strings menores que o mínimo para preservar pontas caem para `FULL`.
- Apenas valores `String` são mascarados nesta versão; tipos não-string anotados são ignorados com log `WARN` uma vez
  por classe (evita spam) e a task de extensão fica registrada.

### D-03: Mascarar na borda de saída, nunca no modelo persistido

| Ponto | Mascarar? | Motivo |
|-------|-----------|--------|
| Grid/listagem Vaadin | Sim | Exposição visual em massa |
| Resposta REST de listagem | Sim | Mesmo dado da listagem via API |
| Resposta REST de detalhe/edição | Não | Formulário precisa do valor real; acesso controlado por autorização + auditoria de leitura |
| JSON de `LogOperation` | Sim | Log é retenção prolongada e ampla |
| Formulário Vaadin | Não | Binder precisa do valor real |
| Banco de dados | Não | Fora de escopo (criptografia/anonimização) |
| Filtros de busca | Não | Semântica de consulta exige o valor real |

### D-04: Integração com o Grid

- `LgpdGridMaskingConfigurer.configure(Grid<?> grid, Class<?> beanType)`:
  - Para cada coluna com `getKey()` não nulo (colunas criadas por `addColumn(property)`),
    resolve o caminho da propriedade no `beanType` via `LgpdMaskingIntrospector`.
  - Se o campo (ou caminho aninhado) estiver anotado com `mask != NONE`, troca o renderer por
    `LgpdMaskingRenderer` (delega para `TextRenderer` com o valor mascarado).
  - Colunas com renderer customizado e sem key são ignoradas (não é possível inferir o campo com segurança).
- Chamado em `ListView.configureColumns()` depois do ajuste de largura.
- O valor completo nunca vai para o DOM; o mascaramento ocorre no servidor.

### D-05: Integração REST (Jackson)

- `LgpdMaskingJacksonModule` (`SimpleModule` + `BeanSerializerModifier`):
  - Para cada `BeanPropertyWriter` cujo membro tenha `@LgpdPersonalData(mask != NONE)`, substitui o serializer por
    um `LgpdMaskingJsonSerializer` que escreve o valor mascarado.
  - Registrado como bean `@Bean` no módulo de configuração de segurança/rest.
- Ativação por contexto de listagem: um `LgpdMaskingContext` (`ThreadLocal` ou atributo de request) é ativado por
  `ListSecuredBaseService.findAll` e limpo ao final; o serializer só mascara quando o contexto está ativo.
  - **Rationale**: evita devolver `***` para o formulário de edição e evita que um cliente regrave o valor mascarado.
  - `findAll` é o mesmo ponto usado pela auditoria de leitura (change `lgpd-read-access-audit`), o que mantém os dois
    comportamentos alinhados.

### D-06: Integração com a trilha de auditoria (Gson)

- `JsonUtil.toMaskedJson(Object)` cria um `Gson` com `LgpdMaskingTypeAdapterFactory`:
  - Em `create(gson, type)`, se a classe tiver campos anotados, envolve o `TypeAdapter` delegado:
    serializa para `JsonObject` e substitui os valores dos campos anotados pelo mascarado antes de escrever.
  - Desserialização continua delegada, sem alteração.
- `LogOperationService.toJson` passa a usar `JsonUtil.toMaskedJson`.
- **Rationale**: o log guarda o payload completo por muito tempo; mascarar só na exibição não protegeria o dado
  persistido no log.

### D-07: Metadados e cache

- `LgpdMaskingIntrospector` varre classe + superclasses uma vez por classe (`ConcurrentHashMap<Class<?>,
  Map<String, MaskType>>`), com chave sendo o caminho da propriedade (ex.: `email`, `contato.telefone`).
- Suporta `List`/`Set`/arrays no caminho? Nesta versão, apenas propriedades diretas e aninhamento de bean; coleções
  são mascaradas pelo proprio adapter de cada elemento quando serializadas.

### D-08: Segurança do valor mascarado

- O valor mascarado nunca é aceito de volta em uma entrada (escrita): `performSave` continua usando o DTO do formulário.
- Se um cliente enviar `***` em um campo anotado, a validação existente do DTO (`@Size`, `@Email`, etc.) tende a
  rejeitar; adicionar teste de regressão para garantir que o valor mascarado não sobresscreva o real.

## Architecture

```
DTO anotado (@LgpdPersonalData(mask=...))
   │
   ├── Grid/listagem Vaadin ── LgpdGridMaskingConfigurer ── LgpdMaskingRenderer
   │
   ├── REST listagem ── LgpdMaskingJacksonModule + LgpdMaskingContext (ativo em findAll)
   │
   └── LogOperation JSON ── JsonUtil.toMaskedJson ── LgpdMaskingTypeAdapterFactory
                                   │
                                   ▼
                          LgpdMaskingService.mask(MaskType, String)
```

## Risks & Mitigations

| Risco | Mitigação |
|-------|-----------|
| Cliente regravar valor mascarado | Mascarar só em listagem; teste de regressão de escrita |
| Mascaramento quebrar exportação/relatórios | Export usa o mesmo DTO; documentar que export de listagem é mascarado e que relatórios internos podem pedir valor completo |
| Performance em grids grandes | Metadados cacheados por classe; mascaramento por célula é O(1) |
| Tipos não-string silenciosamente expostos | Log único por classe + task registrada para extensão |
| Campos aninhados/coleções não tratados | Testes com DTO aninhado e lista; limite documentado |
| Dado mascarado em log atrapalhar suporte | Estratégia `PARTIAL`/`LAST4` preserva referência; `NONE` continua disponível |

## Migration

- Sem migração de dados.
- Anotações existentes não mudam de comportamento (default `NONE`).
- Times podem adotar `mask` campo a campo, de forma incremental.
