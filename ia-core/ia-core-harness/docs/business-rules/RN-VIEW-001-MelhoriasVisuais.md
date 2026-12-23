# RN: VIW-001 Melhorias Visuais

# Regras de Negócio - Módulo Melhorias Visuais (Views Vaadin)

## Metadados

| Campo | Valor |
|-------|-------|
| ID | RN-VIEW-001-MelhoriasVisuais |
| Nome | Regras de Melhorias Visuais para Views Vaadin |
| Descrição | Define regras de negócio para identidade visual consistente, acessibilidade WCAG 2.2 AA, responsividade mobile-first, internacionalização de elementos visuais, padronização de componentes e tokens de design na camada Vaadin view |
| Módulo | ia-core-view |
| Versão | 1.0 |
| Status | Approved |

## Visão Geral

Este documento define as regras de negócio para melhorias visuais na camada de apresentação Vaadin do projeto ia-core, garantindo identidade visual consistente, acessibilidade WCAG 2.2 nível AA, responsividade mobile-first e padronização de componentes.

## Entidades

### View
Representa uma interface de usuário Vaadin que segue o padrão IView e o design system do projeto.

### ViewModel
Representa o modelo de dados de uma view que segue o padrão IViewModel.

### DesignToken
Representa um token de design (cor, tipografia, espaçamento, tema) definido no design system.

#### Regras Implementadas

##### VIW_001 - IdentidadeVisualConsistenteRule
- **Nome**: Identidade Visual Consistente
- **Descrição**: Todas as views Vaadin devem seguir o design system padrão definido em ADR-056 e ADR-100.
- **Critérios**:
  - Views devem usar CSS custom properties do tema Vaadin (Lumo/Aura)
  - Cores devem ser definidas via variáveis CSS do design system
  - Tipografia deve seguir breakpoints padrão (XS, S, M, L, XL)
  - Espaçamento deve usar var(--lumo-space-*)
  - Componentes devem ter bordas sutis e sombras leves
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_002 - AcessibilidadeWCAG22Rule
- **Nome**: Acessibilidade WCAG 2.2 Nível AA
- **Descrição**: Todas as views devem ser acessíveis conforme WCAG 2.2 nível AA (ADR-057).
- **Critérios**:
  - Contraste de cores mínimo 4.5:1 para texto normal, 3:1 para texto grande
  - Focus indicators visíveis em todos os elementos interativos
  - Navegação completa por teclado
  - Suporte a high contrast mode (prefers-contrast: high)
  - Suporte a reduced motion (prefers-reduced-motion: reduce)
  - Labels em todos os campos de formulário
  - Skip links para conteúdo principal
  - Estrutura semântica HTML5
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_003 - ResponsividadeMobileFirstRule
- **Nome**: Responsividade Mobile-First
- **Descrição**: Todas as views devem ser responsivas seguindo abordagem mobile-first (ADR-056).
- **Critérios**:
  - Layout base para mobile (< 640px)
  - Media queries para telas maiores (S, M, L, XL)
  - FormLayout com responsive steps adequados
  - Componentes se adaptam a diferentes tamanhos de tela
  - Scroll funcional mesmo com barra ocultada
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_004 - InternacionalizacaoVisualRule
- **Nome**: Internacionalização de Elementos Visuais
- **Descrição**: Todo texto visível na UI deve ser internacionalizado via Translator (ADR-003).
- **Critérios**:
  - Labels de campos via $(Translator.LABEL.*)
  - Help text via $(Translator.HELP.*)
  - Mensagens de validação via $(Translator.VALIDATION.*)
  - Labels de botões via $(Translator.BOTAO.*)
  - Mensagens de negócio via $(Translator.MESSAGE.*)
  - Nenhuma string hardcoded na UI
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_005 - PadronizacaoComponentesViewRule
- **Nome**: Padronização de Componentes de View
- **Descrição**: Componentes Vaadin devem seguir o padrão de 5 camadas (ADR-101) e padronização de componentes (ADR-100).
- **Critérios**:
  - PageView estende PageView<T> com @Route em kebab-case
  - FormView estende FormView<T> com binding via DTO.CAMPOS (ADR-040)
  - ListView estende ListView<T> com colunas tipadas
  - CollectionPageView para coleções em memória (ADR-099)
  - Subformulários como PageView embutido (ADR-101)
  - Abas (TabSheet) para formulários complexos (> 10 campos)
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_006 - TokensDeDesignRule
- **Nome**: Tokens de Design
- **Descrição**: Tokens de design (cores, tipografia, espaçamento) devem ser definidos e documentados em docs/design-system/.
- **Critérios**:
  - Cores primárias e secundárias definidas
  - Escala tipográfica documentada
  - Espaçamento padronizado
  - Temas (Lumo/Aura) configurados
  - Cada token vinculado ao UC correspondente em docs/use_cases/
- **Severidade**: AVISO
- **Referência CDU**: CDU085-MelhoriasVisuais

## Regra

Todas as regras VIW_001 a VIW_012 são obrigatórias para qualquer view Vaadin no ecossistema ia-core. Violação de regras com severidade ERRO bloqueia a liberação da view. Violação de regras com severidade AVISO requer justificativa documentada.

## Critérios

- [ ] Todas as views usam CSS custom properties do tema Vaadin (VIW_001)
- [ ] Contraste de cores atende WCAG 2.2 AA (mínimo 4.5:1 texto normal, 3:1 texto grande) (VIW_002)
- [ ] Focus indicators visíveis em todos os elementos interativos (VIW_002)
- [ ] Navegação completa por teclado (VIW_002)
- [ ] Layout responsivo mobile-first (VIW_003)
- [ ] Nenhuma string hardcoded na UI (VIW_004)
- [ ] PageView/FormView/ListView seguem padrão de 5 camadas (VIW_005)
- [ ] Tokens de design documentados em docs/design-system/ (VIW_006)
- [ ] Mensagens de erro sem tags HTML (VIW_007)
- [ ] Código de erro e trace-id exibidos no diálogo de exceção (VIW_008)
- [ ] Diálogo de impressão exibe PDF com dados da tela (VIW_009)
- [ ] ViewFactory.help() nunca retorna null (VIW_010)
- [ ] Tema MD3 ativável por configuração, com Lumo como padrão, tokens na direção correta, dark mode sincronizado e carregamento idempotente (VIW_011)
- [ ] Campos anotados com `@LgpdPersonalData(mask != NONE)` exibidos mascarados em listagens e logs, mantendo detalhe/edição completos (VIW_012)

##### VIW_007 - ErroSemTagsHtmlRule
- **Nome**: Mensagem de Erro Sem Tags HTML
- **Descrição**: Mensagens de erro de validação não devem exibir tags HTML como texto cru; devem ser formatadas como texto legível para o usuário final.
- **Critérios**:
  - Mensagens de validação com múltiplos erros devem ser exibidas como lista de texto simples, não como HTML
  - Tags HTML (`<ol>`, `<li>`, etc.) não devem aparecer na interface do usuário
  - Cada erro deve ser exibido em linha separada com bullet ou numeração textual
  - Quebras de linha devem ser preservadas para leitura clara
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_008 - CodigoErroTraceIdRule
- **Nome**: Código de Erro e Trace-ID no Diálogo de Exceção
- **Descrição**: Diálogos de erro devem exibir código de erro, trace-id e informações relevantes para suporte e investigação.
- **Critérios**:
  - Código de erro (errorCode) deve ser exibido no cabeçalho do diálogo
  - Trace-ID / Correlation-ID deve ser exibido quando disponível para rastreamento
  - Nome da classe da exceção deve ser exibido para identificação técnica
  - Informações de suporte devem estar visíveis para print de tela
  - Stack trace deve estar disponível em seção colapsível (detalhes)
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_009 - ImpressaoPdfRule
- **Nome**: Impressão PDF com Dados da Tela
- **Descrição**: Diálogo de impressão deve exibir PDF com listagem dos dados da tela, não conteúdo em branco.
- **Critérios**:
  - Clicar em imprimir deve abrir diálogo com PDF contendo os dados do grid/listagem
  - PDF deve incluir cabeçalhos de coluna e dados visíveis na tela
  - Título do relatório deve ser informativo
  - Em caso de erro, diálogo deve exibir mensagem de erro clara, não conteúdo em branco
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_010 - ViewFactoryNaoNuloRule
- **Nome**: ViewFactory Nunca Retorna Null
- **Descrição**: ViewFactory.help() e outros métodos da fábrica nunca devem retornar null, evitando NullPointerException.
- **Critérios**:
  - helpDialogViewFactory deve ser inicializado com instância válida ou fallback
  - Qualquer chamada a viewFactory.help() deve retornar HelpDialogViewFactory válido
  - Construtor de ViewFactory deve validar dependências não-nulas
  - Pages e Forms que usam viewFactory.help() devem estar protegidos contra null
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_011 - Md3AtivacaoRuntimeRule
- **Nome**: Ativação do Tema MD3 em Runtime
- **Descrição**: O tema MD3 deve ser ativável por configuração sem quebrar o Lumo padrão, com precedência de tokens correta, dark mode sincronizado e carregamento idempotente.
- **Critérios**:
  - `ia-core.view.theme` aceita `lumo` (default) e `md3`; valor inválido falha no startup
  - Com MD3 ativo, `--md-sys-color-*` é a fonte dos tokens e `--lumo-*` espelha os valores MD3
  - Alternar claro/escuro preserva a estratégia MD3 ativa e sincroniza `data-theme` e `theme`
  - Aplicar o tema repetidamente não duplica `<link>`/`<style>`
  - A classe `md3-theme` só altera componentes quando MD3 está ativo
  - Pares de cor usados atendem WCAG 2.2 AA
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

##### VIW_012 - MascaramentoDeDadosPessoaisRule
- **Nome**: Mascaramento de Dados Pessoais Anotados com LGPD
- **Descrição**: Campos anotados com `@LgpdPersonalData(mask != NONE)` devem ser exibidos mascarados nas bordas de saída, sem alterar o dado persistido, o formulário de edição ou requisições de escrita.
- **Critérios**:
  - Colunas de listagem cujo campo está anotado exibem o valor mascarado; colunas não anotadas permanecem integrais
  - O valor completo não trafega para o DOM (mascaramento no servidor)
  - Respostas REST de listagem mascaram; respostas de detalhe/edição permanecem completas
  - `oldValue`/`newValue` da trilha de auditoria mascaram apenas os campos anotados
  - `MaskType.NONE` (default) mantém o comportamento anterior
  - Um valor mascarado reenviado em uma operação de escrita não sobrescreve o valor real persistido
- **Severidade**: ERRO
- **Referência CDU**: CDU085-MelhoriasVisuais

## Validadores

- `ViewVisualValidator` - Orquestra regras de identidade visual, acessibilidade e responsividade
- `ViewAccessibilityValidator` - Valida conformidade WCAG 2.2 AA
- `ViewI18nValidator` - Valida internacionalização de elementos visuais
- `ViewErrorDialogValidator` - Valida formatação de mensagens de erro, código de erro e trace-id
- `ViewPrintValidator` - Valida funcionamento do diálogo de impressão PDF
- `ViewNullSafetyValidator` - Valida ausência de NullPointerException em ViewFactory

## Padrão de Implementação

As regras de negócio seguem o padrão `BusinessRule<T>` do módulo ia-core-service:

```java
public class IdentidadeVisualConsistenteRule implements BusinessRule<ViewDTO> {
    @Override
    public String getCode() {
        return "VIW_001";
    }

    @Override
    public String getName() {
        return "Identidade Visual Consistente";
    }

    @Override
    public String getDescription() {
        return "View deve seguir o design system padrão (ADR-056, ADR-100)";
    }

    @Override
    public void validate(ViewDTO entity, ValidationResult result) {
        // Lógica de validação visual
    }
}
```

## Referências

- ADR-008: Arquitetura MVVM com ViewModel e ViewModelConfig
- ADR-056: Padrão de Customização de Componentes Vaadin com CSS
- ADR-057: Implementar WCAG 2.2 para Acessibilidade em Aplicações Vaadin
- ADR-100: Padrão de Padronização de Componentes de View
- ADR-101: Padrão de Construção de Views CRUD (Client, Manager, Config, ViewModel, View)
- ADR-003: Usar Translator para Internacionalização
- ADR-040: Usar Classe CAMPOS Aninhada para Constantes de DTO
- ADR-099: Padrão de Coleções em Formulários via CollectionPageView
- Service Base: `com.ia.core.service.rules.BusinessRule`