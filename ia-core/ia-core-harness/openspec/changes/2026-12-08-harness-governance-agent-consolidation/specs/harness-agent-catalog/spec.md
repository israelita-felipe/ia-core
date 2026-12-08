## ADDED Requirements

### Requirement: Use one canonical implementation persona
The harness MUST use `.agents/agents/codificador.md` as the single implementation persona, containing the approved implementation and Java/ia-core responsibilities. The legacy `code-implementer.md` and `java-ia-core-especialista.md` files MUST be absent after migration.

#### Scenario: Canonical persona is validated
- **WHEN** the harness validates implementation governance
- **THEN** it checks the consolidated Codificador profile and does not require the removed profiles

#### Scenario: Legacy profiles are absent
- **WHEN** the migration is complete
- **THEN** neither legacy profile exists and no alias is created