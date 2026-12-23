# Convenções de Nomenclatura

Aplicável a todos os módulos `ia-core-*` (change `ia-core-clean-code-javadoc-review`, regras CC-005/JD-001).

## Pacotes
- Base: `com.ia.core.<dominio>.<camada>`, minúsculo, sem hífen.
- Camadas: `model`, `service`, `rest`, `view`; modelos de serviço nos módulos `*-service-model`.
- DTOs de um domínio ficam no pacote do domínio, em `...service.model.<dominio>` ou `...service.model.<dominio>.dto`.

## Classes
Sufixo por camada (design D-05):

| Sufixo | Responsabilidade |
|--------|------------------|
| `*Service` | serviço de negócio |
| `*Repository` | persistência (Spring Data) |
| `*RepositoryPort` | porta de saída (hexagonal) |
| `*Adapter` | adaptador de porta |
| `*Controller` | endpoint REST |
| `*View` | componente Vaia­din (UI) |
| `*ViewModel` | estado/ações da view |
| `*Handler` | handler de evento/cadeia de responsabilidade |
| `*Validator` | validação de negócio |
| `*Rule` | regra de negócio (Business Rule Chain) |
| `*Config` | configuração/DI |
| `*DTO` | transferência de dados |
| `*Exception` | exceção de domínio |
| `*Mapper` | conversão entidade ↔ DTO |
| `*Translator` | chaves de i18n |
| `*SearchRequest` | filtros de busca de um DTO |

- Interfaces sem prefixo `I` (ex.: `AuditHandler`), exceto quando já consolidado no módulo.
- Implementações de uma interface com um único default: `Default<Interface>` (ex.: `DefaultContextBuilder`).
- Proibido sufixo `DTO` para classe que não implementa `com.ia.core.service.dto.DTO`.

## Métodos
- Verbo no infinitivo em camelCase: `salvar`, `findById`, `calcularTotal`.
- Getters/setters JavaBeans (`getX`/`setX`), booleanos `isX`/`hasX`.
- Defaults de interface usados como template: sufixo `BaseService`/`BaseManager` conforme camada.
- Evitar abreviações ambíguas (`proc`, `aux`, `tmp`).

## Campos e variáveis
- `camelCase`, descritivos; coleções no plural (`validators`, `handlers`).
- Constantes `UPPER_SNAKE_CASE`.
- Booleanos com `is`/`has`/`can`/`should`/`deve`/`ativo`.
- Injeção por construtor: `private final`; sem `@Autowired` em campo.

## Idioma
- Javadoc e comentários em português do Brasil (JD-007).
- Identificadores seguem o padrão existente do módulo: inglês técnico (`save`, `find`) ou português de domínio (`titular`, `doacao`), sem misturar no mesmo escopo.
