package com.ia.core.view.components.configuracao;

import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.usecase.ValidationUseCase;
import org.springframework.data.domain.Page;

import java.util.Collection;
import java.util.List;

/**
 * Adapter que implementa o {@link ConfigurationUseCase} delegando ao
 * {@link ConfigurationClient}.
 *
 * @param <T> Tipo da configuração
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ConfigurationUseCaseAdapter<T extends ConfiguracaoSistemaDTO<?>>
  implements ConfigurationUseCase<T>, ValidationUseCase<T> {

  private final ConfigurationClient<T> client;

  /**
   * @param client cliente de configurações
   */
  public ConfigurationUseCaseAdapter(ConfigurationClient<T> client) {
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
  public List<String> listModulos() {
    return client.listModulos();
  }

  @Override
  public List<T> listByModulo(String modulo) {
    return client.listByModulo(modulo);
  }

  @Override
  public Collection<String> validate(T dto) {
    return client.validate(dto);
  }
}
