package com.ia.core.rest.error;

import com.ia.core.model.exception.BusinessException;
import com.ia.core.model.exception.ResourceNotFoundException;
import com.ia.core.model.exception.ValidationException;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.service.translator.Translator;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Centralizador de tratamento de exceções para a API REST. Fornece tratamento
 * padronizado de exceções em todos os controllers REST. Utiliza estrutura
 * {@link ErrorResponse} para comunicação consistente de erros. Documentação
 * OpenAPI: Todos os handlers incluem anotações @Operation e
 *
 * @ApiResponse para automatic documentation de códigos de erro.
 * @author Israel Araújo
 */
@RestControllerAdvice
@RequiredArgsConstructor
public class CoreRestControllerAdvice
  extends ResponseEntityExceptionHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CoreRestControllerAdvice.class);


  /** Service error header name */
  private static final String HEADER_SERVICE_ERROR = "x-service-error";
  /** Internal error header name */
  private static final String HEADER_INTERNAL_ERROR = "x-error";
  /** Trace ID header name */
  private static final String HEADER_TRACE_ID = "x-trace-id";
  /** Correlation ID header name */
  private static final String HEADER_CORRELATION_ID = "x-correlation-id";

  /** Tradutor */
  private final Translator translator;

  private final Environment environment;

  @Value("${ia.core.rest.error.include-details:false}")
  private boolean includeDetails;

  /**
   * Chamada na inicialização
   */
  @PostConstruct
  public void init() {
    log.info("Controller advice inicializado {}", getClass());
  }

  /**
   * Obtém a mensagem traduzida para o código de erro.
   *
   * @param errorCode código de erro
   * @return mensagem traduzida
   */
  private String getTranslatedMessage(RestErrorCode errorCode) {
    return translator.getTranslation(errorCode.getTranslationKey());
  }

  /**
   * Obtém a mensagem traduzida para o código de erro com sufixo _message.
   *
   * @param errorCode código de erro
   * @return mensagem traduzida
   */
  private String getTranslatedMessageWithSuffix(RestErrorCode errorCode) {
    String messageKey = errorCode.getTranslationKey() + ".message";
    return translator.getTranslation(messageKey);
  }

  /**
   * Resolve correlation ID from request header, MDC or generates a new one.
   */
  private String resolveCorrelationId(WebRequest request) {
    String correlationId = null;
    if (request != null) {
      try {
        correlationId = request.getHeader(HEADER_CORRELATION_ID);
      } catch (Exception ignored) {
        // ignore
      }
    }
    if (correlationId == null || correlationId.isBlank()) {
      correlationId = MDC.get("correlationId");
    }
    if (correlationId == null || correlationId.isBlank()) {
      correlationId = generateTraceId();
    }
    return correlationId;
  }

  /**
   * Constrói uma ResponseEntity de erro padrão com trace ID.
   *
   * <p>Este método centraliza a lógica comum de criação de respostas de erro,
   * incluindo geração de trace ID, logging e construção do ErrorResponse.
   *
   * @param status Status HTTP da resposta
   * @param errorCode Código de erro REST
   * @param message Mensagem de erro
   * @param request Requisição web para extrair o path
   * @param logLevel Nível de log (warn ou error)
   * @param logMessage Mensagem de log
   * @param headers Headers adicionais (opcional)
   * @return ResponseEntity configurada com erro e trace ID
   */
  private ResponseEntity<ErrorResponse> buildErrorResponse(
      HttpStatus status,
      RestErrorCode errorCode,
      String message,
      WebRequest request,
      String logLevel,
      String logMessage,
      String... headers) {
    String traceId = resolveCorrelationId(request);

    if ("error".equals(logLevel)) {
      log.error("{} [{}]: {}", logMessage, traceId, message);
    } else {
      log.warn("{} [{}]: {}", logMessage, traceId, message);
    }

    ErrorResponse error = ErrorResponse.of(status.value(), errorCode.getCode(), message, getPath(request), traceId);

    ResponseEntity.BodyBuilder builder = ResponseEntity.status(status)
        .header(HEADER_CORRELATION_ID, traceId)
        .header(HEADER_TRACE_ID, traceId);

    if (headers != null && headers.length > 0) {
      for (int i = 0; i < headers.length; i += 2) {
        if (i + 1 < headers.length) {
          builder.header(headers[i], headers[i + 1]);
        }
      }
    }

    return builder.body(error);
  }

  /**
   * Trata exceção de autenticação.
   *
   * @param ex      {@link AuthenticationException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex,
                                                                     WebRequest request) {
    return buildErrorResponse(
        HttpStatus.UNAUTHORIZED,
        RestErrorCode.AUTHENTICATION_ERROR,
        getTranslatedMessageWithSuffix(RestErrorCode.AUTHENTICATION_ERROR),
        request,
        "warn",
        "Erro de autenticação",
        HEADER_INTERNAL_ERROR, getTranslatedMessage(RestErrorCode.AUTHENTICATION_ERROR)
    );
  }

  /**
   * Captura de exceção de {@link AccessDeniedException}
   *
   * @param ex      {@link AccessDeniedException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex,
                                                                   WebRequest request) {
    return buildErrorResponse(
        HttpStatus.FORBIDDEN,
        RestErrorCode.ACCESS_DENIED,
        getTranslatedMessageWithSuffix(RestErrorCode.ACCESS_DENIED),
        request,
        "warn",
        "Acesso negado",
        HEADER_INTERNAL_ERROR, getTranslatedMessage(RestErrorCode.ACCESS_DENIED)
    );
  }

  /**
   * Captura de exceção de {@link ResourceNotFoundException}
   *
   * @param ex      {@link ResourceNotFoundException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex,
                                                                       WebRequest request) {
    return buildErrorResponse(
        HttpStatus.NOT_FOUND,
        RestErrorCode.ENTITY_NOT_FOUND,
        ex.getMessage(),
        request,
        "warn",
        "Recurso não encontrado"
    );
  }

  /**
   * Captura de exceção de {@link EntityNotFoundException}
   *
   * @param ex      {@link EntityNotFoundException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(EntityNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex,
                                                                     WebRequest request) {
    String message = ex.getMessage() != null ? ex.getMessage() : getTranslatedMessage(RestErrorCode.ENTITY_NOT_FOUND);
    return buildErrorResponse(
        HttpStatus.NOT_FOUND,
        RestErrorCode.ENTITY_NOT_FOUND,
        message,
        request,
        "warn",
        "Recurso não encontrado",
        HEADER_INTERNAL_ERROR, message
    );
  }

  /**
   * Captura de exceção de {@link BusinessException}
   *
   * @param ex      {@link BusinessException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex,
                                                               WebRequest request) {
    return buildErrorResponse(
        HttpStatus.BAD_REQUEST,
        RestErrorCode.VALIDATION_ERROR,
        ex.getMessage(),
        request,
        "warn",
        "Violação de regra de negócio"
    );
  }

  /**
   * Captura de exceção de {@link ValidationException}
   *
   * @param ex      {@link ValidationException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex,
                                                                 WebRequest request) {
    String traceId = generateTraceId();
    log.warn("Erro de validação [{}]: {}", traceId, ex.getMessage());

    List<ErrorResponse.ErrorDetail> details = new ArrayList<>();
    details
        .add(ErrorResponse.ErrorDetail.builder().withCode(ex.getErrorCode())
            .withMessage(ex.getMessage()).withField(ex.getField())
            .withRejectedValue(ex.getRejectedValue()).build());

    ErrorResponse error = ErrorResponse
        .withDetails(HttpStatus.BAD_REQUEST.value(),
                     RestErrorCode.VALIDATION_ERROR.getCode(),
                     ex.getMessage(), getPath(request), traceId, details);

    return ResponseEntity.badRequest().header(HEADER_TRACE_ID, traceId)
        .body(error);
  }

  /**
   * Captura de exceção de {@link DataIntegrityViolationException}
   *
   * @param ex      {@link DataIntegrityViolationException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleDataIntegrityException(DataIntegrityViolationException ex,
                                                                    WebRequest request) {
    String traceId = generateTraceId();
    log.error("Erro de integridade de dados [{}]: {}", traceId, ex.getMessage(), ex);

    String errorMessage = translator.getTranslation(CoreApplicationTranslator.ERROR_DATA_INTEGRITY_MESSAGE);

    ErrorResponse error = ErrorResponse.of(HttpStatus.CONFLICT.value(),
        RestErrorCode.DATA_INTEGRITY_VIOLATION.getCode(), errorMessage,
        getPath(request), traceId);

    return ResponseEntity.status(HttpStatus.CONFLICT)
        .header(HEADER_SERVICE_ERROR, errorMessage)
        .header(HEADER_TRACE_ID, traceId).body(error);
  }

  /**
   * Captura de exceção de {@link ServiceException}
   *
   * @param ex      {@link ServiceException}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(ServiceException.class)
  public ResponseEntity<ErrorResponse> handleServiceException(ServiceException ex,
                                                              WebRequest request) {
    String correlationId = resolveCorrelationId(request);
    log.error("Erro de serviço [{}]: {}", correlationId, ex.getMessage(), ex);

    List<String> errors = ex.getErrors().collect(Collectors.toList());

    List<ErrorResponse.ErrorDetail> details = errors.stream()
        .map(error -> ErrorResponse.ErrorDetail.builder()
            .withCode(RestErrorCode.SERVICE_ERROR.getCode())
            .withMessage(error).build())
        .collect(Collectors.toList());

    ErrorResponse error = ErrorResponse
        .withDetails(HttpStatus.BAD_REQUEST.value(),
                     RestErrorCode.SERVICE_ERROR.getCode(),
                     getTranslatedMessageWithSuffix(RestErrorCode.SERVICE_ERROR),
                     getPath(request), correlationId, details);

    return ResponseEntity.badRequest()
        .header(HEADER_SERVICE_ERROR, ex.getErrors().toArray(String[]::new))
        .header(HEADER_CORRELATION_ID, correlationId)
        .header(HEADER_TRACE_ID, correlationId).body(error);
  }

  /**
   * Captura genérica de exceções não tratadas.
   *
   * @param ex      {@link Exception}
   * @param request {@link WebRequest}
   * @return {@link ResponseEntity} com {@link ErrorResponse}
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGenericException(Exception ex,
                                                              WebRequest request) {
    String traceId = generateTraceId();
    log.error("Erro não tratado [{}]: {}", traceId, ex.getMessage(), ex);

    String message = getTranslatedMessageWithSuffix(RestErrorCode.INTERNAL_ERROR);
    String errorCode = RestErrorCode.INTERNAL_ERROR.getCode();

    ResponseEntity.BodyBuilder builder = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .header(HEADER_CORRELATION_ID, traceId)
        .header(HEADER_TRACE_ID, traceId)
        .header("x-error-code", errorCode)
        .header(HEADER_INTERNAL_ERROR, errorCode);

    if (includeDetails && "true".equalsIgnoreCase(
        environment.getProperty("ia.core.rest.error.include-details"))) {
      builder.header("x-error-details", ex.getLocalizedMessage());
    }

    ErrorResponse error = ErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR.value(),
        errorCode, message, getPath(request), traceId);

    return builder.body(error);
  }

  /**
   * Gera um identificador único para rastreamento.
   *
   * @return UUID para trace
   */
  public String generateTraceId() {
    return UUID.randomUUID().toString();
  }

  /**
   * Extrai o caminho da requisição.
   *
   * @param request {@link WebRequest}
   * @return caminho da requisição
   */
  private String getPath(WebRequest request) {
    String description = request.getDescription(false);
    return description.replace("uri=", "");
  }
}
