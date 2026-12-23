package com.ia.core.communication.service.contatomensagem.adapter;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemRepository;
import com.ia.core.communication.service.contatomensagem.port.ContatoMensagemRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para ContatoMensagemRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class ContatoMensagemJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<ContatoMensagem, ContatoMensagemRepository>
    implements ContatoMensagemRepositoryPort {

    private final ContatoMensagemRepository jpaRepository;

    public ContatoMensagemJpaRepositoryAdapter(ContatoMensagemRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<ContatoMensagem> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<ContatoMensagem> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public ContatoMensagem save(ContatoMensagem entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    /**
     * Retorna o repositório JPA subjacente.
     *
     * @return repositório JPA
     */
    public ContatoMensagemRepository getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public List<ContatoMensagem> findByGrupoContato(Long grupoContatoId) {
    return jpaRepository.findByGrupoContatoId(grupoContatoId);
  }
}
