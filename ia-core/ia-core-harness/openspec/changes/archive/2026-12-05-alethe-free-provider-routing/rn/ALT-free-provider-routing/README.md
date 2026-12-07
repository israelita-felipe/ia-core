# Regras de Negócio - Roteamento Alethe Free

## Visão Geral

Define as restrições de configuração, elegibilidade, delegação e origem de preços para encaminhamento de tarefas pelo Alethe.

## Referência

- **CDU**: [CDU055 - Roteamento Alethe para Modelos Free](../../cdu/CDU055-Roteamento-Alethe-Modelos-Free/README.md)
- **Service**: Roteamento de tarefas do harness (a implementar)
- **Módulo**: ia-core-harness

## Regras de Negócio

### ALT_001 - ConfiguracaoGlobalAlethe
- **Nome**: Configuração Global Alethe
- **Descrição**: Toda tarefa usa a configuração GLOBAL do Alethe, resolvida sob `${XDG_CONFIG_HOME}/alethe` ou `~/.config/alethe` quando XDG_CONFIG_HOME não está definido.
- **Critérios**:
  - Resolver pelo XDG quando definido; usar o caminho padrão caso contrário.
  - Nunca usar uma cópia específica de provedor ou workspace.
  - Se a configuração global não estiver disponível, não recorrer a cópia local.
- **Severidade**: ERRO
- **Referência CDU**: CDU055, fluxos [ALT_001]

### ALT_002 - ModelosFreePermitidos
- **Nome**: Modelos Free Permitidos
- **Descrição**: Somente Kilo `kilo-auto/free` e Junie `junie-lite` podem ser destinos elegíveis.
- **Critérios**:
  - Aceitar `kilo-auto/free` para Kilo.
  - Aceitar `junie-lite` para Junie.
  - Não despachar qualquer outro modelo/provedor.
- **Severidade**: ERRO
- **Referência CDU**: CDU055, fluxos [ALT_002]

### ALT_003 - SelecaoDeDestinoPeloAlethe
- **Nome**: Seleção de Destino pelo Alethe
- **Descrição**: Alethe escolhe provedor e modelo para cada tarefa, incluindo cada subtarefa aninhada.
- **Critérios**:
  - O worker chamador não fixa provedor nem modelo.
  - Cada subtarefa é selecionada pelo Alethe entre os destinos aprovados.
- **Severidade**: ERRO
- **Referência CDU**: CDU055, fluxos [ALT_003]

### ALT_004 - DelegacaoAninhadaLimitadaEAguardada
- **Nome**: Delegação Aninhada Limitada e Aguardada
- **Descrição**: Permitir no máximo uma camada Alethe aninhada e exigir que o pai aguarde o resultado.
- **Critérios**:
  - A tarefa pai pode delegar uma subtarefa.
  - A subtarefa não pode iniciar nova delegação Alethe.
  - O pai não prossegue nem retorna antes do resultado da subtarefa.
- **Severidade**: ERRO
- **Referência CDU**: CDU055, fluxos [ALT_004]

### ALT_005 - PrecoComFonteAutoritativa
- **Nome**: Preço com Fonte Autoritativa
- **Descrição**: Atualizar preço do modelo free Kilo pelo catálogo público Kilo, sem inventar API de preço Junie.
- **Critérios**:
  - Refresh do Kilo usa o catálogo público do modelo.
  - Não chamar nem alegar API de preço Junie não definida.
  - Se o catálogo Kilo estiver indisponível, não fabricar preço.
- **Severidade**: ERRO
- **Referência CDU**: CDU055, fluxos [ALT_005]

### ALT_006 - ClassificacaoObrigatoriaAntesDoDespacho
- **Nome**: Classificação Obrigatória Antes do Despacho
- **Descrição**: Classificar cada tarefa e subtarefa como `baixa`, `media`, `alta` ou `critica` antes de encaminhá-la ao Alethe global e incluir a classificação no brief.
- **Critérios**:
  - Não despachar uma tarefa sem uma classificação permitida.
  - Classificar novamente cada subtarefa antes do despacho aninhado.
  - Usar a classificação para informar o planejamento, nunca para fixar provider, modelo ou esforço.
- **Severidade**: ERRO
- **Referência CDU**: CDU055, fluxo principal 1

## Padrão de Implementação

Exemplo ilustrativo do padrão `BusinessRule<T>` (ADR-018/ADR-019); tipos concretos são definidos na implementação, não por este exemplo:

```java
public class ApprovedFreeModelRule implements BusinessRule<RouteDTO> {
    @Override
    public String getCode() {
        return "ALT_002";
    }

    @Override
    public String getName() {
        return "Modelos Free Permitidos";
    }

    @Override
    public String getDescription() {
        return "Aceita somente os modelos free aprovados.";
    }

    @Override
    public void validate(RouteDTO route, ValidationResult result) {
        // A regra valida Kilo kilo-auto/free ou Junie junie-lite.
    }
}
```

## Referências

- CDU055 - Roteamento Alethe para Modelos Free.
- ADR-012 - Padrões de Teste Automatizado.
- ADR-018 - Business Rule Chain Pattern.
- ADR-019 - Service Validator Pattern.
- ADR-053 - Documentação de Casos de Uso.
- ADR-054 - Documentação de Regras de Negócio.