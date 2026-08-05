package com.ia.core.service.context.rules;

import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;

/**
 * RN CTX_004 - Dados do Contexto Consistentes.
 * <p>
 * Garante que todos os dados do contexto sejam consistentes.
 * </p>
 */
public class DadosContextoConsistentesRule implements BusinessRule<ServiceExecutionContext<?, ?>> {

    private final Translator translator;

    public DadosContextoConsistentesRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "CTX_004";
    }

    @Override
    public String getName() {
        return "DadosContextoConsistentesRule";
    }

    @Override
    public String getDescription() {
        return "Garante que todos os dados do contexto sejam consistentes";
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
        // Se há savedEntity, deve haver model
        if (context.getSavedEntity() != null && context.getModel() == null) {
            result.addError(new ValidationError(
                "model",
                "Dados inconsistentes: savedEntity presente mas model ausente",
                Severity.ERROR,
                null));
        }
        // Se há result, deve haver toSave
        if (context.getResult() != null && context.getToSave() == null) {
            result.addError(new ValidationError(
                "toSave",
                "Dados inconsistentes: result presente mas toSave ausente",
                Severity.ERROR,
                null));
        }
    }
}
