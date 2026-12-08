# Spec Delta

## Purpose

Allows users to define and manage custom parameters for Quartz scheduled jobs, which are provided at job registration time and made available to the job implementation at runtime for configuration such as API keys, parallelism settings, and feature flags.

## ADDED Requirements

### Requirement: User can define job parameters at registration

The system SHALL allow users to define custom key-value parameters when creating or updating a scheduler configuration through the registration UI or REST API.

#### Scenario: Define parameters via UI
- **WHEN** user accesses the scheduler creation form
- **THEN** system displays a parameters section for adding key-value pairs
- **WHEN** user adds parameters (e.g., "apiKey", "maxParallelProcesses", "enableFeatureX")
- **THEN** system accepts string keys and values with appropriate input types
- **WHEN** user submits the form
- **THEN** system persists parameters with the scheduler configuration

#### Scenario: Define parameters via REST API
- **WHEN** client sends POST/PUT to `/api/${api.version}/schedulers/{id}/parametros` with JSON body of key-value pairs
- **THEN** system validates and stores parameters
- **THEN** system returns updated scheduler with parameters

### Requirement: Job parameters are passed to Quartz JobDataMap at scheduling time

The system SHALL include user-defined parameters in the Quartz JobDataMap when scheduling or updating a job, making them accessible to the job implementation via JobExecutionContext.

#### Scenario: Parameters included in JobDetail
- **WHEN** scheduler service creates JobDetail for a scheduler configuration
- **THEN** system adds all user-defined parameters to the JobDataMap
- **WHEN** job executes
- **THEN** job implementation can retrieve parameters via `context.getMergedJobDataMap().get(key)`

#### Scenario: Parameter updates reflected on reschedule
- **WHEN** user updates parameters for an existing scheduler
- **THEN** system updates the JobDataMap when rescheduling the job
- **WHEN** job next executes
- **THEN** job receives updated parameter values

### Requirement: Job implementation can access parameters at runtime

The system SHALL provide a standard mechanism for job implementations to retrieve user-defined parameters during execution.

#### Scenario: Job retrieves string parameter
- **WHEN** job implements `executeJob(JobExecutionContext context)`
- **THEN** job can call `context.getMergedJobDataMap().getString("apiKey")`
- **THEN** returns the value provided at registration or empty if not set

#### Scenario: Job retrieves typed parameter with default
- **WHEN** job needs an integer parameter (e.g., maxParallelProcesses)
- **THEN** job can parse `context.getMergedJobDataMap().getString("maxParallelProcesses")` with default fallback
- **THEN** job handles missing or invalid values gracefully

### Requirement: Parameter validation and constraints

The system SHALL validate job parameters according to defined constraints.

#### Scenario: Parameter key validation
- **WHEN** user provides parameter key
- **THEN** system accepts alphanumeric keys with underscores and dots
- **WHEN** key contains invalid characters
- **THEN** system rejects with validation error

#### Scenario: Parameter size limits
- **WHEN** user provides parameter value
- **THEN** system accepts values up to 4000 characters
- **WHEN** value exceeds limit
- **THEN** system rejects with validation error

#### Scenario: Reserved key protection
- **WHEN** user attempts to set reserved keys (e.g., "schedulerConfigId", "jobName", "jobGroup")
- **THEN** system rejects with validation error
- **THEN** reserved keys remain system-managed

### Requirement: Parameters included in scheduler query and display

The system SHALL include job parameters in scheduler list, detail views, and search results.

#### Scenario: Parameters visible in scheduler list
- **WHEN** user views scheduler list in UI
- **THEN** system shows parameter count or preview for each scheduler

#### Scenario: Parameters included in scheduler detail
- **WHEN** user views scheduler detail
- **THEN** system displays all parameters in key-value table
- **THEN** sensitive values (detected by key name) are masked in display

#### Scenario: Parameters searchable
- **WHEN** user searches schedulers by parameter key or value
- **THEN** system returns matching schedulers

## Non-Functional Requirements (Delta)

| NFR | Target |
|-----|--------|
| Parameter storage | Persisted with SchedulerConfig entity |
| Parameter retrieval latency | < 10ms additional overhead |
| Maximum parameters per job | 50 key-value pairs |
| Maximum value length | 4000 characters |
| Parameter encryption | Sensitive parameters encrypted at rest (future) |

## Affected Modules

| Module | Artifacts |
|--------|-----------|
| `ia-core-quartz-model` | SchedulerConfig entity with parameters field |
| `ia-core-quartz-service-model` | SchedulerConfigDTO with parameters field, CAMPOS constants |
| `ia-core-quartz-service` | SchedulerJobSchedulingService.criarJobDetail, parameter validation rules |
| `ia-core-quartz-view` | QuartzJobFormViewModel, QuartzJobPageViewModel, parameter UI |
| `ia-core-quartz-rest` | SchedulerConfigController parameter endpoints |

## Dependencies

### Internal (ia-core)
- `ia-core-model`: BaseEntity, TSID, HasVersion
- `ia-core-service`: BusinessRuleChain, ServiceValidator, UseCase
- `ia-core-service-model`: AbstractBaseEntityDTO, CAMPOS pattern (ADR-040)
- `ia-core-view`: FormViewModel, PageViewModel, Translator (ADR-003)
- `ia-core-quartz-service`: SchedulerJobSchedulingService, SchedulerConfigService

### External
- Quartz JobDataMap API
- Jakarta Validation
- MapStruct (ADR-001)
- Lombok @SuperBuilder (ADR-020)

## Acceptance Criteria

- [ ] SchedulerConfig entity includes `Map<String, String> parameters` field
- [ ] SchedulerConfigDTO includes parameters with CAMPOS constants
- [ ] `criarJobDetail` merges user parameters into JobDataMap alongside system keys
- [ ] REST endpoints GET/PUT `/schedulers/{id}/parametros` implemented
- [ ] UI form includes parameters section with add/remove key-value rows
- [ ] Validation rules for parameter keys, values, and reserved keys
- [ ] Job implementations can access parameters via `context.getMergedJobDataMap()`
- [ ] Unit tests for parameter validation (≥85% coverage)
- [ ] Integration test for parameter persistence and retrieval
- [ ] E2E test for create scheduler with parameters → execute job → verify parameters received

## References

- **CDU**: CDU014-Manter-Scheduler (steps 7, 9.3, data structure, REST endpoints)
- **RN**: SCH_001-SCH_005 (existing), new rules for parameter validation
- **ADR-001**: MapStruct for DTOs
- **ADR-002**: Specification for filters
- **ADR-003**: Translator for i18n
- **ADR-015**: TSID for identity
- **ADR-020**: SuperBuilder for JPA
- **ADR-040**: CAMPOS nested class for constants
- **ADR-054**: RN for business rules documentation