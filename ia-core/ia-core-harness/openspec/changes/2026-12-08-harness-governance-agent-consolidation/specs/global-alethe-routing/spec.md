## ADDED Requirements

### Requirement: Route only to globally configured and installed providers
Eligible providers MUST be present in the global Alethe policy's `providerOrder` and reported as installed by the global runner. The caller MUST NOT choose or pin a provider or model for an individual task. A `workerAllowlist` field MUST NOT be required unless the installed Alethe schema explicitly supports it. Provider eligibility does not imply that a provider or model is free or has a known price.

#### Scenario: Installed Copilot is globally eligible
- **WHEN** Copilot is present in the global policy's provider order and the Alethe runner reports Copilot as installed
- **THEN** Copilot is eligible for selection by Alethe without the harness forcing a provider or model
- **AND** the harness does not claim that Copilot or its selected model is free without an authoritative pricing source

#### Scenario: Configured provider is not installed
- **WHEN** a provider appears in the global policy but is absent from the runner's installed-provider report
- **THEN** that provider is not eligible for dispatch

#### Scenario: No eligible provider exists
- **WHEN** the global policy is invalid or no configured provider is reported as installed
- **THEN** the harness blocks dispatch and reports the Alethe validation failure

#### Scenario: Caller attempts to pin a destination
- **WHEN** a task brief specifies a provider or model as a dispatch requirement
- **THEN** the request is rejected or rewritten without the pin so Alethe retains destination selection