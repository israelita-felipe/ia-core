package com.ia.core.view.config.feign;

import com.ia.core.security.service.model.jwt.JwtTokenErrorHeaders;
import com.ia.core.service.exception.ServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;
import io.jsonwebtoken.ExpiredJwtException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

/**
 * Decodificador de erros do feign.
 *
 * @author Israel Araújo
 */
public class FeignErrorDecoder
    implements ErrorDecoder {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FeignErrorDecoder.class);

    private static final String HEADER_ERROR = "x-error";
    private static final String HEADER_SERVICE_ERROR = "x-service-error";
    private static final String HEADER_CORRELATION_ID = "x-correlation-id";
    private static final String DEFAULT_ERROR_MESSAGE = "Erro não identificado";

    @Override
    public Exception decode(String methodKey, Response response) {
        log.info(methodKey);
        log.info(response.headers().toString());

        String body = readBody(response);
        if (body != null) {
            log.info("Response body: {}", body);
        }

        Collection<String> correlationId = Optional.ofNullable(response.headers().get(HEADER_CORRELATION_ID))
            .orElse(Collections.emptyList());

        // Prioriza o marcador de token expirado sobre o de token inválido e estes
        // sobre qualquer outro header de erro (especialmente em 401 com
        // x-error/x-service-error preenchidos).
        Collection<String> expiredTokenErrors = Optional.ofNullable(response.headers().get(JwtTokenErrorHeaders.HEADER_EXPIRED_TOKEN))
            .orElse(Collections.emptyList());
        if (!expiredTokenErrors.isEmpty()) {
            ExpiredJwtException expiredJwtException = new ExpiredJwtException(null, null,
                buildExpiredTokenMessage(expiredTokenErrors, body));
            attachCorrelationId(expiredJwtException, correlationId);
            return expiredJwtException;
        }

        Collection<String> invalidTokenErrors = Optional.ofNullable(response.headers().get(JwtTokenErrorHeaders.HEADER_INVALID_TOKEN))
            .orElse(Collections.emptyList());
        if (!invalidTokenErrors.isEmpty()) {
            ExpiredJwtException invalidTokenJwtException = new ExpiredJwtException(null, null,
                buildInvalidTokenMessage(invalidTokenErrors, body));
            attachCorrelationId(invalidTokenJwtException, correlationId);
            return invalidTokenJwtException;
        }

        Collection<String> serviceErrors = new ArrayList<>();
        serviceErrors.addAll(Optional.ofNullable(response.headers().get(HEADER_SERVICE_ERROR)).orElse(Collections.emptyList()));
        serviceErrors.addAll(Optional.ofNullable(response.headers().get(HEADER_ERROR)).orElse(Collections.emptyList()));

        if (!serviceErrors.isEmpty()) {
            ServiceException serviceException = new ServiceException(
                correlationId != null ? extractFirst(correlationId) : ServiceException.DEFAULT_ERROR_CODE, "");
            serviceErrors.forEach(serviceException::add);
            attachCorrelationId(serviceException, correlationId);
            return serviceException;
        }

        String message = body != null && !body.isBlank() ? body : DEFAULT_ERROR_MESSAGE;
        ServiceException serviceException =
            new ServiceException(ServiceException.DEFAULT_ERROR_CODE, message);
        serviceException.add(message);
        attachCorrelationId(serviceException, correlationId);
        return serviceException;
    }

    /**
     * Lê o corpo da resposta uma única vez e devolve o conteúdo textual para
     * log e mensagem de erro, sem consumir o stream em separado.
     */
    private String readBody(Response response) {
        if (response.body() == null) {
            return null;
        }
        try (Reader reader = response.body().asReader(StandardCharsets.UTF_8)) {
            StringBuilder content = new StringBuilder();
            char[] buffer = new char[1024];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                content.append(buffer, 0, read);
            }
            return content.toString();
        } catch (Exception e) {
            log.warn("Não foi possível ler o corpo da resposta", e);
            return null;
        }
    }

    private String buildExpiredTokenMessage(Collection<String> expiredTokenErrors, String body) {
        String headerMessage = String.join(", ", expiredTokenErrors);
        if (body == null || body.isBlank()) {
            return headerMessage;
        }
        return headerMessage.isEmpty() ? body : headerMessage + ": " + body;
    }

    private String buildInvalidTokenMessage(Collection<String> invalidTokenErrors, String body) {
        String headerMessage = String.join(", ", invalidTokenErrors);
        String message = headerMessage.isEmpty() ? "invalid token" : "invalid token: " + headerMessage;
        if (body == null || body.isBlank()) {
            return message;
        }
        return message + ": " + body;
    }

    private String extractFirst(Collection<String> values) {
        if (values != null && !values.isEmpty()) {
            return values.iterator().next();
        }
        return null;
    }

    private void attachCorrelationId(Exception ex, Collection<String> correlationId) {
        for (String id : correlationId) {
            ex.addSuppressed(new Exception("correlationId:" + id));
        }
    }
}
