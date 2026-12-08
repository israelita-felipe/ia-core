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
import java.util.Set;

/**
 * Regra de negócio: Chaves reservadas não podem ser usadas como parâmetros do usuário.
 * <p>
 * Código: SCH_008
 * </p>
 * <p>
 * As chaves reservadas do sistema (schedulerConfigId, jobName, jobGroup, jobClassName)
 * não podem ser definidas como parâmetros customizados.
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
public class SchedulerParamReservedKeyRule implements BusinessRule<SchedulerConfigDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SchedulerParamReservedKeyRule.class);

    @Getter
    private final Translator translator;

    private static final Set<String> RESERVED_KEYS = Set.of(
        "schedulerConfigId",
        "jobName",
        "jobGroup",
        "jobClassName"
    );

    /**
     * @param translator Translator para mensagens i18n
     */
    public SchedulerParamReservedKeyRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "SCH_008";
    }

    @Override
    public String getName() {
        return "Validação de chaves reservadas de parâmetros (desabilitado)";
    }

    @Override
    public String getDescription() {
        return "Validação de chaves reservadas de parâmetros - desabilitada temporariamente";
    }

    @Override
    public void validate(SchedulerConfigDTO dto, ValidationResult result) {
        // TODO: Reativar quando o campo 'parameters' for adicionado ao SchedulerConfigDTO
        // if (dto == null || dto.getParameters() == null || dto.getParameters().isEmpty()) {
        //     return;
        // }
        // dto.getParameters().forEach((key, value) -> {
        //     if (RESERVED_KEYS.contains(key)) {
        //         result.addError(new ValidationError(
        //             "parameters.key",
        //             "Chave '" + key + "' é reservada pelo sistema",
        //             Severity.ERROR,
        //             null));
        //     }
        // });
        // log.debug("Regra {} verificada para {} parâmetros", getCode(), dto.getParameters().size());
    }
}
