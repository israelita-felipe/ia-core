# Tasks: Anotação LGPD das classes de DTO

## Fase 1: Inventário

- [x] T-001 Inventariar os DTOs de `ia-core-*-service-model` que expõem dados pessoais, classificando cada campo pela anotação LGPD aplicável [UC-091] [RN-LGPD-005] [TC-LGPD-005] (docs/use_cases/UC-091-Anotacao-LGPD-DTOs.md, docs/business-rules/RN-LGPD-005-Anotacao-LGPD-DTOs.md, docs/test_cases/TC-LGPD-005-anotacao-lgpd-dtos.md)

## Fase 2: Anotação dos DTOs

- [x] T-002 Anotar os DTOs de entrada/saída LGPD do `ia-core-security-service-model` (`ConsentRequestDTO`, `ConsentResponseDTO`, `ErasureRequestDTO`, `TransferRequestDTO`, `AccessRequestDTO`) [UC-091] [RN-LGPD-005] [TC-LGPD-005] (docs/use_cases/UC-091-Anotacao-LGPD-DTOs.md, docs/business-rules/RN-LGPD-005-Anotacao-LGPD-DTOs.md, docs/test_cases/TC-LGPD-005-anotacao-lgpd-dtos.md)
- [x] T-003 Anotar os DTOs de log/auditoria e de busca que carregam dados pessoais (`LogOperationDTO`, `LogOperationDetailsDTO`, `OperationItemDetailsDTO`, `*SearchRequestDTO`) [UC-091] [RN-LGPD-005] [TC-LGPD-005] (docs/use_cases/UC-091-Anotacao-LGPD-DTOs.md, docs/business-rules/RN-LGPD-005-Anotacao-LGPD-DTOs.md, docs/test_cases/TC-LGPD-005-anotacao-lgpd-dtos.md)
- [x] T-004 Anotar os DTOs dos demais módulos (`ia-core-communication-service-model`, `ia-core-quartz-service-model`, `ia-core-llm-service-model`, `ia-core-flyway-service-model`) [UC-091] [RN-LGPD-005] [TC-LGPD-005] (docs/use_cases/UC-091-Anotacao-LGPD-DTOs.md, docs/business-rules/RN-LGPD-005-Anotacao-LGPD-DTOs.md, docs/test_cases/TC-LGPD-005-anotacao-lgpd-dtos.md)

## Fase 3: Fallback e Testes

- [x] T-005 Anotar entidades JPA apenas quando o dado pessoal não for exposto por DTO, mantendo as anotações existentes em `LgpdConsent` [UC-091] [RN-LGPD-005] [TC-LGPD-005] (docs/use_cases/UC-091-Anotacao-LGPD-DTOs.md, docs/business-rules/RN-LGPD-005-Anotacao-LGPD-DTOs.md, docs/test_cases/TC-LGPD-005-anotacao-lgpd-dtos.md)
- [x] T-006 Cobrir o `LgpdAnnotationScanner` com os cenários de campo, tipo e herança dos DTOs anotados [UC-091] [RN-LGPD-005] [TC-LGPD-005] (docs/use_cases/UC-091-Anotacao-LGPD-DTOs.md, docs/business-rules/RN-LGPD-005-Anotacao-LGPD-DTOs.md, docs/test_cases/TC-LGPD-005-anotacao-lgpd-dtos.md)
- [x] T-007 Revisar duplicidade DTO/entidade e validar `./mvnw clean install` [UC-091] [RN-LGPD-005] [TC-LGPD-005] (docs/use_cases/UC-091-Anotacao-LGPD-DTOs.md, docs/business-rules/RN-LGPD-005-Anotacao-LGPD-DTOs.md, docs/test_cases/TC-LGPD-005-anotacao-lgpd-dtos.md)
