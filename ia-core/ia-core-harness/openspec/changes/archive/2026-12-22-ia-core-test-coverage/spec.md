# Spec: Cobertura de Testes do ia-core

## Resumo Executivo

Eleva a cobertura de testes dos módulos do ia-core até a meta de 85% do ADR-012, com `jacoco:check` vinculado ao `verify`, exclusões justificadas e testes de serviço, integração e view por módulo.

## Escopo

### Incluído
- Metas de cobertura por módulo e gate no build
- Exclusões documentadas (código gerado, DTOs triviais, enums, translators)
- Testes unitários, de integração e de view nos 8 módulos medidos
- Relatório antes/depois

### Não Incluído
- Testes E2E com browser além do existente
- Mudanças de comportamento em produção

## Critérios de Aceite
- `jacoco:check` vinculado ao `verify` com meta por módulo.
- Cobertura ≥85% (ou meta progressiva documentada) em cada módulo alterado.
- Nenhuma exclusão sem justificativa no pom.
- `./mvnw clean install` verde.
