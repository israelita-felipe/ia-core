package com.ia.core.view.components.layout;

import com.ia.core.view.components.dialog.exception.ExceptionViewFactory;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.layout.menu.AbstractMenuLayoutView;
import com.ia.core.view.components.layout.menu.AbstractMenuLayoutViewModel;
import com.ia.core.view.components.properties.HasConfirmDialog;
import com.ia.core.view.components.properties.HasMessageNotification;
import com.ia.core.view.components.properties.HasTranslator;
import com.ia.core.view.properties.HasErrorHandle;
import com.ia.core.view.theme.DesignSystemApplier;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.router.RouterLayout;
import lombok.Getter;

import java.util.Locale;

/**
 * Layout principal de aplicações.
 *
 * @author Israel Araújo
 */
@SuppressWarnings("serial")
public abstract class MainLayoutView
    extends AppLayout
    implements RouterLayout, HasConfirmDialog, HasMessageNotification,
    HasErrorHandle, HasTranslator {
    /**
     * View model do layout
     */
    @Getter
    private MainLayoutViewModel viewModel;
    /**
     * Fábrica genérica de views e diálogos
     */
    protected final ViewFactory viewFactory;

    /**
     * Construtor padrão.
     *
     * @param viewModel  View Model do layout
     * @param viewFactory fábrica genérica de views e diálogos
     */
    public MainLayoutView(MainLayoutViewModel viewModel,
                          ViewFactory viewFactory) {
        this.viewModel = viewModel;
        this.viewFactory = viewFactory;
        DesignSystemApplier.applyToPage(this);
        init();
        createLayout();
        setPrimarySection(Section.DRAWER);
    }


    /**
     * Executa init.
     */
    protected void init() {

    }

    /**
     * Cria o layout principal
     */
    public void createLayout() {
        createMenu(getViewModel().getMenuViewModel());
    }

    /**
     * Cria o menu principal
     *
     * @param menuViewModel view model do menu
     * @return {@link AbstractMenuLayoutView}
     */
    public AbstractMenuLayoutView createMenu(AbstractMenuLayoutViewModel menuViewModel) {
        AbstractMenuLayoutView menuView = createMenuView(menuViewModel);
        addToDrawer(menuView);
        return menuView;
    }

    /**
     * Cria o menu
     *
     * @param menuViewModel {@link AbstractMenuLayoutViewModel} da view
     * @return {@link AbstractMenuLayoutView}
     */
    protected AbstractMenuLayoutView createMenuView(AbstractMenuLayoutViewModel menuViewModel) {
        return new AbstractMenuLayoutView(menuViewModel, viewFactory);
    }

    /**
     * Cria a barra de navegação
     *
     * @param title Título da barra
     */
    public void createNavbar(String title) {
        addToNavbar(true, createToggle(), createTitle(title));
    }

    /**
     * Cria o título da barra de navegação
     *
     * @param title Texto do título
     * @return {@link Component}
     */
    public Component createTitle(String title) {
        H2 titulo = new H2(title);
        titulo.setWidthFull();
        return titulo;
    }

    /**
     * @return {@link DrawerToggle}
     */
    protected DrawerToggle createToggle() {
        return new DrawerToggle();
    }

    @Override
    public Locale getLocale() {
        return super.getLocale();
    }

    @Override
    public void confirm(Runnable action, String title, String message) {
        viewFactory.confirm().show(action, title, message);
    }

    @Override
    public void handleError(Exception ex) {
        HasErrorHandle.super.handleError(ex);
        ExceptionViewFactory.handle(ex);
    }
}
