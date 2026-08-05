package com.ia.core.service.context.rules;

import com.ia.core.service.context.ServiceExecutionContext;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;

/**
 * RN CTX_002 - Cancelamento Impede Persistência.
 * <p>
 * Garante que operações canceladas não sejam persistidas.
 * </p>
 */
public class CancelamentoImpedePersistenciaRule implements BusinessRule<ServiceExecutionContext<?, ?>> {

    private final Translator translator;

    public CancelamentoImpedePersistenciaRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "CTX_002";
    }

    @Override
    public String getName() {
        return "CancelamentoImpedePersistenciaRule";
    }

    @Override
    public String getDescription() {
        return "Garante que operações canceladas não sejam persistidas";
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
        if (context.isCancelled() && context.getSavedEntity() != null) {
            result.addError(new ValidationError(
                "context",
                "Operação cancelada não deve ser persistida. Motivo: " + context.getCancelReason(),
                Severity.ERROR,
                null));
        }
    }
}
