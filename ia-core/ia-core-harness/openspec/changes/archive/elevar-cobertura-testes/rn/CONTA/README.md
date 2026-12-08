# Regras de Negócio - Módulo Conta (CONTA)

## Visão Geral
Documenta as regras de negócio para validação de contas financeiras no módulo `biblia-service`, camada de regras (rules).

## Referência
- CDU: CDU099-GerenciarConta
- Service: com.ia.biblia.service.conta.ContaService
- DTO: com.ia.biblia.service.conta.dto.ContaDTO

## Regras de Negócio

### CONTA_RN001 - Nome Obrigatório
- **Descrição:** O nome da conta é obrigatório e não pode ser nulo, vazio ou apenas espaços em branco.
- **Critérios:** Nome nulo → erro; nome vazio → erro; nome com apenas espaços → erro; nome válido → sem erro.
- **Severidade:** ERROR
- **Referência CDU:** CDU099-GerenciarConta
- **Classe de Implementação:** `ContaNomeObrigatorioRN001`
- **Código da Regra:** CONTA_RN001

### CONTA_RN002 - Tipo de Conta Válido
- **Descrição:** O tipo de conta deve ser um valor válido do enum TipoConta (BANCARIA ou CONTABIL). Tipo nulo ou DTO nulo gera erro.
- **Critérios:** DTO nulo → erro; tipo nulo → erro; tipo inválido → erro; tipo BANCARIA → sem erro; tipo CONTABIL → sem erro.
- **Severidade:** ERROR
- **Referência CDU:** CDU099-GerenciarConta
- **Classe de Implementação:** `ContaTipoValidoRN002`
- **Código da Regra:** CONTA_RN002

### CONTA_RN003 - Saldo Inicial Maior ou Igual a Zero
- **Descrição:** O saldo inicial da conta deve ser maior ou igual a zero. Se não informado, assume-se zero (regra ignorada). Se negativo, gera erro.
- **Critérios:** DTO nulo → erro; saldoInicial nulo → ignorado (sem erro); saldoInicial negativo → erro; saldoInicial zero → sem erro; saldoInicial positivo → sem erro.
- **Severidade:** ERROR
- **Referência CDU:** CDU099-GerenciarConta
- **Classe de Implementação:** `ContaSaldoInicialMaiorIgualZeroRN003`
- **Código da Regra:** CONTA_RN003

## Padrão de Implementação
- Cada regra implementa `com.ia.core.service.rules.BusinessRule<ContaDTO>`
- Utiliza `com.ia.core.service.translator.Translator` para mensagens i18n
- Utiliza `com.ia.core.service.validators.ValidationResult` para acumular erros
- Utiliza `com.ia.core.service.validators.Severity.ERROR` para erros de negócio
