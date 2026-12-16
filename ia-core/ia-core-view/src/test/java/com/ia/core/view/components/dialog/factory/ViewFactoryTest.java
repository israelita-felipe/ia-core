package com.ia.core.view.components.dialog.factory;

import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Testes para ViewFactory - BUG-004 null safety")
class ViewFactoryTest {

  private final InformationDialogViewFactory information = mock(InformationDialogViewFactory.class);
  private final FrameDialogViewFactory frame = mock(FrameDialogViewFactory.class);
  private final ExceptionDialogViewFactory exception = mock(ExceptionDialogViewFactory.class);
  private final ConfirmDialogViewFactory confirm = mock(ConfirmDialogViewFactory.class);
  private final HelpDialogViewFactory help = mock(HelpDialogViewFactory.class);
  private final ReportUtils report = mock(ReportUtils.class);

  @Test
  @DisplayName("help() nao deve ser nulo quando helpDialogViewFactory e informado")
  void helpNaoDeveSerNulo_quandoHelpFactoryInformado() {
    ViewFactory vf = new ViewFactory(information, frame, exception, confirm, help, report);
    assertNotNull(vf.help());
  }

  @Test
  @DisplayName("help() deve retornar fallback nao nulo quando helpDialogViewFactory e nulo")
  void helpDeveRetornarFallbackNaoNulo_quandoHelpFactoryNulo() {
    ViewFactory vf = new ViewFactory(information, frame, exception, confirm, null, report);
    assertNotNull(vf.help());
  }

  @Test
  @DisplayName("fallback help.show() nao deve lancar excecao")
  void fallbackHelpShowNaoDeveLancarExcecao() {
    ViewFactory vf = new ViewFactory(information, frame, exception, confirm, null, report);
    assertDoesNotThrow(() -> vf.help().show("titulo", "<p>conteudo</p>"));
  }

  @Test
  @DisplayName("construtor deve lancar NullPointerException quando dependencia obrigatoria e nula")
  void construtorDeveFalhar_quandoDependenciaObrigatoriaNula() {
    assertThrows(NullPointerException.class,
        () -> new ViewFactory(null, frame, exception, confirm, help, report));
  }
}
