# Especificação ia-core-flyway*

## Visão Geral

The ia-core-flyway* modules provide database migration management using Flyway. The system supports multi-module migrations, migration execution tracking, and schema validation.

## Estrutura do Módulo

```
ia-core-flyway-view (Vaadin UI)
    ↓
ia-core-flyway-service-model (DTOs)
    ↓
ia-core-flyway-service (Business logic)
    ↓
ia-core-flyway-model (Entities)
```

## Dependências do Módulo

```mermaid
graph TD
    A[ia-core-flyway-view] --> B[ia-core-flyway-service-model]
    B --> C[ia-core-flyway-service]
    C --> D[ia-core-flyway-model]
    C --> E[ia-core-service]
    D --> F[ia-core-model]
    A --> G[ia-core-view]
    C --> H[Flyway]
```

## Modelo de Entidade

### Entidades Principais

1. **FlywayExecution** - Migration execution tracking
   - Migration version
   - Migration description
   - Execution status
   - Execution timestamp
   - Execution duration
   - Success/failure flag

## Arquitetura Diagram

```mermaid
classDiagram
    class FlywayExecution {
        +String version
        +String description
        +String scriptName
        +ExecutionStatus status
        +LocalDateTime executionTime
        +Long duration
        +Boolean success
        +String errorMessage
    }

    class FlywayConfiguration {
        +String locations
        +String baselineVersion
        +Boolean baselineOnMigrate
        +Boolean cleanDisabled
        +String table
        +String schemas
    }

    class ModuleFlywayProperties {
        +String moduleName
        +String locations
        +Boolean enabled
    }

    class MultiFlywayMigrationStrategy {
        +migrate()
        +info()
        +validate()
        +baseline()
    }

    FlywayExecution --> FlywayConfiguration : tracks
    FlywayConfiguration --> ModuleFlywayProperties : configures
    MultiFlywayMigrationStrategy --> FlywayConfiguration : uses
```

## Componentes Chave

### Configuration

**FlywayConfigurationProvider**
- Flyway configuration management
- Module-specific configuration
- Migration location management

**FlywayProperties**
- Flyway property definitions
- Module properties
- Constants

**CoreFlywayConfiguration**
- Core Flyway configuration
- Spring integration
- Bean configuration

**MultiFlywayMigrationStrategy**
- Multi-module migration strategy
- Migration orchestration
- Module coordination

**PrefixedMigrationResolver**
- Prefixed migration resolver
- Module-specific migration prefixes
- Migration file resolution

### Execution Services

**FlywayExecutionService**
- Migration execution tracking
- Execution history management
- Execution status updates

**AbstractFlywayExecutionService**
- Base execution service
- Common execution logic
- Template methods

**FlywayExecutionContextProvider**
- Execution context management
- Context injection
- Context validation

## Fluxos

### 1. Migration Execution Flow

```mermaid
sequenceDiagram
    participant UI as Vaadin UI
    participant Strategy as MultiFlywayMigrationStrategy
    participant Flyway as Flyway
    participant DB as Database
    participant Service as FlywayExecutionService
    participant Tracker as FlywayExecution

    UI->>Strategy: migrate()
    Strategy->>Strategy: Load module configurations
    Strategy->>Strategy: Order modules by dependency

    loop For each module
        Strategy->>Flyway: configure(module)
        Flyway->>Flyway: Load migrations
        Flyway->>DB: Check schema version
        Flyway->>Flyway: Identify pending migrations
        Flyway->>DB: Execute migration
        DB-->>Flyway: Success/Failure
        Flyway-->>Strategy: Migration result
        Strategy->>Service: recordExecution(migration, result)
        Service->>Tracker: save(FlywayExecution)
    end

    Strategy-->>UI: Migration complete
```

### 2. Schema Validation Flow

```mermaid
flowchart TD
    A[Start: Validate Schema] --> B[Load Flyway Configuration]
    B --> C[Connect to Database]
    C --> D{Connection Successful?}
    D -->|No| E[Throw ConnectionException]
    D -->|Yes| F[Check Flyway Schema Table]
    F --> G{Table Exists?}
    G -->|No| H[Create Flyway Schema Table]
    G -->|Yes| I[Read Migration History]
    H --> I
    I --> J[Compare with Migration Files]
    J --> K{Schema Valid?}
    K -->|No| L[Throw ValidationException]
    K -->|Yes| M[Return Validation Success]

    style E fill:#ffcccc
    style L fill:#ffcccc
    style M fill:#ccffcc
```

### 3. Multi-Module Migration Flow

```mermaid
flowchart TD
    A[Start: Multi-Module Migrate] --> B[Load All Module Configurations]
    B --> C[Build Dependency Graph]
    C --> D[Topological Sort]
    D --> E{Dependencies Valid?}
    E -->|No| F[Throw DependencyException]
    E -->|Yes| G[Execute Migrations in Order]

    G --> H[Module 1 Migration]
    H --> I{Success?}
    I -->|No| J[Stop and Rollback]
    I -->|Yes| K[Module 2 Migration]

    K --> L{Success?}
    L -->|No| J
    L -->|Yes| M[Continue with Next Module]

    M --> N{More Modules?}
    N -->|Yes| K
    N -->|No| O[All Migrations Complete]

    J --> P[Return Failure]
    O --> Q[Return Success]

    style P fill:#ffcccc
    style Q fill:#ccffcc
```

### 4. Baseline Flow

```mermaid
sequenceDiagram
    participant UI as Vaadin UI
    participant Strategy as MultiFlywayMigrationStrategy
    participant Flyway as Flyway
    participant DB as Database

    UI->>Strategy: baseline(version)
    Strategy->>Flyway: baseline(version)
    Flyway->>DB: Check existing schema
    DB-->>Flyway: Schema exists
    Flyway->>DB: Create flyway_schema_history table
    Flyway->>DB: Insert baseline record
    Flyway-->>Strategy: Baseline complete
    Strategy-->>UI: Baseline successful
```

## Preocupações de Segurança

### Critical Vulnerabilities

1. **SQL Injection in Migration Scripts**
   - Location: Migration SQL files
   - Issue: User-controlled parameters in migration scripts
   - Impact: SQL injection, data corruption
   - Fix: Use parameterized migrations, validate all inputs

2. **No Migration Script Validation**
   - Location: FlywayExecutionService
   - Issue: Migration scripts not validated before execution
   - Impact: Malicious migrations, data corruption
   - Fix: Implement script validation, approval workflow

### High Vulnerabilities

3. **No Rollback Mechanism**
   - Location: FlywayExecutionService
   - Issue: Failed migrations cannot be rolled back
   - Impact: Data inconsistency, manual recovery required
   - Fix: Implement rollback scripts, transaction management

4. **No Migration Approval Workflow**
   - Location: MultiFlywayMigrationStrategy
   - Issue: Migrations execute without approval
   - Impact: Unauthorized schema changes
   - Fix: Implement approval workflow, role-based access

5. **No Concurrent Migration Prevention**
   - Location: MultiFlywayMigrationStrategy
   - Issue: Multiple migrations can run concurrently
   - Impact: Schema conflicts, data corruption
   - Fix: Implement migration lock, distributed lock

### Medium Vulnerabilities

6. **No Migration Audit Logging**
   - Location: FlywayExecutionService
   - Issue: Migrations not audited
   - Impact: Difficult to track changes
   - Fix: Implement audit logging

7. **No Migration Permission Validation**
   - Location: FlywayExecutionService
   - Issue: No permission checks on migration execution
   - Impact: Unauthorized schema changes
   - Fix: Implement permission validation

8. **No Schema Validation Before Migration**
   - Location: FlywayExecutionService
   - Issue: Schema not validated before migration
   - Impact: Migration may break existing schema
   - Fix: Implement pre-migration validation

### Low Vulnerabilities

9. **No Migration Size Limits**
   - Location: Migration files
   - Issue: No limit on migration file size
   - Impact: Memory exhaustion, long execution times
   - Fix: Implement size limits

10. **No Migration Timeout**
    - Location: FlywayExecutionService
    - Issue: No timeout on migration execution
    - Impact: Hanging migrations, resource exhaustion
    - Fix: Implement execution timeout

## Lista de Verificação para Caça a Bugs

### Migration Execution

- [ ] Verificar migration scripts are parameterized (CRÍTICA)
- [ ] Verificar migration scripts are validated (CRÍTICA)
- [ ] Verificar rollback scripts exist (ALTA)
- [ ] Verificar migration approval workflow exists (ALTA)
- [ ] Verificar concurrent migrations are prevented (ALTA)
- [ ] Verificar migration permissions are validated (MÉDIA)
- [ ] Verificar migration audit logging exists (MÉDIA)
- [ ] Verificar schema validation before migration (MÉDIA)
- [ ] Verificar migration size is limited (BAIXA)
- [ ] Verificar migration timeout is enforced (BAIXA)

### Configuration

- [ ] Verificar Flyway configuration is validated
- [ ] Verificar module dependencies are validated
- [ ] Verificar migration locations are correct
- [ ] Verificar baseline configuration is correct
- [ ] Verificar clean-disabled is enforced in production

### Execution Tracking

- [ ] Verificar migration execution is tracked
- [ ] Verificar execution status is updated
- [ ] Verificar execution duration is measured
- [ ] Verificar execution errors are logged
- [ ] Verificar execution history is maintained

### Multi-Module

- [ ] Verificar module dependencies are resolved correctly
- [ ] Verificar modules are migrated in correct order
- [ ] Verificar module isolation is maintained
- [ ] Verificar module prefixes are applied correctly
- [ ] Verificar module-specific configurations work

### General

- [ ] Verificar all services use Service Validator Pattern
- [ ] Verificar all services use Business Rule Chain Pattern
- [ ] Verificar failed migrations are handled correctly
- [ ] Verificar database connections are managed correctly
- [ ] Verificar transactions are used correctly
- [ ] Verificar schema history table is secured

## Especificações de Componentes

### MultiFlywayMigrationStrategy

**Responsibilities:**
- Multi-module migration orchestration
- Module dependency resolution
- Migration execution coordination

**Key Methods:**
- `migrate()` - Execute all pending migrations
- `info()` - Show migration status
- `validate()` - Validate schema
- `baseline()` - Baseline existing schema

**Security Concerns:**
- **ALTA:** No approval workflow
- **ALTA:** No concurrent migration prevention
- **MÉDIA:** No permission validation

### FlywayExecutionService

**Responsibilities:**
- Migration execution tracking
- Execution history management
- Execution status updates

**Key Methods:**
- `recordExecution(FlywayExecutionDTO)` - Record migration execution
- `getExecutionHistory()` - Get execution history
- `getLatestExecution(String version)` - Get latest execution
- `getFailedExecutions()` - Get failed executions

**Security Concerns:**
- **CRÍTICA:** No script validation
- **ALTA:** No rollback mechanism
- **MÉDIA:** No audit logging
- **MÉDIA:** No permission validation

### FlywayConfigurationProvider

**Responsibilities:**
- Flyway configuration management
- Module-specific configuration
- Migration location management

**Key Configuration:**
- Migration locations
- Baseline version
- Schema table name
- Clean disabled flag

**Security Concerns:**
- **BAIXA:** No configuration validation

### PrefixedMigrationResolver

**Responsibilities:**
- Prefixed migration resolution
- Module-specific prefixes
- Migration file discovery

**Key Methods:**
- `resolveMigrations()` - Resolve migration files
- `applyPrefix()` - Apply module prefix
- `validatePrefix()` - Validate prefix format

**Security Concerns:**
- **BAIXA:** No prefix validation

## Pontos de Integração

### External Systems

1. **Flyway**
   - Migration engine
   - Schema versioning
   - Migration execution

2. **Database**
   - Schema management
   - Migration execution
   - Schema history

### Internal Systems

1. **ia-core-security**
   - Migration execution authorization
   - User permissions

## Estratégia de Testes

### Unit Tests
- Test migration logic without database
- Mock Flyway
- Test configuration validation
- Test dependency resolution

### Integration Tests
- Test with real database (Testcontainers)
- Test migration execution
- Test rollback
- Test multi-module migration

### E2E Tests
- Test complete migration flow
- Test migration approval
- Test migration rollback
- Test schema validation

## Considerações de Performance

### Migration Execution
- Optimize large migrations
- Use batch operations
- Implement migration chunking
- Optimize index creation

### Multi-Module
- Parallel independent migrations
- Cache module configurations
- Optimize dependency resolution

## Monitoramento

### Metrics to Track
- Migration execution count
- Migration execution time
- Migration failure rate
- Schema version
- Pending migrations count

### Alerts
- Migration failure
- Long-running migration
- Schema validation failure
- Migration conflict

## Melhores Práticas

### Migration Scripts
- Use parameterized migrations
- Include rollback scripts
- Test migrations in development
- Review migrations before deployment
- Document migration purpose

### Migration Management
- Use version control for migrations
- Never modify existing migrations
- Always add new migrations
- Use descriptive migration names
- Group related migrations

### Production
- Disable clean in production
- Use baseline for existing schemas
- Test migrations in staging first
- Have rollback plan ready
- Monitor migration execution
