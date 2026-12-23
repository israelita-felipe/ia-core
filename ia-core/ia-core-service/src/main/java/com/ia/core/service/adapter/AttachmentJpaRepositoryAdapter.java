package com.ia.core.service.attachment.adapter;

import com.ia.core.model.attachment.Attachment;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.service.attachment.AttachmentRepository;
import com.ia.core.service.attachment.port.AttachmentRepositoryPort;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para AttachmentRepositoryPort.
 * <p>
 * <strong>Não é um componente do container.</strong> Assim como
 * {@link AttachmentRepository}, esta classe é parametrizada pelo tipo concreto da entidade e deve
 * ser <strong>estendida pela aplicação hospedeira</strong>, que declara o componente (ou
 * repositório) com a sua entidade concreta.
 * </p>
 *
 * @param <T> tipo concreto da entidade de anexo
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AttachmentJpaRepositoryAdapter<T extends Attachment>
    implements AttachmentRepositoryPort {

    /**
     * Repositório JPA da entidade de anexo.
     */
    private final AttachmentRepository<T> jpaRepository;

    /**
     * Cria o adaptador associando o repositório JPA que atende a porta de persistência.
     *
     * @param jpaRepository repositório JPA da entidade
     */
    public AttachmentJpaRepositoryAdapter(AttachmentRepository<T> jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Attachment> findAll() {
        return List.copyOf(jpaRepository.findAll());
    }

    @Override
    public Optional<Attachment> findById(Long id) {
        return jpaRepository.findById(id).map(Attachment.class::cast);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Attachment save(Attachment entity) {
        return (Attachment) ((AttachmentRepository) jpaRepository).save(entity);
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

    @Override
    public Page<Attachment> findAll(SearchRequest request) {
        return jpaRepository.findAll(request).map(Attachment.class::cast);
    }

    @Override
    public int count(SearchRequest request) {
        return jpaRepository.count(request);
    }

    /**
     * Retorna o repositório JPA subjacente.
     *
     * @return AttachmentRepository JPA
     */
    public AttachmentRepository<T> getJpaRepository() {
        return jpaRepository;
    }

  @Override
  public List<Attachment> findByMediaType(String mediaType) {
    return jpaRepository.findByMediaType(mediaType).stream()
        .map(Attachment.class::cast)
        .toList();
  }
}
