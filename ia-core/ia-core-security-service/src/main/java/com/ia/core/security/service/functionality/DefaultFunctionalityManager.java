package com.ia.core.security.service.functionality;

import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.service.model.functionality.FunctionalityManager;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;
import java.util.Collection;

/**
 * @author Israel Araújo
 */
public class DefaultFunctionalityManager
    implements FunctionalityManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DefaultFunctionalityManager.class);


    /**
     * Serviço de privilégios
     */
    private final PrivilegeRepositoryPort privilegeRepository;

    /**
     * Mapper de funcionalidade
     */
    private final FunctionalityMapper functionalityMapper;

    /**
     * @param privilegeService
     * @param services
     * @param functionalityMapper
     */
    public DefaultFunctionalityManager(PrivilegeRepositoryPort privilegeService,
                                       Collection<HasFunctionality> services,
                                       FunctionalityMapper functionalityMapper) {
        super();
        this.privilegeRepository = privilegeService;
        this.functionalityMapper = functionalityMapper;
        registryFunctionalities(services);
    }

    @Override
    public void addFunctionality(Functionality functionality) {
        if (!privilegeRepository.existsByName(functionality.getName())) {
            try {
                privilegeRepository.save(Privilege.builder()
                    .name(functionality.getName()).type(functionality.getType())
                    .build());
            } catch (org.springframework.dao.DataAccessException e) {
                log.error("Failed to save privilege: {}", e.getLocalizedMessage(), e);
            }
        }
    }


    /**
     * @param services Registra uma coleção de funcionalidades
     */
    public void registryFunctionalities(Collection<HasFunctionality> services) {
        log.debug("Registrando as funcionalidades");
        if (services == null) {
            return;
        }
        services.forEach(service -> {
            if (service != null) {
                service.registryFunctionalities(this);
            }
        });
    }

}
