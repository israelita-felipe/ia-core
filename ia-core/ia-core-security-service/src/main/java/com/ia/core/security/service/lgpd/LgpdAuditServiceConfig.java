package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.service.DefaultCrudBaseServiceConfig;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Configuração de injeção de dependência para LgpdAuditService.
 * <p>
 * Este serviço NÃO deve ser auditado (evita recursão infinita),
 * por isso não estende os serviços seguros (CrudSecuredBaseService).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class LgpdAuditServiceConfig
  extends DefaultCrudBaseServiceConfig<LgpdAuditAccess, LgpdAuditAccessDTO> {

  public LgpdAuditServiceConfig(LgpdAuditAccessRepositoryPort repository,
                                BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO> mapper,
                                SearchRequestMapper searchRequestMapper,
                                Translator translator,
                                List<IServiceValidator<LgpdAuditAccessDTO>> validators) {
    super(repository, mapper, searchRequestMapper, translator, validators);
  }
}