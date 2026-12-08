# RN: ServiceValidator

## Visão Geral
Define a regra de negócio para validação dinâmica e componível de DTOs antes de operações de persistência, utilizando o padrão Service Validator com registro dinâmico de validadores e integração com Jakarta Validation e Business Rules.

## Referência
- **CDU**: CDU-SV-004 (ClasseServiceValidator)
- **Service**: ia-core-service
- **Módulo**: ia-core-service
- **Regra**: RN-VALIDATOR

## Regras Implementadas

### RN-VALIDATOR - ServiceValidator registra HasValidation e executa BusinessRuleChain
- **Nome**: ServiceValidator registra HasValidation e executa BusinessRuleChain
- **Descrição**: Garante que os serviços de domínio utilizem um ServiceValidator para registrar validadores dinâmicos (HasValidation), executar BusinessRuleChain e integrar com Jakarta Validation e regras de negócio customizadas.
- **Critérios**:
  - O ServiceValidator deve permitir registro dinâmico de validadores
  - Validadores temporários devem ser suportados com limpeza automática (try-with-resources)
  - A execução deve integrar Jakarta Validation com Business Rules
  - Erros de múltiplas fontes devem ser acumulados em um resultado unificado
  - DTOs devem ser validados antes de qualquer operação de persistência
- **Severidade**: ERRO
- **Referência CDU**: CDU-SV-004-ClasseServiceValidator

## Padrão de Implementação
O padrão Service Validator é implementado na classe `ServiceValidator` (ia-core-service), com suporte a validadores dinâmicos, temporários e integração com BusinessRuleChain.

## Referências
- ADR-202: Padrão Service Validator
- ADR-019: Usar Service Validator Pattern para Validações de Serviço
- Classe: `com.ia.core.service.validators.ServiceValidator`
- Interface: `com.ia.core.service.validators.HasValidation`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
