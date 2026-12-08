---
adr: ADR-096
title: adr-096:-análise-de-vulnerabilidades-e-gestão-de-skills-de-agentes-llm
status: Aceito
deciders: ia-core security
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-096
title: "ADR-096: Análise de Vulnerabilidades e Gestão de Skills de Agentes LLM"
status: Aceito
deciders: ia-core security
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-096: Análise de Vulnerabilidades e Gestão de Skills de Agentes LLM

## Status

✅ Aceito

## Contexto e Problema

O projeto ia-core expõe agentes LLM (biblia-service, módulo `llm/agente/`) que utilizam **skills** (pacotes de capacidades baseadas em `SKILL.md`, scripts e recursos, conforme ADR-053/CDU e o padrão ia-core de habilidades). Ao mesmo tempo, o sistema consome dependências de terceiros (Spring Boot, Hibernate, Vaadin, MapStruct, Lombok, Spring AI, ia-core-llm-service) e expõe APIs REST (biblia-rest) e UI Vaadin (biblia-view).

Duas preocupações de segurança precisam ser padronizadas:

1. **Análise de vulnerabilidades**: identificar, classificar, priorizar e corrigir vulnerabilidades nas dependências, no código-fonte e nas configurações da aplicação, antes e depois de releases.
2. **Gestão de skills**: criar, validar, versionar e scanner de skills de agentes LLM, garantindo que não introduzam injeção de prompt, excesso de agência (excessive agency) ou vulnerabilidades de cadeia de suprimentos (supply-chain).

Não há, atualmente, um ADR consolidado que defina o método de análise de vulnerabilidades nem o ciclo de vida de skills no ia-core.

## Drivers de Decisão

- Conformidade com frameworks de segurança reconhecidos: OWASP (VMG, WSTG, Top 10), CWE (MITRE), CVE (Programa CVE), NVD (NIST) e NIST CSF 2.0.
- Pontuação consistente de severidade via CVSS (v3.1 e v4.0) para priorização de correções.
- Detecção precoce de vulnerabilidades em dependências (SCA — Software Composition Analysis) e código-fonte (SAST/DAST).
- Avaliação de risco de skills de agentes LLM antes da ativação (prompt injection, excessive agency, supply-chain de skills).
- Reprodutibilidade e rastreabilidade: cada skill deve ser nomeada, versionada e seu conteúdo registrado no momento da execução.
- Manutenção de 85%+ de cobertura de testes (ADR-012) incluindo cenários de segurança.

## Decisão

Adotar um **programa de análise de vulnerabilidades e gestão de skills** baseado nas seguintes práticas:

### Vulnerabilidades

1. **Inventário de dependências**: manter SBOM (Software Bill of Materials) atualizado via `mvn dependency:tree` e ferramentas de SCA (ex: OWASP Dependency-Check, Snyk, GitHub Dependabot).
2. **Classificação de fraquezas**: mapear cada vulnerabilidade para um identificador **CWE** (MITRE Common Weakness Enumeration) e um **CVE** (Programa CVE / NVD NIST) quando disponível.
3. **Pontuação**: utilizar **CVSS v3.1 / v4.0** (NVD) para definir severidade (Crítica, Alta, Média, Baixa) e priorizar remediação.
4. **Ciclo de gestão**: seguir o ciclo OWASP Vulnerability Management Guide (detecção → reporte → remediação), integrando ao pipeline de build (`mvn clean install`, `mvn verify jacoco:report`).
5. **Status de transparência**: utilizar o modelo **VDR/VEX** (OWASP) para declarar se um componente está afetado ou não por uma vulnerabilidade reportada (`not_affected`, `affected`, `fixed`, `under_investigation`).

### Skills de Agentes LLM

1. **Estrutura de skill**: cada skill é um diretório contendo `SKILL.md` (frontmatter YAML com `name` e `description`), scripts opcionais em `scripts/` e referências em `references/` (padrão Anthropic Agent Skills / OpenAI Codex Skills).
2. **Progressive disclosure**: metadados (`name`, `description`) carregados na inicialização para o agente decidir quando ativar a skill; conteúdo completo lido sob demanda.
3. **Validação de segurança**: antes de ativar uma skill, scanner para:
   - Prompt injection (instruções ocultas que desviam o comportamento do agente).
   - Excessive agency (permissões de ação excessivas, chamadas não intencionais a ferramentas/externos).
   - Supply-chain de skills (verificar procedência, assinatura criptográfica quando disponível, integridade do conteúdo).
4. **Versionamento e reprodutibilidade**: registrar a versão exata do conteúdo da skill no momento da execução (ADR-037 SemVer).
5. **Testes**: cada skill deve possuir testes de validação (skill-validation-test) e ser coberta por testes de unidade/integração quando interagir com serviços de negócio.

## Alternativas Consideradas

| Alternativa | Prós | Contras | Decisão |
|-------------|------|---------|---------|
| Nenhuma padronização (status quo) | Sem esforço inicial | Risco de vulnerabilidades não detectadas; skills não auditadas | ❌ Rejeitada |
| Apenas SCA de dependências (OWASP Dependency-Check) | Cobertura de libs de terceiros | Não cobre código-fonte nem skills de LLM | ❌ Parcialmente insuficiente |
| Apenas gestão de skills (Anthropic/OpenAI) | Skills seguras | Não cobre vulnerabilidades de dependências/código | ❌ Parcialmente insuficiente |
| Programa combinado (vulnerabilidades + skills) com OWASP/CWE/CVE/NVD/CVSS + validação de skills | Cobertura completa; alinhado a padrões oficiais | Esforço de integração no pipeline e validação de skills | ✅ Adotada |

## Detalhes

### Detalhe 1: Referências oficiais de vulnerabilidades

- **OWASP Vulnerability Management Guide (OVMG)** — ciclo de detecção, reporte e remediação de vulnerabilidades.
  - URL: https://owasp.org/www-project-vulnerability-management-guide/
- **OWASP Web Security Testing Guide (WSTG)** — guia de testes de segurança de aplicações web (SAST/DAST).
  - URL: https://owasp.org/www-project-web-security-testing-guide/
- **OWASP Top 10 (2025)** — principais riscos de segurança web (Broken Access Control, Injection, Cryptographic Failures, etc.).
  - URL: https://owasp.org/www-project-top-10/
- **CWE — Common Weakness Enumeration (MITRE)** — catálogo de fraquezas de software/hardware que podem se tornar vulnerabilidades.
  - URL: https://cwe.mitre.org/
- **CVE — Common Vulnerabilities and Exposures (Programa CVE / MITRE)** — identificação e catálogo de vulnerabilidades divulgadas publicamente (>394.000 registros).
  - URL: https://www.cve.org/
- **NVD — National Vulnerability Database (NIST)** — base de dados de vulnerabilidades com pontuação CVSS.
  - URL: https://nvd.nist.gov/
- **NIST Cybersecurity Framework (CSF) 2.0** — gerenciamento de risco cibernético (ID.RA-01: vulnerabilidades identificadas, validadas e registradas).
  - URL: https://www.nist.gov/publications/nist-cybersecurity-framework-csf-20
- **OWASP VDR/VEX** — transparência de vulnerabilidade e declaração de exploitabilidade (`not_affected`, `affected`, `fixed`, `under_investigation`).
  - URL: https://owasp.org/blog/2023/02/07/vdr-vex-comparison

### Detalhe 2: Referências oficiais de skills de agentes LLM

- **Anthropic — Agent Skills** — skill como diretório com `SKILL.md` (frontmatter `name`/`description`), carregamento progressivo e sob demanda.
  - URL: https://www.anthropic.com/engineering/equipping-agents-for-the-real-world-with-agent-skills
- **Microsoft Learn — Agent Skills** — provedor de skills baseado em arquivos, injeção de system prompt, carregamento dinâmico.
  - URL: https://learn.microsoft.com/en-us/agent-framework/agents/skills
- **OpenAI Codex — Build skills** — skill com `SKILL.md`, scripts e references; invocação explícita ou por descrição.
  - URL: https://developers.openai.com/codex/skills
- **Agent Skills para LLMs (arXiv)** — framework de Skill Trust e Lifecycle Governance (proveniência, portões de verificação, implantação graduada).
  - URL: https://arxiv.org/html/2602.12430v2

### Detalhe 3: Exemplo de declaração de skill (`SKILL.md`)

```yaml
name: analise-vulnerabilidades-codigo
description: Analisa código-fonte Java para fraquezas CWE (injeção SQL, XSS, exposição de dados) e reporta severidade CVSS. Use quando o usuário solicitar revisão de segurança de classes ou DTOs.
version: "1.0.0"
author: ia-core security
tags: [cwe, cve, cvss, sast, java, security]
```

```markdown
# Skill: Análise de Vulferabilidades de Código

## Escopo
Detectar fraquezas CWE em classes Java, DTOs e endpoints REST do ia-core.

## Regras de validação
- Não expor entidades JPA diretamente em endpoints REST (usar DTOs — ADR-001/MapStruct).
- Validar entrada do usuário contra injeção (OWASP Top 10: Injection).
- Verificar vulnerabilidades de dependências via SCA antes de ativar.

## Saída
Relatório JSON com: {cwe_id, cve_id, cvss_score, severidade, localizacao, mitigacao}.
```

## Consequências

### Positivas

- ✅ Cobertura completa de vulnerabilidades (dependências, código-fonte, configurações, skills).
- ✅ Alinhamento a padrões oficiais (OWASP, CWE/MITRE, CVE, NVD/NIST, NIST CSF 2.0, CVSS).
- ✅ Priorização objetiva de correções via pontuação CVSS.
- ✅ Skills de LLM auditadas quanto a prompt injection, excessive agency e supply-chain.
- ✅ Rastreabilidade e reprodutibilidade de skills (versão registrada na execução).
- ✅ Suporte a declaração de transparência VDR/VEX para componentes afetados ou não.

### Negativas

- ❌ Esforço de integração de ferramentas SCA/SAST no pipeline de build Maven.
- ❌ Requer manutenção contínua do SBOM e do inventário de CVEs/CWEs.
- ❌ Curva de aprendizado para validação de skills de agentes LLM.
- ❌ Possíveis falsos positivos/negativos em scanners automatizados; requer revisão humana.

## Mitigações

- Integrar scanner de dependências no `mvn verify` (falha o build apenas para vulnerabilidades Críticas/Altas configuráveis).
- Revisão humana de achados de SCA/SAST antes de abrir issues de correção.
- Manter whitelist de skills aprovadas e assinadas; habilidades de terceiros exigem revisão de segurança.
- Revisar este ADR quando houver nova versão do OWASP Top 10, NIST CSF ou padrão de skills (ex: Agent Skills 2.0).

## Status de Implementação

⏳ Pendente

- Pipeline SCA/SAST a ser configurado no CI/CD.
- Inventário inicial de dependências (SBOM) a ser gerado.
- Whitelist de skills aprovadas a ser criada.
- Testes de validação de skills (skill-validation-test) a serem implementados.

## Data

2026-10-24

## Revisores

- Israel Araújo (Architect)
- Especialista Segurança ia-core

## Referências

1. **OWASP Vulnerability Management Guide (OVMG)** — https://owasp.org/www-project-vulnerability-management-guide/
2. **OWASP Web Security Testing Guide (WSTG)** — https://owasp.org/www-project-web-security-testing-guide/
3. **OWASP Top 10 (2025)** — https://owasp.org/www-project-top-10/
4. **CWE — Common Weakness Enumeration (MITRE)** — https://cwe.mitre.org/
5. **CVE — Common Vulnerabilities and Exposures** — https://www.cve.org/
6. **NVD — National Vulnerability Database (NIST)** — https://nvd.nist.gov/
7. **NIST Cybersecurity Framework (CSF) 2.0** — https://www.nist.gov/publications/nist-cybersecurity-framework-csf-20
8. **OWASP VDR/VEX — Vulnerability and Exploitability Transparency** — https://owasp.org/blog/2023/02/07/vdr-vex-comparison
9. **Anthropic — Agent Skills** — https://www.anthropic.com/engineering/equipping-agents-for-the-real-world-with-agent-skills
10. **Microsoft Learn — Agent Skills** — https://learn.microsoft.com/en-us/agent-framework/agents/skills
11. **OpenAI Codex — Build skills** — https://developers.openai.com/codex/skills
12. **Agent Skills for LLMs (arXiv 2602.12430)** — https://arxiv.org/html/2602.12430v2
13. **ADR-012 — Testing Patterns** — padrões de teste automatizado (85% cobertura)
14. **ADR-037 — Semantic Versioning** — versionamento SemVer para skills
15. **ADR-052 — Adotar MADR e Linguagem Normativa RFC 2119/8174 nos ADRs** — palavras-chave normativas
