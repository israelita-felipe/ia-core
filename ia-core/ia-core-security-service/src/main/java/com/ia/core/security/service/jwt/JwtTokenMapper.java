package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.service.model.jwt.JwtTokenDTO;
import com.ia.core.service.mapper.BaseEntityMapper;
import org.mapstruct.Mapper;

/**
 * {@link Mapper} bidirecional entre {@link JwtTokenRecord} e {@link JwtTokenDTO}
 * utilizando MapStruct.
 * <p>
 * Segue o padrão estabelecido por {@code PrivilegeMapper}: interface Spring
 * que estende {@link BaseEntityMapper}, sem implementação manual.
 *
 * @author Israel Araújo
 * @see JwtTokenRecord
 * @see JwtTokenDTO
 * @since 1.0.0
 */
@Mapper(componentModel = "spring")
public interface JwtTokenMapper
    extends BaseEntityMapper<JwtTokenRecord, JwtTokenDTO> {
}
