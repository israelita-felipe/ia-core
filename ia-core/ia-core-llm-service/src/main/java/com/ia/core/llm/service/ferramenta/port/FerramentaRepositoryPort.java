package com.ia.core.llm.service.ferramenta.port;

import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.service.port.RepositoryPort;

/**
 * Porta de persistência para Ferramenta.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Ferramenta,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface FerramentaRepositoryPort extends RepositoryPort<Ferramenta, Long> {

}
