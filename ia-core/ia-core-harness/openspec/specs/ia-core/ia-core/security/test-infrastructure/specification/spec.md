# Specification for Security Test Infrastructure

## Purpose
This specification defines the requirements for test-case files in the ia-core-security-service module to ensure they are complete, ADR-012 compliant, and provide adequate coverage for testing.

## Requirements

### 1. Test-Case File Existence
For every security DTO and every layer (repository, service, controller), there must exist a corresponding test-case file in `src/test/resources/test-cases/` following the naming convention:
`<DTO>-<Layer>.md`
where `<Layer>` is one of: `Repository-Layer`, `Service-Layer`, `Controller-Layer`.

### 2. Test-Case File Format
Each test-case file must follow the ADR-012 compliant format with the following sections:

#### Required Sections:
- `# <Filename>` (the filename as the title)
- `## Caso de Teste`
- `### Pré-condições`
- `### Passos`
- `### Resultado Esperado`
- `## Aderência a ADRs`
- `### Matriz de conformidade`

#### Optional Sections:
- Any additional sections that provide context or details.

### 3. Matriz de conformidade
The "### Matriz de conformidade" section must contain a table or list that maps the test case to the relevant ADRs (Architecture Decision Records) that the test case adheres to. At a minimum, it should reference:
- ADR-012: Testing Patterns
- ADR-053: CDU for Use Cases (if applicable)
- ADR-054: RN for Business Rules (if applicable)
- Any other relevant ADRs for the specific test case.

### 4. Content Quality
- The test case should describe a clear scenario with preconditions, steps, and expected results.
- The language should be Portuguese (pt-BR) consistent with the project.
- The test case should be useful for generating executable tests.

## Compliance
A test-case file is considered compliant if:
1. It exists at the expected location for its DTO and layer.
2. It contains all required sections.
3. The "### Matriz de conformidade" section is present and references relevant ADRs.
4. The content is meaningful and not just placeholder text.

## References
- ADR-012: Padrões de Teste Automatizado
- ADR-053: Usar CDU para Documentação de Casos de Uso
- ADR-054: Usar RN para Documentação de Regras de Negócio