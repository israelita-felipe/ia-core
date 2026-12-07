package com.ia.core.service.exception;

import com.ia.core.model.exception.DomainException;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Exceção base para erros de camada de serviço.
 */
public class ServiceException
    extends DomainException {

    private static final long serialVersionUID = -7117586372811635337L;

    public static final String DEFAULT_ERROR_CODE = "SERVICE_EXCEPTION";

    private Collection<Exception> erros = new LinkedHashSet<>();

    public ServiceException() {
        super(DEFAULT_ERROR_CODE, "Erro de serviço");
    }

    public ServiceException(String error) {
        this();
        if (error != null && !error.isEmpty()) {
            add(error);
        }
    }

    public ServiceException(String errorCode, String message) {
        super(errorCode, message != null ? message : "");
    }

    public ServiceException(String errorCode, String message, Throwable cause) {
        super(errorCode, message != null ? message : "", cause);
        if (cause != null && getCause() == null) {
            try {
                initCause(cause);
            } catch (Throwable ignored) {
            }
        }
    }

    public void add(Exception ex) {
        if (ex == null) {
            return;
        }
        if (!hasErros() && getCause() == null) {
            try {
                initCause(ex);
            } catch (Throwable ignored) {
            }
        }
        this.erros.add(ex);
    }

    public void add(String error) {
        if (error != null && !error.isEmpty()) {
            this.erros.add(new Exception(error));
        }
    }

    public Stream<String> getErrors() {
        return this.erros.parallelStream().map(Exception::getMessage);
    }

    @Override
    public String getMessage() {
        if (hasErros()) {
            return getErrors().collect(Collectors.joining("\n"));
        }
        return "";
    }

    public boolean hasErros() {
        return !erros.isEmpty();
    }
}
