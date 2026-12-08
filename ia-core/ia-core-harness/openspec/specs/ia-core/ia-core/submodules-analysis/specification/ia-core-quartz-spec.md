# Especificação ia-core-quartz*

## Visão Geral

The ia-core-quartz* modules provide job scheduling capabilities using Quartz Scheduler. The system supports cron-based scheduling, periodic jobs, job execution tracking, and job management through Vaadin UI.

## Estrutura do Módulo

```
ia-core-quartz-view (Vaadin UI)
    ↓
ia-core-quartz-service-model (DTOs)
    ↓
ia-core-quartz-service (Business logic)
    ↓
ia-core-quartz-model (Entities)
```

## Dependências do Módulo

```mermaid
graph TD
    A[ia-core-quartz-view] --> B[ia-core-quartz-service-model]
    B --> C[ia-core-quartz-service]
    C --> D[ia-core-quartz-model]
    C --> E[ia-core-service]
    D --> F[ia-core-model]
    A --> G[ia-core-view]
    C --> H[Quartz Scheduler]
```

## Modelo de Entidade

### Entidades Principais

1. **SchedulerConfig** - Job configuration
   - Job name and group
   - Job class
   - Job parameters
   - Trigger configuration

2. **SchedulerConfigTrigger** - Trigger configuration
   - Trigger type (CRON, SIMPLE)
   - Trigger schedule
   - Trigger metadata

3. **Periodicidade** - Periodicity configuration
   - Frequency (HOURLY, DAILY, WEEKLY, MONTHLY)
   - Interval
   - Recurrence pattern
   - Exclusions

4. **ExclusaoRecorrencia** - Recurrence exclusions
   - Exclusion dates
   - Exclusion patterns

### Enums

- **Frequencia** - HOURLY, DAILY, WEEKLY, MONTHLY, YEARLY
- **IntervaloTemporal** - SECONDS, MINUTES, HOURS, DAYS

## Arquitetura Diagram

```mermaid
classDiagram
    class SchedulerConfig {
        +String jobName
        +String jobGroup
        +String jobClass
        +String jobParameters
        +Set~SchedulerConfigTrigger~ triggers
    }

    class SchedulerConfigTrigger {
        +String triggerName
        +String triggerType
        +String cronExpression
        +LocalDateTime startTime
        +LocalDateTime endTime
    }

    class Periodicidade {
        +Frequencia frequencia
        +IntervaloTemporal intervalo
        +Integer valor
        +Set~Recorrencia~ recorrencias
        +Set~ExclusaoRecorrencia~ exclusoes
    }

    class Recorrencia {
        +DayOfWeek dayOfWeek
        +Integer dayOfMonth
        +Month month
    }

    class ExclusaoRecorrencia {
        +LocalDate dataExclusao
        +String padrao
    }

    class AbstractJob {
        +execute(JobExecutionContext)
        +getJobName()
        +getJobGroup()
    }

    SchedulerConfig "1" --> "*" SchedulerConfigTrigger : has
    SchedulerConfig "1" --> "1" Periodicidade : uses
    Periodicidade "1" --> "*" Recorrencia : has
    Periodicidade "1" --> "*" ExclusaoRecorrencia : excludes
    AbstractJob --> SchedulerConfig : implements
```

## Componentes Chave

### Job Services

**SchedulerJobManagementService**
- Job CRUD operations
- Job lifecycle management
- Job configuration

**SchedulerJobSchedulingService**
- Job scheduling
- Trigger management
- Job execution

**SchedulerJobControlService**
- Job start/stop/pause/resume
- Job execution control
- Job status management

**SchedulerJobDiscoveryService**
- Job discovery
- Job registration
- Job class validation

### Configuration Services

**SchedulerConfigService**
- Scheduler configuration CRUD
- Configuration validation
- Configuration management

**PeriodicidadeScheduleBuilder**
- Cron expression building
- Schedule generation
- Trigger creation

### Listeners

**JobsListener**
- Job execution listener
- Job lifecycle events
- Execution tracking

**TriggersListener**
- Trigger state listener
- Trigger events
- Trigger tracking

**SchedulerListenerService**
- Scheduler event management
- Listener registration
- Event handling

### Base Classes

**AbstractJob**
- Base job class
- Job execution template
- Common job functionality

**JobSchedulerChecker**
- Job scheduler validation
- Scheduler health check
- Job status check

## Fluxos

### 1. Job Scheduling Flow

```mermaid
sequenceDiagram
    participant UI as Vaadin UI
    participant Service as SchedulerJobSchedulingService
    participant Builder as PeriodicidadeScheduleBuilder
    participant Quartz as Quartz Scheduler
    participant DB as Database

    UI->>Service: scheduleJob(SchedulerConfigDTO)
    Service->>Service: Validate job class
    Service->>Service: Validate job parameters
    Service->>Builder: buildTrigger(periodicidade)
    Builder->>Builder: Build cron expression
    Builder->>Builder: Create trigger
    Builder-->>Service: Trigger
    Service->>Quartz: scheduleJob(jobDetail, trigger)
    Quartz->>Quartz: Register job
    Quartz->>Quartz: Schedule trigger
    Service->>DB: Save SchedulerConfig
    Service-->>UI: Scheduled successfully
```

### 2. Job Execution Flow

```mermaid
sequenceDiagram
    participant Quartz as Quartz Scheduler
    participant Listener as JobsListener
    participant Job as AbstractJob
    participant Service as SchedulerJobManagementService
    participant DB as Database

    Quartz->>Listener: jobToBeExecuted(jobExecutionContext)
    Listener->>DB: Log job start
    Quartz->>Job: execute(jobExecutionContext)
    Job->>Job: Execute job logic
    Job->>Service: Update job status
    Service->>DB: Save execution status
    Job-->>Quartz: Job completed
    Quartz->>Listener: jobWasExecuted(jobExecutionContext)
    Listener->>DB: Log job completion
```

### 3. Cron Expression Building Flow

```mermaid
flowchart TD
    A[Start: Build Cron] --> B{Frequency Type?}
    B -->|HOURLY| C[Build hourly cron]
    B -->|DAILY| D[Build daily cron]
    B -->|WEEKLY| E[Build weekly cron]
    B -->|MONTHLY| F[Build monthly cron]
    B -->|YEARLY| G[Build yearly cron]

    C --> H[Apply interval]
    D --> H
    E --> I[Apply day of week]
    F --> J[Apply day of month]
    G --> K[Apply month]

    H --> L[Apply exclusions]
    I --> L
    J --> L
    K --> L

    L --> M[Validate cron]
    M --> N{Valid?}
    N -->|No| O[Throw ValidationException]
    N -->|Yes| P[Return cron expression]

    style O fill:#ffcccc
    style P fill:#ccffcc
```

### 4. Job Control Flow

```mermaid
flowchart TD
    A[Start: Control Job] --> B{Control Type?}
    B -->|START| C[Resume job]
    B -->|STOP| D[Pause job]
    B -->|DELETE| E[Delete job]
    B -->|TRIGGER| F[Trigger job now]

    C --> G[Update trigger state]
    D --> G
    E --> H[Remove from scheduler]
    F --> I[Execute immediately]

    G --> J[Save to database]
    H --> J
    I --> K[Save execution result]
    K --> J

    J --> L[Return result]

    style L fill:#ccffcc
```

## Preocupações de Segurança

### High Vulnerabilities

1. **No Job Execution Permission Validation**
   - Location: SchedulerJobSchedulingService
   - Issue: Jobs can be executed without permission checks
   - Impact: Unauthorized job execution, privilege escalation
   - Fix: Implement job execution authorization

2. **No Job Parameter Validation**
   - Location: SchedulerJobManagementService
   - Issue: Job parameters not validated
   - Impact: Parameter injection, code execution
   - Fix: Implement parameter validation, type checking

3. **No Job Class Validation**
   - Location: SchedulerJobDiscoveryService
   - Issue: Job classes not validated before registration
   - Impact: Malicious job classes, code injection
   - Fix: Implement job class whitelist, validation

### Medium Vulnerabilities

4. **No Job Execution Timeout**
   - Location: AbstractJob
   - Issue: Jobs can run indefinitely
   - Impact: Resource exhaustion, system hang
   - Fix: Implement job execution timeout

5. **No Concurrent Job Limit**
   - Location: Quartz Scheduler configuration
   - Issue: No limit on concurrent jobs
   - Impact: Resource exhaustion, system overload
   - Fix: Implement concurrent job limit

6. **No Cron Expression Validation**
   - Location: PeriodicidadeScheduleBuilder
   - Issue: Cron expressions not validated
   - Impact: Invalid schedules, unexpected behavior
   - Fix: Implement cron expression validation

7. **No Job Execution Audit**
   - Location: JobsListener
   - Issue: Job executions not audited
   - Impact: Difficult to track job activity
   - Fix: Implement audit logging

### Low Vulnerabilities

8. **No Job Priority Management**
   - Location: Quartz Scheduler
   - Issue: No job priority
   - Impact: Important jobs may be delayed
   - Fix: Implement job priority

9. **No Job Dependency Management**
   - Location: SchedulerJobSchedulingService
   - Issue: No job dependencies
   - Impact: Jobs may execute in wrong order
   - Fix: Implement job dependencies

10. **No Job History Limits**
    - Location: Database
    - Issue: Unlimited job history
    - Impact: Database growth, performance degradation
    - Fix: Implement history retention policy

## Lista de Verificação para Caça a Bugs

### Job Scheduling

- [ ] Verificar job execution permissions are validated (ALTA)
- [ ] Verificar job parameters are validated (ALTA)
- [ ] Verificar job class is validated (ALTA)
- [ ] Verificar cron expressions are validated (MÉDIA)
- [ ] Verificar job configuration is saved correctly
- [ ] Verificar job triggers are created correctly
- [ ] Verificar job scheduling is transactional

### Job Execution

- [ ] Verificar job execution timeout is enforced (MÉDIA)
- [ ] Verificar concurrent jobs are limited (MÉDIA)
- [ ] Verificar job execution is audited (MÉDIA)
- [ ] Verificar job failures are logged
- [ ] Verificar job failures are retried correctly
- [ ] Verificar job execution context is secure

### Job Control

- [ ] Verificar job start/stop is authorized
- [ ] Verificar job deletion is authorized
- [ ] Verificar job trigger is authorized
- [ ] Verificar job state changes are persisted
- [ ] Verificar job control operations are audited

### Configuration

- [ ] Verificar scheduler configuration is validated
- [ ] Verificar periodicity configuration is validated
- [ ] Verificar recurrence patterns are validated
- [ ] Verificar exclusion patterns are validated
- [ ] Verificar configuration changes are audited

### General

- [ ] Verificar all services use Service Validator Pattern
- [ ] Verificar all services use Business Rule Chain Pattern
- [ ] Verificar job listeners are registered correctly
- [ ] Verificar trigger listeners are registered correctly
- [ ] Verificar scheduler is initialized correctly
- [ ] Verificar scheduler shutdown is graceful
- [ ] Verificar scheduler recovery works after restart

## Especificações de Componentes

### SchedulerJobManagementService

**Responsibilities:**
- Job CRUD operations
- Job configuration management
- Job lifecycle

**Key Methods:**
- `save(SchedulerConfigDTO)` - Save job configuration
- `findById(Long)` - Find job by ID
- `findAll(SearchRequestDTO)` - Search jobs
- `delete(Long)` - Delete job
- `validateJobClass(String)` - Validate job class

**Security Concerns:**
- **ALTA:** No job class validation
- **ALTA:** No parameter validation
- **MÉDIA:** No audit logging

### SchedulerJobSchedulingService

**Responsibilities:**
- Job scheduling
- Trigger management
- Job execution

**Key Methods:**
- `scheduleJob(SchedulerConfigDTO)` - Schedule job
- `unscheduleJob(String, String)` - Unschedule job
- `rescheduleJob(String, Trigger)` - Reschedule job
- `triggerJob(String, String)` - Trigger job immediately

**Security Concerns:**
- **ALTA:** No execution permission validation
- **MÉDIA:** No cron expression validation
- **MÉDIA:** No audit logging

### SchedulerJobControlService

**Responsibilities:**
- Job start/stop/pause/resume
- Job execution control
- Job status management

**Key Methods:**
- `startJob(String, String)` - Start job
- `stopJob(String, String)` - Stop job
- `pauseJob(String, String)` - Pause job
- `resumeJob(String, String)` - Resume job

**Security Concerns:**
- **ALTA:** No authorization on control operations
- **MÉDIA:** No audit logging

### PeriodicidadeScheduleBuilder

**Responsibilities:**
- Cron expression building
- Schedule generation
- Trigger creation

**Key Methods:**
- `buildCronExpression(Periodicidade)` - Build cron expression
- `createTrigger(Periodicidade)` - Create trigger
- `validateCronExpression(String)` - Validate cron expression

**Security Concerns:**
- **MÉDIA:** No cron expression validation
- **BAIXA:** No expression complexity limits

### AbstractJob

**Responsibilities:**
- Base job class
- Job execution template
- Common job functionality

**Key Methods:**
- `execute(JobExecutionContext)` - Execute job
- `getJobName()` - Get job name
- `getJobGroup()` - Get job group

**Security Concerns:**
- **MÉDIA:** No execution timeout
- **MÉDIA:** No resource limits

### JobsListener

**Responsibilities:**
- Job execution listener
- Job lifecycle events
- Execution tracking

**Key Methods:**
- `jobToBeExecuted(JobExecutionContext)` - Before execution
- `jobWasExecuted(JobExecutionContext)` - After execution
- `jobExecutionVetoed(JobExecutionContext)` - On veto

**Security Concerns:**
- **MÉDIA:** No audit logging
- **BAIXA:** No execution metrics

## Pontos de Integração

### External Systems

1. **Quartz Scheduler**
   - Job scheduling engine
   - Trigger management
   - Job persistence

### Internal Systems

1. **ia-core-security**
   - Job execution authorization
   - User permissions

2. **ia-core-communication**
   - Job failure notifications
   - Job completion alerts

## Estratégia de Testes

### Unit Tests
- Test job logic without Quartz
- Mock Quartz scheduler
- Test cron expression building
- Test job validation

### Integration Tests
- Test with real Quartz scheduler
- Test job execution
- Test trigger management
- Test job persistence

### E2E Tests
- Test complete job lifecycle
- Test job scheduling
- Test job execution
- Test job control

## Considerações de Performance

### Job Execution
- Implement job queuing
- Use thread pools for concurrent jobs
- Implement job priority
- Optimize job execution time

### Scheduler Performance
- Optimize trigger checking
- Implement job clustering
- Use persistent job store
- Optimize database queries

## Monitoramento

### Metrics to Track
- Job execution count
- Job execution time
- Job failure rate
- Trigger fire count
- Scheduler queue size
- Concurrent job count

### Alerts
- High job failure rate
- Long-running jobs
- Scheduler queue overflow
- Job execution timeout

## Future Enhancements

### Planned Features
- Job dependencies
- Job chaining
- Distributed job execution
- Job priority queues
- Job retry policies
- Job execution history
- Job performance analytics
