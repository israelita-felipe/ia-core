package com.ia.core.llm.view.construcao.page;

import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.view.components.properties.HasButtonCreator;
import com.ia.core.view.components.properties.HasTextAreaCreator;
import com.ia.core.view.components.properties.HasTextFieldCreator;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

/**
 * Página Vaadin do fluxo de construção de ontologia por diálogo (F3).
 * <p>
 * Mostra o progresso do job (status, axiomas e turnos), permite enviar
 * mensagens, atualizar o progresso e cancelar. A ontologia de entendimento não
 * é exibida.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ConstrucaoPageViewModel
 */
@Route("construcao-ontologia")
public class ConstrucaoPageView extends VerticalLayout
  implements HasButtonCreator, HasTextAreaCreator, HasTextFieldCreator {

  private final ConstrucaoPageViewModel viewModel;
  private final TextField dominio = createTextField("Domínio", null);
  private final Button iniciar = createButton("Iniciar", null);
  private final TextArea mensagem = createTextArea("Mensagem", null);
  private final Button enviar = createButton("Enviar", null);
  private final Button atualizar = createButton("Atualizar progresso", null);
  private final Button cancelar = createButton("Cancelar", null);
  private final Pre progresso = new Pre("Inicie um job informando um domínio.");

  /**
   * @param viewModel view model da página
   */
  public ConstrucaoPageView(ConstrucaoPageViewModel viewModel) {
    this.viewModel = viewModel;
    setSizeFull();
    setPadding(true);
    setSpacing(true);
    iniciar.addClickListener(event -> render(viewModel.iniciar(dominio.getValue())));
    enviar.addClickListener(event -> {
      render(viewModel.enviar(mensagem.getValue()));
      mensagem.clear();
    });
    atualizar.addClickListener(event -> render(viewModel.atualizarProgresso()));
    cancelar.addClickListener(event -> render(viewModel.cancelar()));
    add(new H2("Construção de Ontologia"), dominio, iniciar, mensagem,
        new HorizontalLayout(enviar, atualizar, cancelar), progresso);
  }

  private void render(ResultadoConstrucaoOntologiaDTO resultado) {
    if (resultado == null) {
      progresso.setText("Inicie um job antes de interagir.");
      return;
    }
    int axiomas = resultado.getStatistics() != null ? resultado.getStatistics().getAxiomCount() : 0;
    int turnos = resultado.getStatistics() != null ? resultado.getStatistics().getIterationsUsed() : 0;
    StringBuilder texto = new StringBuilder()
        .append("jobId: ").append(resultado.getJobId()).append('\n')
        .append("status: ").append(resultado.getStatus()).append('\n')
        .append("axiomas: ").append(axiomas).append(" | turnos: ").append(turnos).append('\n');
    if (resultado.getMensagem() != null) {
      texto.append('\n').append(resultado.getMensagem());
    }
    if (resultado.getErrorMessage() != null) {
      texto.append('\n').append("erro: ").append(resultado.getErrorMessage());
    }
    progresso.setText(texto.toString());
  }

  /**
   * @return campo de domínio
   */
  public TextField getDominioField() {
    return dominio;
  }

  /**
   * @return campo de mensagem
   */
  public TextArea getMensagemField() {
    return mensagem;
  }

  /**
   * @return botão de iniciar
   */
  public Button getIniciarButton() {
    return iniciar;
  }

  /**
   * @return botão de enviar
   */
  public Button getEnviarButton() {
    return enviar;
  }

  /**
   * @return botão de cancelar
   */
  public Button getCancelarButton() {
    return cancelar;
  }

  /**
   * @return área de progresso
   */
  public Pre getProgressoField() {
    return progresso;
  }
}
