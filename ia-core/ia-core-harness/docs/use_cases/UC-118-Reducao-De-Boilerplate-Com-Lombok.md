# UC-118 - Redução de Boilerplate com Lombok

## Identificador
UC-118

## Título
Redução de Boilerplate com Lombok

## Objetivo

Reduzir o código repetitivo (boilerplate) dos módulos do reactor `ia-core` por meio de anotações Lombok já previstas nos ADRs 020, 021 e 023, aplicando-as apenas onde a equivalência semântica é comprovável: logging com `@Slf4j`, acessores simples com `@Getter`/`@Setter` e construtores de injeção com `@RequiredArgsConstructor`, sem alterar assinaturas públicas, contratos REST, comportamento de negócio, validação, segurança ou o formato de logs/eventos sensíveis.

## Rastreabilidade
- Artefato OpenSpec: change `reduce-boilerplate-with-lombok`
- RN vinculados: RN-LOMBOK-001
- TC vinculados: TC-LOMBOK-001
- Relacionado: ADR-020 (`@SuperBuilder` em entidades JPA), ADR-021 (Lombok para redução de boilerplate), ADR-023 (Builder com Lombok), ADR-014 (Javadoc)

## Atores
- Engenheiro de Software (aplica as refatorações por lote e mantém os testes verdes)
- Revisor de Código (confere equivalência semântica, exclusões e ausência de regressão de comportamento)
- Arquiteto (valida aderência aos ADRs e coordenação com changes ativas)

## Pré-condições
- O reactor `ia-core` compila com Lombok `1.18.48` já configurado no `pom.xml` raiz e `lombok.config` com `lombok.addLombokGeneratedAnnotation = true`
- O inventário da change `reduce-boilerplate-with-lombok` foi levantado em fontes `src/main/java` (1.285 arquivos, dos quais 319 já usam Lombok), excluindo `target/`, `target.old/`, `node_modules/`, `generated/`, `.git/` e `ia-core-harness/`
- Todas as 34 entidades/mapped superclasses JPA já usam Lombok
- Aprovação humana explícita do blast radius `HARD` registrada em `state.json`
- Changes ativas concorrentes (`refactor-token-management-controller`, `ia-core-serviceconfig-superbuilder-factory`, `fix-corrupted-unicode-characters`) coordenadas antes de editar arquivos compartilhados

## Pós-condições
- Os arquivos do lote seguro de logging usam `@Slf4j`, preservando o logger da própria classe e sem alterar categorias de log intencionais
- As classes de valor/metadados/eventos selecionadas usam `@Getter` (e `@Setter` somente onde os setters são simples) sem alterar validações, setters fluentes, `equals`/`hashCode`/`toString` personalizados ou redação de dados sensíveis
- Os construtores de injeção seguros usam `@RequiredArgsConstructor`, mantendo assinatura, ordem dos parâmetros e chamadas implícitas à superclasse
- Entidades JPA, builders manuais (`TSID`, `TSIDConfig`), classes com lógica personalizada e arquivos de changes ativas permanecem intocados quando listados nas exclusões
- A compilação e as suítes de teste dos módulos afetados passam sem regressão; ao final, o reactor compila e testa com `./mvnw -q test`

## Fluxo principal
1. O engenheiro confirma a aprovação `HARD` do blast radius e o baseline reproduzível (1.285 fontes, 319 com Lombok, 137 declarações seguras de logger, 74 construtores seguros e 14 classes de acessores de alto valor)
2. O engenheiro coordena os arquivos JWT/segurança e configurações com as changes ativas e confirma que nenhum arquivo em andamento será sobrescrito
3. O engenheiro substitui declarações manuais de `LoggerFactory` por `@Slf4j` nos dois lotes (77 arquivos sem Lombok e 60 arquivos que já usam Lombok)
4. O engenheiro aplica `@Getter`/`@Setter` nas classes de metadados, value objects, eventos e viewmodels selecionados, preservando métodos com efeito colateral ou formatação própria
5. O engenheiro aplica `@RequiredArgsConstructor` nos 74 construtores de atribuição pura de campos finais, por módulo, verificando ordem de parâmetros e ausência de `super(...)` com argumentos
6. O revisor audita as exclusões e os casos sensíveis (`JwtToken`, eventos, `ServiceExecutionContext`, `IaCoreViewThemeProperties`, classes JWT)
7. O engenheiro executa compilação/testes por módulo e depois a suíte completa do reactor, registrando evidências nas tasks

## Fluxos alternativos
- AF-1: Arquivo com declaração de logger cuja categoria difere da própria classe (`NullResilienceContextPropagator` usa `SecurityContextPropagator.class`; `AbstractJob` usa `MeuJob.class`) — permanece inalterado e justificado na auditoria
- AF-2: Classe com setter que valida/normaliza (`IaCoreViewThemeProperties.setTheme`) — usa `@Getter` e `@Setter` apenas no campo simples `darkMode`, mantendo o setter manual de `theme`
- AF-3: Classe com construtor que chama `super(...)` com argumento, valida com `Objects.requireNonNull` ou possui mais de um construtor — não usa `@RequiredArgsConstructor`; construtor manual é preservado
- AF-4: Classe de value object sensível (`JwtToken`) — recebe apenas `@Getter`; `equals`/`hashCode` e `toString` com redação de token permanecem manuais
- AF-5: Classe aninhada simples (`TransferRecord`, `SubjectData`) — pode usar `@Getter` e `@RequiredArgsConstructor` desde que o construtor seja de atribuição pura e a visibilidade pública seja preservada

## Fluxos de exceção
- EX-1: Arquivo listado nas exclusões ou compartilhado com change ativa é encontrado no lote — a task é bloqueada até coordenação e o arquivo não é alterado
- EX-2: Aplicação de `@RequiredArgsConstructor` altera ordem/assinatura do construtor ou remove validação/side effect — a alteração é revertida e o construtor manual é mantido
- EX-3: Compilação ou teste falha após a conversão (ex.: conflito de getter com interface, igualdade/hashCode, serialização ou log) — a task não é concluída até a correção e nova execução verde
- EX-4: `@Slf4j` mudaria o nome/categoria do logger ou o nível de log observado em teste — a declaração manual é preservada e o arquivo entra em revisão manual

## Regras de negócio
- RN-LOMBOK-001: Aplicação seletiva e segura de Lombok para redução de boilerplate

## Casos de teste
- TC-LOMBOK-001: Redução de boilerplate com Lombok e preservação de comportamento

## Nível de confiança
🟢 CONFIRMED (baseline verificado no repositório em 2026-12-30: 1.285 fontes Java principais, 319 com import Lombok, 34/34 entidades JPA com Lombok, 137 declarações seguras de logger, 75 construtores puros de campos finais e 88 arquivos com acessores simples em fontes sem Lombok)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-communication-rest, ia-core-communication-service, ia-core-communication-service-model, ia-core-communication-view, ia-core-flyway-service, ia-core-flyway-service-model, ia-core-flyway-view, ia-core-llm-model, ia-core-llm-service, ia-core-llm-view, ia-core-model, ia-core-nlp, ia-core-quartz-model, ia-core-quartz-service, ia-core-quartz-view, ia-core-resilience4j, ia-core-rest, ia-core-security-model, ia-core-security-service, ia-core-security-view, ia-core-service, ia-core-service-model, ia-core-view e ia-core-harness |
| Linked OpenSpec change | reduce-boilerplate-with-lombok |

---
*Este documento segue o padrão AI Unified Process (AIUP).*
