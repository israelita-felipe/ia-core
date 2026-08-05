package com.ia.core.security.service.model.authorization;

import com.ia.core.security.model.functionality.Operation;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.service.dto.request.SearchRequestDTO;

import java.util.Collection;
import java.util.Objects;

/**
 * Interface que define o contrato para autorização de segurança central.
 * <p>
 * Responsável por verificar se um usuário tem permissão para realizar
 * operações específicas com base em funcionalidades, contextos e privilégios.
 *
 * @author Israel Araújo
 * @see HasFunctionality
 * @since 1.0.0
 */
public interface CoreSecurityAuthorizationManager {

    /**
     * Verifica se o usuário pode criar.
     */
    default boolean canCreate(HasFunctionality root, Object object) {
        return isCreateEnabled() || check(root, OperationEnum.CREATE, object);
    }

    /**
     * Verifica se o usuário pode deletar.
     */
    default boolean canDelete(HasFunctionality root, Object object) {
        return isDeleteEnabled() || check(root, OperationEnum.DELETE, object);
    }

    /**
     * Verifica se o usuário pode ler.
     */
    default boolean canRead(HasFunctionality root, Object object) {
        return isReadEnabled() || check(root, OperationEnum.READ, object);
    }

    /**
     * Verifica se o usuário pode atualizar.
     */
    default boolean canUpdate(HasFunctionality root, Object object) {
        return isUpdateEnabled() || check(root, OperationEnum.UPDATE, object);
    }

    default void createContext(String contextName, SearchRequestDTO request) {

    }

    /**
     * Verifica permissão baseado em funcionalidade.
     */
    default boolean check(HasFunctionality root, Operation operation,
                          Object object) {
        if (isEnabledAll()) {
            return true;
        }
        final String name = root.getFunctionalityTypeName();
        boolean hasAuthority = getCurrentRoles().roles().stream()
            .anyMatch(authority -> Objects.equals(name, authority));
        return hasAuthority;
    }

    /**
     * Habilita todas as operações.
     */
    default void enableAll(boolean enabled) {
        setReadEnabled(enabled);
        setUpdateEnabled(enabled);
        setDeleteEnabled(enabled);
        setCreateEnabled(enabled);
    }

    HasRoles getCurrentRoles();

    boolean isCreateEnabled();

    void setCreateEnabled(boolean createEnabled);

    boolean isDeleteEnabled();

    void setDeleteEnabled(boolean deleteEnabled);

    boolean isReadEnabled();

    void setReadEnabled(boolean readEnabled);

    boolean isUpdateEnabled();

    void setUpdateEnabled(boolean updateEnabled);

    /**
     * Verifica se todas as operações estão habilitadas.
     */
    default boolean isEnabledAll() {
        return isUpdateEnabled() && isCreateEnabled() && isDeleteEnabled()
            && isReadEnabled();
    }

    /**
     * Interface para obtenção de papéis do usuário.
     */
    interface HasRoles {
        Collection<String> roles();
    }

}
