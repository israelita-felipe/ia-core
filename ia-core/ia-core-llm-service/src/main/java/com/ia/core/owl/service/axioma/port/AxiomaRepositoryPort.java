package com.ia.core.owl.service.axioma.port;

import com.ia.core.owl.model.axiom.Axioma;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;

/**
 * Porta de persistência para Axioma.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Axioma,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AxiomaRepositoryPort extends RepositoryPort<Axioma, Long> {

    List<Axioma> findAtivos();
}
