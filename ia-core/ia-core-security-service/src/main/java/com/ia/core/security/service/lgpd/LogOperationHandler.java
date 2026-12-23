package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.Serializable;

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

    private final LogOperationService logOperationService;

    public LogOperationHandler(LogOperationService logOperationService,
                               AuditHandlerChain auditHandlerChain) {
        this.logOperationService = logOperationService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria gravando a trilha técnica genérica.
     * <p>
     * Para operações de leitura ({@link OperationType#READ}) não grava a
     * trilha técnica: a leitura não possui {@code oldValue}/{@code newValue} e a
     * duplicaria o registro de acesso LGPD. Retorna {@code true} para que a
     * cadeia continue até o {@link LgpdAuditHandler}, que é quem decide sobre a
     * auditoria de conformidade.
     * <p>
     * Nas demais operações, delega para
     * {@link LogOperationService#log(AuditContext)} que constrói o
     * {@link LogOperationDTO} a partir do contexto (usando oldValue/newValue
     * com a semântica: INSERT=newValue, UPDATE=oldValue+newValue, DELETE=oldValue)
     * e persiste na mesma transação.
     *
     * @param context contexto de auditoria com dados da operação
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public <D extends Serializable> boolean handle(AuditContext<D> context) {
        // Operação de leitura: sem trilha técnica e sem interromper a cadeia
        // (o handler LGPD executa em seguida e grava o acesso).
        OperationType operationType = context.getOperationType();
        if (operationType != null && OperationType.READ.equals(operationType.value())) {
            return true;
        }

        // Usa newValue como referência principal (entidade inserida/atualizada)
        // ou oldValue (entidade excluída) para determinar se há entidade a logar
        Object reference = context.getNewValue() != null ? context.getNewValue() : context.getOldValue();
        if (reference == null) {
            return false;
        }

        // Delega para o LogOperationService que serializa oldValue/newValue
        // para JSON e persiste o LogOperation
        LogOperationDTO log = logOperationService.log(context);
        if (log != null) {
            context.setLogOperationId(log.getId());
        }
        return true;
    }
}
