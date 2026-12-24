package com.ia.core.view.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes para ViewComponentValidator")
class ViewComponentValidatorTest {

  @TempDir
  Path tempDir;

  @Test
  @DisplayName("Deve detectar PageView que não estende PageView<T>")
  void deveDetectarPageViewSemClasseBase() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.hasIssues());
    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("PageView não estende")));
  }

  @Test
  @DisplayName("Não deve reportar problema para PageView correto")
  void naoDeveReportarParaPageViewCorreto() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "@Route(\"usuarios\")\n"
        + "public class UsuarioPageView extends PageView<Usuario> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasIssues());
  }

  @Test
  @DisplayName("Deve detectar FormView que não estende FormView<T>")
  void deveDetectarFormViewSemClasseBase() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioFormView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioFormView {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.hasIssues());
    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("FormView não estende")));
  }

  @Test
  @DisplayName("Deve detectar FormView sem binding CAMPOS")
  void deveDetectarFormViewSemCampos() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioFormView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioFormView extends FormView<Usuario> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("CAMPOS")));
  }

  @Test
  @DisplayName("Deve detectar PageView sem @Route")
  void deveDetectarPageViewSemRoute() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView extends PageView<Usuario> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("@Route")));
  }

  @Test
  @DisplayName("Deve detectar ListView que não estende ListView<T>")
  void deveDetectarListViewSemClasseBase() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioListView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioListView {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("ListView não estende")));
  }

  @Test
  @DisplayName("Não deve reportar problema para ListView correta")
  void naoDeveReportarParaListViewCorreta() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioListView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioListView extends ListView<Usuario> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasIssues());
  }

  @Test
  @DisplayName("Não deve reportar FormView com binding via DTO.CAMPOS")
  void naoDeveReportarFormViewComCampos() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioFormView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioFormView extends FormView<Usuario> {\n"
        + "  void bind() {\n"
        + "    bind(UsuarioDTO.CAMPOS.NOME, nomeField);\n"
        + "  }\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasIssues());
  }

  @Test
  @DisplayName("Comentário com extends PageView não deve satisfazer a regra")
  void comentarioNaoDeveSatisfazerExtends() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "// public class UsuarioPageView extends PageView<Usuario> {}\n"
        + "public class UsuarioPageView {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("PageView não estende")));
  }

  @Test
  @DisplayName("Constante de string com extends PageView não deve satisfazer a regra")
  void constanteNaoDeveSatisfazerExtends() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "  private static final String BASE = \"extends PageView<Usuario>\";\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("PageView não estende")));
  }

  @Test
  @DisplayName("@Route em comentário não deve satisfazer a regra")
  void routeEmComentarioNaoDeveSatisfazer() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "// @Route(\"usuarios\")\n"
        + "public class UsuarioPageView extends PageView<Usuario> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertTrue(validator.getIssues().stream()
        .anyMatch(i -> i.description.contains("@Route")));
  }

  @Test
  @DisplayName("Interface não deve ser validada como view")
  void interfaceNaoDeveSerValidada() throws Exception {
    Path viewFile = tempDir.resolve("IUsuarioListView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public interface IUsuarioListView<T> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasIssues());
  }

  @Test
  @DisplayName("Classe base homônima não deve ser validada")
  void classeBaseHomonimaNaoDeveSerValidada() throws Exception {
    Path viewFile = tempDir.resolve("PageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public abstract class PageView<T> extends VerticalLayout {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasIssues());
  }

  @Test
  @DisplayName("Subclasse indireta da classe base não deve ser reportada")
  void subclasseIndiretaNaoDeveSerReportada() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioFormView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public abstract class UsuarioFormView extends OutroFormView<Usuario> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    assertFalse(validator.hasIssues());
  }

  @Test
  @DisplayName("Deve reportar arquivo e linha do problema")
  void deveReportarArquivoELinha() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    ViewComponentValidator.ComponentIssue issue = validator.getIssues().get(0);
    assertTrue(issue.file.endsWith("UsuarioPageView.java"));
    assertEquals(2, issue.line);
  }

  @Test
  @DisplayName("Validar duas vezes não deve duplicar problemas")
  void validarDuasVezesNaoDeveDuplicar() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "public class UsuarioPageView {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();
    int primeiraExecucao = validator.issueCount();
    validator.validate();

    assertEquals(primeiraExecucao, validator.issueCount());
  }

  @Test
  @DisplayName("Diretório vazio não deve causar exceção")
  void diretorioVazioNaoDeveCausarExcecao() throws Exception {
    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    assertDoesNotThrow(validator::validate);
    assertFalse(validator.hasIssues());
  }

  @Test
  @DisplayName("Deve retornar lista vazia quando não há problemas")
  void deveRetornarListaVaziaSemProblemas() throws Exception {
    Path viewFile = tempDir.resolve("UsuarioPageView.java");
    Files.writeString(viewFile,
        "package com.ia.core.view;\n"
        + "@Route(\"usuarios\")\n"
        + "public class UsuarioPageView extends PageView<Usuario> {\n"
        + "}\n");

    ViewComponentValidator validator = new ViewComponentValidator(tempDir);
    validator.validate();

    List<ViewComponentValidator.ComponentIssue> issues = validator.getIssues();
    assertNotNull(issues);
    assertTrue(issues.isEmpty());
  }
}
