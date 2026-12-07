# Design

## Context

See `proposal.md` for motivation and `specs/free-provider-routing/spec.md` for the required behavior. The change concerns harness routing policy; this change adds no provider-specific copies, endpoints, or dependencies.

## Goals / Non-Goals

**Goals:** Apply the global Alethe configuration consistently, classify every dispatch, constrain free-model eligibility, bound delegation depth, and use only authoritative pricing sources.

**Non-Goals:** Implement a new Junie pricing API, hardcode provider selection, or duplicate global settings into provider skills or workspaces.

## Decisions

- Resolve the configuration root from `XDG_CONFIG_HOME` when set and otherwise use `~/.config/alethe`; always route through the global Alethe configuration, never a provider-specific copy.
- Treat `kilo-auto/free` and `junie-lite` as the complete eligible model set. Delegate the provider/model choice to Alethe for both the original task and any permitted subtask.
- Require the caller to classify every task and subtask as `baixa`, `media`, `alta` or `critica` before dispatch, and include that classification in each worker brief. Classification informs planning but does not select a provider or model.
- Permit a single nested delegation layer. The parent remains blocked until its nested task returns; a nested worker cannot initiate another Alethe delegation.
- Refresh Kilo free-model pricing from Kilo's public model catalog. Do not infer, fabricate, or query a Junie pricing API not defined by this change.

## Risks / Trade-offs

- [Global configuration is unavailable] → Fail routing rather than silently fall back to a provider-specific copy.
- [Public Kilo catalog cannot be refreshed] → Do not invent a price; report the refresh as unavailable and preserve the source distinction.
- [Alethe selection is nondeterministic] → Validate the eligible destination set and delegated result rather than pinning a provider in the caller.

## Migration Plan

Route all applicable task entry points through the global configuration, then verify pre-dispatch classification, the approved model set, nested-delegation barrier, and pricing-source behavior using the test cases. Rollback, if needed, is to revert the routing change; provider-specific configuration copies remain out of scope.