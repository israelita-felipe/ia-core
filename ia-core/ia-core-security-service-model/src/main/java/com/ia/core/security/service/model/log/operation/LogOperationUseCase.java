package com.ia.core.security.service.model.log.operation;

import com.ia.core.service.usecase.CrudUseCase;

/**
 * Caso de uso de {@link LogOperationDTO} na camada de view.
 * <p>
 * Driving port consumido pelos managers da view de auditoria.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LogOperationDTO
 */
public interface LogOperationUseCase extends CrudUseCase<LogOperationDTO> {
}
