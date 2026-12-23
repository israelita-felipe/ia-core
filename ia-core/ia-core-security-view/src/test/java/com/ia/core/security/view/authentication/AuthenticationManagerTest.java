package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.service.model.authentication.AuthenticationUseCase;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos métodos padrão de {@link AuthenticationManager}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationManager")
class AuthenticationManagerTest {

  @Mock
  private AuthenticationUseCase useCase;

  @Mock
  private AuthenticationDetails details;

  private AuthenticationManager manager() {
    return () -> useCase;
  }

  @Test
  @DisplayName("delega as operações ao caso de uso de autenticação")
  void deveDelegarAoUseCase() {
    AuthenticationRequest request = new AuthenticationRequest("u", "s");
    JwtAuthenticationResponseDTO response = JwtAuthenticationResponseDTO.builder()
        .token("t").build();
    when(useCase.authenticate(request)).thenReturn(response);
    when(useCase.createFirstUser(request)).thenReturn(response);
    when(useCase.refreshToken(request)).thenReturn(response);
    when(useCase.initializeSecurity()).thenReturn(true);
    AuthenticationManager manager = manager();

    assertThat(manager.authenticate(request)).isSameAs(response);
    assertThat(manager.createFirstUser(request)).isSameAs(response);
    assertThat(manager.refreshAccessToken(request)).isSameAs(response);
    assertThat(manager.initializeSecurity()).isTrue();
    assertThat(manager.getAuthenticationUseCase()).isSameAs(useCase);
  }

  @Test
  @DisplayName("atualiza os detalhes após autenticar")
  void deveAtualizarDetalhes() {
    AuthenticationRequest request = new AuthenticationRequest("u", "s");
    JwtAuthenticationResponseDTO response = JwtAuthenticationResponseDTO.builder()
        .token("t").build();
    when(useCase.authenticate(request)).thenReturn(response);
    when(useCase.createFirstUser(request)).thenReturn(response);
    when(useCase.refreshToken(request)).thenReturn(response);
    AuthenticationManager manager = manager();

    manager.authenticate(request, details);
    manager.createFirstUser(request, details);
    manager.refreshAccessToken(request, details);

    verify(details, org.mockito.Mockito.times(3)).setAuthentication(response);
  }
}
