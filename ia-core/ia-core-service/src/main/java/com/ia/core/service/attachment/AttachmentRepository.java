package com.ia.core.service.attachment;

import com.ia.core.model.attachment.Attachment;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.data.repository.NoRepositoryBean;
import java.util.List;

/**
 * @author Israel Araújo
 * @param <T> Tipo do anexo.
 */
/**
 * Classe que representa o acesso a dados de attachment.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a AttachmentRepository
 * dentro do sistema.
 *
 * @since 1.0
 */
@NoRepositoryBean
public interface AttachmentRepository<T extends Attachment>
  extends BaseEntityRepository<T> {


  List<T> findByMediaType(String mediaType);
}
