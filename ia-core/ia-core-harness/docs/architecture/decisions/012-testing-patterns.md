---
status: accepted
date: 2026-12-05
decision-makers:
  - Equipe de Arquitetura
consulted:
  - Time de Desenvolvimento
informed:
  - Todos os desenvolvedores do harness
---

# ADR-012: Padrões de Teste Automatizado

## Status

✅ Aceito

## Contexto e Problema

O harness ia-core-harness precisa de uma estratégia consistente para testes automatizados que garanta qualidade, manutenibilidade e cobertura adequada do código.

## Drivers de Decisão

- Framework de testes moderno e amplamente adotado
- Suporte a testes unitários, de integração e E2E
- Integração com ferramentas de cobertura (JaCoCo)
- Suporte a componentes LLM e Spring AI

## Opções Consideradas

### Opção A: JUnit 5 + AssertJ + Mockito + TestContainers

**Prós:**
- JUnit 5 é a versão mais recente e moderna
- Integração nativa com Spring Boot
- Ecossistema maduro e amplamente adotado

**Contras:**
- Curva de aprendizado para equipes vindo de JUnit 4

### Opção B: TestNG + Spock

**Prós:**
- TestNG: Mais features que JUnit 4
- Spock: Excelente para BDD

**Contras:**
- Curva de aprendizado maior
- Menos adotado no ecossistema Spring

## Resultado da Decisão

Adotar **JUnit 5** como framework principal, **AssertJ** para assertions, **Mockito** para mocking e **TestContainers** para testes de integração com banco de dados real.

### Metas de Cobertura

- **Mínimo**: 85% (obrigatório)
- **Alvo**: 90%+
- **Críticos**: 100%

### Estrutura de Testes

- Testes espelham a estrutura `src/main/java`
- Testes em `src/test/java/`
- Test resources em `src/test/resources/`
- Usar classes base do `ia-core-test`

### Organização por Camada (Arquitetura DDD)

| Camada | Cobertura Alvo | Justificativa |
|--------|---------------|---------------|
| Domain Layer | 95%+ | Lógica de negócio crítica |
| Application Layer | 90%+ | Orquestra casos de uso |
| Presentation Layer | 70-80% | Mapeamento HTTP/UI |
| Infrastructure Layer | 70-75% | Código de infraestrutura |

## Consequências

### Positivas

- Estratégia consistente de testes
- Cobertura mensurável via JaCoCo
- Suporte a testes de componentes LLM em três níveis (unitário com mock, integração com Testcontainers, RAG)

### Negativas

- Overhead de configuração inicial
- Testes de LLM têm não-determinismo e latência

## Confirmação de Implementação

- `mvn test jacoco:report -pl <modulo>` executa testes com cobertura
- Relatório em `target/site/jacoco/index.html`
- O `harness-preflight-check` não valida testes diretamente, mas o `openspec-specialist` valida a existência de test-cases antes de aprovar changes

## Referências

1. JUnit 5 User Guide: https://junit.org/junit5/docs/current/user-guide/
2. Mockito Documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html
3. Testcontainers Documentation: https://testcontainers.org/
4. ADR-053: CDU para Documentação de Casos de Uso
5. ADR-054: RN para Regras de Negócio