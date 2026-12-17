# Literature Review - Melhorias Visuais (UC-085)

## Resumo Executivo

Esta revisão de literatura analisa pesquisas recentes sobre acessibilidade web (WCAG 2.2), design systems, componentes web, e geração/reparo de código frontend com IA, para fundamentar a change de melhorias visuais na camada Vaadin view do projeto ia-core. Os principais achados indicam que:

1. **Acessibilidade** não pode ser tratada apenas como checklist de conformidade; requer abordagem centrada no usuário com personalização (arXiv:2506.10324)
2. **Design systems** precisam de abordagem bottom-up, com componentes elevados a partir de produtos existentes (arXiv:2205.10713)
3. **Assistentes de IA** geram código com violações de acessibilidade por padrão; supervisão humana e validação automatizada são essenciais (arXiv:2502.10884)
4. **Diretrizes de design** podem ser codificadas como base de conhecimento para guiar criação e reparo de interfaces (arXiv:2411.01606)
5. **Web Components** requerem acessibilidade intrínseca: estrutura semântica, navegação por teclado, papéis ARIA (arXiv:2311.16601)
6. **Avaliação de UI** deve ser multi-dimensão: geração, edição, reparo, fidelidade visual, acessibilidade, performance (arXiv:2506.06251)

## Fontes Consultadas

### Artigos arXiv

| ID | Título | Ano | Relevância |
|----|--------|-----|------------|
| arxiv-2025-accessibility-comfort-mode-2506.10324 | Beyond Compliance: A User-Autonomy Framework for Inclusive and Customizable Web Accessibility | 2025 | Alta - Comfort Mode, personalização de contraste/tipografia/movimento |
| arxiv-2022-design-systems-practice-2205.10713 | Understanding and Supporting the Design Systems Practice | 2022 | Alta - Design systems bottom-up, tokens de design |
| arxiv-2025-codea11y-accessibility-2502.10884 | CodeA11y: Making AI Coding Assistants Useful for Accessible Web Development | 2025 | Alta - Validação automatizada de acessibilidade, supervisão humana |
| arxiv-2024-designrepair-frontend-repair-2411.01606 | DesignRepair: Dual-Stream Design Guideline-Aware Frontend Repair with Large Language Models | 2024 | Média - Diretrizes de design como base de conhecimento |
| arxiv-2023-elements-web-components-2311.16601 | ELEMENTS: Harnessing Customized Built-in Web Components | 2023 | Média - Web Components, acessibilidade intrínseca |
| arxiv-2025-designbench-frontend-2506.06251 | DesignBench: A Comprehensive Benchmark for MLLM-based Front-end Code Generation | 2025 | Média - Avaliação multi-dimensão de UI |

### Documentação Oficial e ADRs do Projeto

- **ADR-008**: Arquitetura MVVM com ViewModel e ViewModelConfig
- **ADR-056**: Padrão de Customização de Componentes Vaadin com CSS
- **ADR-057**: Implementar WCAG 2.2 para Acessibilidade em Aplicações Vaadin
- **ADR-100**: Padrão de Padronização de Componentes de View (Superseded)
- **ADR-101**: Padrão de Construção de Views CRUD (Client, Manager, Config, ViewModel, View)
- **ADR-003**: Usar Translator para Internacionalização
- **ADR-040**: Usar Classe CAMPOS Aninhada para Constantes de DTO
- **ADR-099**: Padrão de Coleções em Formulários via CollectionPageView
- **WCAG 2.2**: https://www.w3.org/TR/WCAG22/
- **Vaadin Documentation**: https://vaadin.com/docs/latest/styling

### Especificações OpenSpec Existentes

- Change `2026-12-07-melhorias-rastreabilidade-governanca-sdd` (UC-072 - Specs de UI via Visor)
- Change `ia-core-clean-code-javadoc-review` (revisão de clean code e javadoc)

## Achados Principais

### 1. Acessibilidade como Experiência do Usuário, Não Apenas Conformidade

O artigo arXiv:2506.10324 propõe o conceito de **Comfort Mode** — um framework personalizável que permite usuários adaptarem configurações de interface (contraste, tipografia, movimento, escala) conforme necessidades individuais, mantendo a identidade visual da marca. Isso valida a abordagem do ADR-056 e ADR-057 de usar CSS custom properties para temas e suportar prefers-contrast e prefers-reduced-motion.

**Recomendação para a spec**: Incluir suporte a personalização visual via CSS custom properties, permitindo temas alternativos (ex: alto contraste, fonte ampliada) sem quebrar a identidade visual.

### 2. Design Systems com Abordagem Bottom-Up

O artigo arXiv:2205.10713 mostra que design systems eficazes são criados elevando componentes de produtos existentes, não impondo padrões top-down. Líderes de design system valorizam flexibilidade para evolução.

**Recomendação para a spec**: Definir tokens de design em docs/design-system/ a partir dos componentes Vaadin existentes, com mecanismo de evolução à medida que novos componentes são criados.

### 3. Validação Automatizada de Acessibilidade é Essencial

O artigo arXiv:2502.10884 (CodeA11y) mostra que ~96% das páginas web contêm violações de acessibilidade e que assistentes de IA geram código com violações por padrão. Validação automatizada (axe-core, Pa11y) em CI/CD é necessária.

**Recomendação para a spec**: Integrar validação automatizada de acessibilidade no pipeline de build, com relatórios de conformidade WCAG 2.2 AA.

### 4. Diretrizes de Design como Base de Conhecimento

O artigo arXiv:2411.01606 (DesignRepair) mostra que diretrizes de design (ex: Material Design) podem ser codificadas como base de conhecimento para guiar criação e reparo de interfaces, usando RAG com LLMs.

**Recomendação para a spec**: Codificar ADR-056 e ADR-100 como regras verificáveis, permitindo validação automática de conformidade visual das views Vaadin.

### 5. Web Components Precisam de Acessibilidade Intrínseca

O artigo arXiv:2311.16601 (ELEMENTS) enfatiza que acessibilidade é não-negociável em componentes web: estrutura semântica, navegação por teclado, papéis ARIA.

**Recomendação para a spec**: Todas as views Vaadin devem ser testadas com screen readers e validadores de acessibilidade automatizados.

### 6. Avaliação Multi-Dimensão de UI

O artigo arXiv:2506.06251 (DesignBench) mostra que avaliação de UI deve cobrir geração, edição, reparo, fidelidade visual, acessibilidade e performance.

**Recomendação para a spec**: Incluir testes de validação visual nas views Vaadin, além de testes de acessibilidade e responsividade.

## Gaps Identificados

| Gap | Descrição | Impacto |
|-----|-----------|---------|
| G-01 | Nenhuma validação automatizada de acessibilidade configurada em CI/CD para views Vaadin | Alto - risco de regressões de acessibilidade |
| G-02 | Tokens de design não documentados centralizadamente | Médio - inconsistência visual entre views |
| G-03 | Nenhum mecanismo de personalização visual (Comfort Mode) implementado | Médio - limitação para usuários com necessidades especiais |
| G-04 | Testes de validação visual (screenshot comparison) não implementados | Médio - impossível detectar regressões visuais |

## Recomendações para a Spec

1. **Definir tokens de design** em docs/design-system/ (cores, tipografia, espaçamento, temas)
2. **Criar specs de UI** em docs/ui/ para views Vaadin existentes sem especificação
3. **Integrar validação de acessibilidade** (axe-core/Pa11y) no pipeline de build
4. **Implementar suporte a temas alternativos** via CSS custom properties (alto contraste, fonte ampliada)
5. **Criar testes de validação visual** para views críticas
6. **Documentar regras de conformidade visual** baseadas em ADR-056 e ADR-100

## Referências dos Artigos Salvos

- `openspec/changes/2026-12-16-melhorias-visuais/references/arxiv-2025-accessibility-comfort-mode-2506.10324.md`
- `openspec/changes/2026-12-16-melhorias-visuais/references/arxiv-2022-design-systems-practice-2205.10713.md`
- `openspec/changes/2026-12-16-melhorias-visuais/references/arxiv-2025-codea11y-accessibility-2502.10884.md`
- `openspec/changes/2026-12-16-melhorias-visuais/references/arxiv-2024-designrepair-frontend-repair-2411.01606.md`
- `openspec/changes/2026-12-16-melhorias-visuais/references/arxiv-2023-elements-web-components-2311.16601.md`
- `openspec/changes/2026-12-16-melhorias-visuais/references/arxiv-2025-designbench-frontend-2506.06251.md`