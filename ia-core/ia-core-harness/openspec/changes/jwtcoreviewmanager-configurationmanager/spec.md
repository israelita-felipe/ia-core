# Spec: JwtCoreViewManager com ConfigurationManager

## Requisitos funcionais

### RF-001 — JwtCoreViewManager recebe ConfigurationManager via construtor

`JwtCoreViewManager` deve receber `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` como parâmetro de construtor, injetado pelo Spring. Não deve mais usar `@Value("${ia-core.security.jwt.secret}")`.

### RF-002 — Obter jwt.secret via ConfigurationManager

O `JwtCoreViewManager` deve chamar `configurationManager.getConfiguracoesModulo(SecurityModel.NAME)` para obter configurações do módulo "SECURITY", filtrar por `config.getChave().equals(SecurityPropertiesConstants.JWT_SECRET)` e obter `config.getValor()` como o segredo JWT.

### RF-003 — Construir SecretKey com valor obtido

A `SecretKey` de assinatura deve ser construída via `JwtUtil.buildSecretKey(secret)` usando o valor obtido do `ConfigurationManager`.

### RF-004 — Validação de segredo ausente

Se não houver configuração para `jwt.secret` no módulo `SecurityModel.NAME`, ou se o valor estiver em branco, deve lançar `IllegalArgumentException`.

## Requisitos não funcionais

- **ADR-014**: Javadoc completo.
- **ADR-028**: JWT para autenticação stateless.

## Rastreabilidade com OpenSpec specs existentes

Nenhuma.

## Critérios de aceite

Veja `proposal.md` seção "Critérios de aceite".
