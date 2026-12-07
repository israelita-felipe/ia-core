package com.ia.core.security.service.user.validators;

import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ServiceValidator;
import com.ia.core.service.validators.ValidatorScope;

import java.util.List;

/**
 * Validador para UserDTO.
 * <p>
 * Implementa as regras de validação específicas para o domínio de usuários,
 * incluindo validações de negócio via BusinessRules.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class UserValidator extends ServiceValidator<UserDTO> {

   /**
   * Construtor com tradutor e regras de negócio injetadas automaticamente pelo Spring.
   * Todas as regras anotadas com @ValidatorScope que implementam BusinessRule<UserDTO>
   * serão injetadas automaticamente.
   *
   * @param translator   tradutor para mensagens de validação
   * @param businessRules lista de regras de negócio injetadas pelo Spring
   */
  public UserValidator(Translator translator,
                       List<BusinessRule<UserDTO>> businessRules) {
    super(translator, businessRules);
  }
}
