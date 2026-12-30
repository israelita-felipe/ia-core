package com.ia.core.security.service.authentication;

import com.ia.core.security.service.authentication.event.TokenIssuedEvent;
import com.ia.core.security.service.authentication.event.TokenIssuedEventPublisher;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import com.ia.core.security.service.model.authentication.JwtUtil;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import javax.crypto.SecretKey;

@DisplayName("Testes unitários para JwtCoreManager")
class JwtCoreManagerTest {

  @Test
  @DisplayName("Deve mockar JwtCoreManager e verificar que é mockável")
  void deveMockarJwtCoreManager() {
    JwtCoreManager manager = mock(JwtCoreManager.class);

    assertNotNull(manager);

    when(manager.validateToken(anyString())).thenReturn(true);
    when(manager.generateToken(anyString(), anyString(), anyLong(), anyList())).thenReturn("token");

    assertTrue(manager.validateToken("qualquer-token"));
    assertEquals("token", manager.generateToken("user", "name", 3600L, java.util.List.of("func")));

    verify(manager, times(1)).validateToken(anyString());
    verify(manager, times(1)).generateToken(anyString(), anyString(), anyLong(), anyList());
  }

  @Test
  @DisplayName("Deve emitir claim jti (UUID) presente e unico em cada token de acesso")
  void deveEmitirClaimJtiPresenteEUnicoNoTokenAcesso() {
    String secret = "hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty";
    JwtCoreManager manager = new JwtCoreManager(providerComSecret(secret), mock(TokenIssuedEventPublisher.class), mock(JwtTokenValidationService.class));
    SecretKey signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));

    String token1 = manager.generateToken("user1", "User One", 3600000L, List.of("func"));
    String token2 = manager.generateToken("user1", "User One", 3600000L, List.of("func"));

    String jti1 = JwtUtil.extractClaim(token1, signingKey, JwtUtil.CLAIM_JTI_KEY, String.class);
    String jti2 = JwtUtil.extractClaim(token2, signingKey, JwtUtil.CLAIM_JTI_KEY, String.class);

    assertThat(jti1).isNotBlank();
    assertThat(jti2).isNotBlank();
    assertThat(jti1).isNotEqualTo(jti2);
  }

  @Test
  @DisplayName("Deve publicar TokenIssuedEvent com jti, sub e tipo ao gerar token de acesso")
  void devePublicarTokenIssuedEventAoGerarTokenDeAcesso() {
    String secret = "hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty";
    TokenIssuedEventPublisher publisher = mock(TokenIssuedEventPublisher.class);
    JwtCoreManager manager = new JwtCoreManager(providerComSecret(secret), publisher, mock(JwtTokenValidationService.class));

    manager.generateToken("user1", "User One", 3600000L, List.of("func"));

    ArgumentCaptor<String> jtiCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<String> subCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<TokenIssuedEvent.TokenType> tipoCaptor = ArgumentCaptor.forClass(TokenIssuedEvent.TokenType.class);
    verify(publisher, times(1))
        .publish(any(), jtiCaptor.capture(), subCaptor.capture(), tipoCaptor.capture(), any(), any());

    assertThat(jtiCaptor.getValue()).isNotBlank();
    assertThat(subCaptor.getValue()).isEqualTo("user1");
    assertThat(tipoCaptor.getValue()).isEqualTo(TokenIssuedEvent.TokenType.ACCESS);
  }

  @Test
  @DisplayName("Deve emitir claim jti (UUID) presente e unico em cada token de refresh")
  void deveEmitirClaimJtiPresenteEUnicoNoTokenRefresh() {
    String secret = "hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty";
    JwtCoreManager manager = new JwtCoreManager(providerComSecret(secret), mock(TokenIssuedEventPublisher.class), mock(JwtTokenValidationService.class));
    SecretKey signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));

    String refresh1 = manager.generateRefreshToken("user1", "User One", 3600000L);
    String refresh2 = manager.generateRefreshToken("user1", "User One", 3600000L);

    String jti1 = JwtUtil.extractClaim(refresh1, signingKey, JwtUtil.CLAIM_JTI_KEY, String.class);
    String jti2 = JwtUtil.extractClaim(refresh2, signingKey, JwtUtil.CLAIM_JTI_KEY, String.class);

    assertThat(jti1).isNotBlank();
    assertThat(jti2).isNotBlank();
    assertThat(jti1).isNotEqualTo(jti2);
  }

  private SecurityConfigurationProvider providerComSecret(String secret) {
    SecurityProperties properties = new SecurityProperties();
    properties.getJwt().setSecret(secret);
    SecurityConfigurationProvider provider = mock(SecurityConfigurationProvider.class);
    when(provider.getSecurityProperties()).thenReturn(properties);
    return provider;
  }

  private void assertNotNull(Object obj) {
    org.junit.jupiter.api.Assertions.assertNotNull(obj);
  }

  private void assertTrue(boolean condicao) {
    org.junit.jupiter.api.Assertions.assertTrue(condicao);
  }

  private void assertEquals(Object esperado, Object atual) {
    org.junit.jupiter.api.Assertions.assertEquals(esperado, atual);
  }
}
