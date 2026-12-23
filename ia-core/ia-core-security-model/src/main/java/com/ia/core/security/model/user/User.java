package com.ia.core.security.model.user;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.SecurityModel;
import com.ia.core.security.model.role.Role;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;

import java.util.Collection;
import java.util.HashSet;

/**
 * Classe que representa a entidade de domínio user.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a User
 * dentro do sistema.
 *
 * @since 1.0
 */

@Entity
@Table(name = User.TABLE_NAME, schema = User.SCHEMA_NAME)
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class User
    extends BaseEntity {

    /**
     * NOME DA TABELA
     */
    public static final String TABLE_NAME = SecurityModel.TABLE_PREFIX
        + "USER";
    /**
     * NOME DO SCHEMA
     */
    public static final String SCHEMA_NAME = SecurityModel.SCHEMA;
    @Column(name = "account_not_expired", length = 1, nullable = false)
    @Builder.Default
    protected boolean accountNotExpired = true;
    @Column(name = "account_not_locked", length = 1, nullable = false)
    @Builder.Default
    protected boolean accountNotLocked = false;
    @Column(name = "credentials_not_expired", length = 1, nullable = false)
    @Builder.Default
    protected boolean credentialsNotExpired = true;
    @Column(name = "user_name", length = 500, nullable = false)
    private String userName;
    @Column(name = "user_code", length = 500, nullable = false)
    private String userCode;
    @Column(name = "password", length = 500, nullable = true)
    private String password;
    @Column(name = "enabled", length = 1, nullable = false)
    private boolean enabled;
    @Default
    @ManyToMany
    @JoinTable(name = SecurityModel.TABLE_PREFIX + "users_roles",
        schema = SCHEMA_NAME,
        joinColumns = @JoinColumn(name = "user_id",
            referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(name = "role_id",
            referencedColumnName = "id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {
            "user_id", "role_id"}))
    private Collection<Role> roles = new HashSet<>();

    @Default
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY,
        mappedBy = "user", orphanRemoval = true)
    private Collection<UserPrivilege> privileges = new HashSet<>();

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("User [");
        if (userName != null) {
            builder.append("userName=");
            builder.append(userName);
            builder.append(", ");
        }
        if (userCode != null) {
            builder.append("userCode=");
            builder.append(userCode);
            builder.append(", ");
        }
        builder.append("enabled=");
        builder.append(enabled);
        builder.append(", accountNotExpired=");
        builder.append(accountNotExpired);
        builder.append(", accountNotLocked=");
        builder.append(accountNotLocked);
        builder.append(", credentialsNotExpired=");
        builder.append(credentialsNotExpired);
        builder.append("]");
        return builder.toString();
    }
}
