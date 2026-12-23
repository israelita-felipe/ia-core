package com.ia.core.view.components.configuracao;

import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.service.usecase.CrudUseCase;

import java.util.List;

/**
 * Caso de uso de configurações do sistema na view.
 *
 * @param <T> Tipo da configuração
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface ConfigurationUseCase<T extends ConfiguracaoSistemaDTO<?>>
  extends CrudUseCase<T> {

  /**
   * Busca todos os módulos com configurações.
   *
   * @return lista de nomes de módulos
   */
  List<String> listModulos();

  /**
   * Busca configurações de um módulo específico.
   *
   * @param modulo nome do módulo
   * @return lista de configurações do módulo
   */
  List<T> listByModulo(String modulo);
}
