# TC-TRAC-004 - Estágio Físico

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-071-Estagio-Fisico

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-071 |
| Módulo | ia-core-harness |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-TRAC-004 |

## Cenários de Teste

### TC-TRAC-004-001: Validação de detecção de estado físico

**Dado** que existem artefatos em docs/
**Quando** o script de estado físico é executado
**Então** o estado físico de cada artefato é detectado e registrado em state.json

**Pré-condições:**
- Artefatos existem em docs/
- state.json existe e está configurado

**Passos:**
1. Executar script de detecção de estado físico
2. Verificar que state.json inclui seção stagio_fisico
3. Verificar que cada artefato tem estado físico registrado (existente, ausente, desatualizado)

**Resultado Esperado:**
- state.json inclui seção stagio_fisico
- Cada artefato tem estado físico registrado
- Próximo passo do fluxo é sugerido com base na existência dos arquivos

**Referência CDU:** UC-071
**Referência RN:** RN-TRAC-004

---

### TC-TRAC-004-002: Validação de sugestão de próximo passo

**Dado** que o estado físico dos artefatos foi detectado
**Quando** o próximo passo do fluxo é determinado
**Então** o próximo passo é sugerido com base na existência dos arquivos, não apenas em metadados de status

**Pré-condições:**
- Estado físico dos artefatos foi detectado
- state.json inclui seção stagio_fisico

**Passos:**
1. Verificar que o próximo passo é sugerido com base na existência dos arquivos
2. Verificar que artefatos ausentes levam a sugestão de criação
3. Verificar que artefatos desatualizados levam a sugestão de atualização

**Resultado Esperado:**
- Próximo passo é sugerido com base na existência dos arquivos
- Artefatos ausentes geram sugestão de criação
- Artefatos desatualizados geram sugestão de atualização

**Referência CDU:** UC-071
**Referência RN:** RN-TRAC-004
