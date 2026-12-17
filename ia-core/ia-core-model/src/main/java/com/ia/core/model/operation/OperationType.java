package com.ia.core.model.operation;

/**
 * Interface comum para tipos de operação CRUD.
 * <p>
 * Define o contrato padrão para operações de persistência (READ, INSERT, DELETE, UPDATE)
 * permitindo que diferentes implementações (enums, classes) sejam usadas de forma
 * intercambiável por handlers de auditoria, context builders e serviços relacionados.
 * <p>
 * Implementações conhecidas:
 * <ul>
 *   <li>{@link com.ia.core.security.model.functionality.OperationEnum} - em ia-core-security-model</li>
 *   <li>{@link com.ia.core.service.event.CrudOperationType} - em ia-core-service</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see com.ia.core.security.model.functionality.OperationEnum
 * @see com.ia.core.service.event.CrudOperationType
 */
public interface OperationType {

    /**
     * Retorna o valor string que identifica esta operação.
     * <p>
     * Operações padronizadas: {@code READ}, {@code INSERT}, {@code DELETE}, {@code UPDATE}.
     * Implementações existentes podem manter seus valores atuais para retrocompatibilidade.
     *
     * @return valor string da operação (ex.: {@code "READ"}, {@code "INSERT"}, {@code "DELETE"}, {@code "UPDATE"})
     */
    String value();

    /**
     * Operação de leitura/consulta.
     */
    String READ = "READ";

    /**
     * Operação de inserção/criação.
     */
    String INSERT = "INSERT";

    /**
     * Operação de exclusão.
     */
    String DELETE = "DELETE";

    /**
     * Operação de atualização.
     */
    String UPDATE = "UPDATE";

}
