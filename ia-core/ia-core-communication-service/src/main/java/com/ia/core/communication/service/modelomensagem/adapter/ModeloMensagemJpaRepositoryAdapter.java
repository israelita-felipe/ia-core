package com.ia.core.communication.service.modelomensagem.adapter;

import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.service.modelomensagem.ModeloMensagemRepository;
import com.ia.core.communication.service.modelomensagem.port.ModeloMensagemRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para ModeloMensagemRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class ModeloMensagemJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<ModeloMensagem, ModeloMensagemRepository>
    implements ModeloMensagemRepositoryPort {

    private final ModeloMensagemRepository jpaRepository;

    public ModeloMensagemJpaRepositoryAdapter(ModeloMensagemRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<ModeloMensagem> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<ModeloMensagem> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public ModeloMensagem save(ModeloMensagem entity) {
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
    public ModeloMensagemRepository getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public Optional<ModeloMensagem> findByNome(String nome) {
    return jpaRepository.findByNome(nome);
  }

  @Override
  public List<ModeloMensagem> findAtivos() {
    return jpaRepository.findByAtivoTrue();
  }
}
