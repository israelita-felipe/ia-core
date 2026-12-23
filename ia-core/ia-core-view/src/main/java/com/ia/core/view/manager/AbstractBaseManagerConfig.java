package com.ia.core.view.manager;

import com.ia.core.service.usecase.CrudUseCase;
import com.ia.core.view.properties.AutoCastable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.io.Serializable;


/**
 * Classe que representa as configurações para abstract base manager.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a AbstractBaseManagerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */
@RequiredArgsConstructor
@Getter
public class AbstractBaseManagerConfig<D extends Serializable> implements AutoCastable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AbstractBaseManagerConfig.class);

    protected final CrudUseCase<D> useCase;
}
