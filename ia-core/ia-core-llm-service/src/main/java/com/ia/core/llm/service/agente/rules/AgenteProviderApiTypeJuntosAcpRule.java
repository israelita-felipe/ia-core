package com.ia.core.llm.service.agente.rules;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.service.model.agente.AgenteTranslator;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.validators.ValidatorScope;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;
import lombok.Getter;

/**
 * Regra de negócio: Provider e ApiType informados juntos.
 * <p>
 * Código: AGENTE_ACP_003
 * </p>
 * <p>
 * {@code acpProvider} e {@code acpApiType} devem ser preenchidos conjuntamente
 * (ambos ou nenhum).
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteProviderApiTypeJuntosAcpRule implements BusinessRule<AgenteDTO> {

    @Getter
    private final Translator translator;

    public AgenteProviderApiTypeJuntosAcpRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "AGENTE_ACP_003";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.ACP_PROVIDER_AND_API_TYPE_TOGETHER + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.ACP_PROVIDER_AND_API_TYPE_TOGETHER + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null) {
            return;
        }

        boolean providerInformed = dto.getAcpProvider() != null && !dto.getAcpProvider().trim().isEmpty();
        boolean apiTypeInformed = dto.getAcpApiType() != null && !dto.getAcpApiType().trim().isEmpty();

        if (providerInformed != apiTypeInformed) {
            result.addError(new ValidationError(
                AgenteDTO.CAMPOS.ACP_PROVIDER,
                translator.getTranslation(AgenteTranslator.VALIDATION.ACP_PROVIDER_AND_API_TYPE_TOGETHER),
                Severity.ERROR,
                null));
            result.addError(new ValidationError(
                AgenteDTO.CAMPOS.ACP_API_TYPE,
                translator.getTranslation(AgenteTranslator.VALIDATION.ACP_PROVIDER_AND_API_TYPE_TOGETHER),
                Severity.ERROR,
                null));
        }
    }
}
