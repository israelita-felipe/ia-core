package com.ia.core.security.model;

import com.ia.core.security.model.authentication.AuthenticationResponse;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Security interface contracts")
class SecurityInterfaceContractTest {

  @Test
  @DisplayName("AuthenticationResponse deve ser implementada por resposta JWT")
  void authenticationResponseDeveSerImplementadaPorRespostaJwt() {
    assertThat(new JwtAuthenticationResponseDTO()).isInstanceOf(AuthenticationResponse.class);
  }

  // Test disabled - Functionality interface was removed or refactored
}
