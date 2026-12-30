# UC-117 - Normalização de caracteres Unicode em fontes Java

## Identificador
UC-117

## Título
Normalização de caracteres Unicode em fontes Java

## Objetivo

Garantir que os arquivos-fonte Java mantidos no ia-core usem caracteres UTF-8 reais em comentários, Javadoc e literais de string, sem escapes Unicode literais (`\uXXXX`) nem caracteres de substituição (`U+FFFD`), preservando o comportamento do sistema e prevenindo reincidência por meio de um validador no harness.

## Rastreabilidade
- Artefato OpenSpec: change `fix-corrupted-unicode-characters`
- RN vinculados: RN-ENCODING-001
- TC vinculados: TC-ENCODING-001
- Relacionado: ADR-010 (nomenclatura/UTF-8), ADR-050 (diretrizes gerais/UTF-8), `.editorconfig`

## Atores
- Engenheiro de Software (corrige os arquivos-fonte e adiciona o validador)
- Revisor de Código (confere legibilidade, ausência de `U+FFFD` e preservação de comportamento)

## Pré-condições
- Inventário dos arquivos-fonte Java com escapes literais e `U+FFFD` reproduzível por varredura no repositório
- Blast radius `HARD` da change aprovado explicitamente pelo responsável antes de editar código
- Change ativa `refactor-token-management-controller` coordenada para os arquivos JWT compartilhados

## Pós-condições
- Os 11 arquivos Java do inventário contêm caracteres UTF-8 reais, sem escapes `\uXXXX` literais e sem `U+FFFD`
- As palavras corrompidas em `OwlTool.java` e `OwlToolType.java` estão restauradas conforme o contexto
- `\u2011` em prosa Javadoc foi normalizado para hífen ASCII `-` e `Constr\u00f2i` foi corrigido para `Constrói`
- Comportamento, assinaturas e contratos existentes permanecem inalterados
- O harness dispõe de validador preventivo com testes que falha ao encontrar escape Unicode literal ou `U+FFFD` em fontes Java mantidas, respeitando exclusões de build/gerados/harness

## Fluxo principal
1. O engenheiro executa a varredura geral e confirma os arquivos-fonte Java afetados e os escapes intencionais fora de escopo
2. O engenheiro obtém aprovação explícita do blast radius e coordena os arquivos JWT com a change ativa
3. O engenheiro decodifica os escapes literais para UTF-8 real e normaliza `\u2011` para `-`
4. O engenheiro restaura os trechos com `U+FFFD` a partir do contexto em português
5. O revisor confere o diff e a ausência de alterações de assinatura/comportamento
6. O engenheiro valida ausência de escapes e `U+FFFD`, codificação UTF-8 e executa compilação/testes dos módulos afetados
7. O engenheiro adiciona e testa o validador preventivo no harness e o executa sobre o repositório

## Fluxos alternativos
- AF-1: Arquivo com escape intencional em script Python do harness ou em recurso `generated/` permanece intocado e é coberto por exclusão do validador
- AF-2: Ocorrência de acento incorreto evidente em Javadoc, como `Constr\u00f2i`, é corrigida para a forma ortográfica correta (`Constrói`)

## Fluxos de exceção
- EX-1: Validador encontra nova ocorrência de `\uXXXX` literal ou `U+FFFD` em fonte Java mantida — retorna código diferente de zero e aponta arquivo/linha
- EX-2: Conflito com edição em andamento da change ativa nos arquivos JWT — a correção é suspensa e coordenada antes de reaplicar o diff
- EX-3: Compilação ou teste falha após a normalização — a alteração não é concluída até a regressão ser corrigida

## Regras de negócio
- RN-ENCODING-001: Normalização de caracteres Unicode em fontes Java e prevenção de reincidência

## Casos de teste
- TC-ENCODING-001: Normalização de caracteres Unicode e validador preventivo

## Nível de confiança
🟢 CONFIRMED (inventário varrido no repositório em 2026-12-30: 11 arquivos Java, 487 escapes literais e 40 `U+FFFD`)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-llm-model, ia-core-llm-service, ia-core-security-service-model, ia-core-security-service, ia-core-rest e ia-core-harness |
| Linked OpenSpec change | fix-corrupted-unicode-characters |

---
*Este documento segue o padrão AI Unified Process (AIUP).*
