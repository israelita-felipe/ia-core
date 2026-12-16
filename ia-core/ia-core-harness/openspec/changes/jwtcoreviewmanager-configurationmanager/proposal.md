# Proposta: JwtCoreViewManager com ConfigurationManager

## Objetivo

Alterar `JwtCoreViewManager` para receber `ConfigurationManager` via construtor e capturar a propriedade `jwt.secret` através do `ConfigurationManager`, passando `SecurityModel.NAME` e filtrando por `SecurityPropertiesConstants.jwt_secret`, removendo a injeção via `@Value("${ia-core.security.jwt.secret}")`.

## Contexto

Atualmente `JwtCoreViewManager` obtém o segredo JWT via `@Value("${ia-core.security.jwt.secret}")`, que lê diretamente do `application.yml`. O objetivo é mudar para obter o segredo através do `ConfigurationManager`, que busca configurações persistidas no banco de dados via REST (Feign client), filtrando pelo módulo `SecurityModel.NAME` ("SECURITY") e pela chave `SecurityPropertiesConstants.JWT_SECRET` ("jwt.secret").

## Escopo

### Incluído
- Modificar `JwtCoreViewManager` para receber `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` via construtor
- No construtor/inicialização, buscar configurações do módulo `SecurityModel.NAME` e filtrar por `SecurityPropertiesConstants.JWT_SECRET`
- Construir a `SecretKey` com o valor obtido
- Criar configuração Spring para expor `ConfigurationManager` como bean (se necessário)

### Excluído
- Anotação `@Value("${ia-core.security.jwt.secret}")` no `JwtCoreViewManager`

## Critérios de aceite

1. `JwtCoreViewManager` construtor recebe `ConfigurationManager` (não usa mais `@Value`)
2. `jwt.secret` é obtido via `configurationManager.getConfiguracoesModulo(SecurityModel.NAME)` filtrado por `SecurityPropertiesConstants.JWT_SECRET`
3. `SecretKey` é construída com o valor obtido via `JwtUtil.buildSecretKey(secret)`
4. Compilação sem erros em todos os módulos afetados
5. Testes passam

## Rastreabilidade AIUP

- CDU: `docs/use_cases/UC-015-manter-security.md`
- RN: `docs/business-rules/RN-AutenticacaoJWT.md`
- TC: `docs/test_cases/TC-CDU015-cdu015-manter-security.md`
