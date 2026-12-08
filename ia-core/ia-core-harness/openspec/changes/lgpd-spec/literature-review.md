# Literature Review — Change lgpd-spec

## Resumo Executivo

Esta revisão de literatura fundamenta a especificação da change `lgpd-spec`, que propõe um módulo de compliance LGPD (Lei Geral de Proteção de Dados — Lei 13.709/2018) para o framework ia-core, seguindo o padrão de 5 camadas (model, service-model, service, rest, view).

A revisão consolida 5 artigos arXiv (2024-2026) sobre técnicas de anonimização, consent management, privacy engineering, e revogação de consentimento, além de documentação oficial do Spring Boot 4 / Spring Framework 7 / Java 25.

**Conclusão principal**: A change está tecnicamente bem fundamentada, mas apresenta gaps importantes que devem ser corrigidos antes da implementação, especialmente em torno de: (1) estratégias formais de anonimização baseadas em k-anonimato/generalização (não apenas remoção de campos), (2) modelo de consentimento alinhado ao ISO/IEC TS 27560:2023, (3) propagação de revogação a terceiros (gap crítico identificado em 74% dos sites auditados), e (4) integração com o módulo de segurança existente (ContextRegistry, LogOperationService) em vez de criar componentes do zero.

## Fontes Consultadas

| Fonte | Tipo | Ano | Relevância |
|-------|------|-----|------------|
| arXiv:2507.18360 | Artigo acadêmico | 2025 | Técnicas de anonimização para LGPD/GDPR |
| arXiv:2608.11454 | Artigo acadêmico | 2026 | RE para LGPD com LLM + RAG |
| arXiv:2405.04528 | Artigo acadêmico | 2024 | ISO/IEC TS 27560:2023 Consent Records |
| arXiv:2606.23696 | SLR | 2026 | Privacy Engineering systematic review |
| arXiv:2411.15414 | Artigo acadêmico | 2025 | Consent revocation compliance audit |
| Spring Boot 4 / Spring Framework 7 / Java 25 | Documentação oficial | 2025-2026 | Stack tecnológica do framework |

## Achados Principais

### 1. Técnicas de Anonimização (arXiv:2507.18360)

O artigo analisa agregação, generalização, perturbação e k-anonimato aplicados a datasets com dados pessoais e sensíveis. Conclusão: a mera remoção de dados pessoais não garante anonimização conforme LGPD; técnicas formais são essenciais, especialmente quando dados são compartilhados com terceiros.

**Implicação para a change**: A estratégia `CRYPTO_SHRED` e `ANONYMIZE` propostas no UC-LGPD-003 devem ser implementadas com técnicas formais (k-anonimato, generalização, perturbação), não apenas remoção simplista de campos. A entidade `LgpdForgettablePayload` deve armazenar metadados suficientes para permitir reidentificação controlada quando necessário.

### 2. Consent Records — ISO/IEC TS 27560:2023 (arXiv:2405.04528)

O padrão define modelo estruturado para registros de consentimento com campos como: dataSubject, dataController, dataProcessor, jurisdiction, applicableLaw, legalBasis, process, purpose, personalData, storageCondition, notice, impactAssessment, involvementControl, rights, consentStatus, hasIndicationMethod, hasIndicationAtTime.

**Implicação para a change**: A entidade `LgpdConsent` proposta deve seguir esta estrutura canônica para garantir interoperabilidade e rastreabilidade. Atualmente, a spec menciona apenas "consentimento com versão e propósito" — precisa ser expandida para incluir todos os campos obrigatórios do padrão.

### 3. Revogação de Consentimento (arXiv:2411.15414)

Auditoria de 74% dos sites revela que terceiros que receberam consentimento não são informados da revogação, levando a processamento ilegal de dados. A revogação deve ser comunicada de forma consistente e uniforme a todos os processadores.

**Implicação para a change**: O UC-LGPD-001 (fluxo alternativo de revogação) deve incluir mecanismo de notificação de revogação a terceiros/processadores. Atualmente, a spec apenas menciona "sistema interrompe o tratamento" — precisa incluir propagação de revogação.

### 4. Privacy Engineering (arXiv:2606.23696)

SLR identifica privacy tactics (anonymize, aggregate, log) bound a componentes como gateways, data stores e API facades, e pattern repositories com decision records para seleção auditável de padrões de privacidade. Data Subject Rights Management inclui end-to-end rights operations (consent, access, deletion, portability).

**Implicação para a change**: O módulo de auditoria (`LgpdAuditAccess`) e eliminação (`LgpdErasureService`) devem seguir esses padrões de privacy engineering, com decision records para seleção de estratégias de anonimização.

### 5. RE para LGPD com LLM + RAG (arXiv:2608.11454)

Artigo propõe artefato baseado em RAG com Few-Shot Prompting e Chain-of-Thought para auxiliar na elicitação de requisitos LGPD, gerando User Stories e Acceptance Test Scenarios que garantam Privacy by Design desde o início.

**Implicação para a change**: Pode ser usado para gerar automaticamente CDUs, RNs e TCs de LGPD a partir do texto da Lei 13.709/2018 e diretrizes da ANPD, garantindo cobertura completa dos artigos da lei.

### 6. Stack Tecnológica (Spring Boot 4 / Java 25)

Spring Boot 4 (GA Nov 2025) introduz modularização do autoconfigure, Jackson 3, versionamento de API REST, resilience built-in, JSpecify null safety, suporte a AOT/GraalVM. Java 25 traz scoped values, pattern matching improvements, crypto API improvements.

**Implicação para a change**: Os módulos `ia-core-lgpd-*` devem usar records para DTOs, RestClient para chamadas externas, Flyway para migrações, OpenTelemetry para observabilidade, e seguir os ADRs existentes (TSID, @SuperBuilder, Business Rule Chain, Service Validator, Translator).

## Gaps Identificados

| Gap | Descrição | Severidade | Artigo Fonte |
|-----|-----------|------------|--------------|
| G-001 | Estratégias de anonimização não especificadas tecnicamente (apenas nomes: DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED) | Alta | arXiv:2507.18360 |
| G-002 | Modelo de consentimento não segue ISO/IEC TS 27560:2023 (campos obrigatórios ausentes) | Alta | arXiv:2405.04528 |
| G-003 | Falta mecanismo de propagação de revogação a terceiros/processadores | Crítica | arXiv:2411.15414 |
| G-004 | Não há integração com módulo de segurança existente (ContextRegistry, LogOperationService) | Média | Código existente |
| G-005 | Não há decision records para seleção de estratégias de privacidade | Baixa | arXiv:2606.23696 |
| G-006 | Não há uso de RAG/LLM para derivação de requisitos a partir da Lei 13.709/2018 | Baixa | arXiv:2608.11454 |

## Recomendações para a Spec

1. **Especificar técnicas formais de anonimização** para cada estratégia (k-anonimato para ANONYMIZE, destruição de chave para CRYPTO_SHRED, bloqueio reversível para BLOCK).
2. **Expandir entidade LgpdConsent** com campos do ISO/IEC TS 27560:2023 (legalBasis, jurisdiction, storageCondition, consentStatus, indicationMethod, indicationAtTime).
3. **Adicionar componente de propagação de revogação** (RevocationPropagationService) que notifica terceiros quando um consentimento é revogado.
4. **Integrar com LogOperationService existente** para auditoria LGPD em vez de criar LgpdAuditAccess do zero.
5. **Adicionar Privacy Decision Records** para documentar seleção de estratégias de anonimização por tipo de dado.
6. **Considerar RAG/LLM** para derivação automática de CDUs/RNs/TCs a partir do texto da LGPD.

## Validação contra Código Atual

O código atual não possui nenhum módulo `ia-core-lgpd-*`. Os seguintes componentes existentes podem ser reaproveitados:

| Componente existente | Localização | Reaproveitamento na lgpd-spec |
|---------------------|-------------|-------------------------------|
| ContextRegistry | ia-core-security-service | Contexto de consentimento e auditoria |
| LogOperationService | ia-core-security-service/log/operation | Base para LgpdAuditAccess |
| BaseEntity + TSID + @SuperBuilder + @HasVersion | ia-core-model | Padrão de entidade para LgpdConsent, LgpdAuditAccess, etc. |
| Business Rule Chain (ADR-018) | Regras de negócio | Validações de consentimento, eliminação, transferência |
| Service Validator (ADR-019) | Validação de serviços | Validação dinâmica de dados LGPD |
| Translator (ADR-003) | Internacionalização | Mensagens lgpd.* (pt_BR/en_US) |
| CoreRestControllerAdvice | ia-core-rest | Tratamento de erros LGPD |

**Não há conflitos** com o código atual — a change propõe novos módulos que seguem os mesmos padrões estabelecidos.
