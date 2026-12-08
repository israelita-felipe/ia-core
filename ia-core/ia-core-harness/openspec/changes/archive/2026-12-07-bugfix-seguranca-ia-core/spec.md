# Spec: Bugfix Segurança ia-core

## Requirements
- REFRESH: AuthenticationBaseController MUST expose POST /refresh returning JwtAuthenticationResponseDTO.
- CONTEXT: ContextRegistry.getContextValues/getContextFilters MUST NOT throw NPE for unknown contextName; return empty.
- AUTH: AuthenticationDetails.getRefreshToken() MUST be null-safe.
- AUTH: setAuthenticationOnSecurityContext MUST not NPE when HttpSession absent.
- ROLE: RoleService.findAllUserRoles MUST handle null filters.
- USER: UserService.changePassword/resetPassword MUST handle null filters.

## Acceptance
- All affected modules compile.
- Existing tests pass.
