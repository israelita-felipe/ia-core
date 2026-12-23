package com.ia.core.security.service.log.operation;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.masking.LgpdMaskingTypeAdapterFactory;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.CrudBaseService;
import com.ia.core.service.util.JsonUtil;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Serviço da trilha técnica de auditoria ({@link LogOperation}).
 * <p>
 * Expõe o processamento a partir do {@link AuditContext}
 * ({@link #log(AuditContext)}), usado pelo
 * {@link com.ia.core.security.service.lgpd.LogOperationHandler} na cadeia de
 * responsabilidade de auditoria. O pipeline legado de listeners
 * (before/after save/delete) foi removido: a cadeia de handlers é o único
 * ponto de extensão.
 *
 * @author Israel Araújo
 */
@Slf4j
@Service
public class LogOperationService
    extends CrudBaseService<LogOperation, LogOperationDTO> {

    /**
     * Gson com mascaramento LGPD dos campos anotados, usado na serialização de
     * {@code oldValue}/{@code newValue}.
     */
    private static final Gson MASKING_GSON = LgpdMaskingTypeAdapterFactory.maskingGson();

    /**
     * Construtor.
     *
     * @param config configuração do serviço
     */
    public LogOperationService(LogOperationServiceConfig config) {
        super(config);
    }

    /**
     * @param dto DTO a ser convertido
     * @return String contendo a representação em JSON do DTO
     * @throws IOException caso ocorra exceção ao converter o objeto para JSON.
     */
    protected String toJson(Serializable dto)
        throws IOException {
        // UC-085 VIW_012: oldValue/newValue nunca guardam o valor cru de campos
        // anotados com @LgpdPersonalData(mask != NONE).
        return JsonUtil.toJson(dto, MASKING_GSON);

    }

    /**
     * Realiza a operação de log sobre um objeto. Este método deve ser executado
     * de forma síncrona para garantir que o log seja persistido na mesma
     * transação que o objeto logado.
     *
     * @param logOperation {@link LogOperationDTO}
     * @return {@link LogOperationDTO} salvo.
     */
    protected LogOperationDTO log(final LogOperationDTO logOperation) {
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
     * Realiza a operação de log a partir de um contexto de auditoria.
     * <p>
     * Constrói um {@link LogOperationDTO} com os dados do {@link AuditContext}
     * e delega para o método {@link #log(LogOperationDTO)}.
     * <p>
     * A semântica dos valores do AuditContext segue o padrão:
     * <ul>
     *   <li>INSERT: {@code newValue} = entidade inserida, {@code oldValue} = null</li>
     *   <li>UPDATE: {@code oldValue} = entidade antiga, {@code newValue} = entidade nova</li>
     *   <li>DELETE: {@code oldValue} = entidade excluída, {@code newValue} = null</li>
     * </ul>
     *
     * @param auditContext contexto de auditoria contendo dados da operação
     * @return {@link LogOperationDTO} salvo
     */
    public <D extends Serializable> LogOperationDTO log(final AuditContext<D> auditContext) {
        if (auditContext == null) {
            throw new IllegalArgumentException("AuditContext não pode ser nulo");
        }

        OperationEnum operationEnum = mapOperationType(auditContext.getOperationType());

        String oldValueJson = null;
        String newValueJson = null;
        try {
            if (auditContext.getOldValue() != null) {
                oldValueJson = toJson(auditContext.getOldValue());
            }
            if (auditContext.getNewValue() != null) {
                newValueJson = toJson(auditContext.getNewValue());
            }
        } catch (IOException e) {
            log.error("Erro ao serializar DTO para JSON no log de auditoria: {}", e.getLocalizedMessage(), e);
            throw new RuntimeException("Erro ao serializar DTO para JSON no log de auditoria", e);
        }

        LogOperationDTO logOperation = LogOperationDTO.builder()
            .dateTimeOperation(auditContext.getTimestamp() != null
                ? auditContext.getTimestamp()
                : LocalDateTime.now())
            .operation(operationEnum)
            .type(auditContext.getEntityType())
            .valueId(auditContext.getEntityId())
            .oldValue(oldValueJson)
            .newValue(newValueJson)
            .userCode(auditContext.getUserCode())
            .userName(auditContext.getUserName())
            .build();

        return log(logOperation);
    }

    /**
     * Mapeia a operação CRUD do contexto para {@link OperationEnum}.
     * <p>
     * Aceita tanto os valores de {@link OperationEnum} quanto os
     * {@link OperationType} padronizados ({@code INSERT}/{@code UPDATE}/
     * {@code DELETE}/{@code READ}) e seus sinônimos em particípio
     * ({@code CREATED}/{@code UPDATED}/{@code DELETED}), evitando rotular
     * inserções como atualização.
     *
     * @param type operação do contexto
     * @return operação equivalente da trilha técnica
     */
    private OperationEnum mapOperationType(OperationType type) {
        if (type == null) {
            return OperationEnum.UPDATE;
        }
        return switch (type.value()) {
            case OperationType.INSERT, "CREATE", "CREATED" -> OperationEnum.CREATE;
            case OperationType.UPDATE, "UPDATED" -> OperationEnum.UPDATE;
            case OperationType.DELETE, "DELETED" -> OperationEnum.DELETE;
            case OperationType.READ -> OperationEnum.READ;
            default -> OperationEnum.UPDATE;
        };
    }
}
