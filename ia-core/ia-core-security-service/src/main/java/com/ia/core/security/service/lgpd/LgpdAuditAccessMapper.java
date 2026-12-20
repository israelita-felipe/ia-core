package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.service.mapper.BaseEntityMapper;
import org.mapstruct.Mapper;

/**
 * {@link Mapper} de {@link LgpdAuditAccess} para {@link LgpdAuditAccessDTO}
 *
 * @author Israel Araújo
 */
@Mapper(componentModel = "spring")
public interface LgpdAuditAccessMapper
  extends BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO> {

}