# TC-TRAC-006 - Specs de Banco de Dados

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-073-Specs-Banco

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-073 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-TRAC-005 |

## Cenários de Teste

### TC-TRAC-006-001: Validação de extração de specs de banco de dados

**Dado** que existem entidades sem tabela correspondente no banco
**Quando** a skill flyway-schema é executada para extrair specs
**Então** specs de banco de dados são criadas em docs/database/

**Pré-condições:**
- Migrations Flyway existentes em módulos ia-core-*-service
- Skill flyway-schema disponível

**Passos:**
1. Identificar entidades sem tabela correspondente no banco
2. Executar skill flyway-schema para criar migrations versionadas
3. Extrair esquema atual do banco de dados
4. Criar ERD (diagrama Entidade-Relacionamento) em docs/database/
5. Documentar triggers e procedures

**Resultado Esperado:**
- Specs de banco de dados criadas em docs/database/ para entidades sem tabela
- ERD documentado em docs/database/
- Triggers e procedures documentados
- Cada spec vinculada ao UC de persistência correspondente

**Referência CDU:** UC-073
**Referência RN:** RN-TRAC-005

---

### TC-TRAC-006-002: Validação de ERD e triggers

**Dado** que specs de banco de dados foram extraídas
**Quando** ERD e triggers são documentados
**Então** ERD está em docs/database/ e triggers/procedures estão documentados

**Pré-condições:**
- Specs de banco de dados foram extraídas

**Passos:**
1. Verificar que ERD está em docs/database/
2. Verificar que triggers e procedures estão documentados
3. Verificar que cada spec está vinculada ao UC de persistência correspondente

**Resultado Esperado:**
- ERD está em docs/database/
- Triggers e procedures estão documentados
- Cada spec está vinculada ao UC de persistência correspondente

**Referência CDU:** UC-073
**Referência RN:** RN-TRAC-005
