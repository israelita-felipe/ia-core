# Tasks

## 1. Specification and traceability

- [x] 1.1 Create and cross-reference the proposal, capability spec, design, CDU, RN, and test-case artifacts; verify with `openspec validate alethe-free-provider-routing`.

## 2. Global routing and eligible destinations

- [x] 2.1 Route every task through the global XDG/default Alethe configuration, rejecting provider-specific copies; verify XDG-set, XDG-unset, and local-copy cases with automated contract tests.
- [x] 2.2 Enforce the Kilo `kilo-auto/free` and Junie `junie-lite` allowlist while leaving selection to Alethe; verify both accepted destinations and rejection of other models.

## 3. Classification, delegation, and pricing

- [x] 3.1 Classify every task and subtask before dispatch, include the classification in its brief, and document the global Alethe runner/wait flow in the harness skill; verify the routing contract.
- [x] 3.2 Enforce a single nested Alethe delegation layer and wait for its result before the parent continues; verify the global runner's depth guard and the harness contract's wait-before-continue order. Live Junie dispatch remains unverified because its launcher returned `Unrecognized option: --model=junie-lite`.
- [x] 3.3 Refresh Kilo free-model pricing from its public model catalog without introducing a Junie pricing API; verify the Kilo source and absence of Junie API calls.

## 4. Integration verification

- [x] 4.1 Run the applicable routing tests and `openspec validate alethe-free-provider-routing --strict`; verify the harness policy scenarios map to executable contract tests and the change validates.

> Harness tests validate the routing contract only. Nested runtime dispatch remains unverified because the Junie CLI failed before returning a worker result; global Alethe files remain outside this change's scope.