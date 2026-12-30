package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.masking.LgpdMaskingContext;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.service.ListBaseService;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.springframework.core.GenericTypeResolver;
import org.springframework.data.domain.Page;
import org.springframework.util.ClassUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.Set;

/**
 * Interface base para serviços seguros de listagem de entidades com controle
 * de autorização e auditoria de leitura.
 * <p>
 * Estende {@link BaseSecuredService} adicionando a operação de listagem
 * paginada ({@link #findAll(SearchRequestDTO)}) com verificação de permissão
 * de leitura e registro de auditoria para cada listagem realizada.
 * <p>
 * Principais responsabilidades:
 * <ul>
 *   <li>Verificação de autorização para operações de listagem</li>
 *   <li>Listagem paginada de entidades com controle de acesso</li>
 *   <li>Registro de auditoria de leitura em massa</li>
 *   <li>Registro de funcionalidades do serviço</li>
 * </ul>
 *
 * @param <T> tipo da entidade que estende {@link BaseEntity}
 * @param <D> tipo do DTO que estende {@link DTO}
 * @author Israel Araújo
 */
public interface ListSecuredBaseService<T extends Serializable, D extends DTO<?>>
    extends BaseSecuredService<T, D>, ListBaseService<T, D> {

    /**
     * Logger da interface para registro de eventos internos e depuração.
     */
    Logger log = LoggerFactory.getLogger(ListSecuredBaseService.class);

    /**
     * Verifica se o usuário atual possui autorização para listar as entidades
     * conforme o critério de busca informado.
     * <p>
     * Cria o contexto de autorização e delega ao gerenciador de autorizações
     * a verificação de permissão de leitura.
     *
     * @param requestDTO critério de busca e paginação
     * @return true se o usuário possuir autorização para listar, false caso contrário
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
        try {
            Page<D> page = ListBaseService.super.findAll(requestDTO);
            // UC-090: auditoria de leitura — contexto construído via ContextBuilder fluente;
            // nenhuma lógica de montagem, guarda ou deduplicação permanece no serviço.
            if (page != null) {
                auditList(page);
            }
            return page;
        } finally {
            LgpdMaskingContext.deactivate();
        }
    }

    /**
     * Constrói os contextos de auditoria de leitura de lista via
     * {@link ContextBuilder} fluente e executa a cadeia de handlers para cada um.
     * Nenhuma lógica de guarda ou deduplicação permanece no serviço: a guarda de
     * anotações LGPD fica no
     * {@link com.ia.core.security.service.lgpd.AbstractLgpdAuditHandler#buildRecord(AuditContext)}
     * e os handlers de {@code LogOperation} gravam a trilha técnica quando há payload.
     * <p>
     * São construídos dois contextos com builders novos:
     * <ul>
     *   <li>trilha técnica ({@code LogOperation}): {@code newValue = página} lida;</li>
     *   <li>conformidade LGPD: {@code newValue = null} e {@code entityType} com o
     *       canonical name do DTO da página (resolvido pelo primeiro item ou pelos
     *       argumentos genéricos do serviço quando a página está vazia).</li>
     * </ul>
     * O {@code logOperationId} gerado pela trilha técnica é propagado ao contexto LGPD.
     *
     * @param page página retornada pela listagem
     */
    default void auditList(Page<D> page) {
        if (page == null) {
            return;
        }
        Class<?> dtoClass = resolveAuditDtoClass(page);
        String entityType = dtoClass != null
                ? dtoClass.getCanonicalName()
                : page.getClass().getCanonicalName();
        String executionContext = getFunctionalityTypeName();

        AuditContext<Serializable> logContext = newContextBuilder()
                .oldValue(null)
                .newValue((Serializable) page)
                .entityType(entityType)
                .operation(OperationEnum.READ)
                .executionContext(executionContext)
                .build();
        audit(logContext);

        AuditContext<Serializable> lgpdContext = newContextBuilder()
                .oldValue(null)
                .newValue(null)
                .entityType(entityType)
                .operation(OperationEnum.READ)
                .executionContext(executionContext)
                .build();
        lgpdContext.setLogOperationId(logContext.getLogOperationId());
        audit(lgpdContext);
    }

    /**
     * Resolve a classe do DTO exibido pela página: usa o primeiro item não nulo
     * quando houver conteúdo; em página vazia usa o argumento genérico do DTO do
     * serviço ({@code ListSecuredBaseService<T, D>}).
     *
     * @param page página consultada
     * @return classe do DTO, ou {@code null} quando não resolvível
     */
    default Class<?> resolveAuditDtoClass(Page<D> page) {
        if (page != null) {
            for (D item : page.getContent()) {
                if (item != null) {
                    return ClassUtils.getUserClass(item);
                }
            }
        }
        Class<?>[] arguments = GenericTypeResolver.resolveTypeArguments(
                ClassUtils.getUserClass(this), ListSecuredBaseService.class);
        return arguments != null && arguments.length > 1 ? arguments[1] : null;
    }


    /**
     * Registra a funcionalidade do serviço de listagem no gerenciador de
     * funcionalidades.
     * <p>
     * Adiciona a funcionalidade principal deste serviço ao gerenciador,
     * permitindo o controle de acesso baseado em funcionalidades para a
     * operação de listagem.
     *
     * @param functionalityManager o gerenciador de funcionalidades responsável
     *                             pelo registro (não pode ser null)
     * @return conjunto contendo a funcionalidade registrada, nunca null
     */
    @Override
    default Set<Functionality> registryFunctionalities(FunctionalityManager functionalityManager) {
        return Set.of(functionalityManager.addFunctionality(this));
    }
}
