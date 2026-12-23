package com.ia.core.security.service.model.user;

import com.ia.core.model.HasVersion;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.role.RolePrivilegeDTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.beans.Transient;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * DTO para entidade User.
 * <p>
 * Os contextos são definidos através da classe interna estática {@code CONTEXT},
 * seguindo o padrão ADR-040 (CAMPOS).
 *
 * @author Israel Araújo
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserDTO
    extends AbstractBaseEntityDTO<User> {
    /**
     * Serial UID
     */
    private static final long serialVersionUID = -19560738760061623L;
    /**
     * Nome do usuário
     */
    @NotNull(message = UserTranslator.VALIDATION.USER_NAME_REQUIRED)
    @Size(min = 3, max = 200, message = UserTranslator.VALIDATION.USER_NAME_SIZE)
    @LgpdPersonalData(description = "Nome do usuario", category = LgpdPersonalData.Category.IDENTIFICATION)
    private String userName;
    /**
     * Código do usuário
     */
    @NotBlank(message = UserTranslator.VALIDATION.USER_CODE_REQUIRED)
    @Size(min = 3, max = 50, message = UserTranslator.VALIDATION.USER_CODE_SIZE)
    @LgpdPersonalData(description = "Codigo do usuario", category = LgpdPersonalData.Category.IDENTIFICATION)
    private String userCode;

    /**
     * Email do usuário
     */
    @Email(message = UserTranslator.VALIDATION.EMAIL_INVALID)
    @NotBlank(message = UserTranslator.VALIDATION.EMAIL_REQUIRED)
    @LgpdPersonalData(description = "E-mail do usuario", category = LgpdPersonalData.Category.CONTACT)
    private String email;

    /**
     * Senha do usuário
     */
    @Size(min = 8, max = 100, message = UserTranslator.VALIDATION.PASSWORD_SIZE)
    @LgpdPersonalData(description = "Credencial de autenticacao", category = LgpdPersonalData.Category.ONLINE)
    private String password;
    @Default
    private boolean enabled = true;
    @Default
    private boolean accountNotExpired = true;
    @Default
    private boolean accountNotLocked = true;
    @Default
    private boolean credentialsNotExpired = true;
    @Default
    private Collection<UserPrivilegeDTO> privileges = new HashSet<>();
    @Default
    private Collection<UserRoleDTO> roles = new HashSet<>();

    /**
     * @return search request
     */
    public static final SearchRequestDTO getSearchRequest() {
        return new UserSearchRequestDTO();
    }

    /**
     * @return propriedades disponíveis para filtro
     */
    public static Set<String> propertyFilters() {
        return Set.of(CAMPOS.USER_NAME, CAMPOS.USER_CODE);
    }

    @Override
    public UserDTO cloneObject() {
        return toBuilder()
            .privileges(privileges != null ? new HashSet<>(getPrivileges().stream()
                .filter(Objects::nonNull)
                .map(UserPrivilegeDTO::cloneObject).toList()) : new HashSet<>())
            .roles(roles != null ? new HashSet<>(getRoles().stream()
                .filter(Objects::nonNull)
                .map(UserRoleDTO::cloneObject).toList()) : new HashSet<>())
            .build();
    }

    @Override
    public UserDTO copyObject() {
        return toBuilder().id(null).version(HasVersion.DEFAULT_VERSION)
            .privileges(privileges != null ? new HashSet<>(getPrivileges().stream()
                .filter(Objects::nonNull)
                .map(UserPrivilegeDTO::copyObject).toList()) : new HashSet<>())
            .roles(roles != null ? new HashSet<>(getRoles().stream()
                .filter(Objects::nonNull)
                .map(UserRoleDTO::copyObject).toList()) : new HashSet<>())
            .build();
    }

    /**
     * @return all privileges
     */
    @Transient
    public Collection<PrivilegeDTO> getAllPrivileges() {
        if (privileges == null && roles == null) {
            return Collections.emptySet();
        }
        Stream.Builder<PrivilegeDTO> builder = Stream.builder();
        if (privileges != null) {
            privileges.stream()
                .filter(Objects::nonNull)
                .map(UserPrivilegeDTO::getPrivilege)
                .filter(Objects::nonNull)
                .forEach(builder::add);
        }
        if (roles != null) {
            roles.stream()
                .filter(Objects::nonNull)
                .flatMap(role -> role.getPrivileges() != null
                    ? role.getPrivileges().stream()
                    : Stream.empty())
                .filter(Objects::nonNull)
                .map(RolePrivilegeDTO::getPrivilege)
                .filter(Objects::nonNull)
                .forEach(builder::add);
        }
        return builder.build().collect(Collectors.toSet());
    }


    @Override
    public String toString() {
        return String.format("%s (%s)", userName, userCode);
    }

    @SuppressWarnings("javadoc")
    public static class CAMPOS
        extends AbstractBaseEntityDTO.CAMPOS {
        public static final String USER_NAME = "userName";
        public static final String USER_CODE = "userCode";
        public static final String PASSWORD = "password";
        public static final String ENABLED = "enabled";
        public static final String ACCOUNT_NOT_EXPIRED = "accountNotExpired";
        public static final String ACCOUNT_NOT_LOCKED = "accountNotLocked";
        public static final String CREDENTIALS_NOT_EXPIRED = "credentialsNotExpired";
        public static final String PRIVILEGES = "privileges";
        public static final String ROLES = "roles";
    }
}
