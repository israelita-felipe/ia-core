# Regras de Negócio - Cobertura de Testes - Módulo biblia-service

## Visão Geral
Documenta as regras de negócio para aumento de cobertura de testes no módulo `biblia-service`, conforme exigido pelo ADR-012 e gate JaCoCo.

## Referência
- CDU: CDU100-ElevarCoberturaTestes
- Módulo: biblia-service
- Change: elevar-cobertura-testes

## Regras de Negócio

### TESTE_RN001 - Cobertura Mínima de Branches
- **Descrição:** A cobertura de branches do módulo `biblia-service` deve ser ≥ 85% conforme medição do JaCoCo.
- **Critérios:** Branch coverage < 85% → build falha; branch coverage ≥ 85% → build passa.
- **Severidade:** ERROR (bloqueia o build)
- **Referência CDU:** CDU100-ElevarCoberturaTestes
- **Classe de Implementação:** N/A (métrica agregada)
- **Código da Regra:** TESTE_RN001

### TESTE_RN002 - Rastreabilidade de Testes
- **Descrição:** Todo teste executável criado deve ser rastreável a um Test-Case documentado em `openspec/changes/elevar-cobertura-testes/test-cases/`.
- **Critérios:** Teste sem Test-Case correspondente → não aprovado em code review.
- **Severidade:** WARNING
- **Referência CDU:** CDU100-ElevarCoberturaTestes
- **Classe de Implementação:** N/A
- **Código da Regra:** TESTE_RN002

### TESTE_RN003 - Não Alterar Código de Produção
- **Descrição:** Aumento de cobertura deve ser feito exclusivamente através da criação de novos testes em `src/test/java`, sem modificar código de produção.
- **Critérios:** Arquivos em `src/main/java` modificados → rejeitado.
- **Severidade:** ERROR
- **Referência CDU:** CDU100-ElevarCoberturaTestes
- **Classe de Implementação:** N/A
- **Código da Regra:** TESTE_RN003

### TESTE_RN004 - Padrão de Teste ADR-012
- **Descrição:** Testes devem usar JUnit 5 + Mockito + AssertJ, com nomes em português, `@DisplayName` e `@Nested` quando aplicável.
- **Critérios:** Teste não seguindo padrão → não aprovado em code review.
- **Severidade:** WARNING
- **Referência CDU:** CDU100-ElevarCoberturaTestes
- **Classe de Implementação:** N/A
- **Código da Regra:** TESTE_RN004

## Padrão de Implementação
- Cada classe de teste: `*Test.java` em `src/test/java/com/ia/biblia/service/...`
- Mock de dependências externas com Mockito
- Verificação de exceções com `assertThrows`
- Verificação de interações com `verify`
- Nomes de métodos descritivos em português
