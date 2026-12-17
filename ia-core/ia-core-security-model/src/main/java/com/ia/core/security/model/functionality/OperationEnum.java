package com.ia.core.security.model.functionality;

import com.ia.core.model.operation.OperationType;

/**
 * Enumeração que representa a entidade de domínio operation enum.
 * <p>
 * Define os valores possíveis para OperationEnum no sistema.
 * Implementa {@link OperationType} para permitir uso unificado em handlers de auditoria.
 *
 * @since 1.0
 */

public enum OperationEnum implements Operation, OperationType {
    CREATE {
        @Override
        public String value() {
            return CREATE_VALUE;
        }
    },
    DELETE {
        @Override
        public String value() {
            return DELETE_VALUE;
        }
    },
    READ {
        @Override
        public String value() {
            return READ_VALUE;
        }
    },
    UPDATE {
        @Override
        public String value() {
            return UPDATE_VALUE;
        }
    };

    public static final String CREATE_VALUE = "CREATE";
    public static final String DELETE_VALUE = "DELETE";
    public static final String READ_VALUE = "READ";
    public static final String UPDATE_VALUE = "UPDATE";
    public static final String OTHER_VALUE = "OTHER";

    @Override
    public String toString() {
        return value();
    }

}
