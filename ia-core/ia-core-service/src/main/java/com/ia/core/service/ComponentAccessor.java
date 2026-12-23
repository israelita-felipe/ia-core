package com.ia.core.service;

import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;
import com.ia.core.service.port.RepositoryPort;

/**
 * Acessor de componentes do serviço base.
 * <p>
 * Fornece acesso tipado e seguro aos componentes do serviço
 * (mapper, repository, translator, searchRequestMapper) com
 * validação de nulidade e cast genérico.
 * </p>
 *
 * @param <T> Tipo de entidade {@link BaseEntity}
 * @param <D> Tipo de DTO {@link DTO}
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class ComponentAccessor<T extends Serializable, D extends DTO<?>> {

  private final AbstractBaseServiceConfig<T, D> config;

  /**
   * Obtém o mapper de transformação entidade-DTO.
   *
   * @param <M> Tipo do mapper esperado
   * @return Mapper tipado
   * @throws IllegalStateException se mapper for nulo ou incompatível
   */
  @SuppressWarnings("unchecked")
  public <M extends Mapper<T, D>> M getMapper() {
    Mapper<T, D> mapper = config.getMapper();
    if (mapper == null) {
      throw new IllegalStateException("Mapper não pode ser nulo");
    }
    try {
      return (M) mapper;
    } catch (ClassCastException e) {
      throw new IllegalStateException("Mapper incompatível", e);
    }
  }

  /**
   * Obtém o repositório de persistência de entidades.
   *
   * @param <R> Tipo do repositório esperado
   * @return Repository tipado
   * @throws IllegalStateException se repository for nulo ou incompatível
   */
  @SuppressWarnings("unchecked")
  public <R extends com.ia.core.service.port.RepositoryPort<T, Long>> R getRepository() {
    RepositoryPort<T, Long> repository = config.getRepository();
    if (repository == null) {
      throw new IllegalStateException("Repository não pode ser nulo");
    }
    try {
      return (R) repository;
    } catch (ClassCastException e) {
      throw new IllegalStateException("Repository incompatível", e);
    }
  }

  /**
   * Obtém o mapper de requisição de busca.
   *
   * @return SearchRequestMapper ou null se não configurado
   */
  public SearchRequestMapper getSearchRequestMapper() {
    return config.getSearchRequestMapper();
  }

  /**
   * Obtém o tradutor padrão do serviço.
   *
   * @return Translator
   * @throws IllegalStateException se translator for nulo
   */
  public Translator getTranslator() {
    Translator translator = config.getTranslator();
    if (translator == null) {
      throw new IllegalStateException("Translator não pode ser nulo");
    }
    return translator;
  }

  /**
   * Obtém o event publisher se configurado.
   *
   * @return ApplicationEventPublisher ou null
   */
  public org.springframework.context.ApplicationEventPublisher getEventPublisher() {
    return config.getEventPublisher();
  }
}