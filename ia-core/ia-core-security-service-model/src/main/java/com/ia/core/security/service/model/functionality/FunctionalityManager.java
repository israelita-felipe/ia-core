package com.ia.core.security.service.model.functionality;

import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.privilege.PrivilegeType;

import java.util.HashSet;
import java.util.Set;

/**
 * Gerenciador de funcionalidades do sistema.
 * <p>
 * Responsável por gerenciar o registro e recuperação de funcionalidades
 * associadas aos serviços que implementam interfaces com capacidades.
 *
 * @author Israel Araújo
 * @see Functionality
 * @since 1.0.0
 */
public interface FunctionalityManager {

    /**
     * Combina funcionalidades de múltiplos fornecedores.
     *
     * @param suppliers fornecedores que fornecem conjuntos de funcionalidades
     * @return conjunto combinado de funcionalidades
     */
    public static Set<Functionality> combine(java.util.function.Supplier<Set<Functionality>>... suppliers) {
        Set<Functionality> result = new HashSet<>();
        for (java.util.function.Supplier<Set<Functionality>> supplier : suppliers) {
            result.addAll(supplier.get());
        }
        return result;
    }

    /**
     * Adiciona uma funcionalidade ao gerenciador.
     *
     * @param functionality a funcionalidade a ser adicionada
     */
    void addFunctionality(Functionality functionality);

    /**
     * Adiciona funcionalidade a partir de um serviço que a implementa.
     *
     * @param service o serviço com a funcionalidade
     * @return a funcionalidade adicionada
     */
    default Functionality addFunctionality(HasFunctionality service) {
        return addFunctionality(service.getFunctionalityTypeName(),
            PrivilegeType.SYSTEM);
    }

    /**
     * Cria e adiciona uma funcionalidade com os parâmetros especificados.
     *
     * @param name nome da funcionalidade
     * @param type tipo do privilégio
     * @return a funcionalidade criada e adicionada
     */
    default Functionality addFunctionality(String name, PrivilegeType type) {
        Functionality functionality = new Functionality() {


            @Override
            public PrivilegeType getType() {
                return type;
            }

            @Override
            public String getName() {
                return name;
            }
        };
        addFunctionality(functionality);
        return functionality;
    }

}
