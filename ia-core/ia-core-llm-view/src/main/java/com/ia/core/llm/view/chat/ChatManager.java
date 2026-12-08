package com.ia.core.llm.view.chat;

import com.ia.core.llm.service.model.chat.ChatRequestDTO;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
/**
 * @author Israel Araújo
 */
/**
 * Classe que representa o gerenciamento de chat.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a ChatManager
 * dentro do sistema.
 *
 * @since 1.0
 */
@RequiredArgsConstructor
public class ChatManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChatManager.class);


  @Getter
  private final ChatClient client;

  public String ask(ChatRequestDTO request) {
    return client.ask(request);
  }

  @PostConstruct
  public void initBaseService() {
    log.info("{} inicializado com client {}", this.getClass(), client);
  }
}
