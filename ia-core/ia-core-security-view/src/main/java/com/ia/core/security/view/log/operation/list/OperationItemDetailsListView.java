package com.ia.core.security.view.log.operation.list;

import com.ia.core.security.service.model.log.operation.LogOperationTranslator;
import com.ia.core.security.service.model.log.operation.OperationItemDetailsDTO;
import com.ia.core.security.view.utils.FieldTranslatorResolver;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
/**
 * View para exibição e manipulação de operation item details list.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a OperationItemDetailsListView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class OperationItemDetailsListView
  extends ListView<OperationItemDetailsDTO> {

  private static final long serialVersionUID = -4254384005285464654L;

  /**
   * @param viewModel
   */
  public OperationItemDetailsListView(IListViewModel<OperationItemDetailsDTO> viewModel) {
    super(viewModel);
  }

  @Override
  protected void createColumns() {
    super.createColumns();
    addColumn(item -> FieldTranslatorResolver.resolve(item.getEntityType(),
                                                      item.getProperty(),
                                                      this::$))
        .setKey(OperationItemDetailsDTO.CAMPOS.PROPERTY)
        .setHeader($(LogOperationTranslator.PROPERTY));
    addColumn("oldValue").setHeader($(LogOperationTranslator.OLD_VALUE));
    addColumn("newValue").setHeader($(LogOperationTranslator.NEW_VALUE));
  }

}
