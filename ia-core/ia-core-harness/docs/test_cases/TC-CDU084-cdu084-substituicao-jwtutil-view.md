# TC-CDU084 - CDU084-Substituicao-JwtManager-por-JwtUtil-View

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-084-Substituicao-JwtManager-por-JwtUtil-View

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-084-Substituicao-JwtManager-por-JwtUtil-View |
| Módulo | ia-core-security-view |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-VIEW-SEC-006 |

## Cenarios de Teste

### TC-CDU084-001: JwtUtil fornece getJwtSecret() lendo variavel de ambiente JWT_SECRET

**Cenario:** getJwtSecret() retorna o valor da variavel de ambiente JWT_SECRET

**Dado** que a variavel de ambiente JWT_SECRET esta definida com um segredo Base64 valido

**Quando** o metodo `JwtUtil.getJwtSecret()` é invocado

**Entao** o metodo retorna o valor exato da variavel de ambiente JWT_SECRET

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-002: JwtUtil fornece getSigningKey() construindo SecretKey

**Cenario:** getSigningKey() retorna SecretKey valida a partir de JWT_SECRET

**Dado** que a variavel de ambiente JWT_SECRET esta definida com um segredo Base64 valido (32+ bytes decodificados)

**Quando** o metodo `JwtUtil.getSigningKey()` é invocado

**Entao** o metodo retorna uma `SecretKey` nao nula construída via `buildSecretKey(getJwtSecret())`

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-003: JwtCoreViewManager removido do security-view

**Cenario:** A classe JwtCoreViewManager nao existe mais no codigo-fonte

**Dado** que o modulo ia-core-security-view foi refatorado

**Quando** busca-se a classe `JwtCoreViewManager` no pacote `com.ia.core.security.view.authentication`

**Entao** a classe nao e encontrada (arquivo excluido)

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-004: JwtUserProvider nao depende de JwtManager

**Cenario:** JwtUserProvider usa JwtUtil estaticamente sem injetar JwtManager

**Dado** que JwtUserProvider foi refatorado

**Quando** o construtor de JwtUserProvider é inspecionado

**Entao** nao há parametro do tipo `JwtManager`
**E** os métodos `getUserCodeFromJWT`, `getUserNameFromJWT` e `getFunctionalitiesFromJWT` usam `JwtUtil.getSigningKey()` e metodos estaticos de `JwtUtil`

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-005: AuthenticationDetails nao injeta JwtManager

**Cenario:** AuthenticationDetails cria JwtUserProvider sem parametros de JwtManager

**Dado** que AuthenticationDetails foi refatorado

**Quando** o construtor de AuthenticationDetails e o metodo createUser() sao inspecionados

**Entao** nao há campo `jwtManager`
**E** `createUser()` instancia `new JwtUserProvider()` sem argumentos

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-006: TokenRefreshManager usa JwtUtil para expiracao

**Cenario:** TokenRefreshManager verifica expiracao via JwtUtil.getSigningKey() e JwtUtil.extractExpiration()

**Dado** que TokenRefreshManager foi refatorado

**Quando** os metodos `shouldRefreshToken()` e `refreshAccessTokenWithLock()` sao inspecionados

**Entao** nao há campo `jwtManager`
**E** a expiracao e obtida via `JwtUtil.extractExpiration(token, JwtUtil.getSigningKey())`

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-007: Testes unitarios atualizados sem mock de JwtManager

**Cenario:** AuthenticationDetailsTest e TokenRefreshManagerTest nao mockam JwtManager

**Dado** que os testes de unidade do security-view foram atualizados

**Quando** os arquivos de teste sao inspecionados

**Entao** nao há import de `com.ia.core.security.service.model.authentication.JwtManager`
**E** nao há mock de `JwtManager.class`

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-008: Pom do security-view tem property parametrizada para jwt.secret

**Cenario:** O pom.xml do ia-core-security-view contem property para jwt.secret

**Dado** que o pom.xml foi atualizado

**Quando** o arquivo pom.xml e inspecionado

**Entao** existe uma property `ia.core.security.jwt.secret` (ou similar) que pode ser sobrescrito por aplicacoes consumidoras

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-009: application.yml do security-view define ia-core.security.jwt.secret=${JWT_SECRET}

**Cenario:** O application.yml mapeia a propriedade Spring para a variavel de ambiente

**Dado** que o application.yml foi criado no security-view

**Quando** o arquivo application.yml e inspecionado

**Entao** contem `ia-core.security.jwt.secret: \${JWT_SECRET}`

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006

---

### TC-CDU084-010: Modulo compila e testes passam

**Cenario:** Build e testes do modulo ia-core-security-view executam com sucesso

**Dado** que todas as alteracoes foram implementadas

**Quando** `mvn test -pl ia-core-security-view` e executado

**Entao** o modulo compila sem erros
**E** todos os testes unitarios passam
**E** a cobertura de testes e >= 85%

**Referencia CDU:** UC-084-Substituicao-JwtManager-por-JwtUtil-View
**Referencia RN:** RN-VIEW-SEC-006
