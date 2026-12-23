# Revisão ia-core-security-view

- Change: `ia-core-clean-code-javadoc-review` (T-043)
- Data: 2026-12-20
- Checklist: `clean-code-javadoc-checklist.md`

## Métricas (analyze-code-quality.py)

| Métrica | Antes | Depois |
|---|---|---|
| Classes públicas sem Javadoc | 1 | 0 |
| Métodos públicos sem Javadoc | 36 | 0 |
| Métodos com mais de 30 linhas | 1 | 1 (exceção) |
| Números mágicos | 3 | 3 (exceção) |
| Imports wildcard | 1 | 0 |
| Imports não utilizados | 39 | 0 |
| Catches genéricos | 11 | 11 (exceção) |
| **Total** | **92** | **15** |

## Correções aplicadas

- 39 imports não utilizados removidos em ~25 views/view models.
- `UserManager`: wildcard `...model.user.*` substituído por imports explícitos.
- Javadoc de classe em `FilterRequestDTOJsonConverter`.
- Javadoc em 36 métodos públicos/protegidos de views, view models, managers e `AuthenticationDetails`.

## Exceções aceitas

- **11 catches genéricos**: fronteiras de erro de UI e resiliência de renovação de token (`TokenRefreshManager`, `LoginViewModel`, `SecuredMenuView`, `EntityPageView`, `CustomAccessDeniedError`, `FilterRequestCollectionFormViewModel`, `UserPageView`). Cada uma registra/handla o erro sem derrubar a view; estreitar exigiria contrato tipado das camadas de cliente Feign.
- **1 método longo e 3 números mágicos**: layout/configuração de view.

## Validação

- `./mvnw -pl ia-core-security-view test`: verde.
