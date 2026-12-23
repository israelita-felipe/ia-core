# Revisão ia-core-service

- Change: `ia-core-clean-code-javadoc-review` (T-030)
- Data: 2026-12-19
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Arquivos analisados | 69 | 69 |
| Classes públicas sem Javadoc | 1 | 0 |
| Métodos públicos sem Javadoc | 2 | 0 |
| Métodos com mais de 30 linhas | 2 | 1 (exceção) |
| Números mágicos | 3 | 3 (exceção) |
| Imports wildcard | 1 | 0 |
| Imports não utilizados | 8 | 0 |
| Código comentado | 1 | 1 |
| Catches genéricos | 6 | 5 (exceções) |
| **Total** | **24** | **10** |

## Correções aplicadas

- Imports não usados removidos em `ConfigurationValidator`, `DomainEventPublisher`, `CoreConfigurationProvider`, `AttachmentRepositoryPort` e `ConfiguracaoRepositoryPort`.
- `TransactionalReadOnly`: wildcard `java.lang.annotation.*` substituído por imports explícitos.
- Javadoc em `ConfiguracaoServiceConfig`, `CrudBaseService.publishEventIfDtoNotNull` e `ConfigurationRegistry.registry`.
- `AttachmentService`: catch genérico do cleanup trocado por `ServiceException`.
- `CoreConfigurationProvider.validar`: método de 53 linhas dividido em `validarStorageType/Path/Url/Bucket` + `storageTypeConfigurado()`, eliminando duplicação entre url e bucket.

## Exceções aceitas

- **`SaveBaseService`/`DeleteBaseService` (`catch (Exception e) { ex.add(e); }`)**: fronteira de acúmulo de erros que relança como `ServiceException`; estreitar mudaria o comportamento de relato.
- **`AbstractConfiguracaoService`/`ConfigurationRegistry`**: resiliência defensiva na aplicação de configurações de provider (apenas log).
- **`TransactionalNested`**: ocorrência dentro de bloco `<pre>` de Javadoc (falso positivo).
- **`timeout = 30`** nas meta-anotações `@Transactional`: valor de framework; constante compartilhada não agrega.
- **`AttachmentService.save` (34 linhas)**: apenas 4 acima do limite; dividir exigiria extrair escrita em disco, que já é coesa.
- **Linha comentada**: nota histórica em configuração; sem código executável.

## Validação

- `./mvnw -pl ia-core-service test`: verde.
