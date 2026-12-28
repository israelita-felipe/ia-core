package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.lgpd.masking.LgpdMaskingTypeAdapterFactory;
import com.ia.core.service.util.JsonUtil;
import com.google.gson.Gson;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import java.io.Serializable;

/**
 * Classe base abstrata e generica para handlers de operacao de LogOperation
 * na cadeia de responsabilidade de auditoria.
 * <p>
 * Centraliza o comportamento comum de todos os handlers de trilha tecnica:
 * auto-registro na cadeia, verificacao de aplicabilidade
 * ({@link #supports(AuditContext)}), construcao do
 * {@link LogOperationDTO} a partir do {@link AuditContext}
 * ({@link #buildLogOperation(AuditContext)}) e persistencia
 * ({@link #persist(LogOperationDTO, AuditContext)}).
 * <p>
 * Subclasses concretas implementam apenas {@link #supports} e
 * {@link #buildLogOperation}. O metodo {@link #persist} pode ser sobrescrito
 * para usar transacao independente (leituras) em vez da transacao do chamador
 * (escritas).
 * <p>
 * O serviço {@link LogOperationService} nao conhece mais
 * {@link AuditContext}: cada handler e responsavel por serializar
 * oldValue/newValue para JSON, mapear o tipo de operacao e montar o DTO.
 *
 * @param <T> tipo do DTO de dados manipulado pelo handler
 * @author Israel Araujo
 * @since 1.0.0
 * @see AuditHandler
 * @see AuditContext
 * @see LogOperationService
 * @see LogOperationDTO
 * @see AuditHandlerChain
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
public abstract class AbstractLogOperationHandler<T extends Serializable>
    implements AuditHandler {

    /**
     * Gson com mascaramento LGPD dos campos anotados, usado na serializacao de
     * {@code oldValue}/{@code newValue}.
     */
    protected static final Gson MASKING_GSON = LgpdMaskingTypeAdapterFactory.maskingGson();

    protected final LogOperationService logOperationService;

    /**
     * Construtor. Auto-registra este handler na cadeia recebida (quando nao
     * nula).
     *
     * @param logOperationService servico de persistencia de LogOperation
     * @param auditHandlerChain   cadeia na qual este handler se registra
     */
    protected AbstractLogOperationHandler(LogOperationService logOperationService,
                                          AuditHandlerChain auditHandlerChain) {
        this.logOperationService = logOperationService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Metodo de template final. Verifica aplicabilidade, constroi o
     * {@link LogOperationDTO}, persiste e seta o {@code logOperationId}
     * gerado no contexto.
     *
     * @param context contexto de auditoria
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public final <D extends Serializable> boolean handle(AuditContext<D> context) {
        if (!supports(context)) {
            return true;
        }

        LogOperationDTO logOperation = buildLogOperation(context);
        if (logOperation == null) {
            return true;
        }

        LogOperationDTO saved = persist(logOperation, context);
        if (saved != null && saved.getId() != null) {
            context.setLogOperationId(saved.getId());
        }
        return true;
    }

    /**
     * Verifica se este handler deve processar o contexto fornecido.
     *
     * @param context contexto de auditoria
     * @return {@code true} se o handler se aplica ao contexto
     */
    protected abstract boolean supports(AuditContext<?> context);

    /**
     * Constrói o {@link LogOperationDTO} a partir do contexto de auditoria.
     * Implementacoes devem serializar oldValue/newValue para JSON,
     * mapear o tipo de operacao e preencher todos os campos do DTO.
     *
     * @param context contexto de auditoria
     * @return DTO de log pronto para persistencia, ou null para pular
     */
    protected abstract LogOperationDTO buildLogOperation(AuditContext<?> context);

    /**
     * Persiste o {@link LogOperationDTO}. Implementacao padrão usa
     * {@link LogOperationService#log(LogOperationDTO)} (mesma transacao do
     * chamador). Subclasses de leitura podem sobrescrever para usar
     * {@link LogOperationService#logRead(LogOperationDTO)} (transacao
     * independente).
     *
     * @param logOperation DTO a ser persistido
     * @param context      contexto de auditoria (para uso opcional)
     * @return DTO salvo
     */
    protected LogOperationDTO persist(LogOperationDTO logOperation, AuditContext<?> context) {
        return logOperationService.log(logOperation);
    }

    /**
     * Persiste o {@link LogOperationDTO} em transacao independente
     * ({@link LogOperationService#logRead(LogOperationDTO)}). Usado por
     * handlers de leitura para evitar falha quando chamado dentro de
     * transacao somente-leitura ({@code @TransactionalReadOnly}).
     *
     * @param logOperation DTO a ser persistido
     * @param context      contexto de auditoria
     * @return DTO salvo
     */
    protected LogOperationDTO persistRead(LogOperationDTO logOperation, AuditContext<?> context) {
        return logOperationService.logRead(logOperation);
    }

    // -----------------------------------------------------------------------
    // Helpers comuns de serializacao e mapeamento
    // -----------------------------------------------------------------------

    /**
     * Serializa um objeto para JSON com mascaramento LGPD.
     *
     * @param dto objeto a ser serializado
     * @return representacao em JSON ou null se dto for null
     */
    protected static String toJson(Serializable dto) {
        if (dto == null) {
            return null;
        }
        return JsonUtil.toJson(dto, MASKING_GSON);
    }

    /**
     * Converte um valor para JSON, a menos que ja seja uma String (ex.: JSON
     * ja serializado externamente, como uma lista de leitura de lista).
     *
     * @param valor valor a ser convertido
     * @return representacao JSON do valor ou null se valor for null
     */
    protected static String toJsonIfNotString(Serializable valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof String) {
            return (String) valor;
        }
        return toJson(valor);
    }

    /**
     * Mapeia o tipo de operacao do contexto para {@link OperationEnum}.
     *
     * @param type tipo de operacao
     * @return operacao equivalente da trilha tecnica
     */
    protected static OperationEnum mapOperationType(OperationType type) {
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
