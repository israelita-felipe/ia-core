package com.ia.core.flyway.model;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entidade que mapeia a tabela de histórico de execuções do Flyway.
 * <p>
 * Esta entidade representa a tabela {@code flyway_schema_history} que é
 * automaticamente criada e mantida pelo Flyway. Os dados desta tabela são
 * somente leitura e representam o histórico de todas as migrações aplicadas ao
 * banco de dados.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@SuppressWarnings("serial")
@MappedSuperclass
@SuperBuilder(toBuilder = true)
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public abstract class FlywayExecution
    implements Serializable {
    /**
     * Mapeia para a coluna installed_rank. O valor é fornecido pelo banco do
     * Flyway, não é gerado automaticamente.
     */
    @Id
    @Column(name = "\"installed_rank\"")
    private Long id;

    @Column(name = "\"version\"", length = 50, insertable = false,
        updatable = false)
    private String migrationVersion;

    @Column(name = "\"description\"", length = 200)
    private String description;

    @Column(name = "\"type\"", length = 20)
    private String type;

    @Column(name = "\"script\"", length = 1000)
    private String script;

    @Column(name = "\"checksum\"")
    private Integer checksum;

    @Column(name = "\"installed_by\"", length = 100)
    private String installedBy;

    @Column(name = "\"installed_on\"")
    private LocalDateTime installedOn;

    @Column(name = "\"execution_time\"")
    private Integer executionTime;

    @Column(name = "\"success\"")
    private Boolean success;

}
