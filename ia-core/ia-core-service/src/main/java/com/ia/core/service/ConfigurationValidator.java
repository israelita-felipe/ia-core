package com.ia.core.service;

import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;

import java.io.Serializable;

/**
 * Validador de configuração de serviços base.
 * <p>
 * Responsável por validar se todas as dependências obrigatórias
 * estão presentes na configuração do serviço.
 * </p>
 *
 * @param <T> Tipo de entidade {@link BaseEntity}
 * @param <D> Tipo de DTO {@link DTO}
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class ConfigurationValidator<T extends Serializable, D extends DTO<?>> {

  private final AbstractBaseServiceConfig<T, D> config;

  /**
   * Valida se a configuração completa é válida.
   *
   * @throws IllegalStateException se configuração inválida
   */
  public void validate() {
    if (config == null) {
      throw new IllegalStateException("Configuração não pode ser nula");
    }

    validateRepository();
    validateMapper();
    validateTranslator();
  }

  /**
   * Valida se o repositório está configurado.
   *
   * @throws IllegalStateException se repository for nulo
   */
  public void validateRepository() {
    if (config.getRepository() == null) {
      throw new IllegalStateException("Repository não pode ser nulo");
    }
  }

  /**
   * Valida se o mapper está configurado.
   *
   * @throws IllegalStateException se mapper for nulo
   */
  public void validateMapper() {
    if (config.getMapper() == null) {
      throw new IllegalStateException("Mapper não pode ser nulo");
    }
  }

  /**
   * Valida se o translator está configurado.
   *
   * @throws IllegalStateException se translator for nulo
   */
  public void validateTranslator() {
    if (config.getTranslator() == null) {
      throw new IllegalStateException("Translator não pode ser nulo");
    }
  }

  /**
   * Verifica se a configuração possui eventPublisher.
   *
   * @return true se eventPublisher estiver configurado
   */
  public boolean hasEventPublisher() {
    return config != null && config.getEventPublisher() != null;
  }
}