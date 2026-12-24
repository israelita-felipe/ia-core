package com.ia.core.view.manager;

import com.ia.core.service.usecase.CrudUseCase;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.io.Serializable;

/**
 * Classe abstrata base para um service da view.
 *
 * @author Israel Araújo
 * @param <D> {@link Serializable}
 */
public abstract class AbstractBaseManager<D extends Serializable>
  implements BaseManager<D> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AbstractBaseManager.class);

    /**
     * Serviço do controlador.
     */
    protected final AbstractBaseManagerConfig<D> config;

    public AbstractBaseManager(AbstractBaseManagerConfig<D> config) {
        this.config = config;
    }

    public AbstractBaseManagerConfig<D> getConfig() {
        return config;
    }

    /**
     * Inicialização do serviço
     */
    @PostConstruct
    public void initBaseService() {
        log.info("{} inicializado com use case {}", this.getClass(),
                 config.getUseCase().getClass());
    }

    @Override
    public CrudUseCase<D> getUseCase() {
        return getConfig().getUseCase();
    }
}
