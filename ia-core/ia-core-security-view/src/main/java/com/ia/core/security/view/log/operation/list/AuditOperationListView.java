package com.ia.core.security.view.log.operation.list;

import com.ia.core.model.util.FormatUtils;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.security.service.model.log.operation.LogOperationTranslator;
import com.ia.core.security.view.log.operation.form.LogOperationFormView;
import com.ia.core.security.view.log.operation.form.LogOperationFormViewModel;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.utils.DataProviderFactory;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.data.provider.ConfigurableFilterDataProvider;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.Renderer;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.dialog.confirm.ConfirmDialogViewFactory;
import com.ia.core.view.components.dialog.exception.ExceptionDialogViewFactory;
import com.ia.core.view.components.dialog.frame.FrameDialogViewFactory;
import com.ia.core.view.components.dialog.information.InformationDialogViewFactory;
import com.ia.core.view.help.dialog.HelpDialogViewFactory;
import com.ia.core.view.utils.ReportUtils;
/**
 * View para exibição e manipulação de audit operation list.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a AuditOperationListView
 * dentro do sistema.
 *
 * @since 1.0
 */
public class AuditOperationListView
  extends ListView<LogOperationDTO> {

  /** Serial UID */
  private static final long serialVersionUID = -4775874302915529579L;

  /**
   * @param viewModel
   */
  public AuditOperationListView(IListViewModel<LogOperationDTO> viewModel) {
    super(viewModel);
    createDetails();
    createDataProvider();
    setSizeFull();
  }

  @Override
  protected void createColumns() {
    super.createColumns();
    addColumn(log -> FormatUtils
        .formatDateTime(FormatUtils.DATE_TIME_FULL,
                        log.getDateTimeOperation()))
                            .setHeader($(LogOperationTranslator.DATE_TIME));
    addColumn(log -> $(log.getType()))
        .setHeader($(LogOperationTranslator.TYPE));
    addColumn(log -> $(log.getOperation().name()))
        .setHeader($(LogOperationTranslator.OPERATION));
  }


  private void createDataProvider() {
    DataProvider<LogOperationDTO, SearchRequestDTO> dataProvider = DataProviderFactory
        .createDataProviderFromManager(getViewModel().getConfig()
            .getLogOperationService());
    ConfigurableFilterDataProvider<LogOperationDTO, Void, SearchRequestDTO> withConfigurableFilter = dataProvider
        .withConfigurableFilter();
    withConfigurableFilter
        .setFilter(getViewModel().getAuditSearchRequest());
    setDataProvider(withConfigurableFilter);
    refreshAll();
  }

  /**
   * Cria o painel de detalhes de um log
   */
  protected void createDetails() {
    setItemDetailsRenderer(createDetailsRenderer());
    setDetailsVisibleOnClick(true);
  }

  /**
   * Cria a view de detalhes de um log de operação.
   *
   * @param log log a detalhar
   * @return view de detalhes
   */
  protected LogOperationFormView createDetails(LogOperationDTO log) {
    LogOperationFormViewModel logOperationFormViewModel = getViewModel()
        .getLogOperationFormViewModel();
    logOperationFormViewModel.setModel(log);
    return new LogOperationFormView(logOperationFormViewModel,
        new ViewFactory(
            new InformationDialogViewFactory(),
            new FrameDialogViewFactory(),
            new ExceptionDialogViewFactory(),
            new ConfirmDialogViewFactory(),
            new HelpDialogViewFactory(),
            new ReportUtils(new FrameDialogViewFactory())));
  }

  /**
   * @return {@link Renderer} para visualização do log de operação
   */
  protected ComponentRenderer<Component, LogOperationDTO> createDetailsRenderer() {
    return new ComponentRenderer<>(log -> createDetails(log));
  }

  @Override
  public AuditOperationListViewModel getViewModel() {
    return super.getViewModel().cast();
  }
}
