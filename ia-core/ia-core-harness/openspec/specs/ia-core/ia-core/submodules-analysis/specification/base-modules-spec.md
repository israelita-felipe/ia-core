# Especificação de Módulos Base (Model, Service, Service-Model, REST, View)

## Visão Geral

The base modules provide the foundational components for the ia-core framework. All other modules depend on these base modules for entities, services, DTOs, REST controllers, and UI components.

## Resumo do Módulo

| Module | Purpose | Complexity | Security Criticality |
|--------|---------|------------|---------------------|
| ia-core-model | Base entities and models | Medium | Low |
| ia-core-service | Base services | High | Medium |
| ia-core-service-model | Base DTOs | Medium | Low |
| ia-core-rest | Base REST controllers | Medium | Medium |
| ia-core-view | Base Vaadin components | High | Medium |

---

## 1. ia-core-model

### Visão Geral

Provides base entities, TSID generation, and specification pattern for all domain models.

### Key Components

**BaseEntity**
- TSID-based ID generation (ADR-015)
- Audit fields (createdAt, updatedAt, createdBy, updatedBy)
- Soft delete support
- Version field for optimistic locking (ADR-026)

**AbstractEntity**
- Base entity implementation
- Common entity behavior
- JPA annotations

**TSID Generator**
- Time-Sorted Unique Identifier generation
- Distributed ID generation
- Database-friendly IDs

**Specification Pattern**
- Dynamic query building (ADR-002)
- Filter composition
- Type-safe queries

### Arquitetura

```
BaseEntity (Abstract)
    ↓
Domain Entity (extends BaseEntity)
    ↓
JPA Repository
    ↓
Database
```

### Preocupações de Segurança

**Low Vulnerabilities:**
1. **No Entity-Level Validation** - Invalid entity states
2. **No Field-Level Encryption** - Sensitive data exposure
3. **No Audit Field Protection** - Audit tampering

### Lista de Verificação para Caça a Bugs

- [ ] Verificar TSID generation is unique
- [ ] Verificar TSID is sortable by time
- [ ] Verificar audit fields are populated
- [ ] Verificar soft delete works correctly
- [ ] Verificar version field works for optimistic locking
- [ ] Verificar specification pattern works correctly
- [ ] Verificar entity relationships are correct

---

## 2. ia-core-service

### Visão Geral

Provides base services for CRUD operations, event publishing, and business logic orchestration.

### Key Components

**AbstractCrudService**
- Base CRUD operations
- Generic CRUD implementation
- Event publishing
- Transaction management

**AbstractService**
- Base service class
- Common service behavior
- Configuration management

**ServiceConfig**
- Dependency injection (ADR-004)
- Service configuration
- Bean registration

**Event Publishing**
- Domain events (ADR-005)
- Event publishing
- Event listeners

**Business Rule Chain**
- Rule validation (ADR-018)
- Rule composition
- Rule execution

**Service Validator**
- Dynamic validation (ADR-019)
- Validator registration
- Validator execution

### Arquitetura

```
AbstractCrudService
    ↓
Domain Service (extends AbstractCrudService)
    ↓
Repository
    ↓
Database
```

### Fluxos Chave

**CRUD Flow:**
```mermaid
sequenceDiagram
    participant Controller as Controller
    participant Service as AbstractCrudService
    participant Validator as Service Validator
    participant RuleChain as Business Rule Chain
    participant Repository as Repository
    participant DB as Database

    Controller->>Service: save(DTO)
    Service->>Validator: validate(DTO)
    Validator-->>Service: Validation result
    Service->>RuleChain: applyRules(DTO)
    RuleChain-->>Service: Rule result
    Service->>Repository: save(Entity)
    Repository->>DB: Insert/Update
    DB-->>Repository: Success
    Repository-->>Service: Entity
    Service->>Service: publishEvent(Entity)
    Service-->>Controller: DTO
```

### Preocupações de Segurança

**Medium Vulnerabilities:**
1. **No Automatic Authorization** - Manual authorization required
2. **No Input Validation by Default** - Validation must be added
3. **No Output Sanitization** - Output must be sanitized

**Low Vulnerabilities:**
4. **No Audit Logging** - No automatic audit trail
5. **No Rate Limiting** - No protection against abuse

### Lista de Verificação para Caça a Bugs

- [ ] Verificar CRUD operations work correctly
- [ ] Verificar validators are called before operations
- [ ] Verificar business rules are applied
- [ ] Verificar events are published
- [ ] Verificar transactions are managed correctly
- [ ] Verificar optimistic locking works
- [ ] Verificar soft delete works
- [ ] Verificar authorization is checked (manual)
- [ ] Verificar input validation is added
- [ ] Verificar output sanitization is added

---

## 3. ia-core-service-model

### Visão Geral

Provides base DTOs, filter DTOs, search request DTOs, and response DTOs for all services.

### Key Components

**Base DTOs**
- Base DTO interface
- Common DTO behavior
- Clone support

**Filter DTOs**
- FilterRequestDTO
- Filter composition
- Type-safe filters

**Search Request DTOs**
- SearchRequestDTO
- Pagination support
- Sorting support

**Response DTOs**
- Base response structure
- Error responses
- Success responses

**Mappers**
- MapStruct integration (ADR-001)
- Entity-DTO mapping
- DTO-Entity mapping

### Arquitetura

```
Entity
    ↓
Mapper (MapStruct)
    ↓
DTO
    ↓
Controller/Service
```

### Preocupações de Segurança

**Low Vulnerabilities:**
1. **No DTO Validation by Default** - Validation must be added
2. **No DTO Sanitization** - Sanitization must be added
3. **No DTO Size Limits** - Size limits must be added

### Lista de Verificação para Caça a Bugs

- [ ] Verificar mappers work correctly
- [ ] Verificar DTOs are validated
- [ ] Verificar filters work correctly
- [ ] Verificar pagination works correctly
- [ ] Verificar sorting works correctly
- [ ] Verificar DTOs are sanitized
- [ ] Verificar DTO size is limited
- [ ] Verificar cloneObject works correctly

---

## 4. ia-core-rest

### Visão Geral

Provides base REST controllers, exception handlers, and OpenAPI documentation for all REST endpoints.

### Key Components

**Base Controllers**
- AbstractCrudController
- Base controller behavior
- Generic CRUD endpoints

**Exception Handlers**
- Global exception handling
- Error response formatting
- HTTP status mapping

**OpenAPI Documentation**
- @Operation annotations
- @Tag annotations
- API documentation

**Filters**
- Request filters
- Response filters
- Security filters

### Arquitetura

```
REST Request
    ↓
Filter
    ↓
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
    ↓
Response
```

### Fluxos Chave

**REST Request Flow:**
```mermaid
sequenceDiagram
    participant Client as Client
    participant Filter as Filter
    participant Controller as Controller
    participant Service as Service
    participant ExceptionHandler as ExceptionHandler

    Client->>Filter: HTTP Request
    Filter->>Filter: Validate request
    Filter->>Controller: Forward request
    Controller->>Service: Call service
    Service-->>Controller: Result
    Controller-->>Filter: Response
    Filter-->>Client: HTTP Response

    alt Exception
        Service--x>ExceptionHandler: Exception
        ExceptionHandler->>ExceptionHandler: Format error
        ExceptionHandler-->>Client: Error Response
    end
```

### Preocupações de Segurança

**Medium Vulnerabilities:**
1. **No Automatic Authorization** - Manual authorization required
2. **No Rate Limiting** - No protection against abuse
3. **No Input Validation by Default** - Validation must be added

**Low Vulnerabilities:**
4. **No CORS Configuration** - CORS must be configured
5. **No CSRF Protection** - CSRF must be added

### Lista de Verificação para Caça a Bugs

- [ ] Verificar controllers work correctly
- [ ] Verificar exception handling works
- [ ] Verificar OpenAPI documentation is correct
- [ ] Verificar filters work correctly
- [ ] Verificar authorization is checked (manual)
- [ ] Verificar input validation is added
- [ ] Verificar rate limiting is added
- [ ] Verificar CORS is configured
- [ ] Verificar CSRF protection is added

---

## 5. ia-core-view

### Visão Geral

Provides base Vaadin components, views, and UI patterns for all Vaadin-based applications.

### Key Components

**Base Views**
- AbstractView
- FormView
- GridView
- DialogView

**UI Components**
- Base components
- Reusable components
- Component composition

**Layouts**
- Base layouts
- Responsive layouts
- Navigation

**Converters**
- Data converters
- Type conversion
- Formatting

**Validators**
- UI validators
- Form validation
- Input validation

### Arquitetura

```
Vaadin UI
    ↓
View
    ↓
Manager/Service
    ↓
Repository
    ↓
Database
```

### Fluxos Chave

**View Flow:**
```mermaid
sequenceDiagram
    participant User as User
    participant View as View
    participant Manager as Manager
    participant Service as Service

    User->>View: Interact with UI
    View->>View: Validate input
    View->>Manager: Call manager
    Manager->>Service: Call service
    Service-->>Manager: Result
    Manager-->>View: Updated data
    View->>View: Update UI
    View-->>User: Updated UI
```

### Preocupações de Segurança

**Medium Vulnerabilities:**
1. **No Automatic Authorization** - Manual authorization required
2. **No XSS Protection by Default** - XSS must be prevented
3. **No CSRF Protection** - CSRF must be added

**Low Vulnerabilities:**
4. **No Input Validation by Default** - Validation must be added
5. **No Rate Limiting** - No protection against abuse

### Lista de Verificação para Caça a Bugs

- [ ] Verificar views work correctly
- [ ] Verificar managers work correctly
- [ ] Verificar converters work correctly
- [ ] Verificar validators work correctly
- [ ] Verificar authorization is checked (manual)
- [ ] Verificar XSS protection is added
- [ ] Verificar CSRF protection is added
- [ ] Verificar input validation is added
- [ ] Verificar rate limiting is added
- [ ] Verificar UI is responsive

---

## Cross-Module Security Concerns

### Authorization
- **Service:** No automatic authorization (manual checks required)
- **REST:** No automatic authorization (manual checks required)
- **View:** No automatic authorization (manual checks required)

### Validation
- **Service:** No automatic input validation (must be added)
- **Service-Model:** No automatic DTO validation (must be added)
- **REST:** No automatic input validation (must be added)
- **View:** No automatic input validation (must be added)

### Sanitization
- **Service-Model:** No automatic output sanitization (must be added)
- **REST:** No automatic output sanitization (must be added)
- **View:** No automatic XSS protection (must be added)

### Rate Limiting
- **REST:** No automatic rate limiting (must be added)
- **View:** No automatic rate limiting (must be added)

### Audit Logging
- **Service:** No automatic audit logging (must be added)
- **REST:** No automatic audit logging (must be added)

---

## Estratégia de Testes

### Model Module
- Test entity relationships
- Test TSID generation
- Test specification pattern
- Test soft delete
- Test optimistic locking

### Service Module
- Test CRUD operations
- Test validators
- Test business rules
- Test event publishing
- Test transactions

### Service-Model Module
- Test mappers
- Test DTOs
- Test filters
- Test pagination
- Test sorting

### REST Module
- Test controllers
- Test exception handling
- Test filters
- Test OpenAPI documentation

### View Module
- Test views
- Test managers
- Test converters
- Test validators
- Test UI interactions

---

## Considerações de Performance

### Model
- Optimize entity loading
- Use lazy loading appropriately
- Optimize queries

### Service
- Use caching where appropriate
- Optimize database queries
- Use batch operations

### Service-Model
- Optimize mapping
- Use efficient serialization

### REST
- Use compression
- Implement caching
- Optimize response size

### View
- Optimize UI rendering
- Use lazy loading
- Implement pagination

---

## Monitoramento

### Model
- Entity creation rate
- Entity update rate
- Query performance

### Service
- Service call rate
- Service response time
- Error rate

### Service-Model
- Mapping performance
- DTO size

### REST
- Request rate
- Response time
- Error rate
- Endpoint usage

### View
- View render time
- User interactions
- Error rate

---

## Melhores Práticas

### Model
- Use TSID for all entities
- Implement soft delete
- Use optimistic locking
- Document entity relationships

### Service
- Use Service Validator Pattern
- Use Business Rule Chain Pattern
- Publish domain events
- Use transactions correctly

### Service-Model
- Use MapStruct for mapping
- Validate DTOs
- Sanitize output
- Limit DTO size

### REST
- Implement authorization
- Implement rate limiting
- Validate input
- Sanitize output
- Document with OpenAPI

### View
- Implement authorization
- Implement XSS protection
- Implement CSRF protection
- Validate input
- Use responsive design

---

## Resumo de Problemas Críticos

### Must Fix (High Priority)

1. **No Automatic Authorization** - Manual authorization required in all layers
2. **No Automatic Validation** - Validation must be added in all layers
3. **No Automatic Sanitization** - Sanitization must be added in all layers

### Should Fix (Medium Priority)

4. **No Rate Limiting** - Must be added to REST and View
5. **No Audit Logging** - Must be added to Service and REST
6. **No CSRF Protection** - Must be added to REST and View
7. **No XSS Protection** - Must be added to View

### Nice to Fix (Low Priority)

8. **No CORS Configuration** - Should be configured
9. **No Entity-Level Validation** - Should be added
10. **No Field-Level Encryption** - Should be added for sensitive fields
