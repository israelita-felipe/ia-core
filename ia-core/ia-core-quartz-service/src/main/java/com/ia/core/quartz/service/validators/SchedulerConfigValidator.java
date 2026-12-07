package com.ia.core.quartz.service.validators;

import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ServiceValidator;
import com.ia.core.service.validators.ValidatorScope;

import java.util.List;

/**
 * Validador para SchedulerConfigDTO.
 * <p>
 * Implementa as regras de validação específicas para o domínio de configuração
 * de scheduler, incluindo validações de negócio via BusinessRules.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ValidatorScope
public class SchedulerConfigValidator extends ServiceValidator<SchedulerConfigDTO> {

   /**
   * Construtor com tradutor e regras de negócio injetadas automaticamente pelo Spring.
   * Todas as regras anotadas com @ValidatorScope que implementam BusinessRule<SchedulerConfigDTO>
   * serão injetadas automaticamente.
   *
   * @param translator   tradutor para mensagens de validação
   * @param businessRules lista de regras de negócio injetadas pelo Spring
   */
  public SchedulerConfigValidator(Translator translator,
                                 List<BusinessRule<SchedulerConfigDTO>> businessRules) {
    super(translator, businessRules);
  }
}
