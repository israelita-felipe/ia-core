# Revisão ia-core-communication-service

- Change: `ia-core-clean-code-javadoc-review` (T-061)
- Data: 2026-12-20

## Métricas

| Métrica | Antes | Depois |
|---|---|---|
| Classes públicas sem Javadoc | 14 | 0 |
| Métodos públicos sem Javadoc | 22 | 0 |
| Imports não utilizados | 31 | 0 |
| Métodos longos | 17 | 17 (exceção) |
| Números mágicos | 10 | 10 (exceção) |
| Código comentado | 7 | 7 (informativo) |
| Catches genéricos | 21 | 21 (exceção) |
| **Total** | **122** | **55** |

## Correções

- 31 imports não utilizados removidos (repositórios, adapters, serviços de redes sociais, batch de mensagens).
- Javadoc de classe em 14 componentes (providers de contexto, fábrica/estratégias e serviços Facebook/Instagram/TwitterX).
- Javadoc em 22 métodos (envio de e-mail/SMS/Telegram/WhatsApp, estratégia de envio, `MensagemService`, `ResultadoEnvio` e eventos de webhook).

## Exceções aceitas

- **21 catches genéricos**: fronteiras de integração com canais externos; a exceção é convertida em `ResultadoEnvio.falha`/estado da mensagem para não abortar lotes.
- **17 métodos longos**: fluxo de envio por canal (montagem, chamada, tratamento).
- **10 números mágicos** e **7 linhas comentadas**: limites de domínio e notas sem código executável.

## Validação

- `./mvnw -pl ia-core-communication-service -am -DskipTests compile`: sucesso.
