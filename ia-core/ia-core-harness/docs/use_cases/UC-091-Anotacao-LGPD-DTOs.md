# UC-091 - Anotacao LGPD das Classes de DTO

## Identificador
UC-091

## Titulo
Anotacao das classes de DTO com as anotacoes de dados pessoais LGPD

## Objetivo
Inventariar os DTOs de servico que expoem dados pessoais e aplicar as anotacoes LGPD (`@LgpdPersonalData`, `@LgpdLegalBasis`, `@LgpdConsentAnnotation`, `@LgpdErasable`, `@LgpdRetention`, `@LgpdDataSubjects`, `@LgpdInternationalTransfer`, `@LgpdAutomatedDecision`, `@LgpdDpo`) nos campos correspondentes, mantendo as entidades JPA anotadas apenas como fallback quando o dado nao for exposto por DTO.

## Rastreabilidade
- Fonte: diretriz "Estrategia DTOs-primeiro (D-07)" da spec `lgpd-logoperation-reconciliacao`
- Artefato OpenSpec: change `anotacao-lgpd-dtos`
- Documento AUP: este arquivo
- RN vinculados: RN-LGPD-005
- TC vinculados: TC-LGPD-005
- ADRs relacionados: ADR-001 (MapStruct para DTOs), ADR-040 (CAMPOS em DTOs)

## Atores
- Engenheiro de Software (inventaria e anota os DTOs)
- Encarregado de Protecao de Dados / DPO (valida categoria e base legal)

## Pré-condições
- `LgpdAnnotationScanner` e as anotacoes LGPD (`com.ia.core.security.model.lgpd.annotations`) existem
- Cadeia de auditoria executando sobre `AuditContext` com valores do tipo DTO
- Modulos `ia-core-*-service-model` compilando

## Pós-condições
- Inventario de DTOs com dados pessoais documentado
- DTOs que expoem dados pessoais anotados em nivel de campo
- Entidades JPA anotadas apenas quando nao houver DTO do dado
- `LgpdAnnotationScanner` coberto por testes dos cenarios de campo, tipo e heranca
- Nenhum dado anotado simultaneamente em DTO e entidade
- Campos sensiveis podem declarar `mask` (opcional, default `NONE`) para mascaramento de exibicao
- `./mvnw clean install` verde

## Mascaramento de exibição (`mask`)

O atributo `mask()` de `@LgpdPersonalData` declara como o valor deve ser exibido nas bordas de saída.
O default `MaskType.NONE` mantém o comportamento anterior: nenhum DTO muda sem adoção explícita.

| MaskType | Semântica | Exemplo |
|----------|-----------|---------|
| `NONE` | Sem mascaramento (default) | `joao@x.com` → `joao@x.com` |
| `FULL` | Oculta tudo, preservando o tamanho | `joao@x.com` → `**********` |
| `PARTIAL` | Dois primeiros + dois últimos | `João Silva` → `Jo******va` |
| `EMAIL` | Primeira letra do local + domínio | `joao@x.com` → `j***@x.com` |
| `DOCUMENT` | Dois últimos dígitos (CPF/CNPJ pontuados) | `12345678901` → `***.***.***-01` |
| `LAST4` | Quatro últimos caracteres | `4111111111111234` → `************1234` |

Pontos de aplicação:

- **Listagens Vaadin** (`LgpdGridMaskingConfigurer` em `ListView`): colunas de propriedade mascaradas no servidor.
- **Respostas REST de listagem** (`LgpdMaskingJacksonModule`): ativo apenas no contexto de `ListSecuredBaseService.findAll`.
- **Trilha de auditoria** (`LgpdMaskingTypeAdapterFactory` via `JsonUtil.toJson(Object, Gson)`): `oldValue`/`newValue` do `LogOperation`.

Limitações desta versão:

- Apenas valores `String` são mascarados; campos anotados de outros tipos são ignorados com aviso único no log.
- Formulários de edição, filtros de busca e respostas REST de detalhe permanecem completos (o valor real é necessário para editar).
- O dado persistido não é mascarado (criptografia/anonimização em repouso está fora do escopo).
- Apenas campos declarados (DTO e superclasses) são lidos; anotações em métodos acessores não são consideradas.
- Coleções são mascaradas elemento a elemento, mas caminhos que atravessam coleções (`lista.email`) não são resolvidos.
- Um valor mascarado reenviado em atualização é restaurado para o valor real persistido antes do save.

## Fluxo principal
1. Engenheiro lista os DTOs de cada `ia-core-*-service-model`
2. Para cada campo que carrega dado pessoal, classifica a anotacao aplicavel (categoria, base legal, retencao, etc.)
3. Aplica as anotacoes no campo do DTO
4. Verifica se o dado tambem aparece em DTO de entrada/filtro e anota os correspondentes
5. Executa os testes do `LgpdAnnotationScanner` e do fluxo de auditoria do CRUD seguro
6. Valida o build do reactor

## Fluxos alternativos
- AF-1: dado pessoal sem DTO publico - anota a entidade JPA (fallback) com justificativa no inventario
- AF-2: campo herdado de superclasse - anota na classe que declara o campo; o scanner resolve a hierarquia

## Fluxos de exceção
- EX-1: DTO e entidade anotados para o mesmo dado - revisar e manter apenas o DTO
- EX-2: anotacao sem uso pelo scanner - ajustar o campo/tipo ou o scanner

## Regras de negócio
- RN-LGPD-005: Anotacao LGPD primariamente nos DTOs de servico

## Casos de teste
- TC-LGPD-005: Anotacao LGPD das classes de DTO

## Nivel de confiança
🟢 CONFIRMED (baseado na spec vigente D-07/D-07b e no codigo do LgpdAnnotationScanner)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versao | 1.0 |
| Modulo | ia-core-security-service-model, ia-core-communication-service-model, ia-core-quartz-service-model, ia-core-llm-service-model, ia-core-flyway-service-model, ia-core-security-service |
| Linked OpenSpec change | anotacao-lgpd-dtos |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
