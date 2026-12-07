---
adr: ADR-022
21
title: adr-022:-usar-java-21-como-versão-base-do-projeto
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-022
title: "ADR-022: Usar Java 21 como Versão Base do Projeto"
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-022: Usar Java 21 como Versão Base do Projeto

## Status

✅ Aceito (supersedido por ADR-095 — Java 25 como versão base)

## Contexto

O projeto ia-core-apps precisava definir uma versão do Java que:
- Ofereça recursos modernos de linguagem
- Tenha suporte de longo prazo (LTS)
- Seja compatível com frameworks utilizados
- Tenha performance otimizada

No momento desta decisão, o Java 21 era a versão LTS mais recente disponível e compatível com o stack do projeto (Spring Boot, Hibernate, Vaadin).

## Decisão (histórica)

Usar **Java 21 (LTS)** como versão base do projeto, com target de compilação e source.

> **Nota (revisado em 2026-10):** Esta decisão foi revisada à luz do upgrade para **Java 25**. O baseline atual do projeto é Java 25 (LTS), conforme documentado em [ADR-095: Usar Java 25 como Versão Base](095-use-java-25-features.md). As referências a Java 21 abaixo mantêm-se como registro histórico da decisão original.

## Detalhes

### Versão Escolhida (histórica)

| Versão | Tipo | Suporte | Recursos |
|--------|------|---------|----------|
| Java 8 | LTS | Até 2030 | Lambdas, Streams |
| Java 11 | LTS | Até 2032 | HttpClient, var |
| Java 17 | LTS | Até 2029 | Records, Sealed Classes |
| Java 21 | LTS | Até 2031 | Virtual Threads |

### Configuração no pom.xml (histórica — atualizada para Java 25 em ADR-095)

```xml
<!-- Histórico: configurado para Java 21. Substituído por Java 25 em ADR-095. -->
<properties>
    <java.version>21</java.version>
    <maven.compiler.source>21</maven.compiler.source>
    <maven.compiler.target>21</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>

<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.11.0</version>
    <configuration>
        <source>21</source>
        <target>21</target>
        <encoding>UTF-8</encoding>
    </configuration>
</plugin>
```

### Recursos do Java 21 Utilizados (histórico)

| Recurso | Exemplo de Uso |
|---------|----------------|
| Records | DTOs, projeção de queries |
| Pattern Matching (instanceof) | Validações, casts |
| Switch Expressions | Operadores, status |
| Text Blocks | JSON, SQL inline |
| Sealed Classes | Hierarquias controladas |
| var (Java 10) | Variáveis locais |

### Records para DTOs

```java
// Histórico: classes record introduzidas com Java 21
public record PessoaDTO(
    Long id,
    String nome,
    TipoPessoa tipo,
    String cpf
) {}

// Com validação no construtor
public record EventoDTO(
    Long id,
    @NotBlank String titulo,
    @NotNull LocalDateTime dataInicio
) {
    public EventoDTO {
        if (dataInicio.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Data não pode ser no passado");
        }
    }
}
```

### Pattern Matching

```java
// Histórico: Java 21
if (obj instanceof String s) {
    // s disponível diretamente
    log.info("String: {}", s);
}
```

### Switch Expressions

```java
// Histórico: Java 21
String descricao = switch (status) {
    case "ATIVO" -> "Ativo";
    case "INATIVO" -> "Inativo";
    default -> "Desconhecido";
};
```

### Text Blocks

```java
// Histórico: Java 21
String json = """
{
    "nome": "%s",
    "tipo": "%s"
}
""".formatted(pessoa.getNome(), pessoa.getTipo());

String sql = """
    SELECT p.id, p.nome
    FROM pessoa p
    WHERE p.ativo = true
    """;
```

## Compatibility Matrix (histórico)

| Framework | Versão Mínima | Java 21 |
|-----------|---------------|----------|
| Spring Boot | 2.5.x+ | ✅ |
| Hibernate | 6.0+ | ✅ |
| JUnit 5 | 5.7+ | ✅ |
| MapStruct | 1.5+ | ✅ |

## Consequências

### Positivas

- ✅ Recursos modernos de linguagem
- ✅ Suporte de longo prazo (LTS)
- ✅ Performance melhorada
- ✅ Records para DTOs mais limpos
- ✅ Switch expressions mais seguros

### Negativas

- ❌ Requer Java 17+ nos ambientes
- ❌ Alguns libs antigas podem não suportar
- ❌ Curva de aprendizado para devs de Java 8/11

## Status de Implementação

✅ **COMPLETO** (versão histórica)

- Configurado em todos os pom.xml (Java 21)
- Código utiliza recursos do Java 21
- Supersedido pelo upgrade para Java 25 (ADR-095)

## Data

26/03/2026

## Revisores

- Team Lead
- Architect

## Referências

1. **Java 21 Documentation**
   - URL: https://docs.oracle.com/en/java/javase/21/
   - Documentação oficial

2. **Spring Boot - Java Version**
   - URL: https://spring.io/blog/2021/09/02/a-new-era-of-spring-boot
   - Java 17 support

3. **Baeldung - Java 21 Features**
   - URL: https://www.baeldung.com/java-21-new-features
   - Novos recursos

4. **Oracle - Java SE Support Roadmap**
   - URL: https://www.oracle.com/java/technologies/java-se-support-roadmap.html
   - Roadmap de suporte

5. **ADR-095 — Usar Java 25 como Versão Base**
   - Substitui este ADR como baseline atual do projeto
