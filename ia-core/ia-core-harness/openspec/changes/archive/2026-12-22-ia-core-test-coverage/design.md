# Design: Cobertura de Testes do ia-core

## Contexto

Baseline medida em 2026-12-21 com `jacoco:report` (instruções):

| Módulo | Coberto/Total | % |
|---|---:|---:|
| `ia-core-security-service` | 2785/8288 | 33,6% |
| `ia-core-communication-service` | 384/6293 | 6,1% |
| `ia-core-llm-service` | 7592/11963 | 63,5% |
| `ia-core-security-view` | 254/6437 | 3,9% |
| `ia-core-communication-view` | 0/1914 | 0,0% |
| `ia-core-quartz-view` | 0/3314 | 0,0% |
| `ia-core-llm-view` | 532/1688 | 31,5% |

O ADR-012 exige 85%. O `jacoco:check` não está vinculado ao `verify`.

## Decisões

### D-01: Meta progressiva com gate obrigatório
A meta de 85% é o alvo final; o gate entra com a meta por módulo no pom pai, de modo que a cobertura não caia. Módulos abaixo da meta entram com uma meta intermediária (`coverage.minimum`) elevada a cada rodada até 85%.

### D-02: Exclusões justificadas
Excluir do cálculo apenas: código gerado (MapStruct `*Impl`, Lombok), DTOs triviais (getters/setters/builders), enums simples, classes `CAMPOS` e `Translator` (constantes de i18n), e `Application`/configuração de bootstrap. Toda exclusão fica documentada no pom.

### D-03: Pirâmide de testes
- **Unitário** para regras de negócio, validators, estratégias e mappers.
- **Integração** (HSQLDB/testcontainers quando existente) para repositórios, adapters e fluxos.
- **View** com a suíte gratuita baseada em Spring existente para view models, managers e componentes Vaadin.
- **ArchUnit** já entregue na change de ports/adapters.

### D-04: Testes por módulo em tasks separadas
Cada módulo é uma task independente, permitindo medir e elevar a cobertura incrementalmente sem bloquear os demais.

### D-05: Métricas antes/depois
O relatório final (harness) registra a tabela antes/depois com o comando usado.

## Architecture

```
jacoco (pom pai)
   ├─ report  → target/site/jacoco/jacoco.csv
   └─ check   → gate no verify (meta por módulo)
Testes
   ├─ unit        (services, regras, mappers)
   ├─ integracao  (repos, adapters, fluxos HSQLDB)
   ├─ view        (view models, managers, componentes)
   └─ archunit    (regra de dependencia)
```

## Riscos e mitigação

| Risco | Mitigação |
|---|---|
| Elevar cobertura sem qualidade (testes vazios) | Revisão de código exige asserção real por teste |
| Gate bloquear builds por exclusões insuficientes | Meta progressiva + exclusões documentadas |
| Testes de view frágeis | Usar as bases existentes e stub dos clients |
| Tempo de build | Executar testes por módulo nas tasks |
