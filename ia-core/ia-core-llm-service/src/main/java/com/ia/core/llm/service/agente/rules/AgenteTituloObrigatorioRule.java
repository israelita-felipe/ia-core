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
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
/**
 * Regra de negócio: Título do agente é obrigatório.
 * <p>
 * Código: AGENTE_RN002
 * </p>
 * <p>
 * O título do agente (titulo) é obrigatório para identificação na UI.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
@Slf4j
@RequiredArgsConstructor
public class AgenteTituloObrigatorioRule implements BusinessRule<AgenteDTO> {


    @Getter
    private final Translator translator;

    @Override
    public String getCode() {
        return "AGENTE_RN002";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.TITULO_REQUIRED + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.TITULO_REQUIRED + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null || dto.getTitulo() == null || dto.getTitulo().trim().isEmpty()) {
            result.addError(new ValidationError(
                AgenteDTO.CAMPOS.TITULO,
                translator.getTranslation(AgenteTranslator.VALIDATION.TITULO_REQUIRED),
                Severity.ERROR,
                null));
            return;
        }

        log.debug("Regra {} verificada para titulo: {}",
            getCode(), dto.getTitulo());
    }
}