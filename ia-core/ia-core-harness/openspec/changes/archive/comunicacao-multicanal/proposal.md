# Proposal: Comunicação Multicanal

## Why

Auditoria: `Contato`/`TipoContato`, `ModeloMensagem`, `Mensagem` existem no view layer, mas **sem disparo multicanal** (e-mail + WhatsApp + SMS), template com Translator, opt-out, log.

Cúria Online / ParishSOFT / iParóquia têm: disparo segmentado (comunidade/grupo), template, confirmação, opt-out.

Esta change (FASE 5) depende de C01, C20 (portal fiel), C09 (recibo doação via WhatsApp).

## What Changes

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

## Impact

Model/Service/REST/View/Test padrão. 5 migrations. ADRs padrão. Adapter ports (ADR-025).

## Riscos

| Risco | Mitigação |
|---|---|
| Bloqueio WhatsApp/SMS | Provedores múltiplos; fallback; rate limit |
| LGPD opt-out | `OptOutComunicacao` verificado antes de cada disparo |
| Custo | Provedores configuráveis; monitoramento de custo por disparo |