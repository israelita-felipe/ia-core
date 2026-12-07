package com.ia.core.security.view.manager;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.service.dto.DTO;
import com.ia.core.view.client.DefaultBaseClient;
import com.ia.core.view.manager.DefaultBaseManager;
import java.io.Serializable;

/**
 * Classe padrão para criação de um serviço da view com todos os clientes.
 *
 * @param <D> Tipo de dado {@link DTO}
 * @author Israel Araújo
 */
public abstract class DefaultSecuredViewBaseManager<D extends DTO<? extends Serializable>>
    extends DefaultBaseManager<D>
    implements CountSecuredViewBaseManager<D>, FindSecuredViewBaseManager<D>,
    DeleteSecuredViewBaseManager<D>, ListSecuredViewBaseManager<D>,
    SaveSecuredViewBaseManager<D> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DefaultSecuredViewBaseManager.class);



    public DefaultSecuredViewBaseManager(DefaultSecuredViewBaseMangerConfig<D> config) {
        super(config);
    }


    @SuppressWarnings("unchecked")
    @Override
    public DefaultBaseClient<D> getClient() {
        return super.getClient();
    }

  @Override
  public CoreSecurityAuthorizationManager getAuthorizationManager() {
    return getConfig().getAuthorizationManager();
  }

    @Override
    public DefaultSecuredViewBaseMangerConfig<D> getConfig() {
        return (DefaultSecuredViewBaseMangerConfig<D>) super.getConfig();
    }
}
