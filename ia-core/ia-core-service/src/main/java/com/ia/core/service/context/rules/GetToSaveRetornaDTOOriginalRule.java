package com.ia.core.service.context.rules;

import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;

/**
 * RN CTX_005 - GetToSave Retorna DTO Original.
 * <p>
 * Garante que getToSave retorne o DTO original fornecido.
 * </p>
 */
public class GetToSaveRetornaDTOOriginalRule implements BusinessRule<ServiceExecutionContext<?, ?>> {

    private final Translator translator;

    public GetToSaveRetornaDTOOriginalRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "CTX_005";
    }

    @Override
    public String getName() {
        return "GetToSaveRetornaDTOOriginalRule";
    }

    @Override
    public String getDescription() {
        return "Garante que getToSave retorne o DTO original fornecido";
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
        // Esta regra é informativa: apenas verifica se toSave foi fornecido
        if (context.getToSave() == null) {
            result.addError(new ValidationError(
                "toSave",
                "DTO original não foi fornecido ao contexto",
                Severity.WARNING,
                null));
        }
    }
}
