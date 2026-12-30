# TC-ENCODING-001

## Identificador
TC-ENCODING-001

## Título
Normalização de caracteres Unicode e validador preventivo

## CDU Relacionado
UC-117 - Normalização de caracteres Unicode em fontes Java

## RN Relacionada
RN-ENCODING-001 - Normalização de caracteres Unicode em fontes Java e prevenção de reincidência

## Descrição
Verificar que os 11 arquivos Java do inventário não contêm escapes Unicode literais nem `U+FFFD`, que os textos corrompidos foram restaurados, que o comportamento foi preservado nos módulos afetados e que o validador do harness detecta regressões respeitando exclusões.

## Pré-condições
- Blast radius `HARD` aprovado e coordenação com `refactor-token-management-controller` registrada
- Os 11 arquivos Java identificados no inventário disponíveis no worktree
- Maven Wrapper disponível na raiz do reactor `ia-core`

## Dados de Teste
- Os 11 arquivos Java do inventário (5 versionados e 6 da change ativa)
- Fixtures temporárias com `\u00e7`, `U+FFFD` e conteúdo limpo para o validador
- Diretórios de exclusão simulados: `target/`, `target.old/`, `node_modules/`, `generated/`, `.git/`, `.agents/`

## Cenários de Teste

### Cenário - Arquivos normalizados sem escapes ou U+FFFD
**Dado** os 11 arquivos Java do inventário
**Quando** eles são varridos por `\\u[0-9a-fA-F]{4}` e por `U+FFFD` e decodificados como UTF-8
**Então** não há nenhuma ocorrência de escape literal nem de `U+FFFD`
**E** todos decodificam como UTF-8 válido

### Cenário - Palavras corrompidas restauradas
**Dado** `OwlTool.java` e `OwlToolType.java` após a correção
**Quando** o Javadoc é inspecionado
**Então** aparecem `execução`, `operação`, `operações` e `genérica` corretamente
**E** não há hífen `U+2011` restante

### Cenário - Comportamento preservado
**Dado** os módulos `ia-core-llm-model`, `ia-core-llm-service`, `ia-core-security-service-model`, `ia-core-security-service` e `ia-core-rest`
**Quando** a compilação e as suítes de teste são executadas
**Então** o build fica verde sem regressão e sem alteração de assinaturas/contratos

### Cenário - Validador detecta regressão e respeita exclusões
**Dado** fixtures com `\u00e7`, com `U+FFFD` e com conteúdo limpo, além de arquivos dentro de diretórios excluídos
**Quando** `scripts/validate_source_encoding.py` é executado
**Então** ele falha apontando arquivo/linha para as duas primeiras, passa para o arquivo limpo e ignora os diretórios excluídos

### Cenário - Escapes intencionais fora do escopo preservados
**Dado** os scripts `.agents/skills/**/scripts/*.py` e os recursos em `ia-core-view/src/main/frontend/generated/**`
**Quando** o diff da change é revisado
**Então** esses arquivos permanecem inalterados

## Validações Esperadas
- [ ] Zero `\\u[0-9a-fA-F]{4}` literais nos 11 arquivos Java (RN-ENCODING-001)
- [ ] Zero `U+FFFD` e palavras restauradas em `OwlTool.java`/`OwlToolType.java` (RN-ENCODING-001)
- [ ] `Constrói` em `JwtUtil.java` (RN-ENCODING-001)
- [ ] Módulos afetados compilam e testes passam sem regressão (RN-ENCODING-001)
- [ ] Validador preventivo detecta escape/`U+FFFD`, retorna erro e respeita exclusões (RN-ENCODING-001)
- [ ] Escapes intencionais do harness e de `generated/` intocados (RN-ENCODING-001)

## Rastreabilidade
Este caso de teste realiza o caso de uso **UC-117** e valida a regra de negócio **RN-ENCODING-001**.

## Nível de confiança
🟢 CONFIRMED (inventário varrido no repositório em 2026-12-30; formato de teste verificado nos módulos afetados)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-llm-model, ia-core-llm-service, ia-core-security-service-model, ia-core-security-service, ia-core-rest e ia-core-harness |
| Linked OpenSpec change | fix-corrupted-unicode-characters |
