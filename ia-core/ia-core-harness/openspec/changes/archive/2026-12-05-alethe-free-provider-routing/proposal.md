# Proposal

## Why

Task routing needs one authoritative system-wide Alethe configuration and a bounded set of free destinations. Provider-specific copies, uncontrolled model selection, and unbounded nested delegation make routing and cost information unreliable.

## What Changes

- Route every task through the GLOBAL Alethe configuration resolved from the XDG config directory, defaulting to `~/.config/alethe`; never use provider-specific skill or workspace copies.
- Restrict eligible models to Kilo `kilo-auto/free` and Junie `junie-lite`, with Alethe choosing provider/model for top-level and nested tasks.
- Classify every task and nested subtask before dispatch, include the classification in its worker brief, and document the Alethe runner/wait flow in a harness skill.
- Limit nested Alethe delegation to one level and require the parent worker to wait for the nested result.
- Refresh Kilo free-model pricing from Kilo's public model catalog; do not invent a Junie pricing API.

## Capabilities

### New Capabilities
- `free-provider-routing`: System-wide Alethe routing to approved free models, with bounded nested delegation and accurate pricing-source handling.

### Modified Capabilities
- None.

## Impact

- Affects harness task routing and its use of Alethe's global configuration and public model catalog.
- No product API or dependency changes are part of this harness routing change; provider/model selection remains in the system-global Alethe configuration.