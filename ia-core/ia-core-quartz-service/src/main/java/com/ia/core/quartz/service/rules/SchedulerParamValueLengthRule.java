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
 * Regra de negócio: Valor do parâmetro não pode exceder 4000 caracteres.
 * <p>
 * Código: SCH_007
 * </p>
 * <p>
 * Cada valor de parâmetro deve ter no máximo 4000 caracteres.
 * </p>
 * <p>
 * <b>NOTA:</b> Esta regra está temporariamente desabilitada pois o DTO
 * SchedulerConfigDTO não possui o campo 'parameters' implementado.
 * Reativar quando o campo 'parameters' for adicionado ao DTO.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.1.0
 */
@ValidatorScope
public class SchedulerParamValueLengthRule implements BusinessRule<SchedulerConfigDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SchedulerParamValueLengthRule.class);

    @Getter
    private final Translator translator;

    private static final int MAX_VALUE_LENGTH = 4000;

    /**
     * @param translator Translator para mensagens i18n
     */
    public SchedulerParamValueLengthRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "SCH_007";
    }

    @Override
    public String getName() {
        return "Validação de tamanho de parâmetros (desabilitado)";
    }

    @Override
    public String getDescription() {
        return "Validação de tamanho de parâmetros - desabilitada temporariamente";
    }

    @Override
    public void validate(SchedulerConfigDTO dto, ValidationResult result) {
        // TODO: Reativar quando o campo 'parameters' for adicionado ao SchedulerConfigDTO
        // if (dto == null || dto.getParameters() == null || dto.getParameters().isEmpty()) {
        //     return;
        // }
        // dto.getParameters().forEach((key, value) -> {
        //     if (value != null && value.length() > MAX_VALUE_LENGTH) {
        //         result.addError(new ValidationError(
        //             "parameters.value",
        //             "Valor da chave '" + key + "' excede " + MAX_VALUE_LENGTH + " caracteres (atual: " + value.length() + ")",
        //             Severity.ERROR,
        //             null));
        //     }
        // });
        // log.debug("Regra {} verificada para {} parâmetros", getCode(), dto.getParameters().size());
    }
}
