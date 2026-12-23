package com.ia.core.security.service.log.operation;

import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.service.repository.BaseEntityRepository;
import java.util.List;
import java.time.LocalDateTime;
/**
 * Classe que representa o acesso a dados de log operation.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a LogOperationRepository
 * dentro do sistema.
 *
 * @since 1.0
 */

public interface LogOperationRepository
  extends BaseEntityRepository<LogOperation> {

    List<LogOperation> findByUserCode(String userCode);
    List<LogOperation> findByDateTimeOperationBetween(LocalDateTime inicio, LocalDateTime fim);
}
