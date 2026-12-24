# Guia de Contribuição

Obrigado por considerar contribuir para o projeto IA Core! Este documento fornece diretrizes e instruções para contribuir.

## 📋 Índice

- [Código de Conduta](#código-de-conduta)
- [Começando](#começando)
- [Processo de Contribuição](#processo-de-contribuição)
- [Padrões de Código](#padrões-de-código)
- [Checklist de View](#checklist-de-view)
- [Convenções de Commit](#convenções-de-commit)
- [Testes](#testes)
- [Documentação](#documentação)

## Código de Conduta

Este projeto segue o Código de Conduta padrão. Ao participar, você deve apoiar este código.

## Começando

### Pré-requisitos

- Java 17 ou superior
- Maven 3.8+
- Git

### Configuração do Ambiente

1. **Fork o repositório**
   ```
   https://github.com/seu-usuario/ia-core-apps/fork
   ```

2. **Clone localmente**
   ```bash
   git clone https://github.com/seu-usuario/ia-core-apps.git
   cd ia-core-apps/ia-core
   ```

3. **Configure o JDK**
   ```bash
   export JAVA_HOME=/path/to/java-17
   java -version
   ```

4. **Compile o projeto**
   ```bash
   mvn clean install -DskipTests
   ```

## Processo de Contribuição

### 1. Crie uma Branch

```bash
# Para novas funcionalidades
git checkout -b feature/descricao-funcionalidade

# Para correções de bugs
git checkout -b fix/descricao-bug

# Para documentação
git checkout -b docs/melhoria-documentacao
```

### 2. Faça suas Mudanças

- Siga os padrões de código (abaixo)
- Adicione testes para novas funcionalidades
- Atualize a documentação conforme necessário

### 3. Commit suas Mudanças

```bash
# Verifique as mudanças
git status

# Adicione arquivos
git add .

# Commit com mensagem descritiva
git commit -m "feat: adiciona nova funcionalidade de processamento"
```

### 4. Push e Pull Request

```bash
# Push para seu fork
git push origin feature/descricao-funcionalidade

# Abra Pull Request no repositório original
```

## Padrões de Código

### Style Guide

#### Nomenclatura

**Classes:**
- PascalCase: `ComandoSistema`, `TemplateService`
- Sufixo para Services: `*Service`
- Sufixo para Repositories: `*Repository`
- Sufixo para DTOs: `*DTO`
- Sufixo para Mappers: `*Mapper`, `*Translator`

**Métodos:**
- camelCase: `findById()`, `saveEntity()`, `processImage()`
- Verbos para ações: `create`, `update`, `delete`, `find`, `process`
- Prefixos booleanos: `is`, `has`, `can`

**Variáveis:**
- camelCase: `comandoSistema`, `templateList`, `userId`
- Constantes: `SCREAMING_SNAKE_CASE`

#### Estrutura de Classes

```java
// 1. Package
package com.ia.core.llm.service.comando;

// 2. Imports (agrupados: java, jakarta, spring, outros)
// 3. Comentário Javadoc
// 4. Anotações
// 5. Declaração de classe

@Entity
@Table(name = "TB_COMANDO_SISTEMA")
@Getter
@Setter
public class ComandoSistema extends BaseEntity {
  // 1. Constantes estáticas
  // 2. Atributos (públicos, protegidos, privados)
  // 3. Construtores
  // 4. Métodos de negócio
  // 5. Métodos de ciclo de vida
  // 6. Métodos equals/hashCode/toString
}
```

#### Documentação Javadoc

```java
/**
 * Classe que representa um comando de sistema para o modelo de linguagem.
 *
 * <p>Esta classe é responsável por:
 * <ul>
 *   <li>Armazenar comandos do sistema</li>
 *   <li>Associar templates aos comandos</li>
 *   <li>Gerenciar finalidades dos comandos</li>
 * </ul>
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Service
public class ComandoSistemaService {

  /**
   * Busca um comando pelo ID com seu template carregado.
   *
   * <p>Este método utiliza {@link EntityGraph} para evitar N+1 queries
   * ao carregar o relacionamento com {@link Template}.</p>
   *
   * @param id identificador do comando
   * @return {@link Optional} contendo o comando ou vazio se não encontrado
   * @throws EntityNotFoundException se o comando não existir
   */
  public Optional<ComandoSistema> findById(Long id) {
    // implementação
  }
}
```

### Convenções de Arquivo

- **Indentação:** 2 espaços
- **Linha máxima:** 120 caracteres
- **Encoding:** UTF-8
- **Quebras de linha:** LF (Unix)

### Imports

```java
// Java standard library
import java.util.List;
import java.util.Optional;

// Jakarta EE
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

// Spring
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.repository.JpaRepository;

// Projeto
import com.ia.core.llm.model.comando.ComandoSistema;
import com.ia.core.service.repository.BaseEntityRepository;
```

## Checklist de View

Antes de abrir um PR que toca qualquer módulo `ia-core-*-view`, percorra o
checklist abaixo. O padrão completo está em
[`docs/design-system/README.md`](docs/design-system/README.md); as regras vêm de
UC-085, RN-VIEW-001 (VIW_001 a VIW_025) e dos ADRs 003, 056, 057, 099, 100, 101 e
105.

### Tokens e tema

- [ ] Uso apenas tokens semânticos `--ia-*`; nenhuma cor, fonte, espaço, raio,
      sombra ou duração literal na view ([tokens.md](docs/design-system/tokens.md)).
- [ ] Nenhum valor de token duplicado em Java: o CSS (`ia-tokens.css`) é a fonte
      executável e `Md3TokenRegistry`/`ViewSizeTokens` leem dele.
- [ ] O tema funciona em **Lumo (padrão)** e **MD3 (suportado)**, nas aparências
      clara e escura ([md3.md](docs/design-system/md3.md)).
- [ ] Token novo: entrada em `ia-tokens.css`, em `spec/tokens.json` e em
      `tokens.md`, vinculada a UC/RN/TC.

### Componentes e variantes

- [ ] O componente está no catálogo gratuito
      ([components.md](docs/design-system/components.md) e
      `spec/components.yaml`); nenhum componente Pro e nenhuma dependência
      TestBench.
- [ ] O componente é criado por `Has*Creator`/fábrica; nenhuma view concreta
      instancia componente Vaadin diretamente ([components.md](docs/design-system/components.md) R-05).
- [ ] A intenção semântica usa `ViewVariant`/`HasViewVariants`; nenhum `LUMO_*`
      em classe compartilhada.

### Estilo, i18n e direcionalidade

- [ ] A view segue a anatomia padrão: **página** = toolbar + filtro + lista +
      editor; **formulário** = `FormLayout` com `ResponsiveStep`; **diálogo** =
      `DialogHeaderBar` + conteúdo + rodapé de ações (D-08).
- [ ] Nenhum estilo inline (`getStyle().set(...)`): as classes estão em
      `themes/core/*.css` ([ADR-056](docs/architecture/decisions/)).
- [ ] Propriedades lógicas (`margin-inline-*`, `padding-inline-*`,
      `inset-inline-*`, `text-align: start/end`) e renderização verificada com
      `dir="rtl"`.
- [ ] Todo texto visível (label, help, placeholder, mensagem, descrição de ação)
      vem do Translator; nenhuma string literal de UI
      ([ADR-003](docs/architecture/decisions/)).

### Abas

- [ ] No máximo **2 níveis de abas de conteúdo** por jornada; toolbar não conta
      como nível ([tabs.md](docs/design-system/tabs.md) A-01).
- [ ] Um eixo por nível, no máximo 7 abas, conteúdo crítico na primeira aba
      (A-02, A-04, A-05).
- [ ] Toolbar de ações única por página, com variante própria (`ia-toolbar-tabs`)
      e sem campos de formulário (A-03).
- [ ] Rótulos de 1-2 palavras via Translator, sem caixa alta, ícone só com texto
      (A-10).
- [ ] Lazy-load do conteúdo pesado e seleção preservada (A-11).
- [ ] Abaixo de 640 px: scroll horizontal e aninhamento substituído por
      Accordion/Details (A-09).

### Responsividade

- [ ] Breakpoints canônicos 640/768/1024/1440 de `IFormView.ScreenSize`; nenhum
      480/720/1080 ([responsividade.md](docs/design-system/responsividade.md) B-01).
- [ ] `FormLayout` progressivo 1/2/4/6/6; nenhum override para uma única etapa
      (B-03).
- [ ] Larguras fluidas (`clamp()`/`min()`/`max()`); nenhuma largura fixa que
      cause overflow em 320 px (B-04).
- [ ] Container queries para componente embutido (B-05) e alvo de toque de no
      mínimo 24x24 px (B-06).
- [ ] Matriz validada: 320/360/640/768/1024/1440 px + 200% de zoom + `dir="rtl"`
      (B-11), com a declaração de responsividade da view preenchida (B-12).

### Gates e testes

- [ ] `./mvnw -o -pl <módulo> -Pview-conformance verify` passa (validadores no
      build, falhando em ERROR).
- [ ] `python3 scripts/validate_tokens.py` e
      `python3 scripts/validate_design_spec.py` passam (no `ia-core-harness`).
- [ ] Testes de view com **Browserless Testing** (gratuito); TestBench não é
      dependência obrigatória.
- [ ] Gate de acessibilidade WCAG 2.2 AA (axe-core/checker oficial) verde e
      revisão manual de teclado e leitor de tela registrada.
- [ ] `components.md`/`spec` atualizados quando um componente ou token muda, e
      o relatório de drift sem componente fora do catálogo ou token órfão.
- [ ] Documentação e rastreabilidade: a spec de `docs/ui/` declara a
      responsividade da view e o UC/RN/TC da mudança estão vinculados.

## Convenções de Commit

### Formato

```
<tipo>(<escopo>): <descrição>

[corpo opcional]

[rodapé opcional]
```

### Tipos

| Tipo | Descrição |
|------|-----------|
| `feat` | Nova funcionalidade |
| `fix` | Correção de bug |
| `docs` | Mudanças na documentação |
| `style` | Formatação, pontos e vírgulas, etc (sem mudança de código) |
| `refactor` | Refatoração (sem mudança de comportamento) |
| `perf` | Melhorias de performance |
| `test` | Adição ou correção de testes |
| `chore` | Tarefas de manutenção |

### Escopos

| Escopo | Descrição |
|--------|-----------|
| `llm` | Módulo de LLM |
| `quartz` | Módulo de agendamento |
| `nlp` | Módulo de NLP |
| `model` | Entidades e modelos |
| `service` | Serviços |
| `rest` | Controllers REST |
| `view` | Interface MVVM |
| `config` | Configurações |

### Exemplos

```
feat(llm): adiciona serviço de extração de texto

- Implementa TextExtractionService
- Adiciona ImageProcessingService
- Refatora LLMTransformationService para delegação

Closes #123
```

```
fix(quartz): corrige memory leak em SchedulerConfigService

- Remove referência circular
- Adiciona cleanup em destroy

Fixes #456
```

```
docs(readme): atualiza instruções de build

- Adiciona pré-requisitos
- Corrige comandos Maven
```

## Testes

### Estrutura de Testes

```
src/test/java/com/ia/core/
├── service/
│   └── ComandoSistemaServiceTest.java
├── repository/
│   └── ComandoSistemaRepositoryTest.java
└── integration/
    └── LLMServiceIntegrationTest.java
```

### Padrões de Testes

```java
@ExtendWith(MockitoExtension.class)
class ComandoSistemaServiceTest {

  @Mock
  private ComandoSistemaRepository repository;

  @InjectMocks
  private ComandoSistemaService service;

  @Test
  @DisplayName("Deve retornar comando quando encontrado por ID")
  void deveRetornarComandoQuandoEncontrado() {
    // Given
    Long id = 1L;
    ComandoSistema comando = new ComandoSistema();
    comando.setId(id);
    when(repository.findById(id)).thenReturn(Optional.of(comando));

    // When
    Optional<ComandoSistema> result = service.findById(id);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getId()).isEqualTo(id);
  }
}
```

### Cobertura de Código

- Mínimo de **70%** de cobertura
- Testes obrigatórios para Services
- Testes de integração para Repositories

## Documentação

### Atualização de Documentação

1. **README.md**: Atualize para novas funcionalidades
2. **CHANGELOG.md**: Registre mudanças
3. **Javadoc**: Documente novos métodos e classes
4. **Wiki**: Mantenha informações atualizadas

### Style Guide de Documentação

- Use voz ativa
- Mantenha簡潔 e clara
- Forneça exemplos
- Mantenha atualizada

## 📞 Obtenção de Ajuda

- **Issues**: Abra para bugs ou funcionalidades
- **Discussões**: Use para perguntas
- **Wiki**: Consulte documentação

## 🙏 Agradecimentos

Obrigado por contribuir!
