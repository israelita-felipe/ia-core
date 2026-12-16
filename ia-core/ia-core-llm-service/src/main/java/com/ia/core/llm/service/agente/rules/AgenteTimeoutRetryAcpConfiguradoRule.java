package com.ia.core.llm.service.agente.rules;

import com.ia.core.llm.service.config.LlmConfigurationProvider;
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
 * Regra de negócio: Timeout e retry do ACP configurados no LlmConfigurationProvider.
 * <p>
 * Código: LLM_ACP_005
 * </p>
 * <p>
 * Emite um aviso ({@link Severity#WARNING}) quando
 * {@code timeoutSeconds} ou {@code retryAttempts} não estão configurados
 * no {@link LlmConfigurationProvider}. A rules injeta o
 * {@code LlmConfigurationProvider} para avaliar a configuração global do módulo
 * LLM dentro de uma regra de {@code AgenteDTO}.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteTimeoutRetryAcpConfiguradoRule implements BusinessRule<AgenteDTO> {

    @Getter
    private final Translator translator;

    private final LlmConfigurationProvider llmConfigurationProvider;

    public AgenteTimeoutRetryAcpConfiguradoRule(Translator translator, LlmConfigurationProvider llmConfigurationProvider) {
        this.translator = translator;
        this.llmConfigurationProvider = llmConfigurationProvider;
    }

    @Override
    public String getCode() {
        return "LLM_ACP_005";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_005_TIMEOUT_NAO_CONFIGURADO + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_005_TIMEOUT_NAO_CONFIGURADO + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null || llmConfigurationProvider == null) {
            return;
        }

        if (llmConfigurationProvider.getLlmModuleProperties().getTimeoutSeconds() == null) {
            result.addError(new ValidationError(
                "llmConfig.timeoutSeconds",
                translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_005_TIMEOUT_NAO_CONFIGURADO),
                Severity.WARNING,
                null));
        }

        if (llmConfigurationProvider.getLlmModuleProperties().getRetryAttempts() == null) {
            result.addError(new ValidationError(
                "llmConfig.retryAttempts",
                translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_005_TIMEOUT_NAO_CONFIGURADO),
                Severity.WARNING,
                null));
        }
    }
}
