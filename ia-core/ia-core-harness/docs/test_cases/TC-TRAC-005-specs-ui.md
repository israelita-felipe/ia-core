# TC-TRAC-005 - Specs de UI via Visor

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-072-Specs-UI

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-072 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-TRAC-005 |

## Cenários de Teste

### TC-TRAC-005-001: Validação de extração de specs de UI

**Dado** que existem views Vaadin sem specs de UI
**Quando** a skill Visor é executada para extrair specs
**Então** specs de UI são criadas em docs/ui/ vinculadas aos UC correspondentes

**Pré-condições:**
- Views Vaadin existentes em ia-core-*-view
- Skill Visor disponível para capturas de tela

**Passos:**
1. Identificar views Vaadin sem specs de UI correspondentes
2. Executar skill Visor para capturar screenshots de cada view
3. Extrair tokens de design (cores, tipografia, espaçamento)
4. Criar specs de UI em docs/ui/ vinculadas aos UC correspondentes

**Resultado Esperado:**
- Specs de UI criadas em docs/ui/ para views sem especificação
- Tokens de design extraídos em docs/design-system/
- Cada spec de UI está vinculada ao UC correspondente

**Referência CDU:** UC-072
**Referência RN:** RN-TRAC-005

---

### TC-TRAC-005-002: Validação de tokens de design

**Dado** que specs de UI foram extraídas
**Quando** tokens de design são extraídos
**Então** tokens de design estão documentados em docs/design-system/

**Pré-condições:**
- Specs de UI foram extraídas com screenshots

**Passos:**
1. Extrair tokens de design (cores, tipografia, espaçamento) de cada view
2. Documentar tokens em docs/design-system/
3. Verificar que cada token está vinculado ao UC correspondente

**Resultado Esperado:**
- Tokens de design documentados em docs/design-system/
- Cada token está vinculado ao UC correspondente

**Referência CDU:** UC-072
**Referência RN:** RN-TRAC-005
