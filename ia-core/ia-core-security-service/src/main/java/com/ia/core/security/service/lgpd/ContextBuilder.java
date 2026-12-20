package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.UserDetailsConsumer;
import com.ia.core.service.dto.DTO;

import java.io.Serializable;

/**
 * Builder para criar instâncias de {@link AuditContext} com informações de usuário
 * extraídas do contexto de segurança (Spring Security + JWT).
 * <p>
 * Desacopla a criação do contexto de auditoria da lógica de negócio,
 * permitindo que a extração de informações do usuário (nome, código, IP, etc.)
 * seja centralizada e reutilizável.
 * <p>
 * A semântica dos valores segue o padrão:
 * <ul>
 *   <li>INSERT: {@code newValue} = entidade inserida, {@code oldValue} = null</li>
 *   <li>UPDATE: {@code oldValue} = entidade antiga, {@code newValue} = entidade nova</li>
 *   <li>DELETE: {@code oldValue} = entidade excluída, {@code newValue} = null</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AuditContext
 * @see com.ia.core.rest.security.CoreRestSecurityConfig#configureUserDetails(String, String, java.util.Map)
 */
public interface ContextBuilder {

    /**
     * Cria um novo {@link AuditContext} pré-preenchido com informações do usuário
     * autenticado extraídas do contexto de segurança (Spring Security + JWT).
     *
     * @param <D>        tipo do DTO
     * @param oldValue   DTO da entidade antes da operação (null em INSERT)
     * @param newValue   DTO da entidade após a operação (null em DELETE)
     * @param entityType tipo/nome da entidade afetada
     * @param entityId   identificador do registro afetado (PK)
     * @param operation  tipo de operação CRUD
     * @return instância de {@link AuditContext} pré-preenchida
     */
     <D extends Serializable> AuditContext<D> newContext(
            D oldValue,
            D newValue,
            String entityType,
            Long entityId,
            OperationType operation);

    /**
     * Cria um {@link AuditContext} com todos os campos explícitos.
     *
     * @param <D>              tipo do DTO
     * @param oldValue         DTO da entidade antes da operação (null em INSERT)
     * @param newValue         DTO da entidade após a operação (null em DELETE)
     * @param entityType       tipo/nome da entidade
     * @param entityId         ID da entidade
     * @param operationType    tipo de operação CRUD
     * @param userName         nome do usuário (já resolvido)
     * @param userCode         código do usuário (já resolvido)
     * @param userId           ID do usuário no domínio LGPD
     * @param operationType    tipo de operação LGPD
     * @param dataAffected     dados afetados
     * @param legalBasis       base legal LGPD
     * @param executionContext contexto de execução
     * @param sourceIp         IP de origem
     * @return instância de {@link AuditContext} totalmente preenchida
     */
     <D extends Serializable> AuditContext<D> newContext(
            D oldValue,
            D newValue,
            String entityType,
            Long entityId,
            OperationType crudOperation,
            String userName,
            String userCode,
            String userId,
            com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType lgpdOperation,
            String dataAffected,
            String legalBasis,
            String executionContext,
            String sourceIp);

    /**
     * Registra o resolvedor de detalhes do usuário (mesmo contrato funcional do
     * {@code LogOperationService.setUserDetails}): ao criar um novo contexto, o
     * resolvedor popula o mapa {@link AuditContext#getUserDetails()} com código
     * e nome do usuário autenticado, e esses valores prevalecem sobre os
     * defaults de segurança deste builder. A implementação concreta do
     * resolvedor fica na configuração de cada mecanismo de autenticação
     * (ex.: {@code CoreRestSecurityConfig} para REST/JWT), de modo que trocar
     * o mecanismo não exige tocar nos handlers.
     * <p>
     * Default vazio (no-op): builders sem resolvedor mantêm o comportamento
     * baseado em {@code SecurityContextHolder} de {@link #resolveUserName()} /
     * {@link #resolveUserCode()}.
     *
     * @param userDetailsConsumer consumidor que popula o mapa de detalhes do usuário
     */
    default void setUserDetails(UserDetailsConsumer userDetailsConsumer) {
        // sem resolvedor: mantém o fallback de SecurityContextHolder
    }

    /**
     * Verifica se o DTO possui anotações LGPD, delegando ao
     * {@link LgpdAnnotationScanner} (única implementação de detecção).
     *
     * @param dto DTO a ser verificado
     * @return true se possui anotações LGPD
     */
    default boolean hasPersonalDataAnnotations(Object dto) {
        return dto != null && LgpdAnnotationScanner.hasAny(dto.getClass());
    }

    /**
     * Resolve o nome do usuário autenticado no contexto de segurança.
     */
    default String resolveUserName() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        var principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            return ud.getUsername();
        }
        return String.valueOf(principal);
    }

    /**
     * Resolve o código do usuário autenticado.
     */
    default String resolveUserCode() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        var principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            return ud.getUsername();
        }
        return String.valueOf(principal);
    }
}
