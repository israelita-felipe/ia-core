package com.ia.core.service.context.rules;

import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;

/**
 * RN CTX_006 - CancelReason Informado.
 * <p>
 * Garante que o motivo do cancelamento seja registrado.
 * </p>
 */
public class CancelReasonInformadoRule implements BusinessRule<ServiceExecutionContext<?, ?>> {

    private final Translator translator;

    public CancelReasonInformadoRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "CTX_006";
    }

    @Override
    public String getName() {
        return "CancelReasonInformadoRule";
    }

    @Override
    public String getDescription() {
        return "Garante que o motivo do cancelamento seja registrado";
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
        if (context.isCancelled() && (context.getCancelReason() == null || context.getCancelReason().isBlank())) {
            result.addError(new ValidationError(
                "cancelReason",
                "Motivo do cancelamento não foi informado",
                Severity.WARNING,
                null));
        }
    }
}
