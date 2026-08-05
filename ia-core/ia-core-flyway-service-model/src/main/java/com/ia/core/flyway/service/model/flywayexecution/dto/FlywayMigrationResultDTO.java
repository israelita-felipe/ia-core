package com.ia.core.flyway.service.model.flywayexecution.dto;

import com.ia.core.service.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * DTO para representar o resultado de operações do Flyway
 * (migrate, repair, baseline, clean, validate).
 * <p>
 * Encapsula informações sobre o sucesso da operação, mensagem descritiva
 * e quantidade de migrações aplicadas quando relevante.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class FlywayMigrationResultDTO implements DTO<String> {

    /**
     * Indica se a operação foi executada com sucesso.
     */
    private boolean success;

    /**
     * Mensagem descritiva do resultado da operação.
     */
    private String message;

    /**
     * Número de migrações aplicadas (relevante para migrate).
     */
    private Integer migrationsApplied;

    /**
     * Versão alvo quando a operação é direcionada a uma versão específica.
     */
    private String targetVersion;

    /**
     * Cria um resultado de sucesso genérico.
     *
     * @param message mensagem de sucesso
     * @return DTO com sucesso=true
     */
    public static FlywayMigrationResultDTO success(String message) {
        return FlywayMigrationResultDTO.builder()
            .success(true)
            .message(message)
            .build();
    }

    /**
     * Cria um resultado de falha genérico.
     *
     * @param message mensagem de erro
     * @return DTO com sucesso=false
     */
    public static FlywayMigrationResultDTO failure(String message) {
        return FlywayMigrationResultDTO.builder()
            .success(false)
            .message(message)
            .build();
    }
    @Override
    public FlywayMigrationResultDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Constantes para nomes dos campos deste DTO, conforme ADR-040.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS {
        public static final String SUCCESS = "success";
        public static final String MESSAGE = "message";
        public static final String MIGRATIONS_APPLIED = "migrationsApplied";
        public static final String TARGET_VERSION = "targetVersion";
    }
}
