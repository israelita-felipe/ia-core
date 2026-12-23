package com.ia.core.communication.service.grupocontato.adapter;

import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.service.grupocontato.GrupoContatoRepository;
import com.ia.core.communication.service.grupocontato.port.GrupoContatoRepositoryPort;
import com.ia.core.service.adapter.AbstractJpaRepositoryAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para GrupoContatoRepositoryPort.
 * <p>
 * Implementa a porta de persistência usando Spring Data JPA.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ConditionalOnClass(JpaRepository.class)
@Component
public class GrupoContatoJpaRepositoryAdapter
    extends AbstractJpaRepositoryAdapter<GrupoContato, GrupoContatoRepository>
    implements GrupoContatoRepositoryPort {

    private final GrupoContatoRepository jpaRepository;

    public GrupoContatoJpaRepositoryAdapter(GrupoContatoRepository jpaRepository) {
        super(jpaRepository);
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<GrupoContato> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<GrupoContato> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public GrupoContato save(GrupoContato entity) {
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
    public GrupoContatoRepository getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public Optional<GrupoContato> findByNome(String nome) {
    return jpaRepository.findByNome(nome);
  }

  @Override
  public List<GrupoContato> findAtivos() {
    return jpaRepository.findByAtivoTrue();
  }
}
