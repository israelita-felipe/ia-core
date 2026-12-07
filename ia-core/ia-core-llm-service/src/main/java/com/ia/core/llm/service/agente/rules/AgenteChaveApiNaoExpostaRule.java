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
 * Regra de negócio: Chave de API ACP não exposta (guardrail de governança).
 * <p>
 * Código: LLM_ACP_006
 * </p>
 * <p>
 * Regra de consistência/governança: quando o agente está ativo e a
 * comunicação ACP está configurada, a chave de API ({@code acpApiKey})
 * deve estar presente. Serve como guardrail para garantir que a chave
 * sensível não seja omitida quando necessária, e que não seja exposta
 * em representações de resposta (o {@code toString()} do
 * {@link AgenteDTO} já não expõe a chave).
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteChaveApiNaoExpostaRule implements BusinessRule<AgenteDTO> {

    @Getter
    private final Translator translator;

    public AgenteChaveApiNaoExpostaRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "LLM_ACP_006";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_006_CHAVE_NAO_EXPOSTA + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_006_CHAVE_NAO_EXPOSTA + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null) {
            return;
        }

        Boolean ativo = dto.getAtivo();
        if (ativo == null || !ativo) {
            return;
        }

        boolean acpConfigurado = isAcpConfigurado(dto);
        if (!acpConfigurado) {
            return;
        }

        String apiKey = dto.getAcpApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            result.addError(new ValidationError(
                AgenteDTO.CAMPOS.ACP_API_KEY,
                translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_006_CHAVE_NAO_EXPOSTA),
                Severity.ERROR,
                null));
        }
    }

    private boolean isAcpConfigurado(AgenteDTO dto) {
        return dto.getAcpProvider() != null && !dto.getAcpProvider().trim().isEmpty()
            || dto.getAcpBaseUrl() != null && !dto.getAcpBaseUrl().trim().isEmpty()
            || dto.getAcpApiKey() != null && !dto.getAcpApiKey().trim().isEmpty();
    }
}
