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
