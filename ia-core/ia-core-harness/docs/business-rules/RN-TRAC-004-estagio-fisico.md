# RN-TRAC-004

## Visão Geral
Define que o estado físico dos artefatos em docs/ deve ser rastreado no state.json, incluindo seção stagio_fisico, e que o próximo passo do fluxo deve ser sugerido com base na existência dos arquivos.

## Referência
- **CDU**: UC-071 (Estágio Físico)
- **Service**: ia-core-harness (state.json)
- **Módulo**: ia-core-harness
- **Regra**: TRAC-004

## Regra

### TRAC-004 - Estado físico dos artefatos
- **Nome**: Estado físico dos artefatos
- **Descrição**: Garante que o estado físico dos artefatos em docs/ seja rastreado no state.json, permitindo detecção de divergências entre documentação e implementação.

## Critérios
- state.json deve incluir seção stagio_fisico com detecção de estado físico dos artefatos
- Próximo passo do fluxo deve ser sugerido com base na existência dos arquivos, não apenas em metadados de status
- Estado físico deve ser detectado automaticamente por script
- **Severidade**: ERRO
- **Referência CDU**: UC-071-Estagio-Fisico

## Padrão de implementação
- Seção stagio_fisico em state.json
- Script de detecção de estado físico
- Integração com checkpoint de confirmação humana

## Referências
- Seção: state.json stagio_fisico
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-melhorias-rastreabilidade-governanca-sdd |
