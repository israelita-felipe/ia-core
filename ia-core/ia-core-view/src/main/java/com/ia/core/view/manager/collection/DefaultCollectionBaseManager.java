package com.ia.core.view.manager.collection;

import com.ia.core.service.dto.DTO;
import com.ia.core.view.client.collection.DefaultCollectionBaseClient;
import com.ia.core.view.exception.ValidationException;
import com.ia.core.view.manager.CountBaseManager;
import com.ia.core.view.manager.DefaultBaseManager;
import com.ia.core.view.manager.DeleteBaseManager;
import com.ia.core.view.manager.FindBaseManager;
import com.ia.core.view.manager.ListBaseManager;
import com.ia.core.view.manager.SaveBaseManager;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * Classe padrão para criação de um serviço da view com todos os clientes.
 *
 * @author Israel Araújo
 * @param <D> Tipo de dado {@link DTO}
 */
public abstract class DefaultCollectionBaseManager<D extends Serializable>
  extends DefaultBaseManager<D>
  implements CountBaseManager<D>, FindBaseManager<D>, DeleteBaseManager<D>,
  ListBaseManager<D>, SaveBaseManager<D> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DefaultCollectionBaseManager.class);


  /**
   * @param config {@link DefaultCollectionManagerConfig}
   */
  public DefaultCollectionBaseManager(DefaultCollectionManagerConfig<D> config) {
    super(config);
  }

  @Override
  public DefaultCollectionManagerConfig<D> getConfig() {
    return (DefaultCollectionManagerConfig<D>) super.getConfig();
  }

  /**
   * Sobe o objeto da coleção
   *
   * @param object              Objeto a ser movido
   * @param changeIndexListener escutador do objeto na antiga posição e o novo
   *                            índice do objeto atual
   */
  public void down(D object, BiConsumer<D, Integer> changeIndexListener) {
    Collection<D> data = getUseCase().getData();
    if (data.size() == 1) {
      return;
    }
    ArrayList<D> list = new ArrayList<>(data);
    int index = list.indexOf(object);
    if (index < 0 || index >= data.size() - 1) {
      return;
    }
    int newIndex = index + 1;
    Collections.swap(list, index, newIndex);
    data.clear();
    data.addAll(list);
    changeIndexListener.accept(list.get(index), newIndex);
  }

  @Override
  public DefaultCollectionBaseClient<D> getUseCase() {
    return getConfig().getCollectionClient();
  }

  /**
   * @return {@link DefaultCollectionBaseClient#getData()}
   */
  public Collection<D> getData() {
    return getUseCase().getData();
  }

  /**
   * Captura o {@link UUID} do objeto
   *
   * @param object objeto a ser recuperado o identificador
   * @return {@link UUID}. Delega a recuperação para
   *         {@link DefaultCollectionBaseClient#getId(Serializable)}
   */
  public Long getId(D object) {
    return getUseCase().getId(object);
  }

  /**
   * Desce o objeto da coleção
   *
   * @param object              Objeto a ser movido
   * @param changeIndexListener escutador do objeto na antiga posição e o novo
   *                            índice do objeto atual
   */
  public void up(D object, BiConsumer<D, Integer> changeIndexListener) {
    Collection<D> data = getUseCase().getData();
    if (data.size() == 1) {
      return;
    }
    ArrayList<D> list = new ArrayList<>(data);
    int index = list.indexOf(object);
    if (index <= 0) {
      return;
    }
    int newIndex = index - 1;
    Collections.swap(list, index, newIndex);
    data.clear();
    data.addAll(list);
    changeIndexListener.accept(list.get(index), newIndex);
  }

  @Override
  public D update(D old, D updated)
    throws ValidationException {
    if (old == null) {
      throw new ValidationException("Old object is null");
    }
    Collection<D> data = getUseCase().getData();
    synchronized (data) {
      data.add(updated);

      ArrayList<D> list = new ArrayList<>(data);
      int index = list.indexOf(old);
      if (index > -1) {
        Collections.swap(list, index, list.size() - 1);
        list.remove(old);
        data.clear();
        data.addAll(list);
      } else {
        data.remove(updated);
      }
    }
    return updated;
  }

}
