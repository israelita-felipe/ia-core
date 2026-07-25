package com.ia.core.flyway.view.flywayexecution.page;

import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionTranslator;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayMigrationResultDTO;
import com.ia.core.flyway.view.flywayexecution.FlywayExecutionManager;
import com.ia.core.flyway.view.flywayexecution.list.FlywayExecutionListView;
import com.ia.core.service.translator.CoreApplicationTranslator;
import com.ia.core.view.components.form.IFormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.list.IListView;
import com.ia.core.view.components.list.viewModel.IListViewModel;
import com.ia.core.view.components.page.PageView;
import com.ia.core.view.components.page.viewModel.IPageViewModel.PageAction;
import com.vaadin.flow.component.icon.VaadinIcon;

import java.util.ArrayList;
import java.util.Collection;

/**
 * PageView para exibir o histórico de execucoes do Flyway.
 * <p>
 * Esta página exibe uma lista de todas as migracoes do Flyway, com suporte para
 * filtrar por execuções bem-sucedidas ou falhadas, e permite acoes de execucao
 * para reexecutar migrations total ou parcialmente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class FlywayExecutionPageView<T extends FlywayExecutionDTO<?>>
    extends PageView<T> {

    public static final String ROUTE = "flyway-execution";

    public FlywayExecutionPageView(FlywayExecutionPageViewModel<T> viewModel) {
        super(viewModel);
        viewModel.setReadOnly(true);
        refreshButtons();
    }

    @Override
    public IFormView<T> createFormView(IFormViewModel<T> formViewModel) {
        // Não há formulário pois é apenas leitura
        return null;
    }

    @Override
    public IListView<T> createListView(IListViewModel<T> listViewModel) {
        return new FlywayExecutionListView<>(listViewModel);
    }

    @Override
    @SuppressWarnings("unchecked")
    public FlywayExecutionPageViewModel<T> getViewModel() {
        return super.getViewModel().cast();
    }

    @Override
    public Collection<PageAction<T>> createDefaultPageActions() {
        Collection<PageAction<T>> actions = new ArrayList<>();
        actions.add(createMigrateAction());
        actions.add(createRepairAction());
        actions.add(createBaselineAction());
        actions.add(createValidateAction());
        actions.add(createMigrateToVersionAction());
        actions.add(createCleanAction());
        return actions;
    }

    // =========================================================================
    // Acao: Migrate All
    // =========================================================================

    public PageAction<T> createMigrateAction() {
        return PageAction.<T>builder().icon(VaadinIcon.PLAY)
            .enableFunction(object -> true)
            .action(this::migrate)
            .label($(FlywayExecutionTranslator.ACTION.MIGRATE))
            .helpDescription($(FlywayExecutionTranslator.HELP_ACTION.MIGRATE))
            .build();
    }

    protected void migrate() {
        confirm(() -> {
                try {
                    FlywayMigrationResultDTO result = getFlywayManager().migrate();
                    if (result != null && result.isSuccess()) {
                        showSucessMessage(result.getMessage());
                    } else {
                        showErrorMessage(result != null ? result.getMessage()
                            : $(CoreApplicationTranslator.ERROR.INTERNAL));
                    }
                } catch (Exception e) {
                    handleError(e);
                } finally {
                    refreshAll();
                }
            }, $(FlywayExecutionTranslator.ACTION.MIGRATE),
            $(FlywayExecutionTranslator.HELP_ACTION.MIGRATE));
    }

    // =========================================================================
    // Acao: Repair
    // =========================================================================

    public PageAction<T> createRepairAction() {
        return PageAction.<T>builder().icon(VaadinIcon.WRENCH)
            .enableFunction(object -> true)
            .action(this::repair)
            .label($(FlywayExecutionTranslator.ACTION.REPAIR))
            .helpDescription($(FlywayExecutionTranslator.HELP_ACTION.REPAIR))
            .build();
    }

    protected void repair() {
        confirm(() -> {
                try {
                    FlywayMigrationResultDTO result = getFlywayManager().repair();
                    if (result != null && result.isSuccess()) {
                        showSucessMessage(result.getMessage());
                    } else {
                        showErrorMessage(result != null ? result.getMessage()
                            : $(CoreApplicationTranslator.ERROR.INTERNAL));
                    }
                } catch (Exception e) {
                    handleError(e);
                } finally {
                    refreshAll();
                }
            }, $(FlywayExecutionTranslator.ACTION.REPAIR),
            $(FlywayExecutionTranslator.HELP_ACTION.REPAIR));
    }

    // =========================================================================
    // Acao: Baseline
    // =========================================================================

    public PageAction<T> createBaselineAction() {
        return PageAction.<T>builder().icon(VaadinIcon.STAR)
            .enableFunction(object -> true)
            .action(this::baseline)
            .label($(FlywayExecutionTranslator.ACTION.BASELINE))
            .helpDescription($(FlywayExecutionTranslator.HELP_ACTION.BASELINE))
            .build();
    }

    protected void baseline() {
        confirm(() -> {
                try {
                    FlywayMigrationResultDTO result = getFlywayManager().baseline("1",
                        "Baseline migration");
                    if (result != null && result.isSuccess()) {
                        showSucessMessage(result.getMessage());
                    } else {
                        showErrorMessage(result != null ? result.getMessage()
                            : $(CoreApplicationTranslator.ERROR.INTERNAL));
                    }
                } catch (Exception e) {
                    handleError(e);
                } finally {
                    refreshAll();
                }
            }, $(FlywayExecutionTranslator.ACTION.BASELINE),
            $(FlywayExecutionTranslator.HELP_ACTION.BASELINE));
    }

    // =========================================================================
    // Acao: Validate
    // =========================================================================

    public PageAction<T> createValidateAction() {
        return PageAction.<T>builder().icon(VaadinIcon.CHECK)
            .enableFunction(object -> true)
            .action(this::validate)
            .label($(FlywayExecutionTranslator.ACTION.VALIDATE))
            .helpDescription($(FlywayExecutionTranslator.HELP_ACTION.VALIDATE))
            .build();
    }

    protected void validate() {
        confirm(() -> {
                try {
                    FlywayMigrationResultDTO result = getFlywayManager().validate();
                    if (result != null && result.isSuccess()) {
                        showSucessMessage(result.getMessage());
                    } else {
                        showErrorMessage(result != null ? result.getMessage()
                            : $(CoreApplicationTranslator.ERROR.INTERNAL));
                    }
                } catch (Exception e) {
                    handleError(e);
                } finally {
                    refreshAll();
                }
            }, $(FlywayExecutionTranslator.ACTION.VALIDATE),
            $(FlywayExecutionTranslator.HELP_ACTION.VALIDATE));
    }

    // =========================================================================
    // Acao: Migrate to Version (por script selecionado)
    // =========================================================================

    public PageAction<T> createMigrateToVersionAction() {
        return PageAction.<T>builder().icon(VaadinIcon.ARROW_FORWARD)
            .enableFunction(this::canMigrateToVersion)
            .action(this::migrateToVersion)
            .label($(FlywayExecutionTranslator.ACTION.MIGRATE_TO_VERSION))
            .helpDescription($(FlywayExecutionTranslator.HELP_ACTION.MIGRATE_TO_VERSION))
            .build();
    }

    protected boolean canMigrateToVersion(T execution) {
        return execution != null && execution.getMigrationVersion() != null;
    }

    protected void migrateToVersion() {
        T selected = getViewModel().getSelected();
        if (selected == null || selected.getMigrationVersion() == null) {
            return;
        }
        confirm(() -> {
                try {
                    FlywayMigrationResultDTO result = getFlywayManager()
                        .migrateToVersion(selected.getMigrationVersion());
                    if (result != null && result.isSuccess()) {
                        showSucessMessage(result.getMessage());
                    } else {
                        showErrorMessage(result != null ? result.getMessage()
                            : $(CoreApplicationTranslator.ERROR.INTERNAL));
                    }
                } catch (Exception e) {
                    handleError(e);
                } finally {
                    refreshAll();
                }
            }, $(FlywayExecutionTranslator.ACTION.MIGRATE_TO_VERSION),
            $(FlywayExecutionTranslator.HELP_ACTION.MIGRATE_TO_VERSION));
    }

    // =========================================================================
    // Acao: Clean
    // =========================================================================

    public PageAction<T> createCleanAction() {
        return PageAction.<T>builder().icon(VaadinIcon.TRASH)
            .enableFunction(object -> true)
            .action(this::clean)
            .label($(FlywayExecutionTranslator.ACTION.CLEAN))
            .helpDescription($(FlywayExecutionTranslator.HELP_ACTION.CLEAN))
            .build();
    }

    protected void clean() {
        confirm(() -> {
                try {
                    FlywayMigrationResultDTO result = getFlywayManager().clean();
                    if (result != null && result.isSuccess()) {
                        showSucessMessage(result.getMessage());
                    } else {
                        showErrorMessage(result != null ? result.getMessage()
                            : $(CoreApplicationTranslator.ERROR.INTERNAL));
                    }
                } catch (Exception e) {
                    handleError(e);
                } finally {
                    refreshAll();
                }
            }, $(FlywayExecutionTranslator.ACTION.CLEAN),
            "Esta operacao remove todos os objetos do schema. Deseja realmente continuar?");
    }

    // =========================================================================
    // Utilitarios
    // =========================================================================

    protected FlywayExecutionManager<?, T> getFlywayManager() {
        return (FlywayExecutionManager<?, T>) getViewModel().getConfig().getService();
    }

}
