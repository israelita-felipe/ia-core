# TC-CDU102 - Registro de Token

## Identificador
TC-CDU102

## CDU Relacionado
[UC-102](../use_cases/UC-102-emitir-token.md) - Emitir Token

## RN Relacionada
RN-JWT-001 - Registro de Token Obrigatório

## Descrição
Verificar que todo token emitido contém `jti` e é persistido no registry com `status=ACTIVE`, publicando `TokenIssuedEvent` somente após o commit.

## Pré-condições
- `ia-core-security-service` configurado com banco de teste
- Tabela `JWT_TOKEN_RECORD` criada pela migration Flyway

## Dados de Teste
- `sub`: `usuario-teste`
- scopes: `[ROLE_USER]`
- expiração: 30 minutos
- `jti`: gerado automaticamente (UUID)

## Cenários de Teste

### Cenário 1 - Emissão registra o token
**Dado** (Given) que o usuário `usuario-teste` está autenticado e solicita um token
**Quando** (When) o token é emitido com sucesso
**Então** (Then) o token contém o claim `jti` e existe um `JwtTokenRecord` com o mesmo `jti`, `sub` e `status=ACTIVE`
**E** `TokenIssuedEvent` é publicado após o commit

### Cenário 2 - Falha na persistência não entrega o token
**Dado** (Given) que o banco está indisponível durante a gravação do registro
**Quando** (When) a emissão é solicitada
**Então** (Then) nenhum token é entregue e nenhum registro parcial permanece

### Cenário 3 - jti único
**Dado** (Given) que dois tokens são emitidos em sequência
**Quando** (When) os registros são comparados
**Então** (Then) os `jti` são diferentes e a constraint única é respeitada

### Cenário 4 - Token bruto não é persistido
**Dado** (Given) um token emitido e registrado
**Quando** (When) o registro é consultado no banco
**Então** (Then) `tokenHash` contém o SHA-256 do token e o valor bruto do token não aparece em nenhuma coluna

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service |
| Change | token-storage-management |
| Autor | Israel Araújo |
