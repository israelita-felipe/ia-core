package com.ia.core.service.context.rules;

import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;
import java.util.Objects;

/**
 * RN CTX_001 - Contexto Imutável Após Persistência.
 * <p>
 * Garante que o contexto não possa ser modificado após a persistência.
 * </p>
 */
public class ContextoImutavelAposPersistenciaRule implements BusinessRule<ServiceExecutionContext<?, ?>> {

    private final Translator translator;

    public ContextoImutavelAposPersistenciaRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "CTX_001";
    }

    @Override
    public String getName() {
        return "ContextoImutavelAposPersistenciaRule";
    }

    @Override
    public String getDescription() {
        return "Garante que o contexto não possa ser modificado após a persistência";
    }

    @Override
    public Translator getTranslator() {
        return translator;
    }

    @Override
    public void validate(ServiceExecutionContext<?, ?> context, ValidationResult result) {
        if (context == null) {
            return;
        }
        if (context.getSavedEntity() != null && context.getModel() != null) {
            // Verifica se houve modificação no model após persistência
            // Compara ID e versão para detectar alterações
            if (!Objects.equals(context.getModel().getId(), context.getSavedEntity().getId())
                || !Objects.equals(context.getModel().getVersion(), context.getSavedEntity().getVersion())) {
                result.addError(new ValidationError(
                    "model",
                    "Modelo não pode ser modificado após persistência",
                    Severity.ERROR,
                    null));
            }
        }
    }
}
