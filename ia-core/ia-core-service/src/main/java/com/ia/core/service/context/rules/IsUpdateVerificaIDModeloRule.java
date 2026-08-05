package com.ia.core.service.context.rules;

import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;

/**
 * RN CTX_003 - IsUpdate Verifica ID do Modelo.
 * <p>
 * Garante que isUpdate() identifique corretamente operações de atualização.
 * </p>
 */
public class IsUpdateVerificaIDModeloRule implements BusinessRule<ServiceExecutionContext<?, ?>> {

    private final Translator translator;

    public IsUpdateVerificaIDModeloRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "CTX_003";
    }

    @Override
    public String getName() {
        return "IsUpdateVerificaIDModeloRule";
    }

    @Override
    public String getDescription() {
        return "Garante que isUpdate() identifique corretamente operações de atualização";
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
        boolean isUpdate = context.isUpdate();
        if (isUpdate && (context.getModel() == null || context.getModel().getId() == null)) {
            result.addError(new ValidationError(
                "model",
                "isUpdate() retornou true mas model não possui ID",
                Severity.ERROR,
                null));
        }
        if (!isUpdate && context.getModel() != null && context.getModel().getId() != null) {
            result.addError(new ValidationError(
                "model",
                "isUpdate() retornou false mas model possui ID",
                Severity.WARNING,
                null));
        }
    }
}
