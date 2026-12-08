# TC-ID-001 - Classe BaseEntity

## Metadados

| Campo | Valor |
|-------|-------|
| ID | TC-ID-001 |
| Versão | 1.0.0 |
| Data | 2026-12-05 |
| Autor | Extrator de Conhecimento |
| CDU Referência | CDU-ID-001 |
| RN Referência | RN-ID_001 |
| Status | Aprovado |

## Cenário de Teste

Validar que a entidade base gera TSID automaticamente e implementa lock otimista.

## Pré-condições

1. Uma classe de entidade estende BaseEntity
2. O gerador TSID está disponível

## Passos de Teste

| Passo | Ação | Resultado Esperado |
|-------|------|-------------------|
| 1 | Criar uma entidade estendendo BaseEntity | Entidade herda de BaseEntity |
| 2 | Persistir a entidade pela primeira vez | @PrePersist gera ID TSID automaticamente |
| 3 | Verificar se o ID não é nulo após persistência | ID gerado com TSID |
| 4 | Verificar se a versão é inicializada | Versão = 1L (DEFAULT_VERSION) |
| 5 | Comparar duas entidades pelo ID | compareTo() ordena pelo ID |
| 6 | Verificar equals() por ID | Duas entidades com mesmo ID são iguais |

## Dados de Teste

| Campo | Valor |
|-------|-------|
| id | TSID gerado (ex: 1234567890) |
| version | 1L |

## Resultado Esperado

- O ID TSID é gerado automaticamente antes da persistência
- A versão é inicializada com 1L
- A ordenação por ID funciona corretamente
- A igualdade por ID funciona corretamente

## Rastreabilidade

- **CDU**: CDU-ID-001
- **RN**: RN-ID_001
- **Arquivo código**: `ia-core-model/src/main/java/com/ia/core/model/BaseEntity.java:87`
- **Nível de confiança**: 🟢 CONFIRMED