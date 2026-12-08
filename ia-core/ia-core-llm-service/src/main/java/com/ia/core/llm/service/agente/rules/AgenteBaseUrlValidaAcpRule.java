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
import java.net.URI;
import java.net.URISyntaxException;

/**
 * Regra de negócio: Base URL válida quando informada.
 * <p>
 * Código: AGENTE_ACP_002
 * </p>
 * <p>
 * Quando {@code acpBaseUrl} for informado, deve ser uma URI válida.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteBaseUrlValidaAcpRule implements BusinessRule<AgenteDTO> {

    @Getter
    private final Translator translator;

    public AgenteBaseUrlValidaAcpRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "AGENTE_ACP_002";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.ACP_BASE_URL_INVALID + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.ACP_BASE_URL_INVALID + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null) {
            return;
        }

        String baseUrl = dto.getAcpBaseUrl();
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            try {
                new URI(baseUrl.trim());
            } catch (URISyntaxException e) {
                result.addError(new ValidationError(
                    AgenteDTO.CAMPOS.ACP_BASE_URL,
                    translator.getTranslation(AgenteTranslator.VALIDATION.ACP_BASE_URL_INVALID),
                    Severity.ERROR,
                    null));
            }
        }
    }
}
