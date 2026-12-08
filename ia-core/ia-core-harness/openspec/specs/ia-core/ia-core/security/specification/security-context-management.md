# Security Context Management Specification

## Overview

The security context management system provides dynamic, data-level security through context-aware authorization. The system allows privileges to be restricted to specific data contexts (e.g., organization, department, region) and resolves these contexts at runtime to enforce data-level access control.

## Context Management Components

### Key Classes

**Core Interfaces:**
- `ContextProvider<T>` - Interface for context providers
- `ContextRegistry` - Registry of all context providers

**Implementation:**
- `AbstractContextProvider<T, D>` - Base context provider implementation

**Models:**
- `ContextDefinition<T>` - Context definition with filter and extractor

**Authorization Integration:**
- `CoreAuthorizationManager` - Uses context providers for authorization
- `HasContext` - Interface for context retrieval

## Context Management Diagrams

### Context Provider Registration Flow

```mermaid
sequenceDiagram
    participant App as Application Startup
    participant Registry as ContextRegistry
    participant Provider as ContextProvider
    participant Spring as Spring Container

    Spring->>Provider: Create ContextProvider bean
    Provider->>Provider: Implement getContextName()
    Provider->>Provider: Implement getContextFilters()
    Provider->>Provider: Implement getContextValues()
    Spring->>Registry: Inject List<ContextProvider>
    Registry->>Registry: Build provider map
    Registry->>Registry: Map contextName -> provider
    Registry-->>Spring: Registry ready
    Spring-->>App: Application started
```

### Context Resolution Flow

```mermaid
flowchart TD
    A[Start: Authorization Check] --> B[Extract Context from Request]
    B --> C{Context Present?}
    C -->|No| D[Skip Context Check]
    C -->|Yes| E[Get Context Name]
    E --> F[Query ContextRegistry]
    F --> G{Provider Found?}
    G -->|No| H[Deny Access]
    G -->|Yes| I[Get Context Provider]
    I --> J[Get Context Filters]
    J --> K[Resolve Context Values]
    K --> L[Query Database]
    L --> M[Apply Context to Filters]
    M --> N[Check Privilege Context]
    N --> O{Context Match?}
    O -->|No| H
    O -->|Yes| P[Grant Access]
    D --> P

    style H fill:#ffcccc
    style P fill:#ccffcc
```

### Context Provider Implementation Flow

```mermaid
sequenceDiagram
    participant Authz as AuthorizationManager
    participant Registry as ContextRegistry
    participant Provider as ContextProvider
    participant Repo as Repository
    participant DB as Database

    Authz->>Registry: getContextProvider(contextName)
    Registry-->>Authz: ContextProvider
    Authz->>Provider: getContextValues(request)
    Provider->>Provider: Extract context filter
    Provider->>Provider: Build SearchSpecification
    Provider->>Repo: findAll(specification, pageable)
    Repo->>DB: Query with context filter
    DB-->>Repo: Page of entities
    Repo-->>Provider: Page<DTO>
    Provider->>Provider: Extract context values
    Provider-->>Authz: Context values
    Authz->>Authz: Apply to authorization check
```

### Context Definition Flow

```mermaid
flowchart TD
    A[Start: Define Context] --> B[Create FilterRequestDTO]
    B --> C[Define Filter Field]
    C --> D[Define Filter Operator]
    D --> E[Define Filter Value]
    E --> F[Create Extractor Function]
    F --> G[Define Value Extraction Logic]
    G --> H[Build ContextDefinition]
    H --> I[Register in ContextProvider]
    I --> J[Context Ready for Use]

    style J fill:#ccffcc
```

## Detailed Specifications

### 1. ContextProvider Interface

**Location:** `com.ia.core.security.service.context.ContextProvider<T>`

**Methods:**
```java
public interface ContextProvider<T> {
    String getContextName();
    List<ContextDefinition<T>> getContextFilters();
    Page<?> getContextValues(SearchRequestDTO request);
}
```

**Method Descriptions:**

- `getContextName()` - Returns the unique name of this context (e.g., "organization", "department")
- `getContextFilters()` - Returns list of context definitions with filters and extractors
- `getContextValues(SearchRequestDTO request)` - Resolves context values from database

**Implementation Requirements:**
- Must be registered as Spring bean
- Must have unique context name
- Must define at least one context filter
- Must implement value extraction logic

**Security Concerns:**
- **HIGH**: No validation of context name format
- **HIGH**: No validation of context filter definitions
- **MEDIUM**: No limit on number of context providers
- **LOW**: No context provider metadata (description, owner)

### 2. ContextRegistry

**Location:** `com.ia.core.security.service.context.ContextRegistry`

**Structure:**
```java
@Component
public class ContextRegistry {
    private final Map<String, ContextProvider<?>> providers;

    public ContextRegistry(List<ContextProvider<?>> providers) {
        this.providers = providers.stream()
            .collect(Collectors.toMap(
                ContextProvider::getContextName,
                Function.identity()
            ));
    }

    public Page<?> getContextValues(String contextName, SearchRequestDTO request) {
        return providers.get(contextName).getContextValues(request);
    }

    public Collection<FilterRequestDTO> getContextFilters(String contextName) {
        return providers.get(contextName)
            .getContextFilters()
            .stream()
            .map(ContextDefinition::getFilter)
            .toList();
    }

    public ContextProvider<?> getContextProvider(String contextName) {
        return providers.get(contextName);
    }
}
```

**Behavior:**
- Automatically collects all `ContextProvider` beans via Spring dependency injection
- Builds a map of context name to provider
- Provides lookup methods for context resolution

**Security Concerns:**
- **CRITICAL**: No validation of provider registration (any bean can register)
- **HIGH**: No null check on `providers.get(contextName)` - returns null if not found
- **HIGH**: Duplicate context names silently overwrite (last one wins)
- **MEDIUM**: No way to unregister providers
- **MEDIUM**: No way to list all registered contexts
- **LOW**: No context provider metadata

### 3. AbstractContextProvider

**Location:** `com.ia.core.security.service.context.AbstractContextProvider<T, D>`

**Structure:**
```java
public abstract class AbstractContextProvider<T extends Serializable, D extends DTO<?>>
    implements ContextProvider<D> {

    private final BaseEntityRepository<T> repository;
    private final Mapper<T, D> mapper;
    private final SearchRequestMapper searchRequestMapper;

    public ContextDefinition<D> fromFilter(FilterRequestDTO filter) {
        return getContextFilters().stream()
            .filter(definition -> definition.matches(filter))
            .findFirst()
            .orElse(null);
    }

    @Override
    public Page<?> getContextValues(SearchRequestDTO request) {
        FilterRequestDTO context = request.getContext()
            .stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("Context not found"));

        request = request.toBuilder().context(Collections.emptyList()).build();

        SearchSpecification<T> specification = new SearchSpecification<>(
            searchRequestMapper.toModel(request)
        );

        return repository.findAll(
            specification,
            SearchSpecification.getPageable(request.getPage(), request.getSize())
        ).map(entity -> fromFilter(context).extract(mapper.toDTO(entity)));
    }
}
```

**Behavior:**
- Provides base implementation for context value resolution
- Uses repository to query entities based on context filter
- Extracts context values using extractor function
- Clears context from request to avoid infinite recursion

**Security Concerns:**
- **HIGH**: No validation of context filter in request
- **HIGH**: No validation of extractor function
- **MEDIUM**: `fromFilter()` returns null if no match (potential NPE)
- **MEDIUM**: No limit on result set size (DoS risk)
- **LOW**: No caching of context values

### 4. ContextDefinition

**Location:** `com.ia.core.security.service.model.context.ContextDefinition<T>`

**Structure:**
```java
@Builder(toBuilder = true)
@Data
@AllArgsConstructor
public class ContextDefinition<T> implements DTO<Serializable> {
    private FilterRequestDTO filter;
    private Function<T, Object> extractor;

    public boolean matches(ContextDefinition<T> context) {
        return this.filter.equals(context.filter);
    }

    public boolean matches(FilterRequestDTO filter) {
        return this.filter.equals(filter);
    }

    public Object extract(T value) {
        return this.extractor.apply(value);
    }
}
```

**Fields:**
- `filter` - FilterRequestDTO defining the context filter
- `extractor` - Function to extract context value from entity

**Methods:**
- `matches()` - Checks if context matches by filter
- `extract()` - Extracts context value from entity using extractor function

**Security Concerns:**
- **HIGH**: No validation of filter structure
- **HIGH**: No validation of extractor function
- **MEDIUM**: Filter equality check may fail on null values
- **LOW**: No context definition metadata

### 5. Context Integration with Authorization

**Location:** `CoreAuthorizationManager.createContext()`

**Flow:**

1. **Extract Context from Request**
   - Get context filters from request
   - Parse context filters to FilterRequestDTO

2. **Resolve Context Values**
   - Get context provider from registry
   - Call `getContextValues()` with search request
   - Get page of context values from database

3. **Apply Context to Filters**
   - For each context value:
     - Update filter value with resolved value
     - Apply to search request

4. **Check Privilege Context**
   - Get user's privilege context values
   - Compare with resolved context
   - Grant access if match, deny otherwise

**Security Concerns:**
- **HIGH**: No validation of context input
- **HIGH**: Context injection attacks possible
- **MEDIUM**: No caching of resolved context
- **MEDIUM**: No context hierarchy support
- **LOW**: No context fallback mechanism

## Context Types and Examples

### Organization Context

**Use Case:** Multi-tenant SaaS application where users can only access their organization's data.

**Context Definition:**
```java
ContextDefinition<OrganizationDTO> orgContext = ContextDefinition.<OrganizationDTO>builder()
    .filter(FilterRequestDTO.builder()
        .field("organizationId")
        .operator("EQUALS")
        .value("{context}")
        .build())
    .extractor(org -> org.getId())
    .build();
```

**Context Provider:**
```java
@Component
public class OrganizationContextProvider
    extends AbstractContextProvider<Organization, OrganizationDTO> {

    @Override
    public String getContextName() {
        return "organization";
    }

    @Override
    public List<ContextDefinition<OrganizationDTO>> getContextFilters() {
        return List.of(orgContext);
    }
}
```

### Department Context

**Use Case:** Users can only access data from their department.

**Context Definition:**
```java
ContextDefinition<DepartmentDTO> deptContext = ContextDefinition.<DepartmentDTO>builder()
    .filter(FilterRequestDTO.builder()
        .field("departmentId")
        .operator("EQUALS")
        .value("{context}")
        .build())
    .extractor(dept -> dept.getId())
    .build();
```

### Region Context

**Use Case:** Users can only access data from their geographic region.

**Context Definition:**
```java
ContextDefinition<RegionDTO> regionContext = ContextDefinition.<RegionDTO>builder()
    .filter(FilterRequestDTO.builder()
        .field("regionCode")
        .operator("IN")
        .value("{context}")
        .build())
    .extractor(region -> region.getCode())
    .build();
```

## Security Vulnerabilities Summary

### Critical Vulnerabilities

1. **No Context Provider Registration Validation**
   - Location: `ContextRegistry` constructor
   - Issue: Any Spring bean implementing `ContextProvider` is automatically registered
   - Impact: Malicious code can register fake context providers
   - Fix: Add registration validation (whitelist, annotations, or explicit registration)

2. **No Context Input Validation**
   - Location: `AbstractContextProvider.getContextValues()`
   - Issue: Context filter from request is not validated
   - Impact: SQL injection, unauthorized data access via context injection
   - Fix: Validate and sanitize all context input

### High Vulnerabilities

3. **Null Context Provider Lookup**
   - Location: `ContextRegistry.getContextProvider()`
   - Issue: Returns null if context not found, no null check
   - Impact: NullPointerException in authorization flow
   - Fix: Return Optional or throw exception

4. **Duplicate Context Names**
   - Location: `ContextRegistry` constructor
   - Issue: Duplicate context names silently overwrite (last one wins)
   - Impact: Unexpected behavior, potential security bypass
   - Fix: Detect duplicates and throw exception

5. **No Context Filter Validation**
   - Location: `ContextDefinition`
   - Issue: Filter structure not validated
   - Impact: Invalid filters can cause errors or bypass security
   - Fix: Validate filter structure (field, operator, value)

6. **No Extractor Function Validation**
   - Location: `ContextDefinition`
   - Issue: Extractor function not validated
   - Impact: Malicious extractor can expose sensitive data
   - Fix: Validate extractor function or use whitelist

### Medium Vulnerabilities

7. **No Context Value Caching**
   - Location: Context resolution
   - Issue: Context values queried from database on every request
   - Impact: Performance degradation, DoS risk
   - Fix: Cache context values with TTL

8. **No Context Hierarchy**
   - Location: Context model
   - Issue: No inheritance between contexts
   - Impact: Difficult to manage complex context structures
   - Fix: Implement context hierarchy

9. **No Result Set Size Limit**
   - Location: `AbstractContextProvider.getContextValues()`
   - Issue: No limit on number of context values returned
   - Impact: DoS risk via large result sets
   - Fix: Add max result size limit

10. **No Context Provider Metadata**
    - Location: Context providers
    - Issue: No description, owner, or version information
    - Impact: Difficult to manage and audit contexts
    - Fix: Add metadata to context providers

11. **No Context Provider Unregistration**
    - Location: `ContextRegistry`
    - Issue: No way to unregister context providers
    - Impact: Cannot remove malicious or obsolete providers
    - Fix: Add unregistration method

12. **No Context Fallback Mechanism**
    - Location: Context resolution
    - Issue: No fallback if context resolution fails
    - Impact: Authorization fails if context unavailable
    - Fix: Implement fallback to less restrictive context

### Low Vulnerabilities

13. **fromFilter() Returns Null**
    - Location: `AbstractContextProvider.fromFilter()`
    - Issue: Returns null if no match
    - Impact: Potential NullPointerException
    - Fix: Return Optional or throw exception

14. **No Context Name Format Validation**
    - Location: Context providers
    - Issue: No validation of context name format
    - Impact: Inconsistent naming, potential conflicts
    - Fix: Define and validate context name format

15. **No Context Provider Listing**
    - Location: `ContextRegistry`
    - Issue: No way to list all registered contexts
    - Impact: Difficult to debug and audit
    - Fix: Add method to list all context names

## Bug Hunting Checklist

### ContextProvider Interface

- [ ] Verify getContextName() returns unique value
- [ ] Verify getContextName() is not null
- [ ] Verify getContextFilters() returns non-empty list
- [ ] Verify getContextFilters() returns valid ContextDefinitions
- [ ] Verify getContextValues() handles null request
- [ ] Verify getContextValues() handles empty context
- [ ] Verify getContextValues() limits result size

### ContextRegistry

- [ ] Verify provider registration works correctly
- [ ] Verify duplicate context names are detected
- [ ] Verify getContextProvider() returns null for missing context
- [ ] Verify getContextProvider() is null-safe
- [ ] Verify getContextValues() throws exception for missing context
- [ ] Verify getContextFilters() throws exception for missing context
- [ ] Verify provider map is immutable after construction

### AbstractContextProvider

- [ ] Verify fromFilter() handles null filter
- [ ] Verify fromFilter() returns Optional instead of null
- [ ] Verify getContextValues() validates context filter
- [ ] Verify getContextValues() clears context from request
- [ ] Verify getContextValues() limits result size
- [ ] Verify getContextValues() handles empty results
- [ ] Verify extractor function is validated

### ContextDefinition

- [ ] Verify filter is not null
- [ ] Verify extractor is not null
- [ ] Verify matches() handles null context
- [ ] Verify matches() handles null filter
- [ ] Verify extract() handles null value
- [ ] Verify extractor function is safe

### Context Resolution

- [ ] Verify context input is validated
- [ ] Verify context injection is prevented
- [ ] Verify context values are cached
- [ ] Verify context cache expires
- [ ] Verify context resolution failures are handled
- [ ] Verify context fallback works (if implemented)

### Context Integration

- [ ] Verify context is applied to filters correctly
- [ ] Verify context values are compared correctly
- [ ] Verify context mismatch denies access
- [ ] Verify context match grants access
- [ ] Verify context is checked on all operations
- [ ] Verify context is checked on read operations
- [ ] Verify context is checked on write operations

### General

- [ ] Verify context providers are registered securely
- [ ] Verify context providers cannot be registered by unauthorized code
- [ ] Verify context providers can be unregistered
- [ ] Verify context providers are listed for auditing
- [ ] Verify context metadata is maintained
- [ ] Verify context hierarchy works (if implemented)
