package com.ia.core.security.model.log.operation;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.SecurityModel;
import com.ia.core.security.model.functionality.OperationEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * @author Israel Araújo
 */
@Entity
@Table(name = LogOperation.TABLE_NAME, schema = LogOperation.SCHEMA_NAME,
    indexes = {
        @Index(name = "idx_log_operation_type_value_id_date_time_operation",
            columnList = "type ASC, value_id ASC, date_time_operation DESC")})
/**
 * Classe que representa a entidade de domínio log operation.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a LogOperation
 * dentro do sistema.
 *
 * @since 1.0
 */
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class LogOperation
    extends BaseEntity {

    /**
     * NOME DA TABELA
     */
    public static final String TABLE_NAME = SecurityModel.TABLE_PREFIX
        + "LOG_OPERATION";
    /**
     * NOME DO SCHEMA
     */
    public static final String SCHEMA_NAME = SecurityModel.SCHEMA;

    @Column(name = "user_name", length = 500, nullable = false)
    private String userName;

    @Column(name = "user_code", length = 500, nullable = false)
    private String userCode;

    @Column(name = "value_id")
    private Long valueId;

    @Column(name = "type", length = 500)
    private String type;

    @Lob
    @Column(name = "old_value")
    private String oldValue;
    @Lob
    @Column(name = "new_value")
    private String newValue;

    @Default
    @Column(name = "date_time_operation")
    private LocalDateTime dateTimeOperation = LocalDateTime.now();

    @Column(name = "operataion")
    private OperationEnum operation;

    @Override
    public String toString() {
        List<String> parts = new ArrayList<>();
        addIfPresent(parts, "userName", userName);
        addIfPresent(parts, "userCode", userCode);
        addIfPresent(parts, "valueId", valueId);
        addIfPresent(parts, "type", type);
        addIfPresent(parts, "oldValue", oldValue);
        addIfPresent(parts, "newValue", newValue);
        addIfPresent(parts, "dateTimeOperation", dateTimeOperation);
        addIfPresent(parts, "operation", operation);
        return "LogOperation [" + String.join(", ", parts) + "]";
    }

    private static void addIfPresent(List<String> parts, String label, Object value) {
        if (value != null) {
            parts.add(label + "=" + value);
        }
    }
}
