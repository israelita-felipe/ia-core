package com.ia.core.security.model.role;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.SecurityModel;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.model.privilege.PrivilegeOperation;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;
/**
 * Classe que representa a entidade de domínio role privilege.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a RolePrivilege
 * dentro do sistema.
 *
 * @since 1.0
 */

@Entity
@Table(name = RolePrivilege.TABLE_NAME, schema = RolePrivilege.SCHEMA_NAME)
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class RolePrivilege
  extends BaseEntity {

  /** NOME DA TABELA */
  public static final String TABLE_NAME = SecurityModel.TABLE_PREFIX
      + "ROLE_PRIVILEGE";
  /** NOME DA TABELA */
  public static final String USER_PRIVILEGE_OPERATION_TABLE_NAME = SecurityModel.TABLE_PREFIX
      + "ROLE_PRIVILEGE_OPERATION";
  /** NOME DO SCHEMA */
  public static final String SCHEMA_NAME = SecurityModel.SCHEMA;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "privilege_id", referencedColumnName = "id")
  private Privilege privilege;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "role_id", referencedColumnName = "id")
  private Role role;

  @Default
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY,
             orphanRemoval = true)
  @JoinTable(name = USER_PRIVILEGE_OPERATION_TABLE_NAME,
             schema = SCHEMA_NAME,
             joinColumns = @JoinColumn(name = "ROLE_PRIVILEGE",
                                       referencedColumnName = "id"),
             inverseJoinColumns = @JoinColumn(name = "PRIVILEGE_OPERATION",
                                              referencedColumnName = "id"),
             uniqueConstraints = @UniqueConstraint(columnNames = {
                 "ROLE_PRIVILEGE", "PRIVILEGE_OPERATION" }))
  private Set<PrivilegeOperation> operations = new HashSet<>();

  /**
   * Retorna o conjunto de operações de privilégio.
   * <p>
   * <b>Security Note:</b> Retorna visão imutável. As operações de privilégio
   * são sensíveis e não devem ser modificadas externamente sem validação.
   *
   * @bugfix SECURITY: Retorna unmodifiableSet (era Set mutável exposto).
   *
   * @return conjunto imutável de operações
   */
  public Set<PrivilegeOperation> getOperations() {
    return java.util.Collections.unmodifiableSet(operations);
  }

}
