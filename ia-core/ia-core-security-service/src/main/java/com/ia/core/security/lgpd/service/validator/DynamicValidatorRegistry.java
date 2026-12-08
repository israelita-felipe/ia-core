package com.ia.core.security.lgpd.service.validator;

import java.util.HashMap;
import java.util.Map;

/**
 * Registro dinâmico de validadores de serviço.
 * <p>
 * Permite registrar validadores dinamicamente em tempo de execução
 * para validação contextual de regras de negócio.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class DynamicValidatorRegistry {

  private final Map<String, ServiceValidator<?>> validators = new HashMap<>();

  /**
   * Registra um validador com um identificador único.
   *
   * @param id       identificador do validador
   * @param validator validador a ser registrado
   */
  public <T> void register(String id, ServiceValidator<T> validator) {
    validators.put(id, validator);
  }

  /**
   * Obtém um validador registrado pelo identificador.
   *
   * @param id identificador do validador
   * @return validador registrado, ou null se não existir
   */
  @SuppressWarnings("unchecked")
  public <T> ServiceValidator<T> get(String id) {
    return (ServiceValidator<T>) validators.get(id);
  }

  /**
   * Verifica se um validador está registrado para o identificador.
   *
   * @param id identificador do validador
   * @return true se o validador está registrado
   */
  public boolean contains(String id) {
    return validators.containsKey(id);
  }

  /**
   * Retorna todos os identificadores de validadores registrados.
   *
   * @return conjunto de identificadores
   */
  public java.util.Set<String> getValidatorIds() {
    return validators.keySet();
  }
}
