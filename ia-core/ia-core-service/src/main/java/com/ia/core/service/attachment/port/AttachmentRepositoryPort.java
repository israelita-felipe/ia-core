package com.ia.core.service.attachment.port;

import com.ia.core.model.attachment.Attachment;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;

/**
 * Porta de persistência para Attachment.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Attachment,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AttachmentRepositoryPort extends RepositoryPort<Attachment, Long> {


  List<Attachment> findByMediaType(String mediaType);
}
