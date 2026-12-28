package com.ia.core.security.service.log.operation;

import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.annotations.TransactionalWriteIndependent;
import com.ia.core.service.CrudBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Serviço da trilha técnica de auditoria ({@link LogOperation}).
 * <p>
 * Expõe apenas dois pontos de entrada:
 * <ul>
 *   <li>{@link #log(LogOperationDTO)} — grava na transação do chamador
 *       (usado por operações de escrita: INSERT/UPDATE/DELETE)</li>
 *   <li>{@link #logRead(LogOperationDTO)} — grava em transação independente
 *       {@link TransactionalWriteIndependent} (usado por operações de leitura:
 *       READ ITEM/LIST)</li>
 * </ul>
 * <p>
 * Este serviço <b>não conhece</b> {@link com.ia.core.security.service.lgpd.AuditContext}.
 * Cada handler da cadeia de auditoria é responsável por serializar
 * oldValue/newValue para JSON, mapear o tipo de operação e montar o
 * {@link LogOperationDTO} antes de delegar para este serviço.
 * <p>
 * O pipeline legado de listeners (before/after save/delete) foi removido:
 * a cadeia de handlers é o único ponto de extensão.
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see LogOperation
 * @see LogOperationDTO
 * @see CrudBaseService
 */
@Slf4j
@Service
public class LogOperationService
    extends CrudBaseService<LogOperation, LogOperationDTO> {

    /**
     * Construtor.
     *
     * @param config configuração do serviço
     */
    public LogOperationService(LogOperationServiceConfig config) {
        super(config);
    }

    /**
     * Realiza a operação de log sobre um objeto. Este método deve ser executado
     * de forma síncrona para garantir que o log seja persistido na mesma
     * transação que o objeto logado.
     *
     * @param logOperation {@link LogOperationDTO} a ser salvo
     * @return {@link LogOperationDTO} salvo
     */
    public LogOperationDTO log(final LogOperationDTO logOperation) {
        try {
            LogOperationDTO saved = save(logOperation);
            log.info("{}", saved);
            return saved;
        } catch (RuntimeException e) {
            log.error("Erro ao salvar log de operação: {}", e.getLocalizedMessage(), e);
            throw e;
        }
    }

    /**
     * Realiza a operação de log de leitura em transação independente.
     * <p>
     * Executa em transação independente ({@link TransactionalWriteIndependent})
     * para garantir que a gravação do log de leitura não falhe quando chamada
     * de dentro de uma transação de leitura ({@code @TransactionalReadOnly}),
     * como ocorre em {@code FindSecuredBaseService.find()} e
     * {@code ListSecuredBaseService.findAll()}.
     * <p>
     * Como a transação é independente, a gravação do log de leitura não faz
     * rollback junto com a transação principal. Isso é intencional: a leitura
     * nunca deve ser revertida por falha na gravação de auditoria.
     *
     * @param logOperation {@link LogOperationDTO} a ser salvo
     * @return {@link LogOperationDTO} salvo
     */
    @TransactionalWriteIndependent
    public LogOperationDTO logRead(final LogOperationDTO logOperation) {
        try {
            LogOperationDTO saved = save(logOperation);
            log.info("{}", saved);
            return saved;
        } catch (RuntimeException e) {
            log.error("Erro ao salvar log de operação de leitura: {}", e.getLocalizedMessage(), e);
            throw e;
        }
    }
}
