package com.ia.core.llm.view.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.server.VaadinService;
/**
 * Dialog de chat para interação com agentes guiados por ontologia.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ChatDialog extends Dialog {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChatDialog.class);


  private final TextArea chatArea;
  private final TextArea mensagemField;
  private final Button enviarButton;
  private final Button fecharButton;
  private final H3 titulo;

  private StringBuilder historicoChat = new StringBuilder();

  public ChatDialog() {
    setSizeFull();
    setWidth("800px");
    setHeight("600px");

    // Header
    titulo = new H3(t("llm.chat.dialog.title"));

    // Área de chat (somente leitura)
    chatArea = new TextArea(t("llm.chat.dialog.conversation"));
    chatArea.setReadOnly(true);
    chatArea.setWidthFull();
    chatArea.setHeight("400px");
    chatArea.setValue(t("llm.chat.dialog.welcome"));

    // Campo de entrada de mensagem
    mensagemField = new TextArea(t("llm.chat.dialog.message"));
    mensagemField.setPlaceholder(t("llm.chat.dialog.placeholder.message"));
    mensagemField.setWidthFull();
    mensagemField.setHeight("80px");

    // Botões
    enviarButton = new Button(t("llm.chat.dialog.button.send"), VaadinIcon.PAPERPLANE.create());
    enviarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
    enviarButton.addClickListener(e -> enviarMensagem());

    fecharButton = new Button(t("llm.chat.dialog.button.close"), VaadinIcon.CLOSE.create());
    fecharButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
    fecharButton.addClickListener(e -> close());

    HorizontalLayout buttonLayout = new HorizontalLayout(enviarButton, fecharButton);
    buttonLayout.setWidthFull();
    buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

    // Layout principal
    VerticalLayout layout = new VerticalLayout(titulo, chatArea, mensagemField, buttonLayout);
    layout.setSizeFull();
    layout.setPadding(true);
    layout.setSpacing(true);
    layout.setFlexGrow(1, chatArea);

    add(layout);
  }

  /**
   * Envia uma mensagem para o agente.
   */
  private void enviarMensagem() {
    String mensagem = mensagemField.getValue();
    if (mensagem == null || mensagem.trim().isEmpty()) {
      return;
    }

    log.info("Enviando mensagem: {}", mensagem);

    // Adiciona mensagem do usuário ao histórico
    adicionarMensagemUsuario(mensagem);

    // Limpa o campo
    mensagemField.clear();

    // Na implementação completa, chamaria o serviço REST
    // Por enquanto, simula uma resposta
    simularRespostaAgente(mensagem);
  }

  /**
   * Adiciona mensagem do usuário ao chat.
   */
  private void adicionarMensagemUsuario(String mensagem) {
    historicoChat.append("Você: ").append(mensagem).append("\n");
    chatArea.setValue(historicoChat.toString());
  }

  /**
   * Adiciona resposta do agente ao chat.
   */
  private void adicionarRespostaAgente(String resposta) {
    historicoChat.append("Agente: ").append(resposta).append("\n\n");
    chatArea.setValue(historicoChat.toString());
  }

  /**
   * Simula resposta do agente (placeholder).
   */
  private void simularRespostaAgente(String mensagem) {
    // Na implementação completa, chamaria o serviço REST
    String resposta = "Entendi sua mensagem. Processando axiomas OWL...\n" +
                     "Axioma(s) adicionado(s) à ontologia com sucesso.";

    adicionarRespostaAgente(resposta);
  }

  /**
   * Define o título do dialog.
   */
  public void setTitulo(String titulo) {
    this.titulo.setText(titulo);
  }

  /**
   * Limpa o histórico do chat.
   */
  public void limparChat() {
    historicoChat = new StringBuilder();
    historicoChat.append("Chat limpo. Digite sua mensagem abaixo.\n\n");
    chatArea.setValue(historicoChat.toString());
  }

  /**
   * Adiciona uma mensagem programática ao chat.
   */
  public void adicionarMensagem(String mensagem, boolean isUsuario) {
    if (isUsuario) {
      adicionarMensagemUsuario(mensagem);
    } else {
      adicionarRespostaAgente(mensagem);
    }
  }

  /**
   * Obtém tradução via VaadinService I18NProvider, com fallback para a chave.
   *
   * @param chave Chave de tradução
   * @param params Parâmetros opcionais
   * @return Texto traduzido ou a própria chave se não houver tradução
   */
  private String t(String chave, Object... params) {
    try {
      var service = VaadinService.getCurrent();
      if (service != null) {
        var instantiator = service.getInstantiator();
        if (instantiator != null) {
          var i18nProvider = instantiator.getI18NProvider();
          if (i18nProvider != null) {
            return i18nProvider.getTranslation(chave, java.util.Locale.getDefault(), params);
          }
        }
      }
    } catch (Exception e) {
      // Ignorar e usar fallback
    }
    return chave;
  }
}
