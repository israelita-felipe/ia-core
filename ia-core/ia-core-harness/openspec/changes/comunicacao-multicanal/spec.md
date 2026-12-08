# Specificação: Comunicação Multicanal

## Objetivo

Comunicação Multicanal — especificação funcional derivada de `proposal.md`.

## Escopo

- `CanalComunicacao` (tipo = EMAIL, WHATSAPP, SMS, PUSH; provedor, credenciais criptografadas, ativo)
- `TemplateMensagem` (canal, assunto/titulo, corpo Mustache + Translator (C07), variaveis, ativo)
- `DisparoComunicacao` (template, segmentacao = COMUNIDADE/GRUPO/TODOS/FIEL_ESPECIFICO, destinatarios, agendamento, status = AGENDADO/ENVIADO/FALHOU/CANCELADO, logEnvio)
- `OptOutComunicacao` (pessoa, canal, data, motivo) — LGPD (C02)
- Adapter pattern: `EmailAdapter` (SMTP/SendGrid), `WhatsAppAdapter` (Twilio/Zenvia/Meta), `SMSAdapter` (Twilio/TotalVoice), `PushAdapter` (Firebase/OneSignal)
- Job Quartz: processa agendados, retry falhas, respecta opt-out
- RNs: opt-out respeitado, rate limit por provedor, log completo para auditoria
- Endpoints: `/canais`, `/templates`, `/disparos`, `/opt-out`
- Views: `ComunicacaoPageView` (campanhas, templates, logs)

## Capabilities

- `comunicacao-email`: template, disparo, log, bounce
- `comunicacao-whatsapp`: template (HSM), disparo, status entrega/lida
- `comunicacao-sms`: disparo, status
- `comunicacao-push`: portal/app (C20), notificação

## Rastreabilidade AIUP

Esta change referencia os artefatos AIUP canônicos em `docs/` (fonte de verdade):
- Casos de uso: `docs/use_cases/`
- Regras de negócio: `docs/business-rules/`
- Casos de teste: `docs/test_cases/`

Os IDs específicos de CDU/RN/TC devem ser vinculados nas tasks de implementação conforme aprovado no fluxo AIUP.

## Critérios de aceite

- Todos os endpoints e views descritos em `proposal.md` implementados
- Testes executáveis para cada caso de teste AIUP aplicável
- `openspec validate --strict` passa para esta change

