# Test-Case: AcpAutoConfiguration - Cobertura de Branches

## Metadados
- **ID:** TC-ACP-001
- **Classe:** com.ia.biblia.service.llm.acp.AcpAutoConfiguration
- **Caminho:** biblia-service/src/main/java/com/ia/biblia/service/llm/acp/AcpAutoConfiguration.java
- **Caminho do Teste:** biblia-service/src/test/java/com/ia/biblia/service/llm/acp/AcpAutoConfigurationTest.java
- **Referência CDU:** CDU100-ElevarCoberturaTestes
- **Referência RN:** TESTE_RN001, TESTE_RN002, TESTE_RN003, TESTE_RN004
- **Tipo:** Unitário
- **Prioridade:** Alta (0% cobertura de branches)

## Cenário
Verificar que a classe de configuração Spring `AcpAutoConfiguration` pode ser instanciada e seus métodos são cobertos por testes, aumentando a cobertura de branches de 0% para ≥ 85%.

## Pré-condições
- Classe `AcpAutoConfiguration` disponível no classpath
- Dependências `AcpClient` e `AcpSessionManager` podem ser mockadas
- Framework JUnit 5 + Mockito + AssertJ disponível

## Passos
1. Instanciar `AcpAutoConfiguration` com `new AcpAutoConfiguration()`
2. Chamar método `init()` e verificar execução sem exceção
3. Chamar método `acpClient(LlmConfigurationProvider)` com mock de `LlmConfigurationProvider`
4. Chamar método `acpSessionManager(AcpClient, LlmConfigurationProvider)` com mocks
5. Chamar método `shutdown()` e verificar execução sem exceção

## Resultado Esperado
- Todas as instâncias criadas com sucesso
- Todos os métodos executados sem exceção não esperada
- Cobertura de branches da classe aumenta de 0% para ≥ 85%
- Teste passa sem falhas

## Dados de Teste
- `LlmConfigurationProvider` mockado com valores padrão
- `AcpClient` mockado

## Rastreabilidade
- CDU: CDU100-ElevarCoberturaTestes (Fluxo Principal, passo 5)
- RN: TESTE_RN001 (cobertura ≥ 85%), TESTE_RN003 (não alterar produção)
