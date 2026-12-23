# Checklist de Clean Code e Javadoc

Checklist por classe para revisão (regras CC-xxx e JD-xxx da change `ia-core-clean-code-javadoc-review`).
Marcar `[x]` quando atendido, `[ ]` quando pendente e `N/A` com justificativa quando não se aplicar.

## Javadoc

- [ ] **JD-001** Classe pública tem Javadoc com propósito, `@author` e `@since`.
- [ ] **JD-002** Métodos públicos têm Javadoc com `@param`, `@return` (se não `void`) e `@throws`.
- [ ] **JD-003** Campos públicos (constantes incluídas) têm Javadoc.
- [ ] **JD-004** O Javadoc descreve o propósito, não repete o nome do elemento.
- [ ] **JD-005** `@see` usado para referenciar classes/métodos relacionados quando útil.
- [ ] **JD-006** API depreciada usa `@deprecated` com motivo e versão de remoção.
- [ ] **JD-007** Javadoc em português do Brasil, consistente com o restante do projeto.

## Clean Code

- [ ] **CC-001** Classe com responsabilidade única (SRP).
- [ ] **CC-002** Métodos com no máximo 30 linhas.
- [ ] **CC-003** Métodos com no máximo 4 parâmetros.
- [ ] **CC-004** Sem mágic numbers (extrair constantes nomeadas).
- [ ] **CC-005** Variáveis com nomes descritivos e consistentes (português ou inglês, sem misturar no mesmo escopo).
- [ ] **CC-006** Sem código comentado ou morto.
- [ ] **CC-007** Imports organizados (sem wildcard, ordem do projeto).
- [ ] **CC-008** Sem imports não utilizados.
- [ ] **CC-009** Tratamento de exceções específico (não capturar `Exception`/`Throwable` sem motivo).
- [ ] **CC-010** Camadas respeitadas (Controller → Service → Repository; sem chamadas de banco em view/rest).

## Convenções de nomenclatura

- [ ] Nome de classe segue o sufixo da camada (ver `naming-convention.md`).
- [ ] Métodos são verbos em camelCase (`calcularTotal`, `findById`).
- [ ] Constantes em `UPPER_SNAKE_CASE`.
- [ ] Booleanos com prefixo `is`/`has`/`can`/`should`/`deve`.

## Registro da revisão

| Campo | Valor |
|-------|-------|
| Classe | |
| Módulo | |
| Revisor | |
| Data | |
| Violações CC | |
| Violações JD | |
| Ações abertas | |

## Critério de conclusão por classe

- Nenhuma violação de severidade Alta em aberto (CC-001, CC-002, CC-006, CC-009, CC-010, JD-001, JD-002, JD-004, JD-007).
- Violações Médias e Baixas registradas e endereçadas ou justificadas.
