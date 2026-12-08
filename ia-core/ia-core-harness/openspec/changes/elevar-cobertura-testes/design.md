# Design: Implementação de Testes para Cobertura - biblia-service

## Estratégia de Implementação

### Ordem de Prioridade

As classes serão cobertas na seguinte ordem, maximizando ganho de cobertura por esforço:

1. **Classes com 0% de cobertura de branches** (ganho imediato)
   - `AcpAutoConfiguration` - configuração Spring, branches condicionais
   - `IntegracaoMarketplaceServiceValidator` - validador com lógica condicional
   - Classes de exceção do pacote `llm/acp`

2. **Rules de negócio** (alta cobertura por teste)
   - Cada Rule tem poucos branches (if/else simples)
   - Fácil de testar com cenários de entrada/saída

3. **ContextProvider** (estratégia de dados)
   - Métodos de busca e contexto, poucos branches

4. **Services de baixa cobertura**
   - `AcpClientImpl`, `AcpSessionManager` - mockar dependências externas

### Padrão de Teste

Todos os testes seguem:
- JUnit 5 + Mockito + AssertJ
- Nomes de classes: `*Test.java`
- Nomes de métodos em português com `@DisplayName`
- Uso de `@Nested` para agrupar cenários
- Mock de dependências externas (repositories, clients, services)
- Verificação de exceções com `assertThrows`
- Verificação de chamadas com `verify`

### Mocks Necessários

Para classes de serviço:
- Repositories JPA → Mockito.mock()
- Translator → Mockito.mock()
- Clients externos → Mockito.mock()
- Event publishers → Mockito.mock()

## Arquivos de Teste a Criar (estimativa)

| Classe | Caminho do Teste | Tipo | Branches Esperados |
|--------|-----------------|------|-------------------|
| AcpAutoConfiguration | `.../llm/acp/AcpAutoConfigurationTest.java` | Unitário | 4 branches |
| IntegracaoMarketplaceServiceValidator | `.../marketplace/validators/IntegracaoMarketplaceServiceValidatorTest.java` | Unitário | 1 branch |
| AcpClientImpl | `.../llm/acp/AcpClientImplTest.java` | Unitário | 72 branches |
| AcpSessionManager | `.../llm/acp/AcpSessionManagerTest.java` | Unitário | 8 branches |
| AcpException | `.../llm/acp/AcpExceptionTest.java` | Unitário | 10 branches |

## Estimativa de Esforço

- ~15-20 classes de teste para cobrir as classes críticas de 0%
- Cada classe de teste: 30-60 minutos de implementação
- Total estimado: 1-2 dias de desenvolvimento
