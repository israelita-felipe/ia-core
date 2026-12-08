# RN-TRAC-005

## Visão Geral
Define que toda view Vaadin deve ter specs de UI extraídas (screenshots via Visor e tokens de design) e que toda persistência deve ter specs de banco de dados (migrations, esquema, ERD, triggers e procedures).

## Referência
- **CDU**: UC-072 (Specs de UI via Visor), UC-073 (Specs de Banco de Dados)
- **Service**: ia-core-harness (skills Visor e Flyway Schema)
- **Módulo**: ia-core-harness
- **Regra**: TRAC-005

## Regra

### TRAC-005 - Specs completas de UI e banco
- **Nome**: Specs completas de UI e banco
- **Descrição**: Garante que toda view Vaadin tenha specs de UI vinculadas ao UC correspondente e que toda entidade de persistência tenha specs de banco de dados vinculadas ao UC de persistência.

## Critérios
- Views Vaadin devem ter specs extraídas via screenshots (Visor) em docs/ui/
- Tokens de design devem estar em docs/design-system/
- Cada spec de UI deve estar vinculada ao UC correspondente
- Migrations Flyway, esquema, ERD, triggers e procedures devem ter specs em docs/database/
- Cada spec de banco deve estar vinculada ao UC de persistência correspondente
- **Severidade**: ERRO
- **Referência CDU**: UC-072-Specs-UI, UC-073-Specs-Banco

## Padrão de implementação
- Specs de UI em docs/ui/
- Tokens de design em docs/design-system/
- Specs de banco em docs/database/
- Links para UC correspondente em cada spec

## Referências
- Skill: visor (extração de specs de UI)
- Skill: flyway-schema (extração de specs de banco)
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
