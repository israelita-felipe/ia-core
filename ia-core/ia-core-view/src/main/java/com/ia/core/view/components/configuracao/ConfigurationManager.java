package com.ia.core.view.components.configuracao;

import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.view.manager.DefaultBaseManager;
import com.ia.core.view.manager.DefaultBaseManagerConfig;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * Serviço para configurações do sistema
 *
 * @param <T> Tipo da configuração
 * @author Israel Araújo
 */
@Slf4j
public class ConfigurationManager<T extends ConfiguracaoSistemaDTO<?>>
    extends DefaultBaseManager<T> {


    /**
     * @param config {@link DefaultBaseManagerConfig}
     */
    public ConfigurationManager(DefaultBaseManagerConfig<T> config) {
        super(config);
    }


    @Override
    public ConfigurationUseCase<T> getUseCase() {
        return (ConfigurationUseCase<T>) super.getUseCase();
    }

    /**
     * Busca todos os módulos com configurações.
     *
     * @return lista de nomes de módulos
     */
    public List<String> getModulosConfiguracao() {
        return getUseCase().listModulos();
    }

    /**
     * Busca configurações de um módulo específico.
     *
     * @param modulo nome do módulo
     * @return lista de configurações do módulo
     */
    public List<T> getConfiguracoesModulo(String modulo) {
        return getUseCase().listByModulo(modulo);
    }
}
