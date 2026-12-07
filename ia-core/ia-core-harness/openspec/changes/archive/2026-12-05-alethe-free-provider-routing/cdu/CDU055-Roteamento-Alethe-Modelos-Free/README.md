# CDU055 - Roteamento Alethe para Modelos Free

## 1. Metadados

| Campo | Valor |
|---|---|
| Nome do CDU | Roteamento Alethe para Modelos Free |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Autor | OpenSpec change `alethe-free-provider-routing` |
| Status | Proposed |
| Módulos Alvo | ia-core-harness |
| Dependências | Configuração GLOBAL do Alethe e catálogo público de modelos Kilo |
| Referências | ADR-012, ADR-018, ADR-019, ADR-053, ADR-054, ADR-066 |

## 2. Descrição do Caso de Uso

### Descrição Breve
Encaminhar cada tarefa pela configuração GLOBAL do sistema Alethe e permitir somente os modelos gratuitos Kilo `kilo-auto/free` ou Junie `junie-lite`.

### Objetivos
- Usar `${XDG_CONFIG_HOME}/alethe` quando `XDG_CONFIG_HOME` estiver definido; caso contrário, usar `~/.config/alethe`.
- Classificar cada tarefa e subtarefa como `baixa`, `media`, `alta` ou `critica` antes de despachar e incluir a classificação no brief.
- Deixar Alethe escolher provedor e modelo, inclusive para uma subtarefa aninhada.
- Limitar a delegação aninhada a um nível e aguardar o resultado.
- Atualizar preços do Kilo pelo catálogo público sem inventar API de preços do Junie.

### Escopo
**Incluído:** Seleção da configuração global, elegibilidade dos modelos, delegação aninhada e origem dos dados de preço.

**Excluído:** Cópias de configuração específicas de provedor/workspace, novos endpoints de preço e implementação de código nesta change documental.

## 3. Atores

| Ator | Descrição | Tipo |
|---|---|---|
| Worker pai | Submete uma tarefa ao roteador Alethe e aguarda o resultado | Primário |
| Alethe | Seleciona provedor/modelo elegível e encaminha tarefa ou subtarefa | Secundário |
| Kilo / Junie | Provedores candidatos com modelos gratuitos aprovados | Secundário |

## 4. Pré-condições

- A tarefa pode ser encaminhada à configuração GLOBAL do Alethe.
- A elegibilidade está limitada aos dois destinos aprovados.
- Para atualizar o preço do Kilo, o catálogo público do Kilo está acessível.

## 5. Pós-condições

**Sucesso:** A tarefa é encaminhada usando a configuração global e um modelo elegível; eventual subtarefa retorna antes de o worker pai prosseguir.

**Falha:** Um modelo não aprovado, uma terceira camada de delegação ou uma configuração global indisponível não provoca fallback para cópia específica de provedor/workspace.

## 6. Fluxo Principal (Basic Flow)

**Trigger:** Um worker submete uma tarefa que pode usar um provedor gratuito.

1. **Dado** que existe uma tarefa, **Quando** o despacho é preparado, **Então** o chamador classifica a tarefa e inclui a classificação no brief.
2. **Dado** que existe uma tarefa e `XDG_CONFIG_HOME` está definido, **Quando** o roteamento começa, **Então** usa-se a configuração global em `${XDG_CONFIG_HOME}/alethe`.
3. **Dado** que `XDG_CONFIG_HOME` não está definido, **Quando** o roteamento começa, **Então** usa-se `~/.config/alethe`.
4. **Dado** que o roteador recebeu a tarefa, **Quando** Alethe seleciona o destino, **Então** escolhe Kilo `kilo-auto/free` ou Junie `junie-lite`.
5. **Dado** que Alethe delega uma subtarefa, **Quando** a subtarefa retorna, **Então** o worker pai só prossegue após receber esse resultado.
6. **Dado** que preços Kilo precisam ser atualizados, **Quando** a atualização é executada, **Então** usa o catálogo público do Kilo.

## 7. Fluxos Alternativos

- **A1 — Configuração XDG ausente:** resolver a configuração GLOBAL para `~/.config/alethe`.
- **A2 — Provedor específico disponível:** ignorar a cópia local e continuar com a configuração GLOBAL.
- **A3 — Seleção Junie:** usar `junie-lite`; não consultar nem alegar uma API de preços Junie definida por esta change.

## 8. Fluxos de Exceção

- **E1 — Modelo não permitido:** não despachar o destino diferente de `kilo-auto/free` e `junie-lite`.
- **E2 — Tentativa de terceira camada:** não despachar outra delegação Alethe iniciada pela subtarefa.
- **E3 — Configuração GLOBAL indisponível:** falhar o roteamento sem recorrer a cópia específica de provedor/workspace.
- **E4 — Catálogo Kilo indisponível:** não inventar preço; sinalizar a atualização como indisponível.

## 9. Fluxos de Navegação (Mestre-Detalhe)

Não aplicável: o caso de uso não navega entre telas ou registros mestre-detalhe.

## 10. Regras de Negócio

| ID | Regra | Tipo | Aplicação |
|---|---|---|---|
| [ALT_001] | Usar configuração global Alethe (XDG ou padrão) | Restrição | Toda tarefa |
| [ALT_002] | Permitir somente os modelos gratuitos aprovados | Restrição | Cada destino |
| [ALT_003] | Alethe escolhe provedor/modelo, inclusive em subtarefas | Política | Cada tarefa |
| [ALT_004] | Permitir uma camada aninhada e aguardar seu resultado | Restrição | Delegação |
| [ALT_005] | Atualizar preços Kilo pelo catálogo público; não inventar API Junie | Integridade de dados | Preços |
| [ALT_006] | Classificar cada tarefa/subtarefa antes do despacho e incluir no brief | Restrição | Cada despacho |

## 11. Estrutura de Dados

Não há entidades persistidas especificadas; o diagrama é conceitual e representa o fluxo de decisão.

```mermaid
erDiagram
    TASK ||--|| GLOBAL_ALETHE_CONFIG : routes_through
    TASK ||--o| APPROVED_MODEL_ROUTE : selects
    TASK ||--o| NESTED_TASK : delegates_once
    APPROVED_MODEL_ROUTE ||--o| KILO_CATALOG_PRICE : refreshes_from
```

Entidades conceituais: tarefa, configuração global, rota de modelo aprovada, subtarefa limitada e preço Kilo originado no catálogo.

## 12. Contratos de Interface

- **Entrada:** worker submete tarefa ao Alethe global sem fixar provedor/modelo.
- **Saída:** resultado da tarefa, incluindo resultado da única subtarefa permitida antes de retomar o pai.
- Não são definidos endpoints REST nem nomes de métodos nesta especificação.

## 13. Requisitos Especiais

- **Performance:** nenhuma meta adicional é especificada; o pai deve aguardar a subtarefa.
- **Segurança:** não replicar configuração GLOBAL em skills ou workspaces específicos.
- **Conformidade:** usar exclusivamente os modelos aprovados e fontes de preço explicitamente identificadas.

## 14. Pontos de Extensão

Qualquer fonte ou modelo adicional exige alteração aprovada da especificação; uma API de preços Junie não é presumida.

## 15. Referências

- OpenSpec: `proposal.md`, `specs/free-provider-routing/spec.md`, `design.md`.
- RN: `rn/ALT-free-provider-routing/README.md`.
- Test-Cases: `test-cases/AletheFreeProviderRouting-Integration.md`.
- ADR-012, ADR-018, ADR-019, ADR-053, ADR-054 e ADR-066.

## 16. Histórico de Revisões

| Versão | Data | Autor | Mudanças |
|---|---|---|---|
| 1.0 | 2026-12-05 | OpenSpec change | Criação do caso de uso para roteamento Alethe free |