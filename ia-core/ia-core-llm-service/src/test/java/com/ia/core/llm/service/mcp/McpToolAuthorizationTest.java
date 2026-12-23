package com.ia.core.llm.service.mcp;

import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.config.LlmModuleProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;

/**
 * Testes da camada de segurança das tools MCP.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Autorização de tools MCP")
class McpToolAuthorizationTest {

  @Mock
  private LlmConfigurationProvider configurationProvider;

  @Mock
  private LlmModuleProperties properties;

  private LlmModuleProperties.Mcp mcp;
  private McpToolAuthorization authorization;

  @BeforeEach
  void setUp() {
    mcp = new LlmModuleProperties.Mcp();
    lenient().when(configurationProvider.getLlmModuleProperties()).thenReturn(properties);
    lenient().when(properties.getMcp()).thenReturn(mcp);
    authorization = new McpToolAuthorization(configurationProvider);
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  private void autenticar(String usuario) {
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(usuario, "n", List.of()));
  }

  @Test
  @DisplayName("sem autenticação nega a execução")
  void semAutenticacao_deveNegar() {
    assertThatThrownBy(() -> authorization.check("enviar"))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("não autenticado");
  }

  @Test
  @DisplayName("cliente autenticado executa tool sem lista restritiva")
  void autenticado_devePermitir() {
    autenticar("agente-1");

    assertThatCode(() -> authorization.check("enviar")).doesNotThrowAnyException();
  }

  @Test
  @DisplayName("tool fora da lista permitida é negada")
  void toolForaDaLista_deveNegar() {
    mcp.setAllowedTools(List.of("consentimento"));
    autenticar("agente-1");

    assertThatThrownBy(() -> authorization.check("enviar"))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("não autorizada");
    assertThatCode(() -> authorization.check("consentimento")).doesNotThrowAnyException();
  }

  @Test
  @DisplayName("limite de chamadas por minuto é aplicado")
  void limiteDeChamadas_deveNegar() {
    mcp.setRateLimitPerMinute(2);
    autenticar("agente-1");

    authorization.check("a");
    authorization.check("b");
    assertThatThrownBy(() -> authorization.check("c"))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("Limite");
  }
}
