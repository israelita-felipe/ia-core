package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.LgpdReadAuditSupport;
import com.ia.core.security.service.lgpd.ReadAuditScope;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.FindBaseService;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.util.ClassUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Interface base para serviços seguros de busca de entidades com controle de autorização.
 * <p>
 * Esta interface estende {@link BaseSecuredService} adicionando funcionalidades específicas
 * para busca de entidades com verificação de autorização. Implementa a lógica de verificação
 * de permissões de leitura e enriquecimento de contexto com informações da entidade.
 * <p>
 * Principais responsabilidades:
 * <ul>
 *   <li>Verificação de autorização para operações de leitura</li>
 *   <li>Enriquecimento do contexto de autorização com dados da entidade</li>
 *   <li>Registro de funcionalidades do serviço</li>
 *   <li>Integração com o gerenciador de autorizações</li>
 * </ul>
 *
 * @param <T> tipo da entidade que estende {@link BaseEntity}
 * @param <D> tipo do DTO que estende {@link DTO}
 * @author Israel Araújo
 * @see BaseSecuredService
 * @see FindBaseService
 * @see BaseEntityRepository
 * @since 1.0.0
 */
public interface FindSecuredBaseService<T extends Serializable, D extends DTO<?>>
    extends BaseSecuredService<T, D>, FindBaseService<T, D> {

    Logger log = LoggerFactory.getLogger(FindSecuredBaseService.class);

    @TransactionalReadOnly
    @Override
    default D find(Long id) {
        SearchRequestDTO findSearchRequest = createFindSearchRequest(id);
        return find(findSearchRequest);
    }

    private D find(SearchRequestDTO findSearchRequest) {
        if (canFind(findSearchRequest)) {
            SearchRequest request = getSearchRequestMapper().toModel(findSearchRequest);
            request.setFilters(
                    request.getFilters() != null
                            ? request.getFilters().stream()
                            .filter(filter -> filter.getKey() != null
                                    && filter.getOperator() != null)
                            .collect(Collectors.toList())
                            : null
            );
            // UC-090: guarda de leitura — apenas a leitura mais externa audita
            // (chamadas aninhadas de outros serviços seguros não duplicam).
            boolean outermostRead = ReadAuditScope.enter();
            try {
                // realiza a busca convertendo para o dto (porta neutra).
                D dto = getRepository().findAll(request)
                        .map(this::toDTO).stream().findFirst().orElse(null);
                if (outermostRead && dto != null) {
                    auditReadItem(dto);
                    auditReadLogOperation(dto);
                }
                return dto;
            } finally {
                ReadAuditScope.close();
            }
        }
        return null;
    }

    /**
     * Registra o acesso de leitura do item na cadeia de auditoria LGPD quando
     * o suporte está disponível. O retorno da leitura nunca é alterado: falhas
     * seguem o modo configurado em {@link LgpdReadAuditSupport}.
     *
     * @param dto DTO retornado pela leitura
     */
    private void auditReadItem(D dto) {
        LgpdReadAuditSupport support = getLgpdReadAuditSupport();
        if (support == null) {
            return;
        }
        support.auditItem(ClassUtils.getUserClass(this), dto,
                getContextBuilder(), getAuditHandlerChain());
    }

    /**
     * Grava a trilha t\u00e9cnica de leitura ({@link LogOperation}) para
     * opera\u00e7\u00e3o READ, montando um {@link AuditContext} com o DTO lido
     * e executando a cadeia de handlers de auditoria (delegando ao
     * {@link LogOperationReadHandler} com transa\u00e7\u00e3o independente via
     * {@link LogOperationService#logRead(AuditContext)}).
     *
     * @param dto DTO lido pela opera\u00e7\u00e3o find
     */
    private void auditReadLogOperation(D dto) {
        if (getContextBuilder() == null) {
            return;
        }
        // apenas a leitura mais externa audita (evita recurs\u00e3o em chamadas aninhadas)
        if (ReadAuditScope.currentDepth() > 1) {
            return;
        }
        Long entityId = extractId(dto);
        AuditContext<D> context = getContextBuilder().newContext(
            null, dto, dto.getClass().getCanonicalName(), entityId,
            () -> OperationType.READ);
        context.setReadScope(AuditContext.ReadScope.ITEM);
        try {
            var auditChain = getAuditHandlerChain();
            if (auditChain != null) {
                auditChain.execute(context);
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
        if (dto instanceof AbstractBaseEntityDTO<?> baseEntityDTO) {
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

    /**
     * Verifica se o usuário atual possui autorização para ler a entidade especificada.
     * <p>
     * Delega ao gerenciador de autorizações a verificação de permissão de leitura
     * para a entidade identificada pelo ID fornecido. Esta verificação considera
     * as políticas de segurança, contextos e permissões configuradas para o serviço.
     *
     * @param id o identificador único da entidade a ser verificada (pode ser null)
     * @return true se o usuário possuir autorização para ler a entidade, false caso contrário
     */
    @Override
    default boolean canFind(Long id) {
        return canFind(createFindSearchRequest(id));
    }

    default boolean canFind(SearchRequestDTO findSearchRequest) {
        return getAuthorizationManager().canRead(this, findSearchRequest);
    }

    default SearchRequestDTO createFindSearchRequest(Long id) {
        FilterRequestDTO filter = FilterRequestDTO.builder().key(AbstractBaseEntityDTO.CAMPOS.ID).fieldType(FieldType.LONG).operator(OperatorDTO.EQUAL).value(id).build();
        SearchRequestDTO request = SearchRequestDTO.builder().filters(Collections.singletonList(filter)).page(0).size(1).build();
        getAuthorizationManager().createContext(getFunctionalityTypeName(), request);
        return request;
    }


    /**
     * Registra as funcionalidades do serviço no gerenciador de funcionalidades.
     * <p>
     * Este método é invocado durante a inicialização do sistema para registrar
     * as funcionalidades associadas a este serviço. Adiciona a funcionalidade
     * principal do serviço ao gerenciador, permitindo o controle de acesso
     * baseado em funcionalidades.
     *
     * @param functionalityManager o gerenciador de funcionalidades responsável
     *                             pelo registro (não pode ser null)
     * @return conjunto contendo a funcionalidade registrada, nunca null
     * @throws NullPointerException se functionalityManager for null
     */
    @Override
    default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        return Set.of(functionalityManager.addFunctionality(this));
    }
}
