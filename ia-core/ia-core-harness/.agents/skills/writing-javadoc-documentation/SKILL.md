---
name: writing-javadoc-documentation
description: >-
  Escrevendo e mantendo documentação Javadoc seguindo os padrões ADR-014 para documentação clara,
  completa e padronizada de elementos públicos. Use ao criar novas classes, interfaces ou enums,
  implementar novos métodos públicos ou construtores, documentar campos públicos ou constantes,
  refatorar código para adicionar documentação, validar completude do Javadoc, gerar documentação
  automática de API ou integrar validação Javadoc no processo de build.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - documentation
  - javadoc 
  - java
  - standards
  - code-quality
---

# Escrevendo Documentação Javadoc

Escrevendo e mantendo documentação Javadoc seguindo os padrões ADR-014 para documentação clara, completa e padronizada.

## 💡 Quando Usar Esta Skill

- Ao criar uma nova classe, interface ou enum
- Ao implementar um novo método público ou construtor
- Ao documentar um campo público ou constante
- Ao refatorar código para adicionar documentação
- Ao validar completude do Javadoc
- Ao gerar documentação automática de API
- Ao integrar validação Javadoc no processo de build

## ⚡ Referência Rápida

**5 Princípios Fundamentais**:
1. **Completude**: Todos os elementos públicos documentados
2. **Clareza**: Linguagem clara e acessível
3. **Concisão**: Primeira linha resumida (máximo 80 caracteres)
4. **Precisão**: Informações sincronizadas com o código
5. **Coerência**: Padrões consistentes em todo o projeto

**Tags Padrão**:
- `@author`: Autor do código
- `@since`: Versão quando introduzido
- `@param`: Descrição do parâmetro com indicação nullable/non-null
- `@return`: Descrição do valor de retorno
- `@throws`: Descrição da exceção para exceções verificadas
- `@see`: Referência para classes/métodos relacionados

**Configuração Maven**:
```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-javadoc-plugin</artifactId>
  <version>3.5.0</version>
  <configuration>
    <failOnWarnings>true</failOnWarnings>
    <docencoding>UTF-8</docencoding>
  </configuration>
</plugin>
```

## 📝 Exemplos de Código

### Exemplo 1: Documentação de Classe

**Antes (❌)**:
```java
public class Pessoa {
    // código sem Javadoc
}
```

**Depois (✅)**:
```java
/**
 * Representa uma pessoa no sistema.
 *
 * Esta entidade encapsula informações pessoais de um indivíduo,
 * incluindo identificação, contato e relacionamentos com outras entidades.
 *
 * <p>Principais responsabilidades:
 * <ul>
 *   <li>Armazenar dados demográficos e de contato</li>
 *   <li>Manter relacionamentos com Endereço e Telefone</li>
 *   <li>Validar regras de negócio da entidade</li>
 * </ul></p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Endereco
 * @see Telefone
 */
public class Pessoa extends BaseEntity {
    // ...
}
```

### Exemplo 2: Documentação de Método

**Antes (❌)**:
```java
/**
 * Calcula total com desconto.
 *
 * @param valor o valor original
 * @param desconto o desconto a aplicar
 * @throws Exception se ocorrer erro
 */
int calcularTotal(int valor, int desconto);
```

**Depois (✅)**:
```java
/**
 * Calcula o total com desconto aplicado.
 *
 * @param valor o valor original (não pode ser negativo)
 * @param desconto o desconto a aplicar (deve estar entre 0 e 100)
 * @return o total calculado após aplicar o desconto
 * @throws IllegalArgumentException se valor for negativo ou desconto estiver fora do intervalo
 * @throws CalculationException se ocorrer erro de cálculo
 */
int calcularTotal(int valor, int desconto);
```

### Exemplo 3: Método com Múltiplos Parâmetros

**Antes (❌)**:
```java
/**
 * Processa a pessoa.
 *
 * @param p a pessoa
 * @throws ValidationException se inválido
 */
void validar(Pessoa p);
```

**Depois (✅)**:
```java
/**
 * Valida os dados de uma pessoa.
 *
 * <p>Este método aplica validações de nullidade, formato e regras de negócio.
 * A validação é thread-safe e pode ser usada em ambientes concorrentes.</p>
 *
 * <p><b>Nota importante:</b> Este método não modifica o estado da pessoa.</p>
 *
 * <p>Exemplo:
 * <pre>{@code
 * validador.validar(pessoa); // não lança exceção se válido
 * }</pre></p>
 *
 * @param p a pessoa a ser validada (não pode ser null)
 * @throws ValidationException se a validação falhar
 */
void validar(Pessoa p);
```

### Exemplo 4: Documentação de Enum

**Antes (❌)**:
```java
public enum EstadoPessoa {
    ATIVO, INATIVO, DELETADO
}
```

**Depois (✅)**:
```java
/**
 * Estados possíveis de uma Pessoa no sistema.
 *
 * Define o ciclo de vida de uma pessoa:
 * <ul>
 *   <li>ATIVO: Pessoa registrada e ativa no sistema</li>
 *   <li>INATIVO: Pessoa desativada mas com dados históricos preservados</li>
 *   <li>DELETADO: Pessoa marcada como deletada (soft delete)</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public enum EstadoPessoa {
    /**
     * Pessoa ativa no sistema e apta a ser usada.
     */
    ATIVO("Ativo"),

    /**
     * Pessoa inativa mas com histórico mantido.
     */
    INATIVO("Inativo"),

    /**
     * Pessoa deletada logicamente (soft delete).
     */
    DELETADO("Deletado");

    // ...
}
```

### Exemplo 5: Documentação de Construtor

**Antes (❌)**:
```java
public Pessoa(String nome, String email) {
    this.nome = nome;
    this.email = email;
}
```

**Depois (✅)**:
```java
/**
 * Cria nova instância de Pessoa com dados básicos.
 *
 * Inicializa estado como ATIVO e datas de auditoria com timestamp atual.
 *
 * @param nome nome completo da pessoa (obrigatório)
 * @param email email único da pessoa (obrigatório)
 * @throws IllegalArgumentException se nome ou email forem null/vazio
 */
public Pessoa(String nome, String email) {
    this.nome = nome;
    this.email = email;
    this.estado = EstadoPessoa.ATIVO;
}
```

### Exemplo 6: Documentação de Campo

**Antes (❌)**:
```java
public String nome;
```

**Depois (✅)**:
```java
/**
 * Nome completo da pessoa.
 * Campo obrigatório, máximo 255 caracteres.
 */
@Column(name = "nome", nullable = false, length = 255)
private String nome;
```

### Exemplo 7: Indicação de Null-Safety

**Antes (❌)**:
```java
public Optional<Pessoa> findById(Long id) {
    return repository.findById(id);
}
```

**Depois (✅)**:
```java
/**
 * Busca uma pessoa pelo ID.
 *
 * @param id o identificador da pessoa (não pode ser null)
 * @return a pessoa encapsulada em Optional, sendo empty se não encontrada
 * @throws IllegalArgumentException se id for null
 */
Optional<Pessoa> findByIdWithAll(Long id);

/**
 * Obtém a descrição da pessoa.
 *
 * @return a descrição, nunca null
 */
String getDescricao();

/**
 * Define observações.
 *
 * @param observacoes observações adicionais (pode ser null)
 */
void setObservacoes(String observacoes);
```

## 🔧 Referência de API

**Tags Javadoc**:
- `@author`: Autor do código
- `@since`: Versão de introdução
- `@param`: Parâmetro com indicação nullable
- `@return`: Descrição do valor de retorno
- `@throws`: Exceção para exceções verificadas
- `@see`: Referência para classe/método relacionado
- `@link`: Link inline para classe/método
- `@code`: Código inline sem formatação
- `@pre`: Pré-condição
- `@post`: Pós-condição

**Elementos HTML no Javadoc**:
- `<p>`: Parágrafo
- `<ul>`/`<li>`: Lista não ordenada
- `<ol>`/`<li>`: Lista ordenada
- `<pre>{@code ...}</pre>`: Bloco de código
- `<b>`: Negrito
- `<code>`: Código inline
- `<blockquote>`: Bloco de citação

**Configuração do Plugin Maven**:
```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-javadoc-plugin</artifactId>
  <version>3.5.0</version>
  <configuration>
    <source>21</source>
    <detectJavaApiLink>false</detectJavaApiLink>
    <detectLinks>true</detectLinks>
    <failOnWarnings>true</failOnWarnings>
    <failOnError>true</failOnError>
    <docencoding>UTF-8</docencoding>
    <charset>UTF-8</charset>
    <encoding>UTF-8</encoding>
    <excludePackageNames>*.internal:*.config</excludePackageNames>
  </configuration>
</plugin>
```

## 🏗️ Arquitetura

**Estrutura da Documentação**:
1. **Primeira linha**: Resumo conciso (máximo 80 caracteres)
2. **Descrição detalhada**: Contexto adicional quando necessário
3. **Parâmetros**: Cada um com indicação nullable/non-null
4. **Retorno**: Descrição do valor de retorno
5. **Exceções**: Exceções verificadas com condições
6. **Exemplos**: Blocos de código para métodos complexos
7. **Referências**: @see para elementos relacionados

**Processo de Validação**:
1. Compilar com `mvn clean compile`
2. Gerar Javadoc com `mvn javadoc:javadoc`
3. Verificar avisos com `failOnWarnings=true`
4. Inspecionar saída HTML em `target/site/apidocs/`

## ⚠️ Problemas Comuns

**Problema**: Tags @param ou @return ausentes
**Solução**: Adicionar tags para todos os parâmetros e valores de retorno

**Problema**: Primeira linha muito longa (>80 caracteres)
**Solução**: Manter o resumo conciso, mover detalhes para a descrição

**Problema**: Sem indicação de null-safety
**Solução**: Especificar "(não pode ser null)" ou "(pode ser null)" no @param

**Problema**: Referências mortas em @link ou @see
**Solução**: Verificar se todas as referências apontam para classes/métodos existentes

**Problema**: Caracteres especiais não escapados (<, >, &)
**Solução**: Usar entidades HTML ou tags {@code}

**Problema**: Markdown em vez de HTML
**Solução**: Usar elementos HTML adequados (<p>, <ul>, <pre>)

**Problema**: Documentação fora de sincronia com o código
**Solução**: Atualizar Javadoc ao alterar parâmetros, tipos de retorno ou exceções

**Problema**: Documentar getters/setters triviais desnecessariamente
**Solução**: Seguir ADR-001 para getters/setters - documente apenas quando não são triviais

**Problema**: Gerar @throws para exceções não verificadas (RuntimeException)
**Solução**: Documente apenas exceções verificadas (checked exceptions) a menos que sejam parte do contrato

**Problema**: Usar "Este método..." ou "A classe..." nas descrições
**Solução**: Use voz ativa direta: "Busca uma pessoa" em vez de "Este método busca uma pessoa"

**Problema**: Gerar @see para classes que não existem no projeto
**Solução**: Verifique se a classe existe antes de adicionar @see, use FQDN para classes externas

## 📚 Referências

- [ADR-014: Padrões de Documentação Javadoc](/home/israel/git/ia-core-apps/ia-core/ADR/014-javadoc-standards.md)
- [Oracle - Javadoc Tool Documentation](https://docs.oracle.com/javase/8/docs/technotes/tools/unix/javadoc.html)
- [Google Java Style Guide - Javadoc](https://google.github.io/styleguide/javaguide.html#s7-javadoc)
- [Baeldung - Javadoc Guide](https://www.baeldung.com/javadoc)
- [Maven Javadoc Plugin](https://maven.apache.org/plugins/maven-javadoc-plugin/)
