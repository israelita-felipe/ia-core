---
name: documenting-openapi-swagger-for-rest-controllers
description: >-
  Implementing complete and professional OpenAPI/Swagger documentation in Spring Boot REST
  controllers using springdoc-openapi to generate precise and useful specifications for developers
  and API consumers. Use when creating new REST endpoints, documenting existing controllers,
  improving API documentation for frontend integration, generating SDKs or clients automatically,
  or facilitating API testing and debugging.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - openapi
  - swagger
  - rest
  - documentation
  - spring-boot
---

# Documentando OpenAPI/Swagger para REST Controllers

Implementando documentação profissional OpenAPI/Swagger para controllers REST.

## 💡 Quando Usar Esta Skill

- Ao criar novos endpoints REST
- Ao documentar controllers existentes
- Ao melhorar documentação de API para integração frontend
- Ao gerar SDKs ou clientes automaticamente
- Ao facilitar testes e debug de API

## ⚡ Referência Rápida

**Dependência**: `springdoc-openapi-starter-webmvc-ui`

**Anotações**: `@Tag`, `@Operation`, `@ApiResponses`, `@ApiResponse`, `@Parameter`, `@Schema`

**Acesso**: Swagger UI em `/swagger-ui.html`, OpenAPI JSON em `/v3/api-docs`

**Segurança**: Autenticação JWT via `@SecurityRequirement`

## 📝 Exemplos de Código

### Exemplo 1: Dependência Maven

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.5</version>
</dependency>
```

### Exemplo 2: Configuração OpenAPI

```java
@Bean
static OpenAPI customOpenAPI() {
    SecurityScheme securityScheme = new SecurityScheme()
        .name("Bearer Authentication")
        .type(SecurityScheme.Type.HTTP)
        .scheme("Bearer")
        .bearerFormat("JWT");

    return new OpenAPI()
        .info(new Info()
            .title("API Gestão")
            .version("1.0")
            .description("API para gestão de sistemas"))
        .addSecurityItem(new SecurityRequirement()
            .addList("Bearer Authentication"))
        .components(new Components()
            .addSecuritySchemes("Bearer Authentication", securityScheme));
}
```

### Exemplo 3: @Tag no Controller

```java
@Tag(name = "Usuário", description = "Gerenciamento de usuários do sistema")
@RestController
@RequestMapping("/api/${api.version}/user")
public class UserController extends DefaultBaseController<User, UserDTO> {
    // ...
}
```

### Exemplo 4: @Operation no Método

```java
@Operation(
    summary = "Lista usuários com paginação",
    description = "Retorna uma lista paginada de usuários conforme os critérios de busca informados"
)
@PostMapping("/all")
public ResponseEntity<Page<UserDTO>> findAll(@Valid @RequestBody SearchRequestDTO request) {
    return super.findAll(request);
}
```

### Exemplo 5: @ApiResponses

```java
@Operation(summary = "Busca usuário por ID")
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Usuário encontrado",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = UserDTO.class))),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
        content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class))),
    @ApiResponse(responseCode = "401", description = "Token inválido ou expirado")
})
@GetMapping("/{id}")
public ResponseEntity<UserDTO> findById(@PathVariable Long id) {
    return super.findById(id);
}
```

### Exemplo 6: @Parameter

```java
@Operation(summary = "Busca usuário por ID")
@GetMapping("/{id}")
public ResponseEntity<UserDTO> findById(
    @Parameter(description = "ID do usuário a ser buscado", required = true, example = "123")
    @PathVariable Long id) {
    return super.findById(id);
}
```

### Exemplo 7: @Schema no DTO

```java
@Schema(description = "Dados de um usuário do sistema")
public record UserDTO(
    @Schema(description = "ID único do usuário", example = "123", accessMode = READ_ONLY)
    Long id,
    
    @Schema(description = "Nome completo do usuário", example = "João Silva",
            minLength = 2, maxLength = 100)
    String name,
    
    @Schema(description = "Email do usuário", example = "joao.silva@email.com",
            format = "email")
    String email,
    
    @Schema(description = "Status do usuário", example = "ACTIVE")
    UserStatus status
) implements DTO<Long> {
    // ...
}
```

### Exemplo 8: Controller Documentado Completo

```java
@Tag(name = "Usuário", description = "Gerenciamento de usuários do sistema")
@RestController
@RequestMapping("/api/${api.version}/user")
@RequiredArgsConstructor
public class UserController extends DefaultBaseController<User, UserDTO> {

    @Operation(
        summary = "Lista usuários com paginação",
        description = "Retorna uma lista paginada de usuários conforme os filtros aplicados",
        security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Token inválido ou expirado")
    })
    @PostMapping("/all")
    @Override
    public ResponseEntity<Page<UserDTO>> findAll(@Valid @RequestBody SearchRequestDTO request) {
        return super.findAll(request);
    }
}
```

## 🔧 Referência de API

**Anotações Principais**:
- `@Tag`: Agrupa endpoints no Swagger UI
- `@Operation`: Documenta operação do endpoint
- `@ApiResponses`: Lista códigos de resposta possíveis
- `@ApiResponse`: Documenta resposta específica
- `@Parameter`: Documenta parâmetros de path/query
- `@Schema`: Documenta estruturas de DTO

**Pontos de Acesso**:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 🏗️ Arquitetura

**Estrutura de Documentação**:
1. Nível de Controller: @Tag para agrupamento
2. Nível de Método: @Operation para descrição
3. Nível de Resposta: @ApiResponses para códigos
4. Nível de Parâmetro: @Parameter para detalhes
5. Nível de DTO: @Schema para estruturas de dados

**Melhores Práticas**:
- Use @Tag em todos os controllers
- Documente todos os métodos com @Operation
- Inclua @ApiResponses para todos os códigos de resposta
- Use @Parameter para parâmetros de path/query
- Documente DTOs com @Schema
- Sempre inclua @SecurityRequirement para endpoints protegidos

## ⚠️ Problemas Comuns

**Problema**: @Tag ausente no controller
**Solução**: Adicionar @Tag com nome e descrição

**Problema**: @ApiResponses não documentado
**Solução**: Adicionar @ApiResponses com todos os códigos de resposta possíveis

**Problema**: DTOs não documentados
**Solução**: Adicionar @Schema com descrições e exemplos

**Problema**: Segurança não documentada
**Solução**: Adicionar @SecurityRequirement aos endpoints protegidos

## 📚 References

- [SpringDoc OpenAPI](https://springdoc.org/)
- [OpenAPI 3.0 Specification](https://swagger.io/specification/)
- [ADR-024: API Versioning](/home/israel/git/ia-core-apps/ia-core/ADR/024-api-versioning-via-url-path.md)
