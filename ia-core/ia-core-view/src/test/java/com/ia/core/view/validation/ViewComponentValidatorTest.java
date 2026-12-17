package com.ia.core.view.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes para ViewComponentValidator (T-063)")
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
