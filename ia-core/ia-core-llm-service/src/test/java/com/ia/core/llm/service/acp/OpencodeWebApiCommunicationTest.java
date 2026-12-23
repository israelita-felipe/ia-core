package com.ia.core.llm.service.acp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de comunicação web com o OpenCode sem CLI: usa a HTTP API do
 * {@code opencode serve} (Basic auth, usuário {@code opencode}).
 * <p>
 * O OpenCode <b>não</b> expõe ACP via HTTP (o {@code opencode acp} é stdio); a
 * API HTTP é a superfície web oficial. O teste só roda quando as variáveis
 * {@code OPENCODE_PASSWORD} (obrigatória) e {@code OPENCODE_API_URL}
 * (opcional, padrão {@code http://127.0.0.1:4096}) estão definidas no ambiente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@EnabledIfEnvironmentVariable(named = "OPENCODE_PASSWORD", matches = ".+")
@DisplayName("OpenCode HTTP API via web")
class OpencodeWebApiCommunicationTest {

  @Test
  @Timeout(30)
  @DisplayName("GET /api/info responde autenticado")
  void apiInfoDeveResponderAutenticado() throws Exception {
    String baseUrl = System.getenv().getOrDefault("OPENCODE_API_URL", "http://127.0.0.1:4096");
    String credentials = "opencode:" + System.getenv("OPENCODE_PASSWORD");
    String authorization = "Basic " + Base64.getEncoder()
        .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

    HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/info"))
        .header("Authorization", authorization)
        .GET()
        .build();
    HttpResponse<String> response = HttpClient.newHttpClient()
        .send(request, HttpResponse.BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).isNotBlank();
  }
}
