package com.ia.core.quartz.service.rules;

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
 * Regra de negócio: Chave do parâmetro deve seguir padrão válido.
 * <p>
 * Código: SCH_006
 * </p>
 * <p>
 * A chave do parâmetro deve começar com letra e conter apenas letras, números, underscore e ponto.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.1.0
 */
@ValidatorScope
public class SchedulerParamKeyPatternRule implements BusinessRule<SchedulerConfigDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SchedulerParamKeyPatternRule.class);


    @Getter
    private final Translator translator;

    /**
     * @param translator Translator para mensagens i18n
     */
    public SchedulerParamKeyPatternRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "SCH_006";
    }

    @Override
    public String getName() {
        return translator.getTranslation(SchedulerConfigTranslator.RULE.PARAM_KEY_PATTERN + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(SchedulerConfigTranslator.RULE.PARAM_KEY_PATTERN + ".description");
    }

    @Override
    public void validate(SchedulerConfigDTO dto, ValidationResult result) {
        if (dto == null || dto.getParameters() == null || dto.getParameters().isEmpty()) {
            return;
        }

        dto.getParameters().forEach((key, value) -> {
            if (key == null || key.trim().isEmpty()) {
                result.addError(new ValidationError(
                    SchedulerConfigDTO.CAMPOS.PARAMETERS + ".key",
                    translator.getTranslation(SchedulerConfigTranslator.RULE.PARAM_KEY_PATTERN) + ": chave não pode ser vazia",
                    Severity.ERROR,
                    null));
                return;
            }

            if (!key.matches("^[a-zA-Z][a-zA-Z0-9_.]*$")) {
                result.addError(new ValidationError(
                    SchedulerConfigDTO.CAMPOS.PARAMETERS + ".key",
                    translator.getTranslation(SchedulerConfigTranslator.RULE.PARAM_KEY_PATTERN) + ": chave '" + key + "' deve começar com letra e conter apenas letras, números, underscore e ponto",
                    Severity.ERROR,
                    null));
            }
        });

        log.debug("Regra {} verificada para {} parâmetros", getCode(), dto.getParameters().size());
    }
}