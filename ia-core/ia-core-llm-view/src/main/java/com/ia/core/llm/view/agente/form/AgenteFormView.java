package com.ia.core.llm.view.agente.form;

import com.ia.core.llm.model.agente.TipoAgente;
import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.service.model.agente.AgenteTranslator;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;

/**
 * View para exibição e manipulação de agente form.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a AgenteFormView
 * dentro do sistema.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class AgenteFormView
  extends FormView<AgenteDTO> {

  /**
   * @param viewModel
   */
  public AgenteFormView(IFormViewModel<AgenteDTO> viewModel, ViewFactory viewFactory) {
    super(viewModel, viewFactory);
  }

  /**
   * Cria o campo de descrição.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextArea createDescricao(String label, String help) {
    TextArea field = createTextArea(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de instruções.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextArea createInstrucoes(String label, String help) {
    TextArea field = createTextArea(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de identificador.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextField createIdentificador(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de modelo.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextField createModelo(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de título.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextField createTitulo(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de provider ACP.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  /**
   * Cria o campo de tipo do agente.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public ComboBox<TipoAgente> createTipoAgente(String label, String help) {
    ComboBox<TipoAgente> field = createEnumComboBox(label, help, TipoAgente.class);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de provider ACP.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextField createAcpProvider(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de tipo de API ACP.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextField createAcpApiType(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de URL base ACP.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextField createAcpBaseUrl(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  /**
   * Cria o campo de chave de API ACP.
   *
   * @param label rótulo
   * @param help  texto de ajuda
   * @return campo criado
   */
  public TextField createAcpApiKey(String label, String help) {
    TextField field = createTextField(label, help);
    add(field, 6);
    return field;
  }

  @Override
  public void createLayout() {
    super.createLayout();
    bind("identificador", createIdentificador($(AgenteTranslator.IDENTIFICADOR),
                                            $(AgenteTranslator.HELP.IDENTIFICADOR)));
    bind("titulo", createTitulo($(AgenteTranslator.TITULO),
                                $(AgenteTranslator.HELP.TITULO)));
    bind("descricao", createDescricao($(AgenteTranslator.DESCRICAO),
                                     $(AgenteTranslator.HELP.DESCRICAO)));
    bind("instrucoes", createInstrucoes($(AgenteTranslator.INSTRUCOES),
                                         $(AgenteTranslator.HELP.INSTRUCOES)));
    bind("modelo", createModelo($(AgenteTranslator.MODELO),
                                $(AgenteTranslator.HELP.MODELO)));
    bind("tipoAgente", createTipoAgente($(AgenteTranslator.TIPO_AGENTE),
        $(AgenteTranslator.HELP.TIPO_AGENTE)));
    bind("acpProvider", createAcpProvider($(AgenteTranslator.ACP_PROVIDER),
                                          $(AgenteTranslator.HELP.ACP_PROVIDER)));
    bind("acpApiType", createAcpApiType($(AgenteTranslator.ACP_API_TYPE),
                                        $(AgenteTranslator.HELP.ACP_API_TYPE)));
    bind("acpBaseUrl", createAcpBaseUrl($(AgenteTranslator.ACP_BASE_URL),
                                        $(AgenteTranslator.HELP.ACP_BASE_URL)));
    bind("acpApiKey", createAcpApiKey($(AgenteTranslator.ACP_API_KEY),
                                      $(AgenteTranslator.HELP.ACP_API_KEY)));
  }

  @Override
  public AgenteFormViewModel getViewModel() {
    return super.getViewModel().cast();
  }
}

