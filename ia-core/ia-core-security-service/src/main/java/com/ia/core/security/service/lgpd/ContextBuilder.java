package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.UserDetailsConsumer;

import java.io.Serializable;

/**
 * Builder fluente para criar instâncias de {@link AuditContext} com informações de usuário
 * extraídas do contexto de segurança (Spring Security + JWT).
 * <p>
 * Uso típico em um serviço seguro:
 * <pre>{@code
 * getAuditHandlerChain().execute(
 *     newContextBuilder()
 *         .oldValue(null)
 *         .newValue(dto)
 *         .entityType(dto.getClass().getCanonicalName())
 *         .entityId(id)
 *         .operation(OperationType.READ)
 *         .build()
 * );
 * }</pre>
 * <p>
 * O {@code build()} resolve o usuário exclusivamente via {@link UserDetailsConsumer}
 * (registrado pela configuração de autenticação, ex.: {@code CoreRestSecurityConfig}
 * para REST/JWT). Não existem {@code resolveUserName()} nem {@code resolveUserCode()};
 * sem consumidor registrado, {@code userName} e {@code userCode} ficam nulos.
 * <p>
 * Cada contexto deve ser construído por um builder novo: {@link #create()} cria um
 * builder sem estado de construção e {@link #copy()} cria uma cópia limpa com a mesma
 * configuração (ex.: {@code UserDetailsConsumer}) do builder atual. O builder não é
 * thread-safe e acumula estado entre chamadas fluent até {@link #build()}; reutilizá-lo
 * para outro contexto poderia misturar valores de operações distintas.
 * <p>
 * O {@code build()} não aplica guardas de domínio: a guarda de anotações LGPD fica nos
 * handlers da cadeia ({@link AbstractLgpdAuditHandler#buildRecord(AuditContext)}).
 *
 * @param <D> tipo do DTO
 * @author Israel Araújo
 * @since 2.0.0
 * @see AuditContext
 * @see DefaultContextBuilder
 * @see UserDetailsConsumer
 */
public interface ContextBuilder<D extends Serializable> {

    /**
     * Cria um novo builder fluente sem configuração de resolvedor de usuário.
     *
     * @param <D> tipo do DTO
     * @return novo builder fluente
     */
    static <D extends Serializable> ContextBuilder<D> create() {
        return new DefaultContextBuilder<>();
    }

    /**
     * Cria um novo builder limpo (sem estado de construção) com a mesma
     * configuração deste builder, incluindo o {@link UserDetailsConsumer}
     * registrado.
     *
     * @return novo builder configurado
     */
    ContextBuilder<D> copy();

    /**
     * Define o valor antes da operação (entidade antiga em UPDATE, entidade excluída em DELETE).
     *
     * @param oldValue valor anterior
     * @return este builder
     */
    ContextBuilder<D> oldValue(D oldValue);

    /**
     * Define o valor após a operação (entidade inserida em INSERT, entidade atualizada em UPDATE).
     *
     * @param newValue valor novo
     * @return este builder
     */
    ContextBuilder<D> newValue(D newValue);

    /**
     * Define o tipo/nome da entidade afetada (canonical name recomendado).
     *
     * @param entityType tipo da entidade
     * @return este builder
     */
    ContextBuilder<D> entityType(String entityType);

    /**
     * Define o identificador do registro afetado (PK).
     *
     * @param entityId ID da entidade
     * @return este builder
     */
    ContextBuilder<D> entityId(Long entityId);

    /**
     * Define o tipo de operação CRUD.
     *
     * @param operation operação CRUD
     * @return este builder
     */
    ContextBuilder<D> operation(OperationType operation);

    /**
     * Define a base legal LGPD para a operação.
     *
     * @param legalBasis base legal
     * @return este builder
     */
    ContextBuilder<D> legalBasis(String legalBasis);

    /**
     * Define o contexto de execução da operação (módulo, funcionalidade, etc.).
     *
     * @param executionContext contexto de execução
     * @return este builder
     */
    ContextBuilder<D> executionContext(String executionContext);

    /**
     * Define o endereço IP de origem da operação.
     * <p>
     * A resolução via {@code RequestContextHolder} (tecnologia REST/servlet) não
     * ocorre neste módulo service; preencha aqui quando o IP estiver disponível
     * (ex.: implementação de {@link ContextBuilder} no módulo rest).
     *
     * @param sourceIp IP de origem
     * @return este builder
     */
    ContextBuilder<D> sourceIp(String sourceIp);

    /**
     * Constrói o {@link AuditContext} preenchendo todos os campos definidos,
     * resolvendo o usuário via {@link UserDetailsConsumer} e definindo o
     * timestamp. Sempre retorna uma instância; a decisão de auditar ou não
     * (anotações LGPD, tipo desconhecido) pertence aos handlers da cadeia.
     *
     * @return instância de {@link AuditContext} preenchida
     */
    AuditContext<D> build();

    /**
     * Registra o resolvedor de detalhes do usuário (mesmo contrato funcional do
     * {@code LogOperationService.setUserDetails}): ao criar um novo contexto, o
     * resolvedor popula o mapa {@link AuditContext#getUserDetails()} com código
     * e nome do usuário autenticado. A implementação concreta fica na configuração
     * de cada mecanismo de autenticação (ex.: {@code CoreRestSecurityConfig} para
     * REST/JWT).
     * <p>
     * Default vazio (no-op): builders sem resolvedor mantêm userName/userCode nulos.
     *
     * @param userDetailsConsumer consumidor que popula o mapa de detalhes do usuário
     */
    default void setUserDetails(UserDetailsConsumer userDetailsConsumer) {
        // sem resolvedor: userName/userCode ficam nulos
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
}
