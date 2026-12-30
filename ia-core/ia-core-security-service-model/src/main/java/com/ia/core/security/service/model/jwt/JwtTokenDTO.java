package com.ia.core.security.service.model.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.service.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.Instant;

/**
 * DTO (Data Transfer Object) para representar um registro de token JWT.
 * <p>
 * Utilizado para transferir dados de token entre as camadas de serviço e
 * apresentação, sem expor a entidade JPA {@link JwtTokenRecord}.
 *
 * @author Israel Araújo
 * @see JwtTokenRecord
 * @see JwtTokenStatus
 * @since 1.0.0
 */
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class JwtTokenDTO
    implements DTO<JwtTokenRecord>, Serializable {

    private static final long serialVersionUID = 1L;

    private String jti;
    private String sub;
    private String clientId;
    private String tipo;
    private Instant iat;
    private Instant exp;
    private JwtTokenStatus status;
    private Instant revokedAt;
    private String revokedReason;
    private String revokedBy;

    @Override
    public JwtTokenDTO cloneObject() {
        return toBuilder().build();
    }
}
