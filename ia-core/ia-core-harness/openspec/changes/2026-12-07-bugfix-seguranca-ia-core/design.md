# Design: Bugfix Segurança ia-core

## Approach
Minimal null-safety and missing endpoint fixes without changing public contracts beyond adding /refresh.

## Changes
- ia-core-rest: add refresh endpoint.
- ia-core-security-service: null guards.
- ia-core-security-view: null guards.
