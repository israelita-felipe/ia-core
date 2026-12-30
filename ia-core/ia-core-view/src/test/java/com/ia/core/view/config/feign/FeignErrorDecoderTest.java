package com.ia.core.view.config.feign;

import com.ia.core.security.service.model.jwt.JwtTokenErrorHeaders;
import com.ia.core.service.exception.ServiceException;
import feign.Request;
import feign.Response;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do decodificador de erros Feign.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("FeignErrorDecoder")
class FeignErrorDecoderTest {

    private final FeignErrorDecoder decoder = new FeignErrorDecoder();

    private static final String HEADER_INVALID_TOKEN = JwtTokenErrorHeaders.HEADER_INVALID_TOKEN;
    private static final String HEADER_EXPIRED_TOKEN = JwtTokenErrorHeaders.HEADER_EXPIRED_TOKEN;

    private Response response(int status, Map<String, Collection<String>> headers, String body) {
        Request request = Request.create(Request.HttpMethod.GET, "/teste",
            Map.of(), null, StandardCharsets.UTF_8, null);
        Response.Builder builder = Response.builder()
            .status(status)
            .reason("erro")
            .headers(headers)
            .request(request);
        if (body != null) {
            builder.body(body, StandardCharsets.UTF_8);
        }
        return builder.build();
    }

    @Test
    @DisplayName("Prioriza x-service-error-invalid-token sobre x-error e x-service-error em 401")
    void priorizaHeaderTokenInvalidoSobreOutrosHeaders() {
        Map<String, Collection<String>> headers = new LinkedHashMap<>();
        headers.put("x-service-error-invalid-token", List.of("Token revogado"));
        headers.put("x-error", List.of("INTERNAL_ERROR"));
        headers.put("x-service-error", List.of("TOKEN_EXPIRED"));
        Response response = response(401, headers, "{\"detail\":\"token\"");

        Exception error = decoder.decode("AuthClient#refresh", response);

        assertThat(error).isInstanceOf(ExpiredJwtException.class);
        assertThat(error.getMessage())
            .contains("Token revogado")
            .contains("invalid token")
            .contains("{\"detail\":\"token\"");
    }

    @Test
    @DisplayName("Prioriza x-service-error-expired-token sobre x-service-error-invalid-token")
    void priorizaHeaderExpiradoSobreInvalido() {
        Map<String, Collection<String>> headers = new LinkedHashMap<>();
        headers.put(HEADER_EXPIRED_TOKEN, List.of(JwtTokenErrorHeaders.CODE_EXPIRED_TOKEN));
        headers.put(HEADER_INVALID_TOKEN, List.of(JwtTokenErrorHeaders.CODE_INVALID_TOKEN));
        headers.put("x-error", List.of("INTERNAL_ERROR"));
        Response response = response(401, headers, "body");

        Exception error = decoder.decode("AuthClient#refresh", response);

        assertThat(error).isInstanceOf(ExpiredJwtException.class);
        assertThat(error.getMessage()).contains(JwtTokenErrorHeaders.CODE_EXPIRED_TOKEN);
        assertThat(error.getMessage()).doesNotContain("invalid token");
    }

    @Test
    @DisplayName("Header de token inválido gera mensagem com 'invalid token' e o código")
    void headerInvalidoGeraMensagemComCodigo() {
        Map<String, Collection<String>> headers = new LinkedHashMap<>();
        headers.put(HEADER_INVALID_TOKEN, List.of(JwtTokenErrorHeaders.CODE_INVALID_TOKEN));
        Response response = response(401, headers, null);

        Exception error = decoder.decode("AuthClient#refresh", response);

        assertThat(error).isInstanceOf(ExpiredJwtException.class);
        assertThat(error.getMessage()).isEqualTo("invalid token: INVALID_TOKEN");
    }

    @Test
    @DisplayName("Preserva o body lido na mensagem sem consumir o stream previamente")
    void preservaBodyNaMensagem() {
        Map<String, Collection<String>> headers = new LinkedHashMap<>();
        headers.put("x-service-error-invalid-token", List.of("Token expirado"));
        Response response = response(401, headers, "corpo-original");

        Exception error = decoder.decode("AuthClient#refresh", response);

        assertThat(error).isInstanceOf(ExpiredJwtException.class);
        assertThat(error.getMessage()).contains("corpo-original");
    }

    @Test
    @DisplayName("Headers x-service-error e x-error sem token inválido geram ServiceException")
    void headersServiceErrorGeramServiceException() {
        Map<String, Collection<String>> headers = new LinkedHashMap<>();
        headers.put("x-service-error", List.of("ERRO_NEGOCIO"));
        headers.put("x-error", List.of("DETALHE"));
        headers.put("x-correlation-id", List.of("corr-1"));
        Response response = response(400, headers, "body");

        Exception error = decoder.decode("AuthClient#login", response);

        assertThat(error).isInstanceOf(ServiceException.class);
        assertThat(error.getMessage()).contains("ERRO_NEGOCIO");
    }

    @Test
    @DisplayName("Sem headers de erro usa body como mensagem")
    void semHeadersUsaBodyComoMensagem() {
        Response response = response(500, Map.of(), "falha-no-servidor");

        Exception error = decoder.decode("AuthClient#login", response);

        assertThat(error).isInstanceOf(ServiceException.class);
        assertThat(error.getMessage()).contains("falha-no-servidor");
    }

    @Test
    @DisplayName("Sem headers de erro e sem body usa mensagem padrão")
    void semHeadersESemBodyUsaMensagemPadrao() {
        Response response = response(500, Map.of(), null);

        Exception error = decoder.decode("AuthClient#login", response);

        assertThat(error).isInstanceOf(ServiceException.class);
        assertThat(error.getMessage()).contains("Erro não identificado");
    }
}
