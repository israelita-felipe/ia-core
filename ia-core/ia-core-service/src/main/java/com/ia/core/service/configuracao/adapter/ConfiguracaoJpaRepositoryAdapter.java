package com.ia.core.service.configuracao.adapter;

import com.ia.core.model.configuracao.ConfiguracaoSistema;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.service.configuracao.ConfiguracaoRepository;
import com.ia.core.service.configuracao.port.ConfiguracaoRepositoryPort;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador JPA para ConfiguracaoRepositoryPort.
 * <p>
 * <strong>Não é um componente do container.</strong> Assim como
 * {@link ConfiguracaoRepository}, esta classe é parametrizada pelo tipo concreto da entidade e deve
 * ser <strong>estendida pela aplicação hospedeira</strong>, que declara o componente (ou
 * repositório) com a sua entidade concreta — por exemplo:
 * </p>
 * <pre>{@code
 * @Component
 * public class MinhaConfiguracaoJpaRepositoryAdapter
 *     extends ConfiguracaoJpaRepositoryAdapter<MinhaConfiguracao> {
 *
 *     public MinhaConfiguracaoJpaRepositoryAdapter(MinhaConfiguracaoRepository repository) {
 *         super(repository);
 *     }
 * }
 * }</pre>
 *
 * @param <T> tipo concreto da entidade de configuração do sistema
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ConfiguracaoJpaRepositoryAdapter<T extends ConfiguracaoSistema>
    implements ConfiguracaoRepositoryPort {

    /**
     * Repositório JPA da entidade de configuração do sistema.
     */
    private final ConfiguracaoRepository<T> jpaRepository;

    /**
     * Cria o adaptador associando o repositório JPA que atende a porta de persistência.
     *
     * @param jpaRepository repositório JPA da entidade
     */
    public ConfiguracaoJpaRepositoryAdapter(ConfiguracaoRepository<T> jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<ConfiguracaoSistema> findAll() {
        return List.copyOf(jpaRepository.findAll());
    }

    @Override
    public Optional<ConfiguracaoSistema> findById(Long id) {
        return jpaRepository.findById(id).map(ConfiguracaoSistema.class::cast);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public ConfiguracaoSistema save(ConfiguracaoSistema entity) {
        return (ConfiguracaoSistema) ((ConfiguracaoRepository) jpaRepository).save(entity);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public Page<ConfiguracaoSistema> findAll(SearchRequest request) {
        return jpaRepository.findAll(request).map(ConfiguracaoSistema.class::cast);
    }

    @Override
    public int count(SearchRequest request) {
        return jpaRepository.count(request);
    }

    @Override
    public List<ConfiguracaoSistema> findByModulo(String modulo) {
        return List.copyOf(jpaRepository.findByModulo(modulo));
    }

    @Override
    public List<String> findAllModulos() {
        return jpaRepository.findAllModulos();
    }

    @Override
    public List<ConfiguracaoSistema> findByChave(String chave) {
        return List.copyOf(jpaRepository.findByChave(chave));
    }

    /**
     * Retorna o repositório JPA subjacente.
     *
     * @return ConfiguracaoRepository JPA
     */
    public ConfiguracaoRepository<T> getJpaRepository() {
        return jpaRepository;
    }
}
