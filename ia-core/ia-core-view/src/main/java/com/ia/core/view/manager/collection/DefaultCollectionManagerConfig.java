package com.ia.core.view.manager.collection;

import com.ia.core.view.client.collection.DefaultCollectionBaseClient;
import com.ia.core.view.manager.DefaultBaseManagerConfig;

import java.io.Serializable;


/**
 * Classe de configuração para default collection manager.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a DefaultCollectionManagerConfig
 * dentro do sistema.
 *
 * @since 1.0
 */

public class DefaultCollectionManagerConfig<D extends Serializable>
  extends DefaultBaseManagerConfig<D> {

  private final DefaultCollectionBaseClient<D> collectionClient;

  /**
   * @param client {@link DefaultCollectionBaseClient} de comunicação
   */
  public DefaultCollectionManagerConfig(DefaultCollectionBaseClient<D> client) {
    super(client);
    this.collectionClient = client;
  }

  /**
   * @return cliente de coleção em memória
   */
  public DefaultCollectionBaseClient<D> getCollectionClient() {
    return collectionClient;
  }

}
