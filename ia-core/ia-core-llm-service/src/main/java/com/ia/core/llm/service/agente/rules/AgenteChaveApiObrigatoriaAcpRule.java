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
 * Regra de negócio: Chave de API obrigatória quando ACP configurado.
 * <p>
 * Código: AGENTE_ACP_001
 * </p>
 * <p>
 * Quando {@code acpProvider} ou {@code acpBaseUrl} for informado, o campo
 * {@code acpApiKey} (chave de API) torna-se obrigatório.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteChaveApiObrigatoriaAcpRule implements BusinessRule<AgenteDTO> {

    @Getter
    private final Translator translator;

    public AgenteChaveApiObrigatoriaAcpRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "AGENTE_ACP_001";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.ACP_API_KEY_REQUIRED + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.ACP_API_KEY_REQUIRED + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null) {
            return;
        }

        boolean providerInformed = dto.getAcpProvider() != null && !dto.getAcpProvider().trim().isEmpty();
        boolean baseUrlInformed = dto.getAcpBaseUrl() != null && !dto.getAcpBaseUrl().trim().isEmpty();
        boolean apiKeyInformed = dto.getAcpApiKey() != null && !dto.getAcpApiKey().trim().isEmpty();

        if ((providerInformed || baseUrlInformed) && !apiKeyInformed) {
            result.addError(new ValidationError(
                AgenteDTO.CAMPOS.ACP_API_KEY,
                translator.getTranslation(AgenteTranslator.VALIDATION.ACP_API_KEY_REQUIRED),
                Severity.ERROR,
                null));
        }
    }
}
