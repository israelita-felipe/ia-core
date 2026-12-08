package com.ia.core.communication.service.grupocontato.rules;

import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoTranslator;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.Severity;
import com.ia.core.service.validators.ValidationError;
import com.ia.core.service.validators.ValidationResult;
import com.ia.core.service.validators.ValidatorScope;
import lombok.Getter;
/**
 * Regra de negócio: Nome do grupo de contatos é obrigatório.
 * <p>
 * Código: GRUPO_CONTATO_RN001
 * </p>
 * <p>
 * O nome do grupo de contatos (nome) é obrigatório para identificação.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class GrupoContatoNomeObrigatorioRule implements BusinessRule<GrupoContatoDTO> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GrupoContatoNomeObrigatorioRule.class);


    @Getter
    private final Translator translator;

    /**
     * @param translator Translator para mensagens i18n
     */
    public GrupoContatoNomeObrigatorioRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "GRUPO_CONTATO_RN001";
    }

    @Override
    public String getName() {
        return translator.getTranslation(GrupoContatoTranslator.VALIDATION.NOME_NOT_BLANK + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(GrupoContatoTranslator.VALIDATION.NOME_NOT_BLANK + ".description");
    }

    @Override
    public void validate(GrupoContatoDTO dto, ValidationResult result) {
        if (dto == null || dto.getNome() == null || dto.getNome().trim().isEmpty()) {
            result.addError(new ValidationError(
                GrupoContatoDTO.CAMPOS.NOME,
                translator.getTranslation(GrupoContatoTranslator.VALIDATION.NOME_NOT_BLANK),
                Severity.ERROR,
                null));
            return;
        }

        log.debug("Regra {} verificada para nome: {}",
            getCode(), dto.getNome());
    }
}