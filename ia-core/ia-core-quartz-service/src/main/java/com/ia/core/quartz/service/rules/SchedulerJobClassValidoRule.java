package com.ia.core.quartz.service.rules;

import com.ia.core.quartz.service.AbstractJob;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigTranslator;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;
import com.ia.core.service.validators.ValidatorScope;
import lombok.Getter;
/**
 * Regra de negócio: Classe do job deve ser válida e existir no classpath.
 * <p>
 * Código: SCHEDULER_RN001
 * </p>
 * <p>
 * A classe do job (jobClassName) deve ser uma classe válida que existe no classpath
 * e estende AbstractJob.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class SchedulerJobClassValidoRule implements BusinessRule<SchedulerConfigDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SchedulerJobClassValidoRule.class);


    @Getter
    private final Translator translator;

    /**
     * @param translator Translator para mensagens i18n
     */
    public SchedulerJobClassValidoRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "SCHEDULER_RN001";
    }

    @Override
    public String getName() {
        return translator.getTranslation(SchedulerConfigTranslator.RULE.CLASSE_NAO_ENCONTRADA + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(SchedulerConfigTranslator.RULE.CLASSE_NAO_ENCONTRADA + ".description");
    }

    @Override
    public void validate(SchedulerConfigDTO dto, ValidationResult result) {
        if (dto == null || dto.getJobClassName() == null || dto.getJobClassName().trim().isEmpty()) {
            return; // Jakarta validation will catch @NotNull
        }

        try {
            Class<?> jobClass = Class.forName(dto.getJobClassName());
            // Check if it extends AbstractJob
            if (!AbstractJob.class.isAssignableFrom(jobClass)) {
                result.addError(new ValidationError(
                    SchedulerConfigDTO.CAMPOS.JOB_CLASS_NAME,
                    translator.getTranslation(SchedulerConfigTranslator.RULE.CLASSE_NAO_ENCONTRADA) + ": " + dto.getJobClassName() + " não estende AbstractJob",
                    Severity.ERROR,
                    null));
            }
            log.debug("Regra {} verificada para jobClassName: {}",
                getCode(), dto.getJobClassName());
        } catch (ClassNotFoundException e) {
            result.addError(new ValidationError(
                SchedulerConfigDTO.CAMPOS.JOB_CLASS_NAME,
                translator.getTranslation(SchedulerConfigTranslator.RULE.CLASSE_NAO_ENCONTRADA) + ": " + dto.getJobClassName(),
                Severity.ERROR,
                null));
        }
    }
}