# Design: Comunicação Multicanal

## Solução

- `CanalComunicacao` (tipo = EMAIL, WHATSAPP, SMS, PUSH; provedor, credenciais criptografadas, ativo)
- `TemplateMensagem` (canal, assunto/titulo, corpo Mustache + Translator (C07), variaveis, ativo)
- `DisparoComunicacao` (template, segmentacao = COMUNIDADE/GRUPO/TODOS/FIEL_ESPECIFICO, destinatarios, agendamento, status = AGENDADO/ENVIADO/FALHOU/CANCELADO, logEnvio)
- `OptOutComunicacao` (pessoa, canal, data, motivo) — LGPD (C02)
- Adapter pattern: `EmailAdapter` (SMTP/SendGrid), `WhatsAppAdapter` (Twilio/Zenvia/Meta), `SMSAdapter` (Twilio/TotalVoice), `PushAdapter` (Firebase/OneSignal)
- Job Quartz: processa agendados, retry falhas, respecta opt-out
- RNs: opt-out respeitado, rate limit por provedor, log completo para auditoria
- Endpoints: `/canais`, `/templates`, `/disparos`, `/opt-out`
- Views: `ComunicacaoPageView` (campanhas, templates, logs)

## Arquitetura e camadas

Model/Service/REST/View/Test padrão. 5 migrations. ADRs padrão. Adapter ports (ADR-025).

## Dependências

- estrutura-canonica-diocesana
  - portal-fiel-e-app

## Riscos e mitigações

| Risco | Mitigação |
|---|---|
| Bloqueio WhatsApp/SMS | Provedores múltiplos; fallback; rate limit |
| LGPD opt-out | `OptOutComunicacao` verificado antes de cada disparo |
| Custo | Provedores configuráveis; monitoramento de custo por disparo |

## Referências

- Proposta: `proposal.md` desta change
- Artefatos AIUP canônicos: `docs/use_cases/`, `docs/business-rules/`, `docs/test_cases/`
- Stack: `docs/architecture/stack.md`
