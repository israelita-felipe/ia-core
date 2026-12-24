package com.ia.core.view.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Casos positivos e negativos de cada regra de
 * {@link ViewResponsivenessValidator} (B-01, B-03 e B-04 de
 * {@code docs/design-system/responsividade.md}):
 * <ul>
 *   <li>B-04 - tamanho fixo em px sem {@code min()}/{@code max()}/
 *       {@code clamp()} ou unidade relativa, inclusive token
 *       {@code --ia-size-*} base;</li>
 *   <li>B-03 - {@code ResponsiveSteps} progressivos (base em 0px, mais de
 *       uma etapa, colunas não decrescentes, máximo 1/2/4/6/6) e
 *       {@code FormLayout} concreto sem passos;</li>
 *   <li>B-01 - breakpoints canônicos 640/768/1024/1440px.</li>
 * </ul>
 *
 * <p>Os casos históricos que contradiziam as regras foram corrigidos, não
 * removidos: um {@code FormView} que herda os passos deixou de ser falso
 * positivo (DIV-RSP-14) e o breakpoint 560px do fixture passou a ser caso
 * negativo de B-01.</p>
 *
 * @author Israel Araújo
 */
@DisplayName("Testes para ViewResponsivenessValidator")
class ViewResponsivenessValidatorTest {

  @TempDir
  Path tempDir;

  private ViewResponsivenessValidator validate(String fileName, String content)
      throws Exception {
    Path viewFile = tempDir.resolve(fileName);
    Files.writeString(viewFile, content);
    return new ViewResponsivenessValidator(tempDir).validate();
  }

  private static boolean hasRule(ViewResponsivenessValidator validator, String rule) {
    return validator.getIssues().stream()
        .anyMatch(issue -> issue.description.contains(rule));
  }

  @Nested
  @DisplayName("B-04 - tamanho fixo sem limite de viewport")
  class FixedSizes {

    @Test
    @DisplayName("largura fixa em px é detectada")
    void larguraFixaEmPx() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setWidth(\"980px\");\n"
              + "  }\n"
              + "}\n");

      assertTrue(hasRule(validator, "B-04"));
      assertTrue(validator.getIssues().stream()
          .anyMatch(issue -> issue.description.contains("980px")));
    }

    @Test
    @DisplayName("altura fixa em px é detectada")
    void alturaFixaEmPx() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setHeight(\"500px\");\n"
              + "  }\n"
              + "}\n");

      assertTrue(hasRule(validator, "B-04"));
    }

    @Test
    @DisplayName("largura fluida com min() não é detectada")
    void larguraFluidaComMin() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setWidth(\"min(980px, 95vw)\");\n"
              + "    setHeight(\"clamp(200px, 50vh, 600px)\");\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("unidade relativa não é detectada")
    void unidadeRelativa() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setWidth(\"100%\");\n"
              + "    setWidth(\"12em\");\n"
              + "    setMaxWidth(\"40rem\");\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("token base em px sem limite é detectado")
    void tokenBaseSemLimite() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setWidth(\"var(--ia-size-editor-width)\");\n"
              + "  }\n"
              + "}\n");

      assertTrue(hasRule(validator, "B-04"));
    }

    @Test
    @DisplayName("token fluido com min() não é detectado")
    void tokenFluido() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setWidth(\"var(--ia-size-dialog-width-l)\");\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("Size.builder() em pixels é detectado")
    void sizeBuilderEmPixels() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    Size size = Size.builder().size(800).unit(Unit.PIXELS).build();\n"
              + "  }\n"
              + "}\n");

      assertTrue(hasRule(validator, "B-04"));
    }

    @Test
    @DisplayName("setSize de ícone em px não é alvo da regra de largura")
    void setSizeDeIcone() throws Exception {
      ViewResponsivenessValidator validator = validate("IconeView.java",
          "package com.ia.core.view;\n"
              + "public class IconeView {\n"
              + "  void init() {\n"
              + "    setSize(\"16px\");\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }
  }

  @Nested
  @DisplayName("B-03 - ResponsiveSteps progressivos")
  class ProgressiveSteps {

    @Test
    @DisplayName("salto de 1 para 6 colunas em 640px é detectado")
    void saltoDeColunas() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    getFormLayout().setResponsiveSteps(\n"
              + "        new ResponsiveStep(\"0\", 1),\n"
              + "        new ResponsiveStep(\"640px\", 6));\n"
              + "  }\n"
              + "}\n");

      assertTrue(hasRule(validator, "B-03"));
    }

    @Test
    @DisplayName("escala progressiva 1/2/4/6/6 não é detectada")
    void escalaProgressiva() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    getFormLayout().setResponsiveSteps(\n"
              + "        new ResponsiveStep(\"0\", 1),\n"
              + "        new ResponsiveStep(\"640px\", 2),\n"
              + "        new ResponsiveStep(\"768px\", 4),\n"
              + "        new ResponsiveStep(\"1024px\", 6),\n"
              + "        new ResponsiveStep(\"1440px\", 6));\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("etapa única é detectada")
    void etapaUnica() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    getFormLayout().setResponsiveSteps(\n"
              + "        new ResponsiveStep(\"0\", 1));\n"
              + "  }\n"
              + "}\n");

      assertTrue(hasRule(validator, "B-03"));
    }

    @Test
    @DisplayName("ausência de passo base em 0px é detectada")
    void semPassoBase() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    getFormLayout().setResponsiveSteps(\n"
              + "        new ResponsiveStep(\"640px\", 2),\n"
              + "        new ResponsiveStep(\"1024px\", 6));\n"
              + "  }\n"
              + "}\n");

      assertTrue(validator.getIssues().stream()
          .anyMatch(issue -> issue.description.contains("passo base")));
    }

    @Test
    @DisplayName("colunas decrescentes são detectadas")
    void colunasDecrescentes() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    getFormLayout().setResponsiveSteps(\n"
              + "        new ResponsiveStep(\"0\", 4),\n"
              + "        new ResponsiveStep(\"640px\", 2));\n"
              + "  }\n"
              + "}\n");

      assertTrue(validator.getIssues().stream()
          .anyMatch(issue -> issue.description.contains("decrescentes")));
    }

    @Test
    @DisplayName("FormLayout sem passos em classe concreta é detectado")
    void formLayoutSemPassos() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    FormLayout layout = new FormLayout();\n"
              + "    layout.setWidthFull();\n"
              + "  }\n"
              + "}\n");

      assertTrue(validator.getIssues().stream()
          .anyMatch(issue -> issue.description.contains("FormLayout sem responsive steps")));
    }

    @Test
    @DisplayName("FormView concreta que herda os passos não é detectada")
    void formViewHerdaPassos() throws Exception {
      ViewResponsivenessValidator validator = validate("AnexoFormView.java",
          "package com.ia.core.view;\n"
              + "public class AnexoFormView extends FormView<Anexo> {\n"
              + "  public void init() {\n"
              + "    add(createTextField(\"Nome\", null));\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("Comentário com setResponsiveSteps não deve satisfazer a regra")
    void comentarioComResponsiveStepsNaoDeveSatisfazer() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    FormLayout layout = new FormLayout();\n"
              + "    // layout.setResponsiveSteps(new ResponsiveStep(\"0\", 1));\n"
              + "  }\n"
              + "}\n");

      assertTrue(validator.getIssues().stream()
          .anyMatch(issue -> issue.description.contains("FormLayout sem responsive steps")));
    }
  }

  @Nested
  @DisplayName("B-01 - breakpoints canônicos")
  class CanonicalBreakpoints {

    @Test
    @DisplayName("breakpoint 560px é detectado")
    void breakpointNaoCanonico() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    getFormLayout().setResponsiveSteps(\n"
              + "        new ResponsiveStep(\"0\", 1),\n"
              + "        new ResponsiveStep(\"560px\", 2));\n"
              + "  }\n"
              + "}\n");

      assertTrue(hasRule(validator, "B-01"));
      assertTrue(validator.getIssues().stream()
          .anyMatch(issue -> issue.description.contains("560px")));
    }

    @Test
    @DisplayName("breakpoints canônicos do Lumo não são detectados")
    void breakpointsCanonicos() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioFormView extends FormView<Usuario> {\n"
              + "  public void init() {\n"
              + "    getFormLayout().setResponsiveSteps(\n"
              + "        new ResponsiveStep(\"0\", 1),\n"
              + "        new ResponsiveStep(\"640px\", 2),\n"
              + "        new ResponsiveStep(\"768px\", 4),\n"
              + "        new ResponsiveStep(\"1024px\", 6),\n"
              + "        new ResponsiveStep(\"1440px\", 6));\n"
              + "  }\n"
              + "}\n");

      assertFalse(hasRule(validator, "B-01"));
    }
  }

  @Nested
  @DisplayName("Regras estruturais preservadas")
  class StructuralRules {

    @Test
    @DisplayName("Deve detectar PageView sem layout responsivo")
    void deveDetectarPageViewSemLayoutResponsivo() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioPageView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioPageView {\n"
              + "}\n");

      assertTrue(validator.hasIssues());
    }

    @Test
    @DisplayName("Não deve detectar problema para PageView com layout responsivo")
    void naoDeveDetectarParaPageViewComLayoutResponsivo() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioPageView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioPageView extends VerticalLayout {\n"
              + "  void init() {\n"
              + "    setSizeFull();\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("Interface não deve ser validada")
    void interfaceNaoDeveSerValidada() throws Exception {
      ViewResponsivenessValidator validator = validate("IUsuarioFormView.java",
          "package com.ia.core.view;\n"
              + "public interface IUsuarioFormView<T> {\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("Classe abstrata não é validada como view concreta")
    void classeAbstrataNaoDeveSerValidada() throws Exception {
      ViewResponsivenessValidator validator = validate("BaseFormView.java",
          "package com.ia.core.view;\n"
              + "public abstract class BaseFormView<T> extends FormView<T> {\n"
              + "  protected FormLayout create() {\n"
              + "    return new FormLayout();\n"
              + "  }\n"
              + "}\n");

      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("Deve reportar arquivo e linha do problema")
    void deveReportarArquivoELinha() throws Exception {
      ViewResponsivenessValidator validator = validate("UsuarioView.java",
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setWidth(\"980px\");\n"
              + "  }\n"
              + "}\n");

      ViewResponsivenessValidator.ResponsivenessIssue issue = validator.getIssues().get(0);
      assertTrue(issue.file.endsWith("UsuarioView.java"));
      assertEquals(4, issue.line);
    }

    @Test
    @DisplayName("Validar duas vezes não deve duplicar problemas")
    void validarDuasVezesNaoDeveDuplicar() throws Exception {
      Path viewFile = tempDir.resolve("UsuarioView.java");
      Files.writeString(viewFile,
          "package com.ia.core.view;\n"
              + "public class UsuarioView {\n"
              + "  void init() {\n"
              + "    setWidth(\"980px\");\n"
              + "  }\n"
              + "}\n");

      ViewResponsivenessValidator validator = new ViewResponsivenessValidator(tempDir);
      validator.validate();
      int primeiraExecucao = validator.issueCount();
      validator.validate();

      assertTrue(primeiraExecucao > 0);
      assertEquals(primeiraExecucao, validator.issueCount());
    }

    @Test
    @DisplayName("Diretório vazio não deve causar exceção")
    void diretorioVazioNaoDeveCausarExcecao() {
      ViewResponsivenessValidator validator = new ViewResponsivenessValidator(tempDir);
      assertDoesNotThrow(validator::validate);
      assertFalse(validator.hasIssues());
    }

    @Test
    @DisplayName("Colunas efetivas avaliam a etapa aplicável em cada viewport")
    void colunasEfetivasPorViewport() {
      List<ViewResponsivenessValidator.Step> steps = List.of(
          new ViewResponsivenessValidator.Step(1, "0", 1),
          new ViewResponsivenessValidator.Step(2, "640px", 2),
          new ViewResponsivenessValidator.Step(3, "768px", 4),
          new ViewResponsivenessValidator.Step(4, "1024px", 6));

      assertEquals(1, ViewResponsivenessValidator.effectiveColumns(steps, 320));
      assertEquals(2, ViewResponsivenessValidator.effectiveColumns(steps, 640));
      assertEquals(4, ViewResponsivenessValidator.effectiveColumns(steps, 768));
      assertEquals(6, ViewResponsivenessValidator.effectiveColumns(steps, 1024));
      assertEquals(6, ViewResponsivenessValidator.effectiveColumns(steps, 1440));
    }
  }
}
