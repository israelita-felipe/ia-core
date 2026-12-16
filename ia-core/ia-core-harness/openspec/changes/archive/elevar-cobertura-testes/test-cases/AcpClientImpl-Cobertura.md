# Test-Case: AcpClientImpl - Cobertura de Branches

## Metadados
- **ID:** TC-ACP-002
- **Classe:** com.ia.biblia.service.llm.acp.AcpClientImpl
- **Caminho:** biblia-service/src/main/java/com/ia/biblia/service/llm/acp/AcpClientImpl.java
- **Caminho do Teste:** biblia-service/src/test/java/com/ia/biblia/service/llm/acp/AcpClientImplTest.java
- **Referência CDU:** CDU100-ElevarCoberturaTestes
- **Referência RN:** TESTE_RN001, TESTE_RN002, TESTE_RN003, TESTE_RN004
- **Tipo:** Unitário
- **Prioridade:** Alta (branches cobertos: 19/72 = 26%)

## Cenário
Verificar que os métodos de `AcpClientImpl` são exercitados por testes, incluindo caminhos de erro (ProcessBuilder falhando, exceções de conexão, timeouts), aumentando a cobertura de branches.

## Pré-condições
- Classe `AcpClientImpl` disponível no classpath
- ProcessBuilder pode ser mockado ou o binário `kilo` não precisa existir (testar exceção)
- Framework JUnit 5 + Mockito + AssertJ disponível

## Passos
1. Instanciar `AcpClientImpl` com `LlmModuleProperties.Acp` mockado
2. Testar método `configure()` com `enabled = true` (falha esperada: binário `kilo` não existe)
3. Testar método `configure()` com `enabled = false` (caminho sem exceção)
4. Testar método `sendRequest()` com request válido
5. Testar método `initialize()`, `newSession()`, `prompt()`, `closeSession()`, `listSessions()`, `isHealthy()`, `shutdown()`
6. Testar caminhos de erro: exceções em métodos de resposta

## Resultado Esperado
- Todos os métodos executados sem exceção não esperada
- Caminhos de erro (exceções) exercitados
- Cobertura de branches da classe aumenta significativamente
- Teste passa sem falhas

## Dados de Teste
- `LlmModuleProperties.Acp` com `enabled = true` e `enabled = false`
- Mocks para dependências de Process e ProcessBuilder

## Rastreabilidade
- CDU: CDU100-ElevarCoberturaTestes (Fluxo Principal, passo 5)
- RN: TESTE_RN001 (cobertura ≥ 85%), TESTE_RN003 (não alterar produção)
