# CDU100 - Elevar Cobertura de Testes - Módulo biblia-service

## Metadados
- **Código:** CDU100
- **Nome:** Elevar Cobertura de Testes
- **Módulo:** biblia-service
- **Camada:** Testes (Qualidade)
- **Ator:** Equipe de Desenvolvimento / Pipeline CI/CD
- **Versão:** 1.0
- **Change Fonte:** elevar-cobertura-testes

## Descrição
Aumentar a cobertura de testes (line e branch) do módulo `biblia-service` para ≥ 85%, atendendo ao gate JaCoCo definido no ADR-012, através da criação de testes unitários para classes com baixa cobertura.

## Pré-condições
- Módulo `biblia-service` compilando com sucesso
- Relatórios JaCoCo disponíveis em `biblia-service/target/site/jacoco/`
- ADR-012, ADR-097, ADR-098 conhecidos e aplicáveis

## Fluxo Principal (Happy Path)
1. Identificar classes com cobertura de branches < 85% via relatório JaCoCo
2. Criar CDU documentando o caso de uso de aumento de cobertura
3. Criar RN documentando as regras de cobertura obrigatórias
4. Criar Test-Cases para cada cenário de teste a ser implementado
5. Implementar testes unitários seguindo ADR-012 (JUnit 5 + Mockito + AssertJ)
6. Executar `./mvnw verify -pl biblia-service` e validar gate JaCoCo
7. Confirmar que cobertura de branches ≥ 85%

## Fluxos Alternativos
- **Alt1: Classe com dependências externas complexas** - Mockar dependências com Mockito
- **Alt2: Classe sem construtor público** - Usar reflexão ou testar via métodos públicos
- **Alt3: Teste falha por exceção inesperada** - Ajustar teste ou abrir issue para código de produção

## Fluxos de Exceção
- **Exc1: Gate JaCoCo ainda falha após implementação** - Identificar classes restantes e criar testes adicionais (iterar até atingir ≥ 85%)
- **Exc2: Build falha por erro de compilação nos testes** - Corrigir testes e re-executar

## Regras de Negócio Aplicadas
- TESTE_RN001: Cobertura mínima de branches ≥ 85%
- TESTE_RN002: Todo teste deve ser rastreável a um Test-Case documentado
- TESTE_RN003: Não alterar código de produção para aumentar cobertura
- TESTE_RN004: Testes devem seguir padrões ADR-012 (JUnit 5 + Mockito + AssertJ)

## Contrato de Saída
- Relatórios JaCoCo mostrando cobertura ≥ 85% para line e branch
- Testes executáveis em `src/test/java` do módulo `biblia-service`
- CDU/RN/Test-Case documentados em `openspec/changes/elevar-cobertura-testes/`

## Requisitos Especiais
- Nenhum teste de integração com banco de dados (TestContainers) neste escopo
- Foco em testes unitários puros e determinísticos
