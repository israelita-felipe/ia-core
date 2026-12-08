# CDU099 - Gerenciar Conta

## Metadados
- **Código:** CDU099
- **Nome:** Gerenciar Conta
- **Módulo:** biblia-service
- **Camada:** Service / Rule
- **Ator:** Usuário do Sistema / Serviço de Conta
- **Versão:** 1.0

## Descrição
Cadastro e validação de contas financeiras (bancárias e contábeis), incluindo validação de nome obrigatório, tipo válido e saldo inicial não negativo.

## Pré-condições
- ContaDTO instanciado com campos nome, tipo e saldoInicial
- Tradutor (Translator) disponível para mensagens de erro

## Fluxo Principal (Happy Path)
1. Usuário informa nome válido (3-100 caracteres), tipo válido (BANCARIA ou CONTABIL) e saldo inicial >= 0
2. Sistema valida nome obrigatório (CONTA_RN001) — resultado válido
3. Sistema valida tipo válido (CONTA_RN002) — resultado válido
4. Sistema valida saldo inicial >= 0 (CONTA_RN003) — resultado válido
5. Conta é aceita para cadastro

## Fluxos Alternativos
- **Alt1: Nome nulo ou vazio** — CONTA_RN001 retorna erro "conta.rule.nome.obrigatorio"
- **Alt2: Tipo nulo ou inválido** — CONTA_RN002 retorna erro "conta.rule.tipo.valido"
- **Alt3: Saldo inicial negativo** — CONTA_RN003 retorna erro "conta.rule.saldo.inicial.maior.igual.zero"

## Regras de Negócio Aplicadas
- CONTA_RN001: Nome obrigatório
- CONTA_RN002: Tipo de conta válido
- CONTA_RN003: Saldo inicial maior ou igual a zero

## Contrato de Saída
- ValidationResult com ou without errors de nível ERROR
