package com.ia.core.quartz.service.rules;

import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeDTO;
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
 * Regra de negócio: Periodicidade deve ser válida quando ativa.
 * <p>
 * Código: SCHEDULER_RN002
 * </p>
 * <p>
 * A periodicidade do agendamento deve ser válida quando o job está ativo,
 * incluindo intervalo base e regras de recorrência.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class SchedulerPeriodicidadeValidaRule implements BusinessRule<SchedulerConfigDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SchedulerPeriodicidadeValidaRule.class);


    @Getter
    private final Translator translator;

    /**
     * @param translator Translator para mensagens i18n
     */
    public SchedulerPeriodicidadeValidaRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "SCHEDULER_RN002";
    }

    @Override
    public String getName() {
        return translator.getTranslation(SchedulerConfigTranslator.RULE.PERIODICIDADE_INVALIDA + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(SchedulerConfigTranslator.RULE.PERIODICIDADE_INVALIDA + ".description");
    }

    @Override
    public void validate(SchedulerConfigDTO dto, ValidationResult result) {
        if (dto == null || dto.getPeriodicidade() == null) {
            return;
        }

        PeriodicidadeDTO periodicidade = dto.getPeriodicidade();

        // If active, periodicidade must have valid configuration
        if (Boolean.TRUE.equals(periodicidade.getAtivo())) {
            if (periodicidade.getIntervaloBase() == null) {
                result.addError(new ValidationError(
                    SchedulerConfigDTO.CAMPOS.PERIODICIDADE + "." + PeriodicidadeDTO.CAMPOS.INTERVALO_BASE,
                    translator.getTranslation(SchedulerConfigTranslator.RULE.PERIODICIDADE_INVALIDA) + ": intervalo base é obrigatório quando ativo",
                    Severity.ERROR,
                    null));
            }

            if (periodicidade.getRegra() == null) {
                result.addError(new ValidationError(
                    SchedulerConfigDTO.CAMPOS.PERIODICIDADE + "." + PeriodicidadeDTO.CAMPOS.REGRA,
                    translator.getTranslation(SchedulerConfigTranslator.RULE.PERIODICIDADE_INVALIDA) + ": regra de recorrência é obrigatória quando ativo",
                    Severity.ERROR,
                    null));
            }
        }

        log.debug("Regra {} verificada para periodicidade ativo: {}",
            getCode(), periodicidade.getAtivo());
    }
}