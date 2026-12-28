package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Handler LGPD da cadeia de responsabilidade de auditoria.
 * <p>
 * Delega o processamento e a armazenagem do registro de conformidade
 * ({@link LgpdAuditAccess}) para {@link LgpdAuditService#log(AuditContext)},
 * que grava, na mesma transação/sessão da modificação da entidade, o registro
 * correlacionado ao {@code logOperationId} produzido pelo
 * {@link LogOperationHandler}.
 * <p>
 * Este handler é usado pelo fluxo de CRUD seguro ({@link com.ia.core.security.service.CrudSecuredBaseService})
 * para verificar, após cada operação de salvar/atualizar/deletar, se o valor
 * auditado contém campos marcados com {@link LgpdPersonalData} ou
 * {@link LgpdLegalBasis}. Quando positivo, o serviço grava automaticamente o
 * registro de conformidade LGPD (Artigo 37/ROPA).
 * <p>
 * Estratégia de detecção:
 * <ul>
 *   <li>Verifica se o tipo do DTO possui campos anotados com {@link LgpdPersonalData}</li>
 *   <li>Verifica se o tipo do DTO possui campos anotados com {@link LgpdLegalBasis}</li>
 *   <li>Se qualquer anotação for encontrada, considera-se tratamento de dado pessoal</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditService
 * @see LgpdAuditAccess
 * @see LgpdPersonalData
 * @see LgpdLegalBasis
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
public class LgpdAuditHandler implements AuditHandler {

    private final LgpdAuditService lgpdAuditService;

    private final LgpdReadAuditService lgpdReadAuditService;

    /**
     * Construtor sem o serviço de auditoria de leitura (compatibilidade e
     * testes unitários). Leituras caem no fluxo padrão de
     * {@link LgpdAuditService#log(AuditContext)}.
     *
     * @param lgpdAuditService  serviço que processa e grava os registros LGPD
     * @param auditHandlerChain cadeia na qual este handler se registra;
     *                          {@code null} em testes unitários que exercem
     *                          {@link #handle(AuditContext)} isoladamente
     */
    public LgpdAuditHandler(LgpdAuditService lgpdAuditService,
                            AuditHandlerChain auditHandlerChain) {
        this(lgpdAuditService, null, auditHandlerChain);
    }

    /**
     * Construtor completo. Auto-registra este handler na cadeia recebida
     * (quando n\u00e3o nula), executando ap\u00f3s todos os handlers de
     * {@link LogOperationSaveHandler}, {@link LogOperationDeleteHandler},
     * {@link LogOperationReadHandler} e {@link LogOperationListHandler} que
     * geram o {@code logOperationId} de correla\u00e7\u00e3o.
     *
     * @param lgpdAuditService      servi\u00e7o que processa e grava os registros LGPD
     * @param lgpdReadAuditService  servi\u00e7o que grava leituras em transa\u00e7\u00e3o pr\u00f3pria
     * @param auditHandlerChain     cadeia na qual este handler se registra
     */
    @Autowired
    public LgpdAuditHandler(LgpdAuditService lgpdAuditService,
                            LgpdReadAuditService lgpdReadAuditService,
                            AuditHandlerChain auditHandlerChain) {
        this.lgpdAuditService = lgpdAuditService;
        this.lgpdReadAuditService = lgpdReadAuditService;
        if (auditHandlerChain != null) {
            auditHandlerChain.addHandler(this);
        }
    }

    /**
     * Processa o contexto de auditoria na cadeia de responsabilidade.
     * <p>
     * Em leituras ({@code READ}) delega para
     * {@link LgpdReadAuditService#logRead(AuditContext)}, que grava em
     * transação própria ({@code REQUIRES_NEW}) porque a consulta original é
     * somente leitura. Nas demais operações delega para
     * {@link LgpdAuditService#log(AuditContext)}. Quando um registro é gravado,
     * marca o contexto como contendo tratamento de dado pessoal e como já
     * processado pela LGPD.
     *
     * @param context contexto de auditoria com os valores antes/depois, operação, IDs, etc.
     * @return {@code true} para continuar a cadeia
     */
    @Override
    public <D extends Serializable> boolean handle(AuditContext<D> context) {
        // Contextos de leitura com newValue != null vêm de
        // auditReadLogOperation/auditReadLogList (contexto de LogOperation);
        // a auditoria LGPD de leitura já é feita por LgpdReadAuditSupport
        // com newValue == null, então este handler ignora para evitar duplicação.
        if (isRead(context) && context.getNewValue() != null) {
            return true;
        }
        LgpdAuditAccessDTO record = isRead(context)
            ? readAudit(context)
            : lgpdAuditService.log(context);
        if (record != null) {
            context.setPersonalDataProcessing(true);
            context.markLgpdProcessed();
        }
        return true;
    }

    private LgpdAuditAccessDTO readAudit(AuditContext<?> context) {
        if (lgpdReadAuditService == null) {
            return lgpdAuditService.log(context);
        }
        return lgpdReadAuditService.logRead(context);
    }

    private static boolean isRead(AuditContext<?> context) {
        return context.getOperationType() != null
            && OperationType.READ.equals(context.getOperationType().value());
    }

    /**
     * Ponto de entrada legado, mantido para compatibilidade com código existente
     * que o chama diretamente.
     * <p>
     * Monta um {@link AuditContext} a partir dos parâmetros e delega o
     * processamento/armazenagem para {@link LgpdAuditService#log(AuditContext)}.
     *
     * @param dto              DTO da entidade que está sendo tratada
     * @param entityType       tipo/nome da entidade afetada (ex.: "Pessoa", "User")
     * @param valueId          identificador do registro afetado (PK)
     * @param operationType    tipo de operação CRUD (CREATE/UPDATE/DELETE)
     * @param dataAffected     descrição dos dados afetados
     * @param legalBasis       base legal LGPD para a operação
     * @param executionContext contexto de execução (módulo, funcionalidade)
     * @param sourceIp         IP de origem da operação
     * @return {@code null} — nenhum log genérico é criado por este ponto de
     *         entrada legado (sem {@code logOperationId} de correlação)
     */
    public Long handleIfPersonalData(Object dto,
                                     String entityType,
                                     Long valueId,
                                     OperationType operationType,
                                     String dataAffected,
                                     String legalBasis,
                                     String executionContext,
                                     String sourceIp) {
        if (!(dto instanceof Serializable serializable)) {
            return null;
        }

        AuditContext<Serializable> context = new AuditContext<>();
        context.setNewValue(serializable);
        context.setEntityType(entityType);
        context.setEntityId(valueId);
        context.setOperationType(operationType);
        context.setDataAffected(dataAffected);
        context.setLegalBasis(legalBasis);
        context.setExecutionContext(executionContext);
        context.setSourceIp(sourceIp);
        lgpdAuditService.log(context);

        return null;
    }
}
