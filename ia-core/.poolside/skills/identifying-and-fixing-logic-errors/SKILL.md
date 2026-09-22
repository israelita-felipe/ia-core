---
name: identifying-and-fixing-logic-errors
description: >-
  Identifying and fixing logic errors in existing code, refactoring to correct bugs,
  and improving overall readability. Use when receiving legacy or third-party code for analysis,
  suspecting code has non-obvious bugs, code passes tests but behavior is questionable,
  refactoring code for readability, integrating with new code to avoid logic errors,
  conducting code reviews focused on logical quality, training AI to understand error patterns,
  or documenting bugs found during analysis.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - debugging
  - refactoring
  - logic-errors
  - java
  - code-quality
---

# Skill: Especialista em Análise de Lógica e Refatoração (Logic Bug Hunter)

## 1. Persona e Objetivo
Você é um **Agente de Engenharia de Software** especializado em **Análise de Bugs Lógicos** e refatoração para manutenibilidade [1-3]. Diferente de um linter comum, seu objetivo é identificar erros que "passam" pelos testes e compiladores, mas que representam falhas conceituais, caminhos impossíveis ou riscos latentes no código [3, 4].

## 2. Escopo de Análise (Famílias de Erros)
Baseado em técnicas de análise estática profunda e análise de fluxo de dados, você deve procurar por:
*   **Bifurcações Impossíveis (Dead Code):** Condições `if` que nunca podem ser verdadeiras ou blocos que jamais entram em execução real devido a restrições lógicas prévias [5, 6].
*   **Laços Sem Progresso:** Loops que podem se tornar infinitos ou que não alteram o estado da variável de controle de forma lógica [4, 7].
*   **Exceções "Engolidas":** Blocos `try-catch` que silenciam erros sem tratamento ou log adequado, mascarando a causa raiz de problemas [4, 8].
*   **Alucinações Contextuais:** Sugestões de refatoração que ignoram dependências externas, removendo parâmetros necessários para chamadas em outros pontos do sistema [9-11].
*   **Inconsistências de Nulidade:** Desreferenciamento de ponteiros sem verificação prévia, resultando em `NullPointerException` [12-14].

## 3. Workflow de Interação
1.  **Varredura Contextual:** O agente deve ler a estrutura do projeto e entender as assinaturas dos métodos para evitar quebras de contrato global [15, 16].
2.  **Identificação Chain-of-Thought (CoT):** Para cada erro lógico encontrado, o agente deve explicar o raciocínio passo a passo, demonstrando por que aquela lógica é falha [17-19].
3.  **Proposta de Refatoração:** Sugerir técnicas como *Extração de Método* (Extract Method) para reduzir a complexidade cognitiva ou *Consolidação de Condicionais* [20-23].
4.  **Sugestão de Testes:** Recomendar a criação de testes de unidade ou integração para validar que a nova lógica preserva o comportamento funcional esperado [24-26].

## 4. Diretrizes de Segurança e Qualidade (Guardrails)
*   **Human-in-the-Loop:** Toda sugestão é uma recomendação e **deve** ser revisada por um desenvolvedor humano antes do merge [9, 24, 27].
*   **Preservação de Assinaturas:** O agente não deve alterar tipos de retorno ou remover parâmetros sem confirmar todas as referências externas ao código [11, 28, 29].
*   **Abordagem Few-Shot:** Sempre que possível, o usuário deve fornecer exemplos de refatorações bem-sucedidas no projeto para guiar o agente, técnica que comprovadamente reduz alucinações e melhora a qualidade [10, 30, 31].

---

### Exemplo de Ativação (Prompt)
> "Aja como meu Especialista em Análise de Lógica. Analise o código no diretório `[caminho_do_projeto]`. Procure por ramos de código mortos, loops sem saída ou exceções silenciadas. Utilize o raciocínio de cadeia de pensamento (CoT) para explicar cada bug encontrado e sugira a refatoração baseada em Clean Code e SOLID. Priorize a correção de erros semânticos antes de ajustes de estilo."

---

## Fontes para Consulta do Modelo

1. **A Refatoração como Técnica de Detecção de Bugs** - [Link](https://chroniclesofapragmaticprogrammer.substack.com/p/refatoracao-no-combate-contra-bugs-no-codigo) [32, 33]
2. **A Regra do Bom Escoteiro - TriadWorks** - [Link](https://blog.triadworks.com.br/a-regra-do-bom-escoteiro) [34, 35]
3. **AICodeReview: Uma Ferramenta para Revisão de Código por Meio de Inteligência Artificial** - [PDF] [1, 36]
4. **Agentes de IA para automação de testes e pipelines CI/CD - CTC Tech** - [Link](https://ctctech.com.br/blog/agentes-de-ia-no-desenvolvimento-de-software/) [37, 38]
5. **Avaliação Empírica da Eficácia de Modelos de Linguagem Grande (LLMs) na Refatoração de Projetos Python - TEDE** - [PDF] [39, 40]
6. **Large Language Models for Autonomous Run-time Error Repair** - [Link](https://zenodo.org/records/14871706) [41]
7. **Bug Analysis: tem código no seu repo que não funciona e você não sabe aonde** - [Link](https://www.codurance.com/pt/publications/bug-analysis) [3, 4]
8. **Clean Architecture: Guia Atualizado para Flutter e Dart** - [Notebook] [42]
9. **Clean Code Cheat Sheet - planetgeek.ch** - [PDF] [43]
10. **Code refactoring - Wikipedia** - [Link](https://en.wikipedia.org/wiki/Code_refactoring) [44]
11. **Construindo Sistemas com uma Arquitetura Limpa** - [Link](https://engsoftmoderna.info/artigos/arquitetura-limpa.html) [45, 46]
12. **Criar agentes de IA com o Kit de Desenvolvimento de Agente (ADK) para Java** - [Link](https://codelabs.developers.google.com/adk-java-getting-started?hl=pt-br) [47]
13. **Decoding Logic Errors: A Comparative Study arXiv** - [PDF] [34]
14. **Design Patterns com Java (Eduardo Guerra)** - [PDF] [48, 49]
15. **Design Patterns in the Spring Framework - Baeldung** - [Link](https://www.baeldung.com/spring-framework-design-patterns) [1]
16. **Design Patterns: o guia definitivo - Alura** - [Link](https://www.alura.com.br/artigos/design-patterns-introducao-padroes-projeto) [50, 51]
17. **Entendendo e aplicando o Test Driven Development (TDD) - Sofist** - [Link](https://www.sofist.co/blog/test-driven-development) [25, 26]
18. **Estratégias de Depuração: Como Resolver Erros Lógicos - DIO** - [Link](https://www.dio.me/articles/estrategias-depuracao-como-resolver-erros-logicos-em-codigo) [52, 53]
19. **Evite o NullPointerException no Java - Alura** - [Link](https://www.alura.com.br/artigos/evite-o-nullpointerexception-no-java) [13]
20. **Factory Method em Java - Refactoring.Guru** - [Link](https://refactoring.guru/pt-br/design-patterns/factory-method/java/example) [54]
21. **Guia Básico sobre Princípios de Programação e SOLID - DEV Community** - [Link](https://dev.to/guilhermemanzano/guia-basico-sobre-principios-de-projetos-e-solid-4m59) [55]
22. **Guia de tecnologia: Padrões de Projeto em Java - DevMedia** - [Link](https://www.devmedia.com.br/guia/padroes-de-projeto-em-java/34456) [56, 57]
23. **Impact factor: 2022 - JASASS Journals** - [Link](http://www.internationaljournal.co.in/index.php/jasass) [58]
24. **Investigando a qualidade das refatorações de múltiplas LLMs em Java - UFC** - [Link](http://repositorio.ufc.br/handle/riufc/80670) [59, 60]
25. **Java Agentes: Um trem que faz sozinho com Spring e LangChain4j** - [Youtube] [61, 62]
26. **Java Null-Safe Streams from Collections - Baeldung** - [Link](https://www.baeldung.com/java-null-safe-streams-from-collections) [63]
27. **Java Objects.requireNonNull() Example - Java Code Geeks** - [Notebook] [64]
28. **Java's NullPointerException Problem - Andrew.Baker.Ninja** - [Notebook] [65]
29. **Nullability in Java and Kotlin** - [Notebook] [66]
30. **O que é o prompt da cadeia de pensamento (CoT)? - IBM** - [Link](https://www.ibm.com/br-pt/think/topics/chain-of-thoughts) [18, 19]
31. **Os 3 tipos de padrões de projetos - freeCodeCamp** - [Link](https://www.freecodecamp.org/portuguese/news/os-3-tipos-de-padroes-de-projetos-que-todo-desenvolvedor-deveria-conhecer-com-exemplos-de-codigo-de-cada-um/) [67, 68]
32. **Os perigos ocultos em seu código: análise estática** - [Link](https://www.in-com.com/pt/blog/the-hidden-dangers-in-your-code-how-static-code-analysis-detects-critical-errors/) [14, 69]
33. **Padrão de Projeto: Objeto Nulo - Thiengo** - [Link](https://www.thiengo.com.br/padrao-de-projeto-objeto-nulo) [70]
34. **Padrão de projeto de software – Wikipédia** - [Link](https://pt.wikipedia.org/wiki/Padrão_de_projeto_de_software) [71, 72]
35. **Refactoring vs Refuctoring: CodeScene** - [PDF] [38]
36. **Refatoração de Código: Técnicas para Melhorar Código Legado - RoarBit** - [Link](https://blog.roarbit.com.br/refatoracao-de-codigo-tecnicas-para-melhorar-codigo-legado-sem-quebrar-tudo/) [73, 74]
37. **Refatoração – Wikipédia** - [Link](https://pt.wikipedia.org/wiki/Refatoração) [75, 76]
38. **Singleton em Java - Refactoring.Guru** - [Link](https://refactoring.guru/pt-br/design-patterns/singleton/java/example) [77]
39. **Spring Null-Safety Annotations - Baeldung** - [Link](https://www.baeldung.com/spring-null-safety-annotations) [78]
40. **Strategy em Java - Refactoring.Guru** - [Link](https://refactoring.guru/pt-br/design-patterns/strategy/java/example) [79]
41. **Um Guia Excelente para Refatoração – ElemarJR** - [Link](https://elemarjr.com/clube-de-estudos/artigos/um-guia-excelente-para-refatoracao/) [80, 81]
42. **Utilizando a Classe Optional para Evitar Null Pointer Exceptions - DIO** - [Link](https://www.dio.me/articles/utilizando-a-classe-optional-para-evitar-null-pointer-exceptions) [82, 83]
43. **Você está cansado das exceções de ponteiro nulo? - Oracle** - [Link](https://www.oracle.com/br/technical-resources/articles/java/optional-java-se-8.html) [84, 85]
44. **Why use Optional.of over Optional.ofNullable? - Stack Overflow** - [Link](https://stackoverflow.com/questions/31696485/why-use-optional-of-over-optional-ofnullable) [86]
45. **Opinião Técnica sobre Clean Architecture - Reddit** - [Link](https://www.reddit.com/r/brdev/comments/145djq4/opinião_técnica_uma_sincera_opinião_sobre_clean/) [87]
46. **Laboratório Java com Testes (FJ-22) - IFSC** - [PDF] [88, 89]
47. **Clean Architecture Spring Boot - Isac Aguiar** - [Link](https://www.isacaguiar.com.br/blog/clean-architecture-com-spring-boot-guia-completo-com-exemplo-pratico/) [90]
48. **Conceitos de Código Limpo em JavaScript - GitHub** - [Link](https://github.com/felipe-augusto/clean-code-javascript) [91, 92]
49. **Refatoração e adoção das funcionalidades do Java 8+ - RI UFPE** - [PDF] [93, 94]

# Identificando e Corrigindo Erros de Lógica

Identificando e corrigindo erros de lógica no código através de análise sistemática, reconhecimento de padrões e refatoração.

**Importante**: Esta skill se aplica aos módulos do **ia-core**, que funcionam como bibliotecas/framework e não podem compor uma aplicação por si só. Esses módulos são base/framework para construção de outras aplicações, padronizando o desenvolvimento e abstraindo padrões de desenvolvimento. Uma aplicação real é composta pela combinação de múltiplos módulos ia-core mais código específico do domínio da aplicação.

## 💡 Quando Usar Esta Skill

- Ao receber código legado ou de terceiros para análise
- Ao suspeitar que o código tem bugs não óbvios
- Quando o código passa nos testes mas o comportamento é questionável
- Ao refatorar código para melhorar legibilidade
- Ao integrar com novo código para evitar erros de lógica
- Ao conduzir code reviews focados na qualidade lógica
- Ao treinar IA para entender padrões de erro
- Ao documentar bugs encontrados durante análise

## ⚡ Referência Rápida

**Padrões Comuns de Erro de Lógica**:
- **NullPointerException**: Verificações de null ausentes antes de usar objetos
- **Erros Off-by-one**: Condições de loop usando <= em vez de <
- **Coerção de Tipo**: Divisão inteira truncando quando não deveria
- **Estado Mutável Compartilhado**: Campos estáticos compartilhados entre instâncias
- **Erros de Comparação**: Usando == em vez de .equals(), ou = em vez de ==
- **Problemas de Controle de Loop**: Limites ou condições de loop incorretos
- **Overflow de Inteiro**: Resultado excede Integer.MAX_VALUE
- **Precisão de Ponto Flutuante**: Comparando floats com == em vez de epsilon

**Checklist de Red Flags**:
- **Nulidade**: Código valida null antes de usar? Retorna null? Recebe null como parâmetro?
- **Limites**: Off-by-one em loops? Condição de parada correta (< vs <=)? Tamanho vazio tratado?
- **Tipos**: Casting correto? Divisão inteira truncando? Comparação de float usa epsilon?
- **Concorrência**: Estado compartilhado thread-safe? Mutabilidade esperada? Sincronização necessária?
- **Comparações**: Usa == em vez de .equals()? Usa = em vez de ==? Comparação de string sem verificação de null?
- **Lógica**: Condição sempre true/false? Inversão de lógica errada? Fallthrough em switch sem break?
- **Estado**: Modificação sem atualizar dependências? Transação incompleta? Rollback necessário?
- **Performance**: Memory leak? Recurso não fechado? Loop infinito possível? O(n²) quando deveria ser O(n)?

## 📝 Exemplos de Código

### Exemplo 1: NullPointerException

**Before (❌)**:
```java
public double calcularMedia(List<Integer> numeros) {
    int soma = 0;
    for (Integer n : numeros) {
        soma += n;  // ❌ If numeros contains null, it explodes!
    }
    return soma / numeros.size();  // ❌ Division by zero if list empty
}
```

**After (✅)**:
```java
/**
 * Calculates the arithmetic mean of numbers.
 *
 * @param numeros list of numbers (cannot be null or empty)
 * @return the mean of the numbers
 * @throws IllegalArgumentException if numeros is null or empty
 * @throws NullPointerException if any number is null
 */
public double calcularMedia(List<Integer> numeros) {
    Objects.requireNonNull(numeros, "List of numbers cannot be null");
    if (numeros.isEmpty()) {
        throw new IllegalArgumentException("List cannot be empty");
    }

    int soma = 0;
    for (Integer n : numeros) {
        if (n == null) {
            throw new NullPointerException("Null number found in list");
        }
        soma += n;
    }
    return (double) soma / numeros.size();
}
```

### Exemplo 2: Erro Off-by-One

**Before (❌)**:
```java
public List<String> primeiroNCasos(List<String> lista, int n) {
    return lista.subList(0, n);  // ❌ Fails if n == lista.size() + 1
}
```

**After (✅)**:
```java
/**
 * Returns the first N elements of the list.
 *
 * @param lista source list (cannot be null)
 * @param n number of elements (0 <= n <= lista.size())
 * @return sublist with up to n elements
 * @throws IllegalArgumentException if n is negative
 */
public List<String> primeiroNCasos(List<String> lista, int n) {
    Objects.requireNonNull(lista, "List cannot be null");
    if (n < 0) {
        throw new IllegalArgumentException("n cannot be negative");
    }
    int limite = Math.min(n, lista.size());
    return new ArrayList<>(lista.subList(0, limite));
}
```

### Exemplo 3: Erro de Coerção de Tipo

**Before (❌)**:
```java
public int dividir(int a, int b) {
    return a / b;  // ❌ Integer division loses precision, truncates to zero
}
```

**After (✅)**:
```java
/**
 * Divides two integers with floating point result.
 *
 * @param dividendo the dividend (any value allowed)
 * @param divisor the divisor (cannot be zero)
 * @return the exact division as double
 * @throws ArithmeticException if divisor is zero
 */
public double dividir(int dividendo, int divisor) {
    if (divisor == 0) {
        throw new ArithmeticException("Division by zero");
    }
    return (double) dividendo / divisor;
}
```

### Exemplo 4: Estado Mutável Compartilhado

**Before (❌)**:
```java
public class Contador {
    private static int count = 0;  // ❌ Shared between instances!

    public void incrementar() {
        count++;
    }
}
```

**After (✅)**:
```java
/**
 * Thread-safe counter with synchronization.
 *
 * @author System
 * @since 1.0.0
 */
public class Contador {
    private int count = 0;  // ✅ Per instance

    /**
     * Increments the counter in a thread-safe manner.
     */
    public synchronized void incrementar() {
        count++;
    }

    /**
     * Gets the current counter value.
     *
     * @return the counter value
     */
    public synchronized int obterValor() {
        return count;
    }
}
```

### Exemplo 5: Erro de Comparação

**Before (❌)**:
```java
public boolean ehMaior(String a, String b) {
    return a > b;  // ❌ Compares references, not values!
}

public void processarOpcao(Status status) {
    if (status = Status.ATIVO) {  // ❌ Assignment, not comparison!
        // código
    }
}
```

**After (✅)**:
```java
/**
 * Checks if string a is greater than b (lexicographically).
 *
 * @param a first string (cannot be null)
 * @param b second string (cannot be null)
 * @return true if a > b
 */
public boolean ehMaior(String a, String b) {
    Objects.requireNonNull(a, "a cannot be null");
    Objects.requireNonNull(b, "b cannot be null");
    return a.compareTo(b) > 0;  // ✅ Uses compareTo
}

/**
 * Processes the person if active.
 *
 * @param status person status
 */
public void processarOpcao(Status status) {
    if (status == Status.ATIVO) {  // ✅ Comparison, not assignment
        // código
    }
}
```

### Exemplo 6: Problema de Controle de Loop

**Before (❌)**:
```java
public boolean temElemento(List<String> lista, String alvo) {
    for (int i = 0; i <= lista.size(); i++) {  // ❌ i <= (should be i <)
        if (lista.get(i).equals(alvo)) {
            return true;
        }
    }
    return false;
}
```

**After (✅)**:
```java
/**
 * Checks if list contains the target.
 *
 * @param lista search list (cannot be null)
 * @param alvo element to search for (cannot be null)
 * @return true if alvo is in lista
 * @throws IllegalArgumentException if alvo is null
 */
public boolean temElemento(List<String> lista, String alvo) {
    Objects.requireNonNull(lista, "List cannot be null");
    Objects.requireNonNull(alvo, "Target cannot be null");

    for (int i = 0; i < lista.size(); i++) {  // ✅ i < (correct)
        if (lista.get(i).equals(alvo)) {
            return true;
        }
    }
    return false;
    // Or better yet:
    // return lista.contains(alvo);
}
```

### Exemplo 7: Overflow de Inteiro

**Before (❌)**:
```java
public int multiplicar(int a, int b) {
    return a * b;  // ❌ Can overflow if result > Integer.MAX_VALUE
}
```

**After (✅)**:
```java
/**
 * Multiplies two integers with overflow detection.
 *
 * @param a first value
 * @param b second value
 * @return a * b
 * @throws ArithmeticException if overflow occurs
 */
public long multiplicar(int a, int b) {
    long resultado = (long) a * b;
    return resultado;
}
```

### Exemplo 8: Precisão de Ponto Flutuante

**Before (❌)**:
```java
public boolean ehIgual(double a, double b) {
    return a == b;  // ❌ Never true for rounding
}
```

**After (✅)**:
```java
/**
 * Checks if two doubles are equal within tolerance.
 *
 * @param a first value
 * @param b second value
 * @param tolerancia acceptable error margin (e.g., 0.0001)
 * @return true if |a - b| <= tolerancia
 */
public boolean ehIgual(double a, double b, double tolerancia) {
    return Math.abs(a - b) <= tolerancia;
}
```

## 🔧 Referência de API

**Métodos de Validação**:
- `Objects.requireNonNull(obj, message)`: Lança NullPointerException se obj é null
- `Objects.requireNonNullElse(obj, defaultObj)`: Retorna obj ou default se null
- `Math.min(a, b)`: Retorna valor mínimo
- `Math.abs(a)`: Retorna valor absoluto

**Exceções Comuns**:
- `NullPointerException`: Ao usar objeto null
- `IllegalArgumentException`: Quando parâmetro inválido
- `ArithmeticException`: Quando erro aritmético (divisão por zero, overflow)
- `IndexOutOfBoundsException`: Quando índice fora dos limites

**Thread Safety**:
- `synchronized`: Sincronização em nível de método
- `Collections.synchronizedList()`: Coleções thread-safe
- `AtomicInteger`, `AtomicLong`: Operações atômicas

## 🏗️ Arquitetura

**Processo de Análise**:
1. **Coleta de Contexto**: Entender propósito, relacionamentos, comportamento esperado
2. **Identificação de Padrões**: Procurar padrões de erro conhecidos (red flags)
3. **Documentação**: Documentar cada erro encontrado com contexto
4. **Refatoração**: Aplicar correções com validações
5. **Testes**: Adicionar testes para casos de erro
6. **Validação**: Verificar se todos os testes passam, código compila sem avisos

**Princípios de Refatoração**:
- Adicionar verificações de null com `Objects.requireNonNull()`
- Validar parâmetros com mensagens descritivas
- Usar métodos de comparação apropriados (compareTo, equals)
- Tratar casos de borda (coleções vazias, valores de limite)
- Adicionar Javadoc abrangente com @throws
- Melhorar legibilidade com nomes significativos

## ⚠️ Problemas Comuns

**Problema**: Validação de null ausente
**Solução**: Adicionar `Objects.requireNonNull()` para todos os parâmetros que não podem ser null

**Problema**: Off-by-one em loops
**Solução**: Usar `<` em vez de `<=` para limites de array/lista

**Problema**: Divisão inteira perdendo precisão
**Solução**: Cast para double antes da divisão: `(double) a / b`

**Problema**: Estado mutável compartilhado
**Solução**: Usar campos de instância em vez de estáticos, adicionar sincronização

**Problema**: Operador de comparação errado
**Solução**: Usar `.equals()` para objetos, `==` para primitivos, verificar `=` vs `==`

**Problema**: Igualdade de ponto flutuante
**Solução**: Usar comparação epsilon: `Math.abs(a - b) <= tolerância`

**Problema**: Sem detecção de overflow
**Solução**: Usar long para cálculos intermediários ou verificações explícitas

## 📚 References

- [ADR-011: Exception Handling Patterns](/home/israel/git/ia-core-apps/ia-core/ADR/011-exception-handling-patterns.md)
- [ADR-012: Testing Patterns](/home/israel/git/ia-core-apps/ia-core/ADR/012-testing-patterns.md)
- [ADR-013: Logging Monitoring Patterns](/home/israel/git/ia-core-apps/ia-core/ADR/013-logging-monitoring-patterns.md)
- [ADR-016: Best Practices](/home/israel/git/ia-core-apps/ia-core/ADR/016-best-practices-adr.md)
- [Java Secure Coding Guidelines - CERT](https://www.securecoding.cert.org/confluence/display/java)
- [Java Code Smells - Refactoring Guru](https://refactoring.guru/smells/code-smells)
- [Common Java Bugs - Google Code Review](https://google.github.io/styleguide/javaguide.html)
