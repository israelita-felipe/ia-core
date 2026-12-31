package com.ia.core.view.manager;

import com.ia.core.service.usecase.CrudUseCase;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.io.Serializable;
import lombok.extern.slf4j.Slf4j;

/**
 * Classe abstrata base para um service da view.
 *
 * @author Israel Araújo
 * @param <D> {@link Serializable}
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractBaseManager<D extends Serializable>
  implements BaseManager<D> {

    /**
     * Serviço do controlador.
     */
    protected final AbstractBaseManagerConfig<D> config;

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
