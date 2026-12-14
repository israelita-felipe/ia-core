package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.service.event.CrudOperationType;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Handler genérico da cadeia de responsabilidade de auditoria.
 * <p>
 * Delega a gravação da trilha técnica genérica ({@link LogOperation}) para a
 * porta de persistência ({@link LogOperationRepositoryPort}) e seta o
 * {@code logOperationId} gerado no {@link AuditContext}, permitindo que o
 * handler LGPD subsequente correlacione o registro de conformidade com o log
 * genérico.
 * <p>
 * Grava também {@code oldValue}/{@code newValue} (JSON) capturados pelo serviço
 * de CRUD seguro e colocados no contexto antes/depois da modificação da entidade
 * — substituindo a captura legada do {@code LogOperationService} nos fluxos
 * {@code SaveSecuredBaseService}/{@code DeleteSecuredBaseService}, agora na mesma
 * transação/sessão da escrita. Nome/código do usuário vêm prioritariamente do
 * mapa de detalhes do contexto (populado pela configuração de autenticação),
 * com fallback para os campos do contexto.
 * <p>
 * Este handler é usado pelo fluxo de CRUD seguro
 * ({@link com.ia.core.security.service.CrudSecuredBaseService}) para gravar a
 * trilha técnica após cada operação de salvar/atualizar/deletar. Ao ser
 * construído, auto-registra-se na {@link AuditHandlerChain} recebida e executa
 * primeiro na cadeia ({@link Order} {@link Ordered#HIGHEST_PRECEDENCE}), pois é
 * ele quem gera o {@code logOperationId} de correlação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperation
 * @see LogOperationRepositoryPort
 * @see AuditHandlerChain
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LogOperationHandler implements AuditHandler {

    private final LogOperationRepositoryPort logOperationRepository;

    /**
     * Construtor. Auto-registra este handler na cadeia recebida (quando não nula).
     *
     * @param logOperationRepository porta de persistência de {@link LogOperation}
     * @param auditHandlerChain      cadeia na qual este handler se registra;
     *                               {@code null} em testes unitários que exercem
     *                               {@link #handle(AuditContext)} isoladamente
     */
    public LogOperationHandler(LogOperationRepositoryPort logOperationRepository,
                               AuditHandlerChain auditHandlerChain) {
        this.logOperationRepository = logOperationRepository;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria gravando a trilha técnica genérica.
     *
     * @param context contexto de auditoria com dados da operação
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public boolean handle(AuditContext context) {
        LogOperation entity = new LogOperation();
        entity.setUserName(firstNonBlank(context.getUserNameFromDetails(), context.getUserName(), "anonymous"));
        entity.setUserCode(firstNonBlank(context.getUserCodeFromDetails(), context.getUserCode(), "anonymous"));
        entity.setValueId(context.getEntityId());
        entity.setType(context.getEntityType() != null ? context.getEntityType() : "Unknown");
        entity.setOldValue(context.getOldValue());
        entity.setNewValue(context.getNewValue());
        entity.setDateTimeOperation(
            context.getTimestamp() != null ? context.getTimestamp() : LocalDateTime.now());
        entity.setOperation(mapOperation(context.getOperationType()));

        LogOperation saved = logOperationRepository.save(entity);
        context.setLogOperationId(saved.getId());

        return true;
    }

    private OperationEnum mapOperation(CrudOperationType type) {
        if (type == null) {
            return OperationEnum.CREATE;
        }
        return switch (type) {
            case CREATED -> OperationEnum.CREATE;
            case UPDATED -> OperationEnum.UPDATE;
            case DELETED -> OperationEnum.DELETE;
        };
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
