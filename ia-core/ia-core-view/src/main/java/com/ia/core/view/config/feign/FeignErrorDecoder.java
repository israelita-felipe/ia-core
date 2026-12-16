package com.ia.core.view.config.feign;

import com.ia.core.service.exception.ServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;
import io.jsonwebtoken.ExpiredJwtException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Decodificador de erros do feign.
 *
 * @author Israel Araújo
 */
public class FeignErrorDecoder
    implements ErrorDecoder {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FeignErrorDecoder.class);

    private static final String HEADER_INVALID_TOKEN_SERVICE_ERROR = "x-service-error-invalid-token";
    private static final String HEADER_ERROR = "x-error";
    private static final String HEADER_SERVICE_ERROR = "x-service-error";
    private static final String HEADER_CORRELATION_ID = "x-correlation-id";

    @Override
    public Exception decode(String methodKey, Response response) {
        log.info(methodKey);
        log.info(response.headers().toString());

        if (response.body() != null) {
            try (var reader = new BufferedReader(new InputStreamReader(response.body().asInputStream(), StandardCharsets.UTF_8))) {
                String body = reader.lines().collect(Collectors.joining(System.lineSeparator()));
                log.info("Response body: {}", body);
            } catch (Exception e) {
                log.warn("Não foi possível ler o corpo da resposta", e);
            }
        }

        Collection<String> serviceErrors = new ArrayList<>();
        serviceErrors.addAll(Optional.ofNullable(response.headers().get(HEADER_SERVICE_ERROR)).orElse(Collections.emptyList()));
        serviceErrors.addAll(Optional.ofNullable(response.headers().get(HEADER_ERROR)).orElse(Collections.emptyList()));
        Collection<String> correlationId = Optional.ofNullable(response.headers().get(HEADER_CORRELATION_ID)).orElse(Collections.emptyList());

        if (!serviceErrors.isEmpty()) {
            ServiceException serviceException = new ServiceException(correlationId != null ? extractFirst(correlationId) : ServiceException.DEFAULT_ERROR_CODE, "");
            serviceErrors.forEach(serviceException::add);
            attachCorrelationId(serviceException, correlationId);
            return serviceException;
        }

        Collection<String> invalidTokenErrors = Optional.ofNullable(response.headers().get(HEADER_INVALID_TOKEN_SERVICE_ERROR)).orElse(Collections.emptyList());
        if (!invalidTokenErrors.isEmpty()) {
            ExpiredJwtException expiredJwtException = new ExpiredJwtException(null, null, invalidTokenErrors.toString());
            attachCorrelationId(expiredJwtException, correlationId);
            return expiredJwtException;
        }

        ServiceException serviceException = new ServiceException(ServiceException.DEFAULT_ERROR_CODE,
            response.body() != null ? response.body().toString() : "Erro não identificado"
        );
        attachCorrelationId(serviceException, correlationId);
        return serviceException;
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
