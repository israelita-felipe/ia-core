# Design: Anotação LGPD das classes de DTO

## Contexto

As anotações LGPD (`com.ia.core.security.model.lgpd.annotations`) são lidas pelo
`LgpdAnnotationScanner` (ia-core-security-service), que percorre a classe do valor
auditado e suas superclasses procurando anotações em campos e no próprio tipo.
Esse resultado alimenta o `LgpdAuditService.log(AuditContext)`, que decide se grava
`LgpdAuditAccess` e com qual base legal.

No fluxo de CRUD seguro (`SaveSecuredBaseService`/`DeleteSecuredBaseService`), o
`AuditContext` carrega **DTOs** (`oldValue`/`newValue`). Ou seja, a classe efetivamente
varrida pelo scanner é o DTO.

## Decisão: anotar DTOs de serviço (primário), entidades JPA apenas como fallback

### D-01: DTO/serviço é o local primário

- **É o que o scanner vê**: o contexto de auditoria transporta o DTO; anotações
  apenas na entidade nunca seriam detectadas no fluxo atual.
- **É a fronteira do dado**: o DTO descreve o dado pessoal que cruza a API/camada de
  serviço; a anotação documenta exposição, finalidade e base legal no contrato.
- **Desacopla domínio de conformidade**: a entidade JPA é detalhe de persistência,
  compartilhada por vários contextos; não deve carregar metadados de tratamento.
- **Versionamento**: mudanças de exposição acompanham a evolução do DTO.
- **Já é a diretriz da spec vigente**: `lgpd-logoperation-reconciliacao` define
  "Estratégia DTOs-primeiro (D-07)" e "Entidades JPA como Fallback (D-07b)".

### D-02: Entidade JPA somente quando não houver DTO que exponha o dado

Exemplos: `LgpdConsent.personalData`, `LgpdForgettablePayload.personalDataJson`,
`LgpdSubjectKey.dataSubjectId`. Nesses casos não existe DTO público do dado, então a
anotação vai na entidade (fallback documentado em D-07b).

### D-03: Anotação em campo, não no tipo, sempre que possível

O scanner já suporta tipo e campo; a anotação de campo (`@LgpdPersonalData`,
`@LgpdLegalBasis`, etc.) dá granularidade, permite validar categoria/base legal por
atributo e evita marcar o DTO inteiro como pessoal quando só um campo é.

### D-04: Aplicar em DTOs de resposta, requisição e filtro

Dados pessoais aparecem nos três formatos: resposta (exposição), entrada
(gravação) e filtro de busca (consulta por CPF/telefone). Todos devem ser anotados
quando carregarem o dado.

### D-05: Local das classes e das anotações

- Os DTOs permanecem nos módulos `ia-core-*-service-model`.
- As anotações permanecem em `ia-core-security-model`
  (`com.ia.core.security.model.lgpd.annotations`), sem mover para o módulo de serviço.
- Herança: anotar o campo na classe que o declara; o scanner já resolve a hierarquia.

## Alternativas rejeitadas

- **Anotar somente entidades JPA**: não funciona no fluxo de auditoria atual (o
  scanner recebe DTOs) e acopla conformidade ao modelo de persistência.
- **Anotar DTO e entidade simultaneamente**: duplica a fonte de verdade e pode gerar
  dois registros LGPD para o mesmo tratamento.
- **Anotar no tipo do DTO em vez do campo**: menos preciso e impede mapear base legal
  por atributo.

## Riscos e mitigação

| Risco | Mitigação |
|-------|-----------|
| Excesso de registros LGPD por anotação indevida | Inventário por DTO e revisão da categoria/base legal antes de anotar |
| DTO anotado mas não usado na auditoria | Testes do scanner por DTO e cenário de auditoria do CRUD seguro |
| Duplicidade DTO/entidade | Checklist de revisão: se o DTO expõe, a entidade não repete |
