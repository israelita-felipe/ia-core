package com.ia.core.service.configuracao.port;

import com.ia.core.model.configuracao.ConfiguracaoSistema;
import com.ia.core.service.port.RepositoryPort;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência para ConfiguracaoSistema.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de ConfiguracaoSistema,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface ConfiguracaoRepositoryPort extends RepositoryPort<ConfiguracaoSistema, Long> {

    /**
     * Busca todas as configurações de um módulo específico.
     *
     * @param modulo nome do módulo
     * @return lista de configurações do módulo
     */
    List<ConfiguracaoSistema> findByModulo(String modulo);

    /**
     * Busca todos os módulos distintos que possuem configurações.
     *
     * @return lista de nomes de módulos únicos
     */
    List<String> findAllModulos();

    /**
     * Busca configurações por chave.
     *
     * @param chave chave da configuração
     * @return lista de configurações com a chave
     */
    List<ConfiguracaoSistema> findByChave(String chave);
}
