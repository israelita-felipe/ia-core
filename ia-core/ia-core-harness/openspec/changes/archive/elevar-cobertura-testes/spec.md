# Spec: Elevar Cobertura de Testes - Módulo biblia-service

## Objetivo

Aumentar a cobertura de testes (line e branch) do módulo `biblia-service` para ≥ 85%, atendendo ao gate do JaCoCo definido no ADR-012 e eliminando a falha de build no módulo.

## Contexto

O módulo `biblia-service` falha no gate JaCoCo com:
- **Line coverage**: 71.1% (mínimo 85%)
- **Branch coverage**: 58.8% (mínimo 85%)

As classes com maior déficit de cobertura incluem:
- Camada de regras de negócio (Rules) - 60 classes, 888 linhas não cobertas
- MapperImpl (MapStruct gerado) - 54 classes, 1981 linhas não cobertas
- ContextProvider - 25 classes, 572 linhas não cobertas
- Specification - 3 classes, 152 linhas não cobertas
- Validator - 22 classes, 55 linhas não cobertas
- Outros (services, configs, jobs) - 137 classes, 1447 linhas não cobertas

## Escopo

### Incluído
- Criação de testes unitários em `src/test/java` para classes de baixa cobertura no módulo `biblia-service`
- Foco em classes puras e determinísticas: ContextProvider, Rules, Specification, Validators
- Testes para serviços de baixa cobertura (ex: AcpAutoConfiguration, AcpClientImpl, AcpSessionManager)

### Excluído
- Não alterar código de produção
- Não reduzir thresholds do JaCoCo
- Não excluir classes do gate
- Não modificar ADRs
- Testes de integração (TestContainers) - fora do escopo desta change

## Critérios de Aceitação

1. `./mvnw verify -pl biblia-service` passa sem falha de cobertura JaCoCo
2. Branch coverage ≥ 85% em `biblia-service`
3. Line coverage ≥ 85% em `biblia-service`
4. Todos os testes seguem ADR-012 (JUnit 5 + Mockito + AssertJ, nomes em português, `@Nested`/`@DisplayName`)
5. Cada teste é rastreável a um Test-Case documentado em `openspec/changes/elevar-cobertura-testes/test-cases/`

## Rastreabilidade

- ADR-012: Padrões de Teste Automatizado (cobertura mínima 85%)
- ADR-097: TDD guiado por Test-Cases em changes OpenSpec
- ADR-098: Ciclo de Implementação de Agentes (cobertura ≥ 85%)
