# TC-EV-001 - Classe BaseServiceEvent

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: CDU-EV-001-ClasseBaseServiceEvent (diretorio domain_events)

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | CDU-EV-001-ClasseBaseServiceEvent |
| Modulo | ia-core-service |
| Versao | 1.0 |
| Status | Proposed |

## Cenarios de Teste

### TC-EV-001-001: Fluxo Principal - Publicacao de Evento de Dominio

**Cenario:** Verificar a publicacao de um evento de dominio via BaseServiceEvent.

**Pre-condicoes:**
- Modulo ia-core-service em execucao
- DomainEventPublisher configurado

**Passos:**
1. Criar um evento de dominio derivado de BaseServiceEvent
2. Publicar o evento via DomainEventPublisher
3. Verificar que o evento e despachado para os ouvintes registrados

**Resultado Esperado:**
- Evento de dominio publicado com sucesso
- Ouvintes recebem o evento corretamente
- Comunicacao desacoplada entre modulos

**Referencia CDU:** CDU-EV-001-ClasseBaseServiceEvent
**Regra de negocio:** RN-EVENTS

### TC-EV-001-002: Fluxo de Excecao - Falha na Publicacao

**Cenario:** Verificar o tratamento de falha na publicacao de evento de dominio.

**Pre-condicoes:**
- Modulo ia-core-service em execucao

**Passos:**
1. Tentar publicar um evento com ouvinte invalido ou ausente
2. Verificar que o sistema trata a falha adequadamente

**Resultado Esperado:**
- Falha tratada sem quebrar a aplicacao
- Log de erro registrado para auditoria
- Sistema permanece em estado consistente

**Referencia CDU:** CDU-EV-001-ClasseBaseServiceEvent
**Regra de negocio:** RN-EVENTS
