package com.ia.core.view.components.attachment;

import com.ia.core.service.attachment.dto.AttachmentDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.usecase.ValidationUseCase;
import feign.Response;
import org.springframework.data.domain.Page;

import java.io.IOException;
import java.util.Collection;
import java.io.InputStream;

/**
 * Adapter que implementa o {@link AttachmentUseCase} delegando ao
 * {@link AttachmentClient}.
 *
 * @param <T> Tipo do anexo
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AttachmentUseCaseAdapter<T extends AttachmentDTO<?>>
  implements AttachmentUseCase<T>, ValidationUseCase<T> {

  private final AttachmentClient<T> client;

  /**
   * @param client cliente de anexos
   */
  public AttachmentUseCaseAdapter(AttachmentClient<T> client) {
    this.client = client;
  }

  @Override
  public T save(T toSave) {
    return client.save(toSave);
  }

  @Override
  public void delete(Long id) {
    client.delete(id);
  }

  @Override
  public int count(SearchRequestDTO requestDTO) {
    return client.count(requestDTO);
  }

  @Override
  public T find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<T> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public byte[] download(Long id) {
    ServiceException serviceException = new ServiceException();
    try {
      Response response = client.download(id.toString());
      if (response.status() == 200 && response.body() != null) {
        try (InputStream inputStream = response.body().asInputStream()) {
          return inputStream.readAllBytes();
        }
      }
      serviceException.add("Não foi possível baixar o arquivo");
    } catch (IOException e) {
      serviceException.add(e);
    }
    throw serviceException;
  }

  @Override
  public Collection<String> validate(T dto) {
    return client.validate(dto);
  }
}
