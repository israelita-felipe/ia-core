package com.ia.core.security.view.authentication;

import com.ia.core.security.model.authentication.AuthenticationRequest;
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
 * Testes de {@link AuthenticationUseCaseFeignAdapter}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationUseCaseFeignAdapter")
class AuthenticationUseCaseFeignAdapterTest {

  @Mock
  private AuthenticationBaseClient client;

  @Test
  @DisplayName("delega todas as operações ao cliente de autenticação")
  void deveDelegarAoCliente() {
    AuthenticationUseCaseFeignAdapter adapter =
        new AuthenticationUseCaseFeignAdapter(client);
    AuthenticationRequest request = new AuthenticationRequest("u", "s");
    JwtAuthenticationResponseDTO response = JwtAuthenticationResponseDTO.builder()
        .token("t").build();
    when(client.authenticate(request)).thenReturn(response);
    when(client.createFirstUser(request)).thenReturn(response);
    when(client.refreshToken(request)).thenReturn(response);
    when(client.initializeSecurity()).thenReturn(true);

    assertThat(adapter.authenticate(request)).isSameAs(response);
    assertThat(adapter.createFirstUser(request)).isSameAs(response);
    assertThat(adapter.refreshToken(request)).isSameAs(response);
    assertThat(adapter.initializeSecurity()).isTrue();

    verify(client).authenticate(request);
    verify(client).createFirstUser(request);
    verify(client).refreshToken(request);
    verify(client).initializeSecurity();
  }
}
