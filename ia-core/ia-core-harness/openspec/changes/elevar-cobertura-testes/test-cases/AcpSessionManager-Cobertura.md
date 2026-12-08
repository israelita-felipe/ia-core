# Test-Case: AcpSessionManager - Cobertura de Branches

## Metadados
- **ID:** TC-ACP-003
- **Classe:** com.ia.biblia.service.llm.acp.AcpSessionManager
- **Caminho:** biblia-service/src/main/java/com/ia/biblia/service/llm/acp/AcpSessionManager.java
- **Caminho do Teste:** biblia-service/src/test/java/com/ia/biblia/service/llm/acp/AcpSessionManagerTest.java
- **Referência CDU:** CDU100-ElevarCoberturaTestes
- **Referência RN:** TESTE_RN001, TESTE_RN002, TESTE_RN003, TESTE_RN004
- **Tipo:** Unitário
- **Prioridade:** Alta (branches cobertos: 2/8 = 25%)

## Cenário
Verificar que os métodos de gerenciamento de sessão do `AcpSessionManager` são exercitados, incluindo criação, obtenção, fechamento, limpeza de sessões expiradas e contagem de sessões ativas.

## Pré-condições
- Classe `AcpSessionManager` disponível no classpath
- `AcpClient` mockado
- Framework JUnit 5 + Mockito + AssertJ disponível

## Passos
1. Instanciar `AcpSessionManager` com `AcpClient` mockado
2. Chamar `getOrCreateSession(sessionId, supplier)` - sessão não existente
3. Chamar `getOrCreateSession(sessionId, supplier)` - sessão já existente (retorna da cache)
4. Chamar `getSession(sessionId)` - sessão existente
5. Chamar `getSession(sessionId)` - sessão não existente (retorna null)
6. Chamar `closeSession(sessionId)`
7. Chamar `closeAllSessions()`
8. Chamar `cleanupExpiredSessions(timestamp)` - sessões expiradas
9. Chamar `getActiveSessionCount()`

## Resultado Esperado
- Todas as operações de sessão funcionam corretamente
- Caminhos de cache hit/miss exercitados
- Cobertura de branches da classe aumenta de 25% para ≥ 85%
- Teste passa sem falhas

## Dados de Teste
- IDs de sessão: "sessao-1", "sessao-2", "sessao-inexistente"
- Timestamps para teste de expiração

## Rastreabilidade
- CDU: CDU100-ElevarCoberturaTestes (Fluxo Principal, passo 5)
- RN: TESTE_RN001 (cobertura ≥ 85%), TESTE_RN003 (não alterar produção)
