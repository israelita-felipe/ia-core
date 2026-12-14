package com.ia.core.security.service.log.operation;

import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.log.operation.LogOperationTranslator;
import com.ia.core.service.CrudBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Serviço de CRUD/consulta de {@link LogOperation} (trilha técnica genérica).
 * <p>
 * A gravação da trilha durante o CRUD seguro não é mais feita por este serviço:
 * os métodos legados baseados em listeners/{@code ThreadLocal}
 * ({@code logBeforeSave/logAfterSave/logBeforeDelete/logAfterDelete} e
 * {@code logInsert/logUpdate/logDelete}) foram removidos. A escrita genérica
 * passou para o {@code LogOperationHandler} da cadeia de responsabilidade de
 * auditoria ({@code AuditHandlerChain}/{@code AuditContext}), executada na
 * mesma transação/sessão da entidade modificada, com captura de
 * {@code oldValue}/{@code newValue} pelo serviço de CRUD seguro.
 * <p>
 * Permanecem neste serviço apenas o CRUD herdado de
 * {@link CrudBaseService} (consulta/listagem da trilha, usado pelas views) e
 * o contrato de resolução de detalhes do usuário ({@link UserDetailsConsumer}
 * e as chaves {@link #USER_NAME_PARAMETER}/{@link #USER_CODE_PARAMETER}),
 * reutilizado pelo {@code ContextBuilder} da cadeia de auditoria.
 *
 * @author Israel Araújo
 */
@Slf4j
@Service
public class LogOperationService
  extends CrudBaseService<LogOperation, LogOperationDTO> {
  /** Parâmetro - nome do usuário */
  public static final String USER_NAME_PARAMETER = LogOperationTranslator.USER_NAME;
  /** Parâmetro - código do usuário */
  public static final String USER_CODE_PARAMETER = LogOperationTranslator.USER_CODE;

  /**
   * Construtor com a configuração de serviço.
   *
   * @param config configuração de injeção de dependência
   */
  public LogOperationService(LogOperationServiceConfig config) {
    super(config);
  }

  /**
   * Interface funcional que define os parâmetros de serão inseridos do mapa de
   * parâmetros para utilização do log
   *
   * @author Israel Araújo
   */
  @FunctionalInterface
  public static interface UserDetailsConsumer {
    /**
     * Aceita os dados
     *
     * @param userCodeLabel Nome do parâmetro de código do usuário
     * @param userNameLabel Nome do parâmetro de nome do usuário
     * @param map           Mapa de parâmetros
     */
    void accept(String userCodeLabel, String userNameLabel,
                Map<String, Object> map);
  }
}
