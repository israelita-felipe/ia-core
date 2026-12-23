package com.ia.core.communication.service.mensagem.adapter;

import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.service.mensagem.MensagemRepository;
import com.ia.core.communication.service.mensagem.port.MensagemRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.model.mensagem.StatusMensagem;

/**
 * Adaptador JPA para MensagemRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class MensagemJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<Mensagem, MensagemRepository>
    implements MensagemRepositoryPort {

    private final MensagemRepository jpaRepository;

    public MensagemJpaRepositoryAdapter(MensagemRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Mensagem> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<Mensagem> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Mensagem save(Mensagem entity) {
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
    public MensagemRepository getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public List<Mensagem> findByTipoCanal(TipoCanal tipoCanal) {
    return jpaRepository.findByTipoCanal(tipoCanal);
  }

  @Override
  public List<Mensagem> findByStatus(StatusMensagem status) {
    return jpaRepository.findByStatusMensagem(status);
  }

  @Override
  public Optional<Mensagem> findByIdExterno(String idExterno) {
    return jpaRepository.findByIdExterno(idExterno);
  }
}
