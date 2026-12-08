# RN: FailFastConstrutor

## Visão Geral
Define a regra de negócio para rejeição de dependências nulas nos construtores de controladores REST e serviços, garantindo fail-fast na inicialização de componentes.

## Referência
- **CDU**: UC-012 (Manter-REST) / UC-053 (Infraestrutura de Testes)
- **Service**: ia-core-rest / ia-core-service
- **Módulo**: ia-core-rest
- **Regra**: RN-FAILFAST

## Regras Implementadas

### RN-FAILFAST - Fail-fast: dependencias nulas rejeitadas no construtor
- **Nome**: Fail-fast: dependências nulas rejeitadas no construtor
- **Descrição**: Garante que dependências injetadas via construtor nunca sejam nulas, utilizando `Objects.requireNonNull` para rejeitar dependências ausentes no momento da construção do componente, evitando falhas silenciosas em tempo de execução.
- **Critérios**:
  - Todas as dependências de construtor devem ser validadas com `Objects.requireNonNull`
  - Dependências nulas devem gerar exceção imediata no construtor
  - Nenhum componente deve ser instanciado com estado inválido (dependência nula)
  - A validação deve ocorrer no momento da construção, não no primeiro uso
- **Severidade**: ERRO
- **Referência CDU**: UC-012-Manter-REST

## Padrão de Implementação
O fail-fast é implementado nos controladores base (ex.: `DefaultBaseController`) e serviços através de chamadas a `Objects.requireNonNull` nos parâmetros do construtor.

## Referências
- ADR-011: Exception Handling Patterns
- Classe: `com.ia.core.rest.control.DefaultBaseController`
- Nível de confiança: 🟢 CONFIRMED (extraído de código existente)
