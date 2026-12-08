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
 * Regra de negócio: Endpoint ACP obrigatório quando agente ativo e ACP solicitado.
 * <p>
 * Código: LLM_ACP_004
 * </p>
 * <p>
 * Quando o agente está ativo para execução ({@code ativo == true}) e a
 * comunicação via ACP está solicitada (qualquer campo ACP preenchido),
 * o campo {@code acpBaseUrl} deve estar preenchido (não nulo nem vazio).
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteEndpointAcpObrigatorioRule implements BusinessRule<AgenteDTO> {

    @Getter
    private final Translator translator;

    public AgenteEndpointAcpObrigatorioRule(Translator translator) {
        this.translator = translator;
    }

    @Override
    public String getCode() {
        return "LLM_ACP_004";
    }

    @Override
    public String getName() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_004_BASE_URL_OBRIGATORIO + ".name");
    }

    @Override
    public String getDescription() {
        return translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_004_BASE_URL_OBRIGATORIO + ".description");
    }

    @Override
    public void validate(AgenteDTO dto, ValidationResult result) {
        if (dto == null) {
            return;
        }

        Boolean ativo = dto.getAtivo();
        if (ativo == null || !ativo) {
            return;
        }

        boolean acpSolicitado = isAcpSolicitado(dto);
        if (!acpSolicitado) {
            return;
        }

        String baseUrl = dto.getAcpBaseUrl();
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            result.addError(new ValidationError(
                AgenteDTO.CAMPOS.ACP_BASE_URL,
                translator.getTranslation(AgenteTranslator.VALIDATION.LLM_ACP_004_BASE_URL_OBRIGATORIO),
                Severity.ERROR,
                null));
        }
    }

    private boolean isAcpSolicitado(AgenteDTO dto) {
        return dto.getAcpProvider() != null && !dto.getAcpProvider().trim().isEmpty()
            || dto.getAcpApiType() != null && !dto.getAcpApiType().trim().isEmpty()
            || dto.getAcpBaseUrl() != null && !dto.getAcpBaseUrl().trim().isEmpty()
            || dto.getAcpModel() != null && !dto.getAcpModel().trim().isEmpty()
            || dto.getAcpSessionMode() != null && !dto.getAcpSessionMode().trim().isEmpty()
            || dto.getAcpApiKey() != null && !dto.getAcpApiKey().trim().isEmpty();
    }
}
