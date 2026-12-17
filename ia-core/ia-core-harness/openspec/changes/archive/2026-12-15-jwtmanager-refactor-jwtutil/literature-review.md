# Literature Review: Refatoração JwtManager com JwtUtil centralizado

## Resumo executivo

Esta change propõe uma refatoração arquitetural do contrato JWT do framework ia-core, centralizando a lógica de manipulação de JWT em uma classe utilitária estática (`JwtUtil`) localizada em `ia-core-security-service-model`, adicionando métodos `default` à interface `JwtManager`, migrando a interface para `security-service-model`, e criando uma implementação própria da camada view (`JwtCoreViewManager`) com bean registrado. O objetivo é eliminar duplicação de lógica JJWT entre as camadas view, service e rest, e permitir que a view seja autossuficiente em sua implementação de `JwtManager`.

## Fontes consultadas

### Código existente (repositório local)
- `ia-core-security-model/src/main/java/com/ia/core/security/model/authentication/JwtManager.java` — interface atual sem métodos default.
- `ia-core-security-service/src/main/java/com/ia/core/security/service/authentication/JwtCoreManager.java` — implementação com lógica JJWT embarcada.
- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/TokenRefreshManager.java` — consome `JwtManager` via injeção.
- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/JwtUserProvider.java` — consome `JwtManager` via construtor.
- `ia-core-security-view/src/main/java/com/ia/core/security/view/authentication/AuthenticationDetails.java` — consome `JwtManager` via construtor.
- `ia-core-security-service-model/src/main/java/com/ia/core/security/service/utils/CryptUtils.java` — exemplo de classe utilitária estática no mesmo módulo alvo (`security-service-model`).
- `ia-core-security-service/src/main/java/com/ia/core/security/service/config/SecurityConfigurationProvider.java` — provedor de configuração de segurança.
- `ia-core-security-service/src/main/java/com/ia/core/security/service/config/SecurityProperties.java` — propriedades de segurança (`jwt.secret`, etc.).

### Padrões de referência no próprio projeto
- `CryptUtils` em `ia-core-security-service-model`: classe utilitária estática com construtor privado — modelo a seguir para `JwtUtil`.
- `SecurityConfigurationProvider`: padrão `*ModuleProperties` + `ConfigurationProvider` adotado pelo framework (ADR-060).
- `LlmModuleProperties` + `LlmConfigurationProvider`: exemplo de migração recente de configuração para padrão padronizado.

### ADRs aplicáveis
- **ADR-014**: Javadoc Standards.
- **ADR-021**: Lombok para Boilerplate.
- **ADR-028**: JWT para Autenticação Stateless.
- **ADR-060**: Configuração Extensível Modular.

## Achados principais

1. **Duplicação de lógica JJWT**: `JwtCoreManager` (service) contém toda a lógica de construção de `SecretKey`, validação de assinatura, extração de claims e expiração. A view consome `JwtManager` via beans do service/rest, mas não tem sua própria implementação.
2. **`JwtManager` sem métodos default**: A interface expõe apenas assinaturas abstratas, forçando cada implementação a reescrever lógica comum.
3. **`JwtManager` em `ia-core-security-model`**: A interface está no módulo de modelo, mas é consumida por camadas superiores (service, view, rest). Mover para `security-service-model` alinha com o padrão de DTOs e modelos de serviço já existentes ali (`JwtAuthenticationResponseDTO`, `CryptUtils`, etc.).
4. **View sem implementação própria de `JwtManager`**: As classes de view (`TokenRefreshManager`, `JwtUserProvider`, `AuthenticationDetails`) dependem de beans definidos em outras camadas, acoplando a view ao service/rest.

## Gaps identificados

- Nenhum gap crítico. A refatoração é mecânica: criar `JwtUtil`, adicionar métodos `default`, migrar interface, criar `JwtCoreViewManager`, atualizar imports.
- Será necessário decidir como `JwtUtil` obtém a `SecretKey` (derivada de `jwt.secret`): via parâmetro, via `SecurityConfigurationProvider`, ou via método estático que aceita a string base64.

## Recomendações para a spec

1. Executar T-001 a T-008 em ordem, com T-003 (migração de `JwtManager`) antes de T-007 (atualização de imports) para evitar referências quebradas.
2. `JwtUtil` deve receber a `SecretKey` como parâmetro ou derivá-la internamente a partir de um secret configurado, mantendo-se como utilitário puro sem dependência de Spring.
3. `JwtCoreViewManager` deve ser declarada como bean na configuração de segurança da view para que as classes de view a injetem diretamente.
4. Atualizar testes existentes que mockam `JwtManager` para continuar funcionando com a interface migrada.
