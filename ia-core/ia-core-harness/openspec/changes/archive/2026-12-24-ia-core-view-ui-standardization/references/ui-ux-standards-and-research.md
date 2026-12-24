# Referência: Standards e Pesquisa sobre Padronização de UI/UX

Notas de fonte consultadas em 2026-12-23. Uso: fundamentar os princípios P-01 a
P-15 de [../literature-review.md](../literature-review.md).

## Standards

| Fonte | O que estabelece | Relevância para o ia-core |
|---|---|---|
| WCAG 2.2 (W3C Rec. 2023) | Critérios POUR, níveis A/AA/AAA; AA como alvo legal | Alvo de acessibilidade (ADR-057) e gate T-043 |
| WAI-ARIA APG | Padrões de teclado, foco e papéis por componente | Validação de uso dos componentes Vaadin |
| Design Tokens Format Module 2025.10 (W3C DTCG) | Token = nome/valor tipado; grupos, aliases, tipos compostos | Contrato dos `--ia-*` e validação docs ↔ CSS |
| Material Design 3 | Sistema de tokens (cores, tipos, shape, elevação, motion) | Base do tema MD3 já implementado |
| ISO 9241-210 | Design centrado no humano para sistemas interativos | Processo de design do framework |

## Pesquisa académica

| Fonte | Achado | Relevância |
|---|---|---|
| Nielsen (1994), 10 heuristics (NN/g) | Heurística 4: consistência e standards | Justifica padronização e catálogo |
| Nielsen & Molich (1990), CHI | Avaliação heurística como inspeção barata | Base dos validadores |
| Grudin (1989), DOI 10.1145/67900.67910 | Métodos de coordenação de UI e os perigos da consistência tola | Governança viva, não padrão fossilizado |
| Style guides em organizações (1999), DOI 10.1016/S0953-5438(98)00069-1 | Benefício tangível, gestão subdefinida | Necessidade de enforcement e atualização |
| Lamine & Cheng (2022), arXiv:2205.10713 | Design systems bottom-up; tensão padronização × customização | Fábricas e catálogo evolutivos |
| Design Systems for Scalable Apps (2022), DOI 10.47363/jmca/2022(1)e131 | Consistência e eficiência entre produtos | Padronização entre 6 módulos view |
| Enterprise HCI Standards (2021), arXiv:2105.05375 | Design standards + methodology standards em 3 níveis | Modelo de referência do conjunto de artefatos |
| Luxce Model (2023), DOI 10.1177/21695067231192570 | Manter standards em portfólio grande exige governança | Manutenção multi-módulo |
| Comfort Mode (2025), arXiv:2506.10324 | Personalização além da conformidade | Temas alternativos e `prefers-*` |
| CodeA11y (2025), arXiv:2502.10884 | Código gerado por IA viola acessibilidade por padrão | Gate automatizado é essencial |
| ELEMENTS (2023), arXiv:2311.16601 | Acessibilidade intrínseca de web components | Validar uso, não só componente |
| DesignRepair (2024), arXiv:2411.01606 | Diretrizes codificadas guiam reparo de UI | Regras verificáveis no build |
| DesignBench (2025), arXiv:2506.06251 | Avaliação multi-dimensional de UI | Combinar validadores + browserless + revisão |

## Evidências arXiv complementares (busca por termos, 2026-12-23)

| Fonte | Achado | Relevância |
|---|---|---|
| Design-System-Aware Development (2026), arXiv:2607.13156 | DS-aware AI reduz tempo de entrega 46,7-69,4%, aumenta completude e reduz variabilidade | Evidência de retorno do investimento |
| DesignEvo (2026), arXiv:2611.32020 | Docs e bibliotecas não capturam o design system implementado; F1 0,85 | Validar docs↔código e detectar drift |
| OGen (2026), arXiv:2612.34248 | Design system como ontologia; validação contra component registry; fallback explícito | Catálogo como registry verificável |
| DesignSpecs (2026), arXiv:2611.17713 | DESIGN.md com tokens + prosa; linter oficial | Design spec legível por máquina |
| Portal UX Agent (2025), arXiv:2511.00843 | Geração limitada a componentes/templates aprovados, com auditabilidade | Fábricas e catálogo fechado |
| Affora (2026), arXiv:2609.19125 | Design system para humanos e agentes; checks executáveis | Checks no build |
| WCAG migration em design systems (2023), arXiv:2312.02992 | Processo avaliação → planejamento → implementação → teste | Fases do gate de acessibilidade |
| ACORN HSI Style Guide (2023), arXiv:2312.12579 | Guia de estilo corporativo de longo prazo | Documentação como produto |
| Heuristic vs LLM UI ratings (2026), arXiv:2609.05423 | Concordância fraca (kappa < 0,15) | LLM não substitui heurística determinística |
| Runtime BiDi verification (2026), arXiv:2610.32934 | CSS físico gera defeitos RTL que axe/Playwright/Stylelint não pegam | Propriedades lógicas + teste RTL |
| Legally mandated but inaccessible (2026), arXiv:2608.12552 | Checklist ≠ acessibilidade vivida | Revisão humana além dos gates |
| GPT-4 UI mockup feedback (2024), arXiv:2403.13139 | Feedback automático útil mas imperfeito | Revisão humana obrigatória |
| BDD UI artifacts (2022), arXiv:2209.06034 | BDD conecta requisitos, protótipos e GUI | Rastreabilidade UC/TC → UI |

## Organização de abas e divulgação progressiva (refinamento 2026-12-23)

| Fonte | Achado | Relevância |
|---|---|---|
| Tabs, Used Right (NN/g, 2024) | Poucas abas, uma fileira, não empilhar listas, alta frequência primeiro, rótulos curtos, conteúdo crítico fora das abas | Diretriz de abas A-01..A-12 |
| Mobile UX incident reporting (2021), arXiv:2102.02510 | Sem diferença entre abas e scroll em formulários curtos | Formulário curto sem abas |
| Progressive Disclosure (2018), arXiv:1811.02164 | Divulgação progressiva ajuda a formar heurísticas, mas excesso simultâneo distrai | Limitar níveis visíveis |
| Is Progressive Disclosure All You Need... (2026), arXiv:2607.17598 | Um nível basta; um segundo nível de roteamento não ajuda e pode piorar | Profundidade máxima 2 |
| Biomedical visualization heuristics (2026), arXiv:2609.01569 | Heurísticas: transparência ativa, guia no ponto de uso, divulgação faseada | Reduzir complexidade visível |

## Documentação Vaadin

| Fonte | Achado | Relevância |
|---|---|---|
| vaadin.com/docs/latest/components | Lista oficial de componentes 25.4, por categoria | Catálogo `components.md` |
| vaadin.com/docs/latest/styling/styling-components | Ordem recomendada: tema → variante → style properties → CSS | Camada `--ia-*` acima de `--lumo-*`/`--md-sys-*` |
| vaadin.com/docs/latest/styling/themes | Aura (default) e Lumo gratuitos; não misturar `--aura-*` e `--lumo-*` | OQ-VIEW-001 |
| vaadin.com/docs/latest/styling/themes/lumo | Style properties e utility classes do Lumo | Tokens do modo Lumo |
| vaadin.com/accessibility | WCAG 2.1 AA alvo; teste com screen readers; auditoria externa | Gate de acessibilidade |
| vaadin.com/pricing | Gratuito: framework, componentes core, Figma, Browserless; Pro: componentes comerciais e TestBench | Stack gratuita; remoção de TestBench |
| github.com/vaadin/web-components | Separação explícita core (Apache 2.0) vs Pro | Catálogo e proibição de Pro |
