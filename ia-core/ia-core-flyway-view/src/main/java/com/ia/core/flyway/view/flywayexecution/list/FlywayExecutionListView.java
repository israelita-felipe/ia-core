package com.ia.core.flyway.view.flywayexecution.list;

import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionTranslator;
import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.list.ListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.dialog.factory.ViewFactory;

/**
 * ListView para exibir a lista de execuções do Flyway.
 * <p>
 * Exibe as colunas: versão, descrição, tipo, script, usuário, data,
 * tempo de execução e status (sucesso/falha).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class FlywayExecutionListView<T extends FlywayExecutionDTO<?>>
    extends ListView<T> {

    public FlywayExecutionListView(IListViewModel<T> viewModel) {
        super(viewModel);
    }

    @Override
    protected void createColumns() {
        addColumn((T execution) -> execution.getId())
            .setHeader($(FlywayExecutionTranslator.RANK))
            .setSortable(true);

        addColumn((T execution) -> execution.getMigrationVersion())
            .setHeader($(FlywayExecutionTranslator.VERSION))
            .setSortable(true);

        addColumn((T execution) -> execution.getDescription())
            .setHeader($(FlywayExecutionTranslator.DESCRIPTION))
            .setSortable(true);

        addColumn((T execution) -> execution.getType())
            .setHeader($(FlywayExecutionTranslator.TYPE));

        addColumn((T execution) -> execution.getScript())
            .setHeader($(FlywayExecutionTranslator.SCRIPT));

        addColumn((T execution) -> execution.getInstalledBy())
            .setHeader($(FlywayExecutionTranslator.INSTALLED_BY));

        addColumn((T execution) -> execution.getInstalledOn())
            .setHeader($(FlywayExecutionTranslator.INSTALLED_ON));

        addColumn((T execution) -> execution.getExecutionTime())
            .setHeader($(FlywayExecutionTranslator.EXECUTION_TIME));

        addColumn((T execution) -> execution.getSuccess()
            ? $(FlywayExecutionTranslator.STATUS_SUCCESS)
            : $(FlywayExecutionTranslator.STATUS_FAILURE))
            .setHeader($(FlywayExecutionTranslator.STATUS))
            .setSortable(true);
        getColumns().forEach(column -> column.setAutoWidth(true));
    }
}
