package com.ia.core.view.components.layout;

import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.layout.menu.AbstractMenuLayoutViewModel;
import com.ia.core.view.components.properties.HasMessageNotification;
import com.ia.core.view.components.properties.HasTranslator;
import com.ia.core.view.properties.HasErrorHandle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para MainLayoutView (injeção de dependência)")
class MainLayoutViewTest {

  private static class TestMainLayoutView extends MainLayoutView {
    public TestMainLayoutView(MainLayoutViewModel viewModel, ViewFactory viewFactory) {
      super(viewModel, viewFactory);
    }
  }

  @Test
  @DisplayName("Deve verificar injeção de ViewFactory via construtor")
  void deveInjetarViewFactory() {
    ViewFactory factory = mock(ViewFactory.class);
    MainLayoutViewModel viewModel = mock(MainLayoutViewModel.class);

    MainLayoutView layout = new TestMainLayoutView(viewModel, factory);

    assertNotNull(layout);
    assertNotNull(layout.getViewModel());

    verify(viewModel, atLeastOnce()).getMenuViewModel();
  }

  @Test
  @DisplayName("Deve delegar confirm() para factory injetada (não estático)")
  void deveDelegarConfirmParaFactoryInjetada() {
    ViewFactory factory = mock(ViewFactory.class);
    ConfirmDialogViewFactory confirmFactory = mock(ConfirmDialogViewFactory.class);
    MainLayoutViewModel viewModel = mock(MainLayoutViewModel.class);

    when(factory.confirm()).thenReturn(confirmFactory);

    MainLayoutView layout = new TestMainLayoutView(viewModel, factory);
    Runnable action = () -> { };

    layout.confirm(action, "Título", "Mensagem");

    verify(confirmFactory, times(1)).show(action, "Título", "Mensagem");
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
