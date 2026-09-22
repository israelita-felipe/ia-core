---
name: implementing-dto-campos-constants
description: >-
  Implementing consistent CAMPOS nested class in DTOs following ADR-040 to standardize field name
  access without reflection, facilitating Vaadin binding and dynamic search filters. Use when creating
  a new DTO, adding fields to an existing DTO, refactoring DTOs to follow the pattern, implementing
  search filters or Vaadin binding, or requiring type-safe field name access.
version: 1.0.0
platforms:
  - claude
  - gemini
  - openai
  - markdown
tags:
  - dto
  - constants
  - vaadin
  - binding
  - java
---

# Implementando Constantes CAMPOS de DTO

Implementando classe aninhada CAMPOS em DTOs para acesso type-safe a nomes de campos.

## 💡 Quando Usar Esta Skill

- Ao criar um novo DTO
- Ao adicionar campos a um DTO existente
- Ao refatorar DTOs para seguir o padrão
- Ao implementar filtros de busca ou binding Vaadin
- Ao exigir acesso type-safe a nomes de campos

## ⚡ Referência Rápida

**Padrão**: Classe estática aninhada `CAMPOS` com constantes String

**Métodos**: `values()` retorna `Set<String>` de todas as constantes

**Herança**: Estende CAMPOS do pai se o DTO estende AbstractBaseEntityDTO

**Anotação**: `@SuppressWarnings("javadoc")` na classe CAMPOS

**Uso**: `bind(DTO.CAMPOS.FIELD, componente)` para binding Vaadin

## 📝 Exemplos de Código

### Exemplo 1: Classe CAMPOS Básica (Sem Herança)

```java
public class MeuDTO implements DTO<Long> {
    private Long id;
    private String nome;
    private String descricao;
    
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String ID = "id";
        public static final String NOME = "nome";
        public static final String DESCRICAO = "descricao";
        
        public static Set<String> values() {
            return Set.of(ID, NOME, DESCRICAO);
        }
    }
}
```

### Exemplo 2: CAMPOS com Herança

```java
public class MeuDTO extends AbstractBaseEntityDTO<MinhaEntidade> {
    private String nome;
    private String descricao;
    private String dataCriacao;
    
    @SuppressWarnings("javadoc")
    public static class CAMPOS extends AbstractBaseEntityDTO.CAMPOS {
        public static final String NOME = "nome";
        public static final String DESCRICAO = "descricao";
        public static final String DATA_CRIACAO = "dataCriacao";
        
        public static Set<String> values() {
            return Set.of(NOME, DESCRICAO, DATA_CRIACAO);
        }
    }
}
```

### Exemplo 3: Mudança de Propriedade em Setters

```java
public void setNome(String nome) {
    firePropertyChange(CAMPOS.NOME, this.nome, nome);
    this.nome = nome;
}

public void setDocumento(String documento) {
    firePropertyChange(CAMPOS.DOCUMENTO, this.documento, documento);
    this.documento = documento;
}
```

### Exemplo 4: Binding Vaadin

```java
public class MeuFormView extends FormView<MeuDTO> {
    private void createNomeField(FormLayout layout) {
        nomeField = createTextField(label, help);
        layout.add(nomeField, 2);
        bind(MeuDTO.CAMPOS.NOME, nomeField); // Type-safe binding
    }
    
    private void createDocumentoField(FormLayout layout) {
        documentoField = createTextField(label, help);
        layout.add(documentoField, 2);
        bind(MeuDTO.CAMPOS.DOCUMENTO, documentoField);
    }
}
```

### Exemplo 5: SearchRequest com CAMPOS

```java
public static class PessoaSearchRequest extends SearchRequestDTO {
    private static final Map<FilterProperty, Collection<FilterRequestDTO>> filterMap = new HashMap<>();
    
    protected PessoaSearchRequest() {
        createFilters(filterMap, PessoaTranslator.NOME,
                      PessoaDTO.CAMPOS.NOME, FieldType.STRING,
                      OperatorDTO.EQUAL, OperatorDTO.LIKE);
        
        createFilters(filterMap, PessoaTranslator.DOCUMENTO,
                      PessoaDTO.CAMPOS.DOCUMENTO, FieldType.STRING,
                      OperatorDTO.EQUAL, OperatorDTO.LIKE);
    }
    
    @Override
    public Map<FilterProperty, Collection<FilterRequestDTO>> getAvaliableFilters() {
        return filterMap;
    }
}
```

## 🔧 Referência de API

**Estrutura da Classe CAMPOS**:
- Constantes String estáticas finais para cada campo
- Método `values()` retornando Set<String>
- Anotação `@SuppressWarnings("javadoc")`
- Estende CAMPOS do pai se o DTO tiver pai

**Benefícios**:
- Validação em tempo de compilação de nomes de campos
- Refatoração segura quando nomes de campos mudam
- Consistência entre DTO, FormView e filtros
- Gerenciamento centralizado de nomes de campos

## 🏗️ Arquitetura

**Padrão**: Padrão Objeto Constante para nomes de campos type-safe

**Pontos de Integração**:
- Binding Vaadin: `bind(CAMPOS.CONSTANTE, campo)`
- Filtros de busca: `createFilters(..., CAMPOS.CAMPO, ...)`
- Mudança de propriedade: `firePropertyChange(CAMPOS.CAMPO, antigo, novo)`

**Princípio de Design**: DRY - Don't Repeat Yourself para nomes de campos

## ⚠️ Problemas Comuns

**Problema**: Classe CAMPOS ausente
**Solução**: Criar classe estática aninhada com constantes

**Problema**: Constantes não correspondem aos campos reais
**Solução**: Garantir que valores das constantes correspondam exatamente aos nomes dos campos

**Problema**: Método values() ausente
**Solução**: Adicionar método retornando Set de todas as constantes

**Problema**: Não estende CAMPOS do pai
**Solução**: Estender CAMPOS do pai quando o DTO estende AbstractBaseEntityDTO

## 📚 References

- [ADR-040: CAMPOS Pattern](/home/israel/git/ia-core-apps/ia-core/ADR/040-use-campos-class-for-field-constants.md)
