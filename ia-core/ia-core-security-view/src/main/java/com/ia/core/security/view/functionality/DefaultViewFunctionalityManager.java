package com.ia.core.security.view.functionality;

import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.view.exception.ValidationException;
import java.util.Collection;

/**
 * @author Israel Araújo
 */
public class DefaultViewFunctionalityManager
    implements FunctionalityManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DefaultViewFunctionalityManager.class);


    /**
     * Servico de privilégios.
     */
    private final PrivilegeManager privilegeService;

    /**
     * Mapper de funcionalidade
     */
    private final FunctionalityMapper functionalityMapper;

    /**
     * @param privilegeService
     * @param hasFunctionalities
     * @param functionalityMapper
     */
    public DefaultViewFunctionalityManager(PrivilegeManager privilegeService,
                                           Collection<HasFunctionality> hasFunctionalities,
                                           FunctionalityMapper functionalityMapper) {
        super();
        this.privilegeService = privilegeService;
        this.functionalityMapper = functionalityMapper;
        registryFunctionalities(hasFunctionalities);
    }

    @Override
    public void addFunctionality(Functionality functionality) {
        if (!privilegeService.existsByName(functionality.getName())) {
            try {
                privilegeService.save(PrivilegeDTO.builder()
                    .type(functionality.getType()).name(functionality.getName())
                    .build());
            } catch (ValidationException e) {
                log.error("Validation error saving privilege: {}", e.getLocalizedMessage(), e);
            }
        }
    }


    /**
     * Executa registro functionalities.
     *
     * @param services parâmetro services
     */
    public void registryFunctionalities(Collection<HasFunctionality> services) {
        log.info("Registrando as funcionalidades");
        if (services == null) {
            log.warn("Coleção de serviços é null, não há funcionalidades para registrar");
            return;
        }
        services.forEach(service -> {
            if (service != null) {
                service.registryFunctionalities(this);
            }
        });
    }
}
