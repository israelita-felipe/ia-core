package com.ia.core.communication.service.contatomensagem.port;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;

/**
 * Porta de persistência para ContatoMensagem.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de ContatoMensagem,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface ContatoMensagemRepositoryPort extends RepositoryPort<ContatoMensagem, Long> {


  List<ContatoMensagem> findByGrupoContato(Long grupoContatoId);
}
