package com.ia.core.security.view.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.ia.core.security.view.authentication.AuthenticationDetails;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes unitários para {@link SecurityUtils}.
 * <p>
 * Valida o comportamento de logout limpo.
 *
 * @see SecurityUtils
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityUtils - Testes de Logout")
class SecurityUtilsTest {

    @Test
    @DisplayName("logout deve chamar clearAuthentication quando há autenticação corrente")
    void logoutDeveChamarClearAuthenticationQuandoHaAutenticacao() {
        // Arrange
        AuthenticationDetails details = mock(AuthenticationDetails.class);
        AuthenticationDetails.setCurrent(details);
        UI ui = mock(UI.class);
        com.vaadin.flow.component.page.Page page = mock(com.vaadin.flow.component.page.Page.class);
        when(ui.getPage()).thenReturn(page);

        // Act
        SecurityUtils.logout(ui);

        // Assert
        verify(details).clearAuthentication();
        // Limpar ThreadLocal
        AuthenticationDetails.setCurrent(null);
    }

    @Test
    @DisplayName("logout não deve lançar exceção quando não há autenticação corrente")
    void logoutNaoDeveLancarExcecaoQuandoNaoHaAutenticacao() {
        // Arrange
        AuthenticationDetails.setCurrent(null);
        UI ui = mock(UI.class);
        com.vaadin.flow.component.page.Page page = mock(com.vaadin.flow.component.page.Page.class);
        when(ui.getPage()).thenReturn(page);

        // Act & Assert - não deve lançar exceção
        assertThatNoException().isThrownBy(() -> SecurityUtils.logout(ui));
    }

    @Test
    @DisplayName("logout com UI null não deve lançar exceção")
    void logoutComUINullNaoDeveLancarExcecao() {
        // Arrange
        AuthenticationDetails.setCurrent(null);

        // Act & Assert - não deve lançar exceção
        assertThatNoException().isThrownBy(() -> SecurityUtils.logout(null));
    }
}
