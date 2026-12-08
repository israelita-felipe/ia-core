# Visão do Produto (AIUP)

> **Template AIUP** — Preencha cada seção com informações específicas do projeto.
> Remova as instruções entre colchetes `[...]` após preencher.

---

## 1. Missão do Produto

**Declaração de missão**: [Uma frase que resume o propósito fundamental do produto. Ex.: "Fornecer uma plataforma de gestão eclesiástica integrada, segura e acessível para igrejas de todos os portes."]

**Problema que resolve**: [Descreva o problema principal que o produto resolve. Ex.: "Igrejas enfrentam dificuldades para gerenciar membros, eventos, finanças e comunicação de forma integrada, usando múltiplas ferramentas desconectadas."]

**Proposta de valor única**: [O que torna este produto diferente/desejável. Ex.: "Única solução open-source com arquitetura modular, IA integrada para pesquisa bíblica e conformidade LGPD nativa."]

---

## 2. Usuários Alvo e Personas

| Persona | Descrição | Necessidades Principais | Prioridade |
|---------|-----------|------------------------|------------|
| [Ex.: Pastor/Líder] | [Líder da igreja, toma decisões estratégicas] | [Visão geral, relatórios, gestão de equipe] | Alta |
| [Ex.: Secretário/Administrativo] | [Operacional do dia a dia] | [Cadastro de membros, agendamento, finanças] | Alta |
| [Ex.: Membro da Igreja] | [Usuário final do app/web] | [Agenda de eventos, doações, comunicação] | Média |
| [Ex.: Desenvolvedor/Integrador] | [Estende a plataforma] | [APIs, documentação, SDKs] | Baixa |

---

## 3. Objetivos Estratégicos

| ID | Objetivo | Descrição | Métrica de Sucesso | Prazo |
|----|----------|-----------|-------------------|-------|
| OBJ-001 | [Ex.: Lançar MVP] | [Lançar versão mínima viável com gestão de membros e eventos] | [10 igrejas ativas] | [Q1 2026] |
| OBJ-002 | [Ex.: Conformidade LGPD] | [Garantir conformidade total com LGPD] | [Auditoria aprovada] | [Q2 2026] |
| OBJ-003 | [Ex.: IA Integrada] | [Integrar pesquisa bíblica via LLM] | [90% satisfação usuários] | [Q3 2026] |

---

## 4. Escopo

### 4.1 Incluído (In Scope)

- [ ] [Ex.: Gestão de Membros (CRUD, histórico, família)]
- [ ] [Ex.: Gestão de Eventos (agenda, inscrições, check-in)]
- [ ] [Ex.: Gestão Financeira (dízimos, ofertas, relatórios)]
- [ ] [Ex.: Comunicação (e-mail, WhatsApp, notificações push)]
- [ ] [Ex.: Pesquisa Bíblica com IA (LLM/Ollama)]
- [ ] [Ex.: Multi-tenancy (múltiplas igrejas)]
- [ ] [Ex.: Conformidade LGPD (consentimento, anonimização, exclusão)]
- [ ] [Ex.: API REST + GraphQL para integrações]
- [ ] [Ex.: Interface Web (Vaadin) + Mobile (PWA)]

### 4.2 Excluído (Out of Scope)

- [ ] [Ex.: Contabilidade fiscal completa (integração com contabilidade externa)]
- [ ] [Ex.: Sistema de streaming de vídeo próprio (usar YouTube/Vimeo)]
- [ ] [Ex.: App nativo iOS/Android (usar PWA)]
- [ ] [Ex.: Gestão de RH/folha de pagamento (fora do escopo eclesiástico)]

---

## 5. Restrições

### 5.1 Restrições Técnicas

- **Linguagem**: Java 25 (LTS)
- **Framework**: Spring Boot 4.x, Vaadin 25.x
- **Banco de Dados**: PostgreSQL (produção), H2 (testes)
- **ORM**: Spring Data JPA / Hibernate
- **Build**: Maven 3.9+
- **IA/LLM**: Ollama local (privacidade) + OpenAI opcional
- **Deploy**: Docker + Kubernetes (opcional)
- **Observabilidade**: OpenTelemetry, Prometheus, Grafana

### 5.2 Restrições de Negócio

- **Licença**: Open Source (Apache 2.0 / MIT)
- **Privacidade**: Dados sensíveis nunca saem da infraestrutura da igreja (LGPD)
- **Offline-first**: Funcionalidade core deve funcionar offline
- **Multi-idioma**: PT-BR obrigatório, EN/ES desejável
- **Acessibilidade**: WCAG 2.2 AA mínimo

### 5.3 Restrições de Projeto

- **Orçamento**: [Definir se aplicável]
- **Equipe**: [Número de desenvolvedores, skills]
- **Prazo hard**: [Se houver data fixa de lançamento]

---

## 6. Premissas

| ID | Premissa | Impacto se Falha | Mitigação |
|----|----------|------------------|-----------|
| PREM-001 | [Ex.: Ollama roda local com hardware suficiente] | [IA não funciona] | [Fallback para API externa] |
| PREM-002 | [Ex.: Igrejas têm infraestrutura básica de servidor] | [Deploy falha] | [Opção SaaS gerenciado] |
| PREM-003 | [Ex.: Equipe conhece Java/Spring/Vaadin] | [Curva de aprendizado alta] | [Treinamento inicial] |

---

## 7. Riscos

| ID | Risco | Probabilidade | Impacto | Mitigação |
|----|-------|---------------|---------|-----------|
| RISC-001 | [Ex.: Mudança na API do Ollama] | Média | Alto | [Abstração via ia-core-llm-service] |
| RISC-002 | [Ex.: Vazamento de dados sensíveis] | Baixa | Crítico | [Criptografia, auditoria, LGPD by design] |
| RISC-003 | [Ex.: Baixa adoção por igrejas] | Média | Alto | [UX research, onboarding, suporte] |

---

## 8. Métricas de Sucesso (KPIs)

| Métrica | Meta | Frequência | Responsável |
|---------|------|------------|-------------|
| [Ex.: Igrejas ativas mensais] | [50 em 6 meses] | Mensal | [Product Owner] |
| [Ex.: Tempo médio para cadastrar membro] | [< 2 min] | Contínuo | [UX/Dev] |
| [Ex.: Satisfação pesquisa bíblica IA] | [> 4.0/5.0] | Trimestral | [IA Team] |
| [Ex.: Incidentes segurança] | [0 críticos/ano] | Contínuo | [Sec Team] |
| [Ex.: Cobertura de testes] | [> 85%] | Por PR | [QA/Dev] |

---

## 9. Stakeholders

| Stakeholder | Papel | Interesse | Influência | Comunicação |
|-------------|-------|-----------|------------|-------------|
| [Ex.: Pastores/Líderes] | [Sponsor/Decisor] | Alto | Alto | Reunião mensal |
| [Ex.: Secretários/Admins] | [Usuário chave] | Alto | Médio | Workshop semanal |
| [Ex.: Membros] | [Usuário final] | Médio | Baixo | Beta testing, feedback |
| [Ex.: Equipe Dev] | [Implementação] | Alto | Alto | Daily standup |
| [Ex.: DPO/LGPD] | [Compliance] | Alto | Alto | Revisão quinzenal |

---

## 10. Cronograma de Alto Nível (Roadmap)

| Fase | Entregas Principais | Início | Fim | Status |
|------|---------------------|--------|-----|--------|
| **Descoberta** | Levantamento requisitos, arquitetura, PoC IA | [Data] | [Data] | [Planejado/Em Andamento/Concluído] |
| **MVP Core** | Membros, Eventos, Financeiro básico, Auth | [Data] | [Data] | [Planejado] |
| **IA Integration** | Pesquisa bíblica, agentes LLM, RAG | [Data] | [Data] | [Planejado] |
| **LGPD & Security** | Consentimento, anonimização, auditoria, LGPD | [Data] | [Data] | [Planejado] |
| **Beta & Launch** | Testes com igrejas piloto, docs, launch | [Data] | [Data] | [Planejado] |
| **Evolução Contínua** | Mobile, relatórios avançados, integrações | [Data] | Contínuo | [Planejado] |

---

## 11. Governança e Rastreabilidade

- **Change OpenSpec**: `adaptacao-conceitos-engenharia-harware`
- **CDU**: `CDU001-ExtracaoConceitosEngenharia`
- **RN**: `RN_ExtracaoConceitos` (RN-ENG-001 a RN-ENG-008)
- **TC**: `TC-ExtracaoConceitos-Engenharia` (TC-001 a TC-010)
- **State**: `state.json` (fase atual: `descricao`)
- **Matrizes**: `rastreabilidade/spec-impact-matrix.md`, `rastreabilidade/code-spec-matrix.md`

---

## 12. Controle de Versões

| Versão | Data | Autor | Descrição |
|--------|------|-------|-----------|
| 1.0.0 | 2026-12-05 | Orquestrador | Template AIUP inicial criado via Task 1.3 |

---

> **Nota**: Este documento deve ser mantido atualizado conforme o projeto evolui. Cada mudança significativa deve gerar nova versão com rastreabilidade no `state.json` e nas matrizes de rastreabilidade.