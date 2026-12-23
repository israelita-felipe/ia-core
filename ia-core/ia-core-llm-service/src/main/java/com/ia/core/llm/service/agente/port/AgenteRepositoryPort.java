package com.ia.core.llm.service.agente.port;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para Agente.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Agente,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AgenteRepositoryPort extends RepositoryPort<Agente, Long> {

    Optional<Agente> findByIdentificador(String identificador);
    List<Agente> findAtivos();
}
