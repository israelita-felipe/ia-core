package com.ia.core.view.components.attachment;

import com.ia.core.service.attachment.dto.AttachmentDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.view.manager.DefaultBaseManager;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import java.util.Base64;
import java.util.UUID;

/**
 * Serviço para anexos
 *
 * @param <T> Tipo do anexo
 * @author Israel Araújo
 */
public class AttachmentManager<T extends AttachmentDTO<?>>
    extends DefaultBaseManager<T> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AttachmentManager.class);


    /**
     * @param config {@link DefaultBaseManagerConfig}
     */
    public AttachmentManager(DefaultBaseManagerConfig<T> config) {
        super(config);
    }

    /**
     * Realiza o download de um arquivo
     *
     * @param id {@link UUID} do arquivo
     * @return byte[] do conteúdo do arquivo
     * @throws ServiceException caso ocorra alguma exceção ao recuperar o arquivo
     */
    public byte[] download(Long id)
        throws ServiceException {
        return getUseCase().download(id);
    }

    /**
     * Executa carregar.
     *
     * @param object objeto
     * @return carregar
     */
    public T load(T object)
        throws ServiceException {
        try {
            byte[] content = download(object.getId());
            object.setContent(Base64.getEncoder().encodeToString(content));
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
        }
        return object;
    }

    @Override
    public AttachmentUseCase<T> getUseCase() {
        return (AttachmentUseCase<T>) super.getUseCase();
    }
}
