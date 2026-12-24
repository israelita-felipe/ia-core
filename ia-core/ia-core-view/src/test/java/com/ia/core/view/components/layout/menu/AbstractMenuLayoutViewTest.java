package com.ia.core.view.components.layout.menu;

import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.layout.menu.AbstractMenuLayoutViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes unitários para AbstractMenuLayoutView (injeção de dependência)")
class AbstractMenuLayoutViewTest {

  @Test
  @DisplayName("Deve verificar injeção de ViewFactory via construtor")
  void deveInjetarViewFactory() {
    ViewFactory factory = mock(ViewFactory.class);
    AbstractMenuLayoutViewModel viewModel = mock(AbstractMenuLayoutViewModel.class);

    AbstractMenuLayoutView menu = new AbstractMenuLayoutView(viewModel, factory);

    assertNotNull(menu);
  }

  @Test
  @DisplayName("Deve aplicar DesignSystemApplier (ds-page e md3-theme)")
  void deveAplicarDesignSystemApplier() {
    ViewFactory factory = mock(ViewFactory.class);
    AbstractMenuLayoutViewModel viewModel = mock(AbstractMenuLayoutViewModel.class);

    AbstractMenuLayoutView menu = new AbstractMenuLayoutView(viewModel, factory);

    assertTrue(menu.getElement().getClassList().contains("ds-page"),
        "AbstractMenuLayoutView deve ter classe ds-page");
    assertTrue(menu.getElement().getClassList().contains("md3-theme"),
        "AbstractMenuLayoutView deve ter classe md3-theme");
  }

  @Test
  @DisplayName("Deve delegar confirm() para factory injetada (não estático)")
  void deveDelegarConfirmParaFactoryInjetada() {
    ViewFactory factory = mock(ViewFactory.class);
    ConfirmDialogViewFactory confirmFactory = mock(ConfirmDialogViewFactory.class);
    AbstractMenuLayoutViewModel viewModel = mock(AbstractMenuLayoutViewModel.class);

    when(factory.confirm()).thenReturn(confirmFactory);

    AbstractMenuLayoutView menu = new AbstractMenuLayoutView(viewModel, factory);
    Runnable action = () -> { };

    menu.confirm(action, "Título", "Mensagem");

    verify(confirmFactory, times(1)).show(action, "Título", "Mensagem");
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }
}
