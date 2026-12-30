# RN-ENCODING-001

## Visão Geral
Arquivos-fonte Java mantidos no ia-core MUST usar caracteres UTF-8 reais em comentários, Javadoc e literais de string, sem escapes Unicode literais `\uXXXX` para acentos nem caracteres de substituição `U+FFFD`; exceções intencionais em recursos gerados e scripts do harness MUST ficar explicitamente fora do escopo.

## Referência
- **CDU**: UC-117 (Normalização de caracteres Unicode em fontes Java)
- **TC**: TC-ENCODING-001
- **Módulo**: ia-core-llm-model, ia-core-llm-service, ia-core-security-service-model, ia-core-security-service, ia-core-rest e ia-core-harness
- **Regra**: ENCODING-001

## Regra

### ENCODING-001 - Normalização de caracteres Unicode em fontes Java e prevenção de reincidência
- **Nome**: Normalização de caracteres Unicode em fontes Java
- **Descrição**: Os arquivos-fonte Java do inventário MUST ser normalizados para UTF-8 real, decodificando `\uXXXX` para o caractere correspondente, normalizando `\u2011` para hífen ASCII `-` em prosa Javadoc, restaurando os trechos com `U+FFFD` conforme o contexto e corrigindo `Constr\u00f2i` para `Constrói`. A correção MUST se limitar a comentários, Javadoc e literais de string, sem mudar comportamento, assinaturas ou contratos. Um validador no harness MUST detectar `\uXXXX` literal e `U+FFFD` em fontes Java mantidas e falhar com código diferente de zero, ignorando `target/`, `target.old/`, `node_modules/`, `generated/`, `.git/` e `.agents/`.
- **Severidade**: ALTA
- **Referência CDU**: UC-117

## Critérios
- Os 11 arquivos Java do inventário não contêm `\\u[0-9a-fA-F]{4}` literal nem `U+FFFD`
- Os arquivos permanecem decodificáveis como UTF-8 válido e sem BOM inesperado
- `OwlTool.java` não contém `U+2011` e `OwlToolType.java`/`OwlTool.java` exibem `execução`, `operação`, `operações` e `genérica` corretamente
- `JwtUtil.java` exibe `Constrói` (não `Constr\u00f2i`/`Constròi`)
- Nenhuma assinatura, identificador, contrato REST, DTO, entidade ou comportamento em runtime é alterado
- Escapes intencionais em `.agents/skills/**/scripts/*.py` e em `ia-core-view/src/main/frontend/generated/**` permanecem intocados
- `ia-core-harness/scripts/validate_source_encoding.py` detecta escape literal e `U+FFFD`, aponta arquivo/linha e retorna código diferente de zero; testes unitários passam
- Compilação e suítes de teste dos cinco módulos afetados (`ia-core-llm-model`, `ia-core-llm-service`, `ia-core-security-service-model`, `ia-core-security-service`, `ia-core-rest`) passam sem regressão
- A correção dos arquivos JWT é coordenada com a change ativa `refactor-token-management-controller`, sem editar os artefatos dela

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-llm-model, ia-core-llm-service, ia-core-security-service-model, ia-core-security-service, ia-core-rest e ia-core-harness |
| Linked OpenSpec change | fix-corrupted-unicode-characters |
