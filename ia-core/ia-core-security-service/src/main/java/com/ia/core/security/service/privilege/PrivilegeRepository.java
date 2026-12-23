package com.ia.core.security.service.privilege;

import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import com.ia.core.security.model.privilege.PrivilegeType;

/**
 * Repositório para acesso a dados de privilege.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a PrivilegeRepository
 * dentro do sistema.
 *
 * @since 1.0
 */
public interface PrivilegeRepository
    extends BaseEntityRepository<Privilege> {

    /**
     * Verifica se existe um privilégio com mesmo nome
     *
     * @param name nome
     * @return <code>true</code> se existir privilégio com mesmo nome.
     */
    @Query("select count(p) > 0 from Privilege p where p.name = :name")
    boolean existsByName(@Param("name") String name);

    /**
     * Recupera todos os valores de contexto de operação de privilégio para um usuário.
     * <p>
     * A consulta navega por dois caminhos possíveis:
     * 1. User -> UserPrivilege -> PrivilegeOperation -> PrivilegeOperationContext.values
     * 2. User -> Role -> RolePrivilege -> PrivilegeOperation -> PrivilegeOperationContext.values
     *
     * @param userCode código do usuário
     * @return lista de valores de contexto
     */
    @Query("select distinct v from PrivilegeOperationContext poc " +
        "join poc.values v " +
        "join poc.privilegeOperation po " +
        "where po in (" +
        "select po2 from User u " +
        "join u.privileges up " +
        "join up.operations po2 " +
        "where u.userCode = :userCode and up.privilege.name = :contextName" +
        ") " +
        "or po in (" +
        "select po3 from User u " +
        "join u.roles r " +
        "join r.privileges rp " +
        "join rp.operations po3 " +
        "where u.userCode = :userCode and rp.privilege.name = :contextName" +
        ")")
    List<String> loadAllContextValueByUserName(@Param("userCode") String userCode, @Param("contextName") String contextName);

    List<Privilege> findByType(PrivilegeType type);
}
