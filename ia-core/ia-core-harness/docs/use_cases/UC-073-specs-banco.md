# UC-073 - Specs de Banco de Dados

## Identificador
UC-073

## Objetivo
Criar skill e extrair specs de banco de dados (migrations Flyway, esquema, ERD, triggers e procedures) para documentar a camada de persistência.

## Rastreabilidade
- Fonte: Melhorias de Rastreabilidade e Governança SDD
- Artefato OpenSpec: change `2026-12-07-melhorias-rastreabilidade-governanca-sdd`, task T-006
- Documento AUP: este arquivo
- RN vinculados: RN-TRAC-005
- TC vinculados: TC-TRAC-006

## Atores
- Engenheiro de Software (executa extração de specs de banco)
- DBA (valida specs de banco de dados)

## Pré-condições
- Migrations Flyway existentes em módulos ia-core-*-service
- Skill flyway-schema disponível

## Pós-condições
- Specs de banco de dados criadas em docs/database/ para cada entidade sem tabela
- ERD (diagrama Entidade-Relacionamento) documentado
- Triggers e procedures documentados
- Cada spec vinculada ao UC de persistência correspondente

## Fluxo principal
1. Identificar entidades sem tabela correspondente no banco
2. Executar skill flyway-schema para criar migrations versionadas
3. Extrair esquema atual do banco de dados
4. Criar ERD (diagrama Entidade-Relacionamento) em docs/database/
5. Documentar triggers e procedures
6. Vincular specs aos UC de persistência correspondentes

## Fluxos alternativos
- AF-1 (Entidade já tem tabela): Entidade já mapeada é pulada
- AF-2 (Trigger complexo): Triggers complexos são documentados com aviso

## Fluxos de exceção
- EX-1 (Banco não disponível): Banco não acessível é documentado como pendente

## Pós-condições
- Specs de banco de dados criadas para entidades sem tabela
- ERD documentado em docs/database/
- Triggers e procedures documentados

## Regras de negócio
- RN-TRAC-005: Persistência deve ter specs correspondentes

## Casos de teste
- TC-TRAC-006: Validação de specs de banco de dados

## Nível de confiança
🟢 CONFIRMED (baseado em requisitos da change)

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-harness |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
