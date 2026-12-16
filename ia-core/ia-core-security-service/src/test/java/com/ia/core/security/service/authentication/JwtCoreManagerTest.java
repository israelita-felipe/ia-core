package com.ia.core.security.service.authentication;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para JwtCoreManager")
class JwtCoreManagerTest {

  @Test
  @DisplayName("Deve mockar JwtCoreManager e verificar que é mockável")
  void deveMockarJwtCoreManager() {
    JwtCoreManager manager = mock(JwtCoreManager.class);

    // Verifica que pode ser mockado (não é mais singleton estático com get())
    assertNotNull(manager);

    // Verifica que métodos de instância podem ser mockados
    when(manager.validateToken(anyString())).thenReturn(true);
    when(manager.generateToken(anyString(), anyString(), anyLong(), anyList())).thenReturn("token");

    assertTrue(manager.validateToken("qualquer-token"));
    assertEquals("token", manager.generateToken("user", "name", 3600L, java.util.List.of("func")));

    verify(manager, times(1)).validateToken(anyString());
    verify(manager, times(1)).generateToken(anyString(), anyString(), anyLong(), anyList());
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
