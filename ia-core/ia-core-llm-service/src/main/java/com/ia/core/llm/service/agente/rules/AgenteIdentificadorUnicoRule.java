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
 * Regra de negócio: Identificador do agente deve ser único.
 * <p>
 * Código: AGENTE_RN001
 * </p>
 * <p>
 * O identificador do agente (identificador) deve ser único no sistema.
 * A validação de unicidade é feita no repositório via constraint UNIQUE.
 * Esta regra serve como placeholder para o padrão de validação.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteIdentificadorUnicoRule implements BusinessRule<AgenteDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AgenteIdentificadorUnicoRule.class);


    @Getter
    private final Translator translator;

    /**
     * @param translator Translator para mensagens i18n
     */
    public AgenteIdentificadorUnicoRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "AGENTE_RN001";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.RULE.IDENTIFICADOR_DUPLICADO + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.RULE.IDENTIFICADOR_DUPLICADO + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null || dto.getIdentificador() == null) {
            return;
        }

        // Validation is handled by database constraint (UNIQUE)
        // This rules is for documentation and future extensibility
        log.debug("Regra {} verificada para identificador: {}",
            getCode(), dto.getIdentificador());
    }
}
