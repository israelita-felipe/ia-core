package com.ia.core.communication.service.mensagem.port;

import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.service.port.RepositoryPort;

/**
 * Porta de persistência para Mensagem.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Mensagem,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface MensagemRepositoryPort extends RepositoryPort<Mensagem, Long> {

}
