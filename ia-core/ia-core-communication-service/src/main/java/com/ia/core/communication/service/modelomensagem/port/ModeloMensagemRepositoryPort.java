package com.ia.core.communication.service.modelomensagem.port;

import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.service.port.RepositoryPort;

/**
 * Porta de persistência para ModeloMensagem.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de ModeloMensagem,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface ModeloMensagemRepositoryPort extends RepositoryPort<ModeloMensagem, Long> {

}
