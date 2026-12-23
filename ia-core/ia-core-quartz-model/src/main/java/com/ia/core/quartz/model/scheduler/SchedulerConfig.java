package com.ia.core.quartz.model.scheduler;

import com.ia.core.model.BaseEntity;
import com.ia.core.quartz.model.QuartzModel;
import com.ia.core.quartz.model.periodicidade.Periodicidade;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;

import java.util.HashMap;
import java.util.Map;
import jakarta.validation.ConstraintViolationException;

/**
 * Entidade que armazena a configuração de agendamento de jobs.
 * <p>
 * Cada SchedulerConfig contém uma referência a uma classe de job e sua periodicidade
 * associada, permitindo o agendamento de tarefas recorrentes. Esta entidade é
 * utilizada para gerenciar jobs do Quartz de forma persistida.
 *
 * @author Israel Araújo
 * @see Periodicidade
 * @since 1.0.0
 */
@Entity
@Table(name = SchedulerConfig.TABLE_NAME,
    schema = SchedulerConfig.SCHEMA_NAME)
@NamedEntityGraph(name = "SchedulerConfig.withPeriodicidade",
    attributeNodes = @NamedAttributeNode("periodicidade"))
/**
 * Entidade de configuração de agendamento do Quartz.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class SchedulerConfig
    extends BaseEntity {

    /**
     * Nome da tabela no banco de dados
     */
    public static final String TABLE_NAME = QuartzModel.TABLE_PREFIX
        + "SCHEDULER_CONFIG";
    /**
     * Nome do schema no banco de dados
     */
    public static final String SCHEMA_NAME = QuartzModel.SCHEMA;

    /**
     * Nome completo da classe do job a ser executado.
     */
    @Column(name = "JOB_CLASS_NAME", nullable = false, unique = false)
    private String jobClassName;

    /**
     * Periodicidade associada ao job.
     */
    @Default
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY,
        optional = false, orphanRemoval = true,
        targetEntity = Periodicidade.class)
    @JoinColumn(name = "periodicidade", referencedColumnName = "id")
    private Periodicidade periodicidade = new Periodicidade();

    /**
     * Parâmetros customizados do job (chave-valor).
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = QuartzModel.TABLE_PREFIX + "SCHEDULER_CONFIG_PARAMS",
        joinColumns = @JoinColumn(name = "scheduler_config_id"))
    @MapKeyColumn(name = "param_key")
    @Column(name = "param_value", length = 4000)
    @Default
    private Map<String, String> parameters = new HashMap<>();

    public SchedulerConfig(String jobClassName, Periodicidade periodicidade) {
        this.jobClassName = jobClassName;
        this.periodicidade = periodicidade;
        if (this.periodicidade == null) {
            this.periodicidade = new Periodicidade();
        }
        if (this.parameters == null) {
            this.parameters = new HashMap<>();
        }
    }

    /**
     * Valida campos obrigatórios antes de persistir ou atualizar.
     * <p>
     * Campos anotados com {@code @Column(nullable = false)} são verificados.
     * Lança {@link ConstraintViolationException} se algum campo obrigatório
     * estiver nulo.
     *
     * @throws ConstraintViolationException se algum campo obrigatório for nulo
     */
    @PrePersist
    @PreUpdate
    public void validateRequiredFields() {
        if (this.jobClassName == null || this.jobClassName.isBlank()) {
            throw new ConstraintViolationException("O campo jobClassName é obrigatório", null);
        }
        if (this.periodicidade == null) {
            throw new ConstraintViolationException("O campo periodicidade é obrigatório", null);
        }
    }
}
