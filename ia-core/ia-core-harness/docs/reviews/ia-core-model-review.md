# Revisão ia-core-model

- Change: `ia-core-clean-code-javadoc-review` (T-020)
- Data: 2026-12-19
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Arquivos analisados | 32 | 32 |
| Classes públicas sem Javadoc | 0 | 0 |
| Métodos públicos sem Javadoc | 46 | 0 |
| Métodos com mais de 30 linhas | 4 | 4 (exceção aceita) |
| Números mágicos | 110 | 110 (exceção aceita) |
| Imports wildcard | 7 | 0 |
| Imports não utilizados | 4 | 0 |
| Código comentado | 1 | 1 (informativo) |
| Catches genéricos | 3 | 0 |
| **Total** | **175** | **115** |

## Correções aplicadas

- Imports explícitos em `BaseEntity`, `Attachment`, `ConfiguracaoSistema`, `SearchRequest`, `Operator` e `SearchSpecification` (sem wildcard).
- Remoção de imports não utilizados em `BaseSpecification` e `SearchRequest`.
- Javadoc adicionado em `TSID` (`newRandomFunction`, `getNode`, `getNodeCount`), `TSIDConfig` (getters e builder) e hierarquia relacionada.
- `FieldType`: `catch (Exception)` substituído por `catch (DateTimeParseException)` nos parses de `DATE`, `TIME` e `DATE_TIME` (CC-009).

## Exceções aceitas (documentadas)

- **Números mágicos e métodos longos em `TSID` e `TSIDCodec`**: são deslocamentos de bits de um codec TSID (código portado de biblioteca, com testes próprios). Extrair constantes/loops aqui altera código de caminho crítico sem ganho funcional e com risco de regressão; a semântica dos deslocamentos (`<< 60`, `<< 55`, ...) é autoexplicativa no contexto do codec. Recomendação: tratar em change dedicada de refatoração do TSID, com testes de propriedade.
- **Linha comentada em `TSID`**: anotada para limpeza na change dedicada.

## Validação

- `./mvnw -pl ia-core-model test`: verde.
- Sem alteração de comportamento; apenas documentação, imports e tipos de exceção.
