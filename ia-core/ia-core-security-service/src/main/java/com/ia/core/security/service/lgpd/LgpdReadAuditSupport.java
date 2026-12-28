package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.ListSecuredBaseService;
import com.ia.core.service.dto.entity.BaseEntityDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.GenericTypeResolver;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Suporte à montagem e execução do contexto de auditoria de leitura LGPD.
 * <p>
 * Chamado pelos hooks de leitura dos serviços seguros
 * ({@link com.ia.core.security.service.FindSecuredBaseService#find(Long)} e
 * {@link ListSecuredBaseService#findAll(com.ia.core.service.dto.request.SearchRequestDTO)})
 * quando a leitura mais externa retorna um DTO auditável. Responsabilidades:
 * <ul>
 *   <li>montar o {@link AuditContext} de {@code READ} com escopo
 *       ({@code ITEM}/{@code LIST}), ids afetados, {@code dataAffected}
 *       agregado e truncado, {@code executionContext} e {@code sourceIp};</li>
 *   <li>resolver o usuário pelo {@link ContextBuilder};</li>
 *   <li>aplicar as guardas: só DTO anotado, exclusão de tipos da infraestrutura
 *       de auditoria e deduplicação por requisição ({@link ReadAuditScope});</li>
 *   <li>executar a {@link AuditHandlerChain} respeitando o modo de falha
 *       ({@code LOG} mantém a leitura; {@code FAIL} propaga).</li>
 * </ul>
 * {@code dataAffected} carrega apenas ids e contagem, nunca valores de campos
 * (privacidade, RN-READ-AUDIT-004).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdReadAuditProperties
 * @see ReadAuditScope
 * @see LgpdReadAuditService
 */
@Component
public class LgpdReadAuditSupport {

    private static final Logger log = LoggerFactory.getLogger(LgpdReadAuditSupport.class);

    /**
     * Tamanho máximo de {@code dataAffected} no DTO de auditoria
     * ({@code @Size(max = 2000)} em
     * {@link com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO}).
     */
    static final int MAX_DATA_AFFECTED_LENGTH = 2000;

    /**
     * Tamanho máximo de {@code executionContext} no DTO de auditoria.
     */
    static final int MAX_EXECUTION_CONTEXT_LENGTH = 500;

    /**
     * Sufixo aplicado quando um valor precisa ser truncado.
     */
    private static final String TRUNCATED_SUFFIX = "...[truncado]";

    private final LgpdReadAuditProperties properties;

    /**
     * Construtor.
     *
     * @param properties propriedades da auditoria de leitura
     */
    public LgpdReadAuditSupport(LgpdReadAuditProperties properties) {
        this.properties = properties;
    }

    /**
     * Indica se a auditoria de leitura est\u00e1 habilitada.
     *
     * @return true quando a auditoria de leitura est\u00e1 ativada
     */
    public boolean isEnabled() {
        return properties.isEnabled();
    }

    /**
     * Audita a leitura de um item ({@code find}).
     *
     * @param serviceClass   classe do serviço seguro que executou a leitura
     * @param dto            DTO retornado pela leitura (nunca nulo aqui)
     * @param contextBuilder builder do contexto de auditoria do serviço
     * @param chain          cadeia de handlers de auditoria do serviço
     */
    public void auditItem(Class<?> serviceClass,
                          Object dto,
                          ContextBuilder contextBuilder,
                          AuditHandlerChain chain) {
        if (dto == null) {
            return;
        }
        Long id = extractId(dto);
        List<Long> ids = id != null ? List.of(id) : List.of();
        audit(serviceClass, "find", dto.getClass(), id, ids,
            formatItem(id), contextBuilder, chain);
    }

    /**
     * Audita a leitura de uma página ({@code findAll}). O total registrado é o
     * total da página (elementos que atendem ao filtro), não apenas os ids
     * agregados.
     *
     * @param serviceClass   classe do serviço seguro que executou a leitura
     * @param page           página retornada pela leitura
     * @param contextBuilder builder do contexto de auditoria do serviço
     * @param chain          cadeia de handlers de auditoria do serviço
     */
    public void auditList(Class<?> serviceClass,
                          Page<?> page,
                          ContextBuilder contextBuilder,
                          AuditHandlerChain chain) {
        if (page == null) {
            return;
        }
        List<?> content = page.getContent();
        Class<?> dtoClass = resolveDtoClass(serviceClass, content);
        if (dtoClass == null) {
            return;
        }
        List<Long> ids = content.stream()
            .filter(Objects::nonNull)
            .map(LgpdReadAuditSupport::extractId)
            .filter(Objects::nonNull)
            .limit(maxIds())
            .toList();
        audit(serviceClass, "findAll", dtoClass, null, ids,
            formatList(ids, page.getTotalElements()), contextBuilder, chain);
    }

    private void audit(Class<?> serviceClass,
                       String method,
                       Class<?> dtoClass,
                       Long entityId,
                       List<Long> ids,
                       String dataAffected,
                       ContextBuilder contextBuilder,
                       AuditHandlerChain chain) {
        if (!properties.isEnabled() || contextBuilder == null || chain == null) {
            return;
        }
        if (!isAuditable(dtoClass)) {
            return;
        }
        String executionContext = executionContext(serviceClass, method);
        if (!ReadAuditScope.markIfAbsent(dedupKey(method, dtoClass, dataAffected))) {
            return;
        }

        AuditContext<Serializable> context = contextBuilder.newContext(
            null,
            null,
            dtoClass.getCanonicalName(),
            entityId,
            () -> OperationType.READ);
        context.setReadScope("find".equals(method)
            ? AuditContext.ReadScope.ITEM
            : AuditContext.ReadScope.LIST);
        context.setAffectedIds(ids);
        context.setDataAffected(dataAffected);
        context.setExecutionContext(executionContext);
        context.setSourceIp(resolveSourceIp());

        execute(chain, context);
    }

    private void execute(AuditHandlerChain chain, AuditContext<?> context) {
        try {
            chain.execute(context);
        } catch (RuntimeException e) {
            if (properties.getFailureMode() == LgpdReadAuditProperties.FailureMode.FAIL) {
                throw e;
            }
            log.error("Falha ao gravar auditoria de leitura LGPD (failure-mode=LOG); a leitura prossegue: {}",
                e.getMessage(), e);
        }
    }

    private boolean isAuditable(Class<?> dtoClass) {
        if (dtoClass == null) {
            return false;
        }
        return !isExcluded(dtoClass) && LgpdAnnotationScanner.hasAny(dtoClass);
    }

    private boolean isExcluded(Class<?> dtoClass) {
        List<String> excludedTypes = properties.getExcludedTypes();
        if (excludedTypes == null || excludedTypes.isEmpty()) {
            return false;
        }
        for (Class<?> current = dtoClass; current != null && current != Object.class;
             current = current.getSuperclass()) {
            String canonicalName = current.getCanonicalName();
            String simpleName = current.getSimpleName();
            for (String excluded : excludedTypes) {
                if (excluded == null || excluded.isBlank()) {
                    continue;
                }
                String trimmed = excluded.trim();
                if (trimmed.equals(canonicalName) || trimmed.equals(simpleName)) {
                    return true;
                }
            }
        }
        return false;
    }

    private Class<?> resolveDtoClass(Class<?> serviceClass, List<?> content) {
        if (!content.isEmpty() && content.get(0) != null) {
            return content.get(0).getClass();
        }
        if (serviceClass == null) {
            return null;
        }
        // Página vazia: resolve o DTO pelo argumento genérico do serviço,
        // para registrar a listagem vazia (total=0) de um tipo anotado.
        // ListSecuredBaseService<T, D> tem dois argumentos: D é o segundo.
        Class<?>[] arguments = GenericTypeResolver.resolveTypeArguments(
            serviceClass, ListSecuredBaseService.class);
        return arguments != null && arguments.length > 1 ? arguments[1] : null;
    }

    private String executionContext(Class<?> serviceClass, String method) {
        String serviceName = serviceClass != null
            ? ClassUtils.getUserClass(serviceClass).getSimpleName()
            : "SecuredBaseService";
        return truncate(serviceName + "#" + method, MAX_EXECUTION_CONTEXT_LENGTH);
    }

    private String dedupKey(String method, Class<?> dtoClass, String dataAffected) {
        return OperationType.READ + "|" + method + "|" + dtoClass.getCanonicalName() + "|" + dataAffected;
    }

    private int maxIds() {
        return Math.max(1, properties.getMaxIds());
    }

    private String formatItem(Long id) {
        return truncate(id != null ? "id=" + id : "id=desconhecido", MAX_DATA_AFFECTED_LENGTH);
    }

    private String formatList(List<Long> ids, long total) {
        String joined = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        return truncate("ids=[" + joined + "] total=" + total, MAX_DATA_AFFECTED_LENGTH);
    }

    private static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - TRUNCATED_SUFFIX.length()) + TRUNCATED_SUFFIX;
    }

    /**
     * Extrai o id de um DTO: {@link BaseEntityDTO#getId()} quando disponível,
     * com fallback reflexivo para {@code getId()} em DTOs fora da hierarquia
     * base.
     *
     * @param dto DTO lido
     * @return id, ou {@code null} quando ausente
     */
    static Long extractId(Object dto) {
        if (dto == null) {
            return null;
        }
        if (dto instanceof BaseEntityDTO<?> baseEntityDTO) {
            Object id = baseEntityDTO.getId();
            if (id instanceof Long value) {
                return value;
            }
        }
        try {
            Method getId = dto.getClass().getMethod("getId");
            Object id = getId.invoke(dto);
            return id instanceof Long value ? value : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Resolve o IP de origem da requisição em andamento (REST/servlet),
     * considerando o primeiro valor de {@code X-Forwarded-For}; retorna
     * {@code null} quando não há requisição (ex.: testes, jobs).
     *
     * @return IP de origem, ou {@code null}
     */
    static String resolveSourceIp() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            var request = servletAttributes.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return null;
    }
}
