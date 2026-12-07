package com.ia.core.llm.service.agente.validators;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ServiceValidator;
import com.ia.core.service.validators.ValidatorScope;

import java.util.List;

/**
 * Validador para AgenteDTO.
 * <p>
 * Implementa as regras de validação específicas para o domínio de agentes,
 * incluindo validações de negócio via BusinessRules.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class AgenteValidator extends ServiceValidator<AgenteDTO> {

   /**
   * Construtor com tradutor e regras de negócio injetadas automaticamente pelo Spring.
   * Todas as regras anotadas com @ValidatorScope que implementam BusinessRule<AgenteDTO>
   * serão injetadas automaticamente.
   *
   * @param translator   tradutor para mensagens de validação
   * @param businessRules lista de regras de negócio injetadas pelo Spring
   */
  public AgenteValidator(Translator translator,
                         List<BusinessRule<AgenteDTO>> businessRules) {
    super(translator, businessRules);
  }
}
