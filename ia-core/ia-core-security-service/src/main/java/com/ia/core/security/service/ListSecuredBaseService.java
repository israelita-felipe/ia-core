package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.LgpdReadAuditSupport;
import com.ia.core.security.service.lgpd.ReadAuditScope;
import com.ia.core.security.service.lgpd.masking.LgpdMaskingContext;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.ListBaseService;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.util.JsonUtil;
import org.springframework.data.domain.Page;
import org.springframework.util.ClassUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * Interface que busca uma {@link BaseEntity} por meio de um
 * {@link BaseEntityRepository}
 *
 * @param <T> {@link BaseEntity}
 * @param <D> {@link DTO}
 * @author Israel Araújo
 */
public interface ListSecuredBaseService<T extends Serializable, D extends DTO<?>>
    extends BaseSecuredService<T, D>, ListBaseService<T, D> {

    Logger log = LoggerFactory.getLogger(ListSecuredBaseService.class);

    /**
     * @param requestDTO {@link SearchRequestDTO}
     * @return se pode listar
     */
    @Override
    default boolean canList(SearchRequestDTO requestDTO) {
        getAuthorizationManager().createContext(getFunctionalityTypeName(), requestDTO);
        return getAuthorizationManager().canRead(this, requestDTO);
    }

    @TransactionalReadOnly
    @Override
    default Page<D> findAll(SearchRequestDTO requestDTO) {
        getAuthorizationManager().createContext(getFunctionalityTypeName(), requestDTO);
        // UC-085 VIW_012: mascaramento restrito à listagem. O contexto é
        // desativado no finally e, durante uma requisição HTTP, permanece como
        // atributo até o fim dela para cobrir a serialização da resposta.
        LgpdMaskingContext.activate();
        // UC-090: guarda de leitura — apenas a leitura mais externa audita.
        boolean outermostRead = ReadAuditScope.enter();
        try {
            Page<D> page = ListBaseService.super.findAll(requestDTO);
            if (outermostRead) {
                auditReadList(page);
                auditReadLogList(page);
            }
            return page;
        } finally {
            ReadAuditScope.close();
            LgpdMaskingContext.deactivate();
        }
    }

    /**
     * Registra o acesso de leitura da página na cadeia de auditoria LGPD
     * quando o suporte está disponível. O retorno da leitura nunca é alterado:
     * falhas seguem o modo configurado em {@link LgpdReadAuditSupport}.
     *
     * @param page página retornada pela listagem
     */
    private void auditReadList(Page<D> page) {
        LgpdReadAuditSupport support = getLgpdReadAuditSupport();
        if (support == null) {
            return;
        }
        support.auditList(ClassUtils.getUserClass(this), page,
            getContextBuilder(), getAuditHandlerChain());
    }

    /**
     * Grava a trilha t\u00e9cnica de leitura ({@link LogOperation}) para
     * opera\u00e7\u00e3o READ de listagem, montando um {@link AuditContext}
     * com a p\u00e1gina lida e executando a cadeia de handlers de auditoria.
     *
     * @param page p\u00e1gina retornada pela listagem
     */
    private void auditReadLogList(Page<D> page) {
        if (getContextBuilder() == null) {
            return;
        }
        if (ReadAuditScope.currentDepth() > 1) {
            return;
        }
        List<D> content = page.getContent();
        // Serializa toda a lista de conteudos como newValue (array JSON),
        // nao apenas o primeiro elemento. Assim a view de auditoria exibe
        // todos os itens visualizados na operacao de leitura de lista.
        // A serializacao e feita com mascaramento LGPD via Gson.
        String newValueJson;
        try {
            newValueJson = JsonUtil.toJson(content,
                com.ia.core.security.service.lgpd.masking.LgpdMaskingTypeAdapterFactory.maskingGson());
        } catch (Exception e) {
            log.error("Falha ao serializar lista para auditoria de leitura: {}",
                e.getMessage(), e);
            newValueJson = null;
        }
        AuditContext<String> context = getContextBuilder().newContext(
            null, newValueJson,
            content.isEmpty() ? null : content.get(0).getClass().getCanonicalName(),
            null, () -> OperationType.READ);
        try {
            LogOperationDTO log = getLogOperationService().logRead(context);
            if (log != null) {
                context.setLogOperationId(log.getId());
            }
        } catch (RuntimeException e) {
            log.error("Falha ao gravar auditoria de leitura (failure-mode=LOG); a leitura prossegue: {}",
                e.getMessage(), e);
        }
    }

    private static Long extractId(Object dto) {
        if (dto == null) {
            return null;
        }
        if (dto instanceof com.ia.core.service.dto.entity.AbstractBaseEntityDTO<?> baseEntityDTO) {
            Object id = baseEntityDTO.getId();
            if (id instanceof Long value) {
                return value;
            }
        }
        try {
            java.lang.reflect.Method getId = dto.getClass().getMethod("getId");
            Object id = getId.invoke(dto);
            return id instanceof Long value ? value : null;
        } catch (Exception e) {
            return null;
        }
    }


    @Override
    default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        return Set.of(functionalityManager.addFunctionality(this));
    }
}
