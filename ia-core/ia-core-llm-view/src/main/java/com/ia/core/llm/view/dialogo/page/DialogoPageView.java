package com.ia.core.llm.view.dialogo.page;

import com.ia.core.llm.service.model.dialogo.DialogoResponseDTO;
import com.ia.core.llm.service.model.dialogo.FlowMode;
import com.ia.core.view.components.properties.HasButtonCreator;
import com.ia.core.view.components.properties.HasComboBoxCreator;
import com.ia.core.view.components.properties.HasTextAreaCreator;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.Route;

/**
 * Página Vaadin do fluxo de diálogo LLM (F1).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoPageViewModel
 */
@Route("dialogo")
public class DialogoPageView extends VerticalLayout
  implements HasButtonCreator, HasComboBoxCreator, HasTextAreaCreator {

  private final DialogoPageViewModel viewModel;
  private final TextArea texto = createTextArea("Mensagem", null);
  private final ComboBox<FlowMode> flowMode = createComboBox("Modo do fluxo", null);
  private final Button enviar = createButton("Enviar", null);
  private final Pre resposta = new Pre();
  private final Span aviso = new Span();

  /**
   * @param viewModel view model da página
   */
  public DialogoPageView(DialogoPageViewModel viewModel) {
    this.viewModel = viewModel;
    setSizeFull();
    setPadding(true);
    setSpacing(true);
    flowMode.setItems(FlowMode.values());
    flowMode.setValue(FlowMode.DIALOGO);
    flowMode.addValueChangeListener(event -> atualizarAviso());
    enviar.addClickListener(event -> enviar());
    add(new H2("Diálogo LLM"), texto, flowMode, aviso, enviar, resposta);
    atualizarAviso();
  }

  private void atualizarAviso() {
    aviso.setText(flowMode.getValue() == FlowMode.ENTENDIMENTO
        ? "A ontologia de entendimento é usada como contexto e não é exibida."
        : "");
  }

  private void enviar() {
    DialogoResponseDTO result = viewModel.enviar(texto.getValue(), flowMode.getValue());
    resposta.setText(result != null && result.getResposta() != null ? result.getResposta() : "");
    texto.clear();
  }

  /**
   * @return campo de texto da mensagem
   */
  public TextArea getTextoField() {
    return texto;
  }

  /**
   * @return seletor do modo do fluxo
   */
  public ComboBox<FlowMode> getFlowModeField() {
    return flowMode;
  }

  /**
   * @return botão de envio
   */
  public Button getEnviarButton() {
    return enviar;
  }

  /**
   * @return aviso do modo selecionado
   */
  public Span getAvisoField() {
    return aviso;
  }

  /**
   * @return área de resposta
   */
  public Pre getRespostaField() {
    return resposta;
  }
}
