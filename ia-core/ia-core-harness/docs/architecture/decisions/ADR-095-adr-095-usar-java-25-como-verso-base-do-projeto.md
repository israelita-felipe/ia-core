---
adr: ADR-095
25
title: adr-095:-usar-java-25-como-versão-base-do-projeto
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

---
adr: ADR-095
title: "ADR-095: Usar Java 25 como Versão Base do Projeto"
status: Aceito
deciders: Equipe de Arquitetura
data: 2026-11-29
tags:
  - adr
  - decisao-arquitetural
---

# ADR-095: Usar Java 25 como Versão Base do Projeto

## Status

✅ Aceito

## Contexto e Problema

O projeto ia-core-apps precisa definir a versão base do Java que será utilizada por todos os módulos (ia-core, biblia-model, biblia-service, biblia-rest, biblia-view, biblia-grammar, biblia-nlp, biblia-service-model, biblia-test). A versão anterior (Java 21, documentada em ADR-022) continua recebendo suporte, mas o Java 25 é uma versão LTS (Long-Term Support) disponível desde setembro de 2025 e traz novos recursos de linguagem, bibliotecas e melhorias de desempenho no runtime que são relevantes para o domínio do sistema de gestão de igrejas.

O upgrade para Java 25 já foi aplicado nas propriedades `java.version` dos arquivos `pom.xml` (change `upgrade-java-25`) e as dependências do stack foram verificadas quanto à compatibilidade (Spring Boot 4.0.6, Vaadin 25.1.5).

## Drivers de Decisão

- Usar uma versão LTS do Java com suporte de longo prazo (Java 25 suportado até setembro de 2030, atualizações até pelo menos setembro de 2033).
- Aproveitar novos recursos da linguagem (pattern matching para tipos primitivos, declarações de importação de módulos, concorrência estruturada) para simplificar DTOs, validações de negócio e chamadas concorrentes a serviços.
- Manter compatibilidade com frameworks utilizados: Spring Boot 4.0.6, Hibernate 6.x, Vaadin 25.1.5, JUnit 5, MapStruct.
- Melhorar desempenho de inicialização e throughput com AOT Class Loading & Linking e Generational ZGC.

## Decisão

Usar **Java 25 (LTS)** como versão base do projeto, com target de compilação e source definidos como `25` em todos os `pom.xml`.

```xml
<properties>
    <java.version>25</java.version>
    <maven.compiler.source>25</maven.compiler.source>
    <maven.compiler.target>25</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>

<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <source>25</source>
        <target>25</target>
        <encoding>UTF-8</encoding>
        <release>25</release>
    </configuration>
</plugin>
```

## Alternativas Consideradas

| Alternativa | Prós | Contras | Decisão |
|-------------|------|---------|---------|
| Manter Java 21 (ADR-022) | Estabilidade máxima, todas as libs compatíveis | Sem acesso a novos recursos LTS; fim do suporte premier em 2026 | Rejeitada — upgrade já aprovado |
| Java 26 (non-LTS, março de 2026) | Novos recursos mais recentes | Suporte curto (6 meses), não adequado para baseline de produção | Rejeitada |
| Java 25 (LTS) | LTS, novos recursos, suporte até 2033 | Requer validação de compatibilidade de dependências | ✅ Adotada |

## Detalhes

### Detalhe 1: Primitive Types in Patterns, instanceof e switch (JEP 507 — Third Preview)

Permite usar tipos primitivos (`int`, `long`, `double`, etc.) em contextos de pattern matching, estendendo `instanceof` e `switch` para funcionar com todos os tipos primitivos. Útil para validações de negócio e discriminação de tipos de DTO.

```java
// Exemplo: validação de tipo de transação financeira com pattern matching em switch
public String classificarTransacao(Object valor) {
    return switch (valor) {
        case Integer i -> "Transação com valor inteiro: " + i;
        case Long l    -> "Transação com valor longo: " + l;
        case Double d  -> "Transação com valor decimal: " + d;
        case null      -> "Valor não informado";
        default        -> "Tipo desconhecido: " + valor.getClass().getSimpleName();
    };
}

// instanceof com tipo primitivo
if (dto.getValor() instanceof Integer quantidade) {
    // quantidade disponível diretamente, sem cast explícito
    validarQuantidadePositiva(quantidade);
}
```

### Detalhe 2: Declarações de Importação de Módulos (Module Import Declarations — Preview)

Permite importar pacotes inteiros de um módulo com uma única declaração, reduzindo o boilerplate de imports em DTOs, services e entidades.

```java
// Antes: imports individuais
import com.ia.biblia.model.Pessoa;
import com.ia.biblia.model.Endereco;
import com.ia.biblia.model.Contato;
import com.ia.biblia.model.TipoPessoa;

// Depois (Java 25, preview): importação de módulo/pacote
module import com.ia.biblia.model;
```

### Detalhe 3: Concorrência Estruturada (Structured Concurrency — JEP 505, Fifth Preview)

Trata múltiplas tarefas relacionadas como uma unidade única, simplificando o tratamento de erro e cancelamento. Relevante para serviços que agregam dados de múltiplas fontes (ex: dados do membro + endereços + eventos).

```java
// Exemplo: buscar dados do membro e eventos em paralelo, com cancelamento automático em caso de falha
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    var futuroPessoa = scope.fork(() -> pessoaService.buscarPorId(pessoaId));
    var futuroEventos = scope.fork(() -> eventoService.listarPorPessoa(pessoaId));

    scope.join();          // aguarda ambas as tarefas
    scope.throwIfFailed(); // propaga exceção de qualquer tarefa

    Pessoa pessoa = futuroPessoa.get();
    List<Evento> eventos = futuroEventos.get();
    return new MembroComEventos(pessoa, eventos);
}
```

### Detalhe 4: Coleções Sequenciadas (Sequenced Collections — Java 21, aprimorado em 25)

Fornece acesso ordenado ao primeiro e último elemento de coleções e mapas, útil para listas de eventos, escalas e leituras bíblicas onde a ordem importa.

```java
// Exemplo: obter leitura mais recente e mais antiga de uma sequência
SequencedCollection<Leitura> leituras = leituraRepository.listarPorLivro(livroId);
Leitura primeira = leituras.first();
Leitura ultima   = leituras.last();

// Inversão de ordem simplificada
SequencedCollection<Leitura> inversa = leituras.reversed();
```

### Detalhe 5: Troca de Chave Híbrida Pós-Quântica para TLS 1.3 (JEP 527)

Adiciona algoritmos de troca de chave híbrida (`X25519MLKEM768`, `SecP256r1MLKEM768`, `SecP384r1MLKEM1024`) ao TLS 1.3, protegendo comunicações REST entre view, REST e service contra ataques futuros de computação quântica. Ativado por padrão; nenhuma mudança de código é requerida.

```yaml
# security-view.yml — nenhum ajuste obrigatório; X25519MLKEM768 é o grupo preferido por padrão
server:
  ssl:
    enabled: true
```

## Consequências

### Positivas

- ✅ Suporte de longo prazo (LTS) até setembro de 2030, com atualizações de segurança até pelo menos setembro de 2033.
- ✅ Código mais conciso com pattern matching para tipos primitivos e module import declarations.
- ✅ Chamadas concorrentes mais seguras e fáceis de manter com Structured Concurrency.
- ✅ Melhor desempenho de inicialização e throughput com AOT Class Loading & Linking e Generational ZGC.
- ✅ Segurança de transporte reforçada com troca de chave pós-quântica (JEP 527).

### Negativas

- ❌ Alguns recursos estão em preview (JEP 507, JEP 505, module imports) e exigem flag `--enable-preview` em tempo de compilação e execução.
- ❌ Requer validação de compatibilidade de dependências de terceiros com Java 25.
- ❌ Curva de aprendizado para desenvolvedores acostumados a Java 17/21.

## Mitigações

- Usar recursos em preview apenas em módulos internos onde o flag `--enable-preview` pode ser controlado; evitar expô-los em APIs públicas estáveis.
- Manter o ADR-022 como registro histórico da decisão Java 21.
- Revisar este ADR quando o Java 26 ou 27 se tornar LTS.

## Status de Implementação

✅ **COMPLETO**

- Propriedade `java.version` definida como `25` em todos os `pom.xml` (change `upgrade-java-25`).
- Dependências verificadas quanto à compatibilidade com Java 25.
- Nenhuma mudança de código-fonte requerida além da configuração de build.

## Data

2026-10-14

## Revisores

- Israel Araújo (Architect)
- Especialista Java ia-core

## Referências

1. **Java SE 25 / JDK 25 Release Notes (Oracle)**
   - URL: https://www.oracle.com/java/technologies/javase/25all-relnotes.html
   - Lançamento: 16 de setembro de 2025 (LTS)

2. **Oracle Java SE Support Roadmap**
   - URL: https://www.oracle.com/java/technologies/java-se-support-roadmap.html
   - Java 25 (LTS): setembro de 2025 a setembro de 2030 (premier), setembro de 2033 (estendido)

3. **JEP 507 — Primitive Types in Patterns, instanceof, and switch**
   - URL: https://openjdk.org/jeps/507

4. **JEP 505 — Structured Concurrency**
   - URL: https://openjdk.org/jeps/505

5. **JEP 527 — Post-Quantum Hybrid Key Exchange for TLS 1.3**
   - URL: https://openjdk.org/jeps/527

6. **JEP 483 — Ahead-of-Time Class Loading & Linking**
   - URL: https://openjdk.org/jeps/483

7. **JEP 514 — Ahead-of-Time Command-Line Ergonomics**
   - URL: https://openjdk.org/jeps/514

8. **ADR-022 — Usar Java 21 como Versão Base do Projeto**
   - Decisão histórica substituída por este ADR

9. **ADR-052 — Adotar MADR e Linguagem Normativa RFC para ADRs**
   - As palavras-chave `MUST`, `SHOULD`, `MAY` são interpretadas conforme RFC 2119 e RFC 8174
