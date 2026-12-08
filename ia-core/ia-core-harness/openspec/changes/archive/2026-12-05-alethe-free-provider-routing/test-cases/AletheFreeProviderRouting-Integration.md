# Test-Cases - Roteamento Alethe Free

## Visão Geral

Validação de integração/contrato do roteamento de tarefas no harness, incluindo origem da configuração, modelos elegíveis, delegação e dados de preço.

## Conformidade com ADR-012

- **Classe de Teste Base**: a definir na implementação, conforme padrão de testes do harness.
- **Referências CDU**: [CDU055 - Roteamento Alethe para Modelos Free](../cdu/CDU055-Roteamento-Alethe-Modelos-Free/README.md).
- **Tipo de Teste**: Integração/contrato; cenários automatizáveis com configuração e resposta de catálogo controladas.
- **Padrões de Teste**: JUnit 5, AssertJ/Mockito conforme ADR-012; não depender de serviço público ao executar os testes.

## Cenários de Teste

### 0. Classificar cada despacho — [ALT_006]

**Dado** uma tarefa ou subtarefa a ser delegada  
**Quando** o brief é preparado para o Alethe global  
**Então** ele contém uma classificação permitida (`baixa`, `media`, `alta` ou `critica`) sem fixar provider, modelo ou esforço.

**Casos de borda:**
- **0.1** Despacho sem classificação é bloqueado.
- **0.2** Toda subtarefa recebe classificação própria antes de seu despacho.

**Referência RN:** ALT_006

### 1. Resolver exclusivamente a configuração global — [ALT_001]

**Dado** `XDG_CONFIG_HOME` definido, arquivos globais e cópias locais de provedor/workspace disponíveis  
**Quando** uma tarefa for encaminhada  
**Então** o roteamento usa `${XDG_CONFIG_HOME}/alethe` e ignora as cópias.

**Casos de borda:**
- **1.1** Sem `XDG_CONFIG_HOME`, usa `~/.config/alethe`.
- **1.2** Sem configuração global, não faz fallback para cópia de provedor/workspace.

**Referência RN:** ALT_001

### 2. Restringir os modelos elegíveis — [ALT_002]

**Dado** um destino selecionado pelo roteador  
**Quando** o destino for Kilo `kilo-auto/free` ou Junie `junie-lite`  
**Então** o destino é aceito.

**Casos de borda:**
- **2.1** Outro modelo Kilo é rejeitado.
- **2.2** Outro modelo Junie ou outro provedor/modelo é rejeitado.

**Referência RN:** ALT_002

### 3. Deixar seleção de provedor/modelo ao Alethe — [ALT_003]

**Dado** uma tarefa sem provedor/modelo fixado pelo worker  
**Quando** ela é roteada, inclusive como subtarefa  
**Então** Alethe escolhe um destino permitido para cada tarefa independentemente.

**Casos de borda:**
- **3.1** Verificar que o chamador não injeta uma escolha de provedor/modelo.
- **3.2** A seleção da tarefa pai não é herdada como escolha forçada pela subtarefa.

**Referência RN:** ALT_003

### 4. Limitar a delegação aninhada e aguardar — [ALT_004]

**Dado** um worker pai que delega uma subtarefa pelo Alethe  
**Quando** a subtarefa está em execução  
**Então** o pai aguarda o resultado antes de continuar ou retornar.

**Casos de borda:**
- **4.1** Uma tentativa de terceira camada não é despachada.
- **4.2** O pai não conclui antes do resultado da subtarefa.

**Referência RN:** ALT_004

### 5. Atualizar preços somente de fonte definida — [ALT_005]

**Dado** uma atualização de preço do modelo Kilo `kilo-auto/free`  
**Quando** o refresh for executado  
**Então** o preço vem do catálogo público do Kilo.

**Casos de borda:**
- **5.1** Catálogo indisponível não resulta em preço fabricado.
- **5.2** Junie `junie-lite` não provoca chamada ou alegação de API de preços Junie inventada.

**Referência RN:** ALT_005

## Fluxo do Teste

1. Preparar configuração global controlada para caminho XDG e para o caminho padrão, além de cópias locais sentinela.
2. Submeter tarefa e conferir configuração utilizada, destino aprovado e rejeição de modelos não permitidos.
3. Verificar que o contrato de despacho bloqueia brief sem classificação e exige classificação própria em cada subtarefa.
4. Simular uma subtarefa, verificar seleção Alethe, bloqueio do pai até o retorno e recusa de nova delegação.
5. Simular dados do catálogo público Kilo e ausência de catálogo; confirmar que nenhum endpoint Junie é consultado ou inventado.