# Literature Review: JwtCoreViewManager com ConfigurationManager

## Resumo executivo

Esta change altera `JwtCoreViewManager` para obter o segredo JWT via `ConfigurationManager` (busca via REST/Feign) em vez de `@Value("${ia-core.security.jwt.secret}")` (leitura direta do application.yml). Isso permite que o segredo seja gerenciado dinamicamente através do módulo de configurações do sistema.

## Fontes consultadas

- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/JwtCoreViewManager.java` — implementação atual com `@Value`
- `ia-core-view/src/main/java/com/ia/core/view/components/configuracao/ConfigurationManager.java` — classe de gerenciamento de configurações
- `ia-core-security-model/src/main/java/com/ia/core/security/model/SecurityModel.java` — `NAME = "SECURITY"`
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/model/config/SecurityPropertiesConstants.java` — `JWT_SECRET = "jwt.secret"`
- `ia-core-security-service/src/main/java/com/ia/core/security/service/config/SecurityConfigurationProvider.java` — provedor que já usa `SecurityModel.NAME` e `SecurityPropertiesConstants.JWT_SECRET`

## Achados principais

1. `ConfigurationManager` é genérico `<T extends ConfiguracaoSistemaDTO<?>>` e depende de um `DefaultBaseManagerConfig` com `BaseClient` (Feign).
2. `SecurityModel.NAME = "SECURITY"` é usado pelo `SecurityConfigurationProvider.getModulo()`.
3. `SecurityPropertiesConstants.JWT_SECRET = "jwt.secret"` é a chave usada consistentemente.
4. `ConfigurationManager.getConfiguracoesModulo(String)` retorna `List<T>` de `ConfiguracaoSistemaDTO<?>` com `getChave()` e `getValor()`.

## Gaps identificados

- Não existe um bean `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` configurado como `@Component` ou `@Bean` no contexto Spring. Será necessário criar uma configuração para expor esse bean.
- O `ConfigurationManager` depende de um Feign client (`ConfigurationClient`) que faz chamadas HTTP para um servidor de configurações. Isso pode introduzir dependência de rede na inicialização do bean.

## Recomendações

1. Criar uma classe `@Configuration` que instancie `ConfigurationManager<ConfiguracaoSistemaDTO<?>>` com um `ConfigurationClient` Feign configurado.
2. O `JwtCoreViewManager` deve injetar o `ConfigurationManager` via construtor.
3. Considerar fallback para `@Value` caso o `ConfigurationManager` não esteja disponível (para evitar falha na inicialização).
