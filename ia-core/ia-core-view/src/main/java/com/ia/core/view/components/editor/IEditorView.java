package com.ia.core.view.components.editor;

import com.ia.core.view.components.IView;
import com.ia.core.view.components.IViewModel;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel;
import com.ia.core.view.components.editor.viewModel.IEditorViewModel.EditorAction;
import com.ia.core.view.components.properties.HasId;
import com.ia.core.view.properties.AutoCastable;
import com.ia.core.view.properties.HasClose;
import com.ia.core.view.properties.HasErrorHandle;
import com.ia.core.view.utils.Size;
import com.vaadin.flow.component.HasSize;

import java.io.Serializable;
import java.util.Collection;
/**
 * View para exibição e manipulação de i editor.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a IEditorView
 * dentro do sistema.
 *
 * @since 1.0
 */
public interface IEditorView<T extends Serializable, V extends IView<T>>
  extends AutoCastable, HasErrorHandle, HasSize, HasId, IView<T>, HasClose {

  /**
   * Adiciona uma ação no editor
   *
   * @param action Ação a ser adicionada
   */
  void addAction(EditorAction<T> action);

  /**
   * Adiciona uma coleção de ações no editor
   *
   * @param actions {@link EditorAction}
   */
  void addActions(Collection<EditorAction<T>> actions);

  /**
   * Cria o conteúdo do editor
   *
   * @param viewModel {@link IViewModel} do editor
   * @return {@link IView}
   */
  V createContentView(IViewModel<T> viewModel);

  /**
   * @return {@link Collection} de {@link EditorAction} padrão do editor
   */
  Collection<EditorAction<T>> createDefaultEditorActions();

  @Override
  IEditorViewModel<T> getViewModel();

  /**
   * Atualiza uma ação
   *
   * @param action {@link EditorAction}
   * @return <code>true</code> se foi atualizada, <code>false</code> caso
   *         contrário
   */
  boolean refreshAction(EditorAction<T> action);

  /**
   * Atualiza os botões
   */
  void refreshButtons();

  /**
   * Atribui o título
   *
   * @param title Título do editor
   */
  void setHeaderTitle(String title);

  /**
   * Atribui o tamanho.
   * <p>
   * A implementação aplica o limite de viewport sobre o tamanho base:
   * {@code min(largura, 95vw)} e {@code min(altura, 85vh)}, sem overflow em
   * 320px (B-04/D-17).
   *
   * @param width  largura
   * @param height altura
   */
  public void setSize(Size width, Size height);

  /**
   * Exibe o editor
   */
  void show();

}
