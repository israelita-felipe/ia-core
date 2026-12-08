# Tasks: Implementação de Testes para Cobertura - biblia-service

## Tarefas da Change

### Fase 1: Classes com 0% de cobertura de branches (Ganho Imediato)

- [ ] T-001: Criar teste para `AcpAutoConfiguration` (llm/acp)
- [ ] T-002: Criar teste para `IntegracaoMarketplaceServiceValidator` (marketplace/validators)
- [ ] T-003: Criar teste para `AcpClientImpl` (llm/acp) - mockar ProcessBuilder
- [ ] T-004: Criar teste para `AcpSessionManager` (llm/acp)
- [ ] T-005: Criar teste para `AcpException` (llm/acp)

### Fase 2: Classes de exceção e configuração (Baixa cobertura)

- [ ] T-006: Criar teste para `AcpAuthenticationException` (llm/acp)
- [ ] T-007: Criar teste para `AcpConnectionException` (llm/acp)
- [ ] T-008: Criar teste para `AcpSessionNotFoundException` (llm/acp)
- [ ] T-009: Criar teste para `AcpToolExecutionException` (llm/acp)
- [ ] T-010: Criar teste para `AcpProperties` (llm/acp)

### Fase 3: Rules e Validators de baixa cobertura

- [ ] T-011: Criar teste para regras de negócio do módulo conta (CONTA_RN001, RN002, RN003)
- [ ] T-012: Criar teste para validators de marketplace
- [ ] T-013: Criar teste para ContextProviders de baixa cobertura

### Fase 4: Serviços críticos

- [ ] T-014: Criar teste para `EventoService` - cenários de exclusão e salvamento
- [ ] T-015: Criar teste para `PessoaService` - validações de CPF e dados

### Fase 5: Verificação de Coverage

- [ ] T-016: Executar `./mvnw verify -pl biblia-service` e verificar JaCoCo
- [ ] T-017: Adicionar testes adicionais se coverage < 85%

## Definição de Pronto (DoD)

- Cada classe de teste implementada e compilando
- Todos os testes passando (0 falhas, 0 erros)
- Cobertura de branches do módulo ≥ 85%
- Cada teste rastreável a um Test-Case em `test-cases/`
