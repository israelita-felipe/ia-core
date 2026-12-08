package com.ia.core.communication.view.grupocontato.page;

import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.view.grupocontato.GrupoContatoManager;
import com.ia.core.communication.view.grupocontato.form.GrupoContatoFormView;
import com.ia.core.communication.view.grupocontato.list.GrupoContatoListView;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;

import java.util.Collection;
import java.util.List;
import com.ia.core.view.components.dialog.factory.ViewFactory;
/**
 * Página principal para visualização de GrupoContato.
 * <p>
 * Responsável por gerenciar a interface visual da página de grupo de contato,
 * incluindo criação de formulários e listas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */

public class GrupoContatoPageView extends PageView<GrupoContatoDTO> {
  public static final String ROUTE = "grupo-contato";

  public GrupoContatoPageView(GrupoContatoPageViewModel viewModel,
                                    ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  @Override
  public IFormView<GrupoContatoDTO> createFormView(IFormViewModel<GrupoContatoDTO> formViewModel) {
    return new GrupoContatoFormView(formViewModel, viewFactory);
  }

  @Override
  public IListView<GrupoContatoDTO> createListView(IListViewModel<GrupoContatoDTO> listViewModel) {
    return new GrupoContatoListView(listViewModel);
  }

  @Override
  public Collection<PageAction<GrupoContatoDTO>> createDefaultPageActions() {
    List<PageAction<GrupoContatoDTO>> actions = new java.util.ArrayList<>();
    actions.add(createViewAction());
    actions.add(createPrintAction());
    return actions;
  }

  @Override
  public GrupoContatoPageViewModel getViewModel() {
    return super.getViewModel().cast();
  }

  protected GrupoContatoManager getGrupoContatoManager() {
    return getViewModel().getConfig().getGrupoContatoManager();
  }
}
