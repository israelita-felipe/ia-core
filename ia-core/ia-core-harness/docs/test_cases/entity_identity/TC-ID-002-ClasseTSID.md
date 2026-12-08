# TC-ID-002 - Classe TSID

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-ID-002 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-ID-002 |
| RN Referência | RN-ID_002 |
| Status | Aprovado |

## Cenário de Teste

Validar que o TSID gera identificadores únicos ordenados temporalmente.

## Pré-condições

1. A fábrica TSID está disponível
2. Opcionalmente, um nó está configurado

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Gerar um TSID via TSID.Factory.getTsid() | TSID gerado com sucesso |
| 2 | Converter o TSID para string | String de 13 caracteres (base 32 de Crockford) |
| 3 | Converter o TSID para array de bytes | Array de 8 bytes |
| 4 | Converter o TSID para número longo | Número longo de 64 bits |
| 5 | Gerar dois TSIDs consecutivos | IDs diferentes e ordenados temporalmente |
| 6 | Verificar getInstant() | Retorna o instante de criação |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| tsidString | 13 caracteres (base 32) |
| tsidBytes | 8 bytes |
| tsidLong | Número longo de 64 bits |

## Resultado Esperado

- O TSID é único e ordenável temporalmente
- A string tem 13 caracteres
- O array de bytes tem 8 bytes
- Dois TSIDs gerados em sequência têm IDs diferentes

## Rastreabilidade

- **CDU**: CDU-ID-002
- **RN**: RN-ID_002
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/TSID.java:993`
- **Nível de confiança**: 🟢 CONFIRMED