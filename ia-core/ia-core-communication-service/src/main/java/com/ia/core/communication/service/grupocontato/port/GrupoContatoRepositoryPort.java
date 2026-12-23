package com.ia.core.communication.service.grupocontato.port;

import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para GrupoContato.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de GrupoContato,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface GrupoContatoRepositoryPort extends RepositoryPort<GrupoContato, Long> {


  Optional<GrupoContato> findByNome(String nome);
  List<GrupoContato> findAtivos();
}
