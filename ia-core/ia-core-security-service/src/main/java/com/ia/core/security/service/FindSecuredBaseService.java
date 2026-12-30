package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.FieldType;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.lgpd.*;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.FindBaseService;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.repository.BaseEntityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.Collections;
import java.util.Set;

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
 * <p>
 * Auditoria de leitura: após obter o DTO, o serviço apenas constrói um
 * {@link AuditContext} via {@link ContextBuilder} fluente e executa a
 * {@link com.ia.core.security.service.lgpd.AuditHandlerChain}; nenhuma lógica
 * de montagem, guarda ou deduplicação de auditoria permanece no serviço.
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

    /**
     * Logger da interface para registro de eventos internos e depuração.
     */
    Logger log = LoggerFactory.getLogger(FindSecuredBaseService.class);

    @TransactionalReadOnly
    @Override
    default D find(Long id) {
        SearchRequestDTO findSearchRequest = createFindSearchRequest(id);
        return find(id,findSearchRequest);
    }

    /**
     * Executa a busca da entidade por ID usando o critério de busca já montado,
     * após verificação de autorização de leitura.
     * <p>
     * Realiza a consulta no repositório, converte o resultado para DTO e,
     * se encontrado, dispara a auditoria de leitura via
     * {@link #audit(Long, Object)}.
     *
     * @param id                 identificador único da entidade
     * @param findSearchRequest  critério de busca já montado com filtro por ID
     * @return o DTO da entidade encontrada, ou null se não existir ou sem autorização
     */
    private D find(Long id,SearchRequestDTO findSearchRequest) {
        if (canFind(findSearchRequest)) {
            SearchRequest request = getSearchRequestMapper().toModel(findSearchRequest);
            request.setFilters(
                    request.getFilters() != null
                            ? request.getFilters().stream()
                            .filter(filter -> filter.getKey() != null
                                    && filter.getOperator() != null)
                            .collect(java.util.stream.Collectors.toList())
                            : null
            );
            // realiza a busca convertendo para o dto (porta neutra).
            D dto = getRepository().findAll(request)
                    .map(this::toDTO).stream().findFirst().orElse(null);
            // UC-090: auditoria de leitura — contexto construído via ContextBuilder fluente;
            // nenhuma lógica de auditoria permanece no serviço.
            if (dto != null) {
                auditFind(id,dto);
            }
            return dto;
        }
        return null;
    }

    /**
     * Constrói os contextos de auditoria de leitura via {@link ContextBuilder} fluente
     * e executa a cadeia de handlers para cada um. Nenhuma lógica de guarda ou
     * deduplicação permanece no serviço: a guarda de anotações LGPD fica no
     * {@link AbstractLgpdAuditHandler#buildRecord(AuditContext)} e os handlers de
     * {@code LogOperation} gravam a trilha técnica quando há payload.
     * <p>
     * São construídos dois contextos com builders novos:
     * <ul>
     *   <li>trilha técnica ({@code LogOperation}): {@code newValue = DTO} lido;</li>
     *   <li>conformidade LGPD: {@code newValue = null} e {@code entityType} com o
     *       canonical name do DTO, para o {@link LgpdAuditReadHandler} resolver a
     *       classe e gravar o registro READ em transação própria.</li>
     * </ul>
     * O {@code logOperationId} gerado pela trilha técnica é propagado ao contexto LGPD.
     *
     * @param id  identificador do DTO retornado
     * @param dto DTO retornado pela leitura
     */
    default void auditFind(Long id, D dto) {
        if (dto == null) {
            return;
        }
        String entityType = dto.getClass().getCanonicalName();
        String executionContext = getFunctionalityTypeName();

        AuditContext<Serializable> logContext = newContextBuilder()
                .oldValue(null)
                .newValue((Serializable) dto)
                .entityType(entityType)
                .entityId(id)
                .operation(OperationEnum.READ)
                .executionContext(executionContext)
                .build();
        audit(logContext);

        AuditContext<Serializable> lgpdContext = newContextBuilder()
                .oldValue(null)
                .newValue(null)
                .entityType(entityType)
                .entityId(id)
                .operation(OperationEnum.READ)
                .executionContext(executionContext)
                .build();
        lgpdContext.setLogOperationId(logContext.getLogOperationId());
        audit(lgpdContext);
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
