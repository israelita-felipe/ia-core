package com.ia.core.communication.service.whatsapp;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.service.config.CommunicationConfigurationProvider;
import com.ia.core.communication.service.mensagem.MensagemProvider;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Serviço para interação com a API do WhatsApp Business.
 * <p>
 * Implementa a interface MensagemProvider para envio de mensagens
 * através do canal WhatsApp. Utiliza Feign Client para maior
 * resiliência e integração com Resilience4j.
 * <p>
 * Principais funcionalidades:
 * <ul>
 *   <li>Envio de mensagens de texto</li>
 *   <li>Validação de webhooks</li>
 *   <li>Tratamento de erros de envio</li>
 *   <li>Suporte a credenciais dinâmicas via {@link MensagemDTO#credenciais}</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class WhatsAppService implements MensagemProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WhatsAppService.class);


  private final WhatsAppClient whatsAppClient;
  private final CommunicationConfigurationProvider communicationConfigurationProvider;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public ResultadoEnvio enviar(MensagemDTO mensagem) {
    try {
      mensagem = enviarMensagem(mensagem);
      return ResultadoEnvio.sucesso(mensagem.getIdExterno());
    } catch (Exception e) {
      log.error("Erro ao enviar mensagem WhatsApp: {}", e.getMessage(), e);
      return ResultadoEnvio.falha(e.getLocalizedMessage());
    }
  }

  /**
   * Extrai credenciais do WhatsApp a partir do JSON de credenciais dinâmicas
   * ou das properties globais.
   *
   * @param mensagem mensagem com possíveis credenciais dinâmicas
   * @return mapa com accessToken, phoneNumberId e apiUrl resolvidos
   */
  private Map<String, String> extrairCredenciaisWhatsApp(MensagemDTO mensagem) {
    Map<String, String> credenciais = new HashMap<>();

    try {
      if (mensagem.getCredenciais() != null && !mensagem.getCredenciais().isBlank()) {
        Map<String, Object> json = objectMapper.readValue(mensagem.getCredenciais(), Map.class);
        credenciais.put("accessToken", (String) json.getOrDefault("accessToken", ""));
        credenciais.put("phoneNumberId", (String) json.getOrDefault("phoneNumberId", ""));
        credenciais.put("apiUrl", (String) json.getOrDefault("apiUrl", ""));
      }
    } catch (Exception e) {
      log.debug("Falha ao parsear credenciais WhatsApp, usando properties: {}", e.getMessage());
    }

    var properties = communicationConfigurationProvider.getCommunicationProperties().getWhatsapp();
    credenciais.putIfAbsent("accessToken", properties.getApiKey());
    credenciais.putIfAbsent("phoneNumberId", properties.getPhoneNumberId());
    credenciais.putIfAbsent("apiUrl", properties.getApiUrl());

    return credenciais;
  }

  /**
   * Envia uma mensagem via WhatsApp.
   *
   * @param mensagem Entidade Mensagem a ser enviada
   * @return Mensagem atualizada com o status
   */
  /**
   * Envia uma mensagem pelo WhatsApp.
   *
   * @param mensagem dados da mensagem
   * @return mensagem enviada
   */
  @Tool(description = "Envia uma mensagem de texto via WhatsApp Business API para um destinatário específico. " +
             "Utiliza o campo telefoneDestinatario como número de WhatsApp e corpoMensagem como conteúdo da mensagem. " +
             "Integra-se com a API do WhatsApp Business através de Feign Client com resiliência. " +
             "Útil para comunicações diretas, notificações e interações com usuários via WhatsApp. " +
             "Retorna mensagem atualizada com status de envio e ID externo da mensagem.")
  @Resilient(ResilienceProfile.EXTERNAL_API)
  public MensagemDTO enviarMensagem(
          @ToolParam(description = "Dados da mensagem WhatsApp a ser enviada (MensagemDTO, obrigatório). " +
                          "Inclui telefoneDestinatario (número de WhatsApp) e corpoMensagem (conteúdo da mensagem).", required = true) MensagemDTO mensagem) {
    if (mensagem == null) {
      log.warn("Mensagem nula recebida para envio WhatsApp");
      return mensagem;
    }

    try {
      Map<String, String> credenciais = extrairCredenciaisWhatsApp(mensagem);

      String apiUrl = credenciais.getOrDefault("apiUrl", "https://graph.facebook.com/v18.0");
      String accessToken = credenciais.getOrDefault("accessToken", "");
      String phoneNumberId = credenciais.getOrDefault("phoneNumberId", "");

      if (accessToken.isBlank() || phoneNumberId.isBlank()) {
        log.warn("Credenciais WhatsApp incompletas para mensagem id={}", mensagem.getId());
        mensagem.setStatusMensagem(StatusMensagem.FALHA);
        mensagem.setMotivoFalha("Credenciais WhatsApp não configuradas");
        return mensagem;
      }

      String bearerToken = "Bearer " + accessToken;

      // Cria o request
      Map<String, String> textMessage = new HashMap<>();
      textMessage.put("body", mensagem.getCorpoMensagem() != null ? mensagem.getCorpoMensagem() : "");

      WhatsAppMessageRequest request = new WhatsAppMessageRequest(
          "whatsapp",
          mensagem.getTelefoneDestinatario() != null ? mensagem.getTelefoneDestinatario() : "",
          "text",
          textMessage
      );

      String targetUrl = apiUrl.endsWith("/") ? apiUrl + phoneNumberId + "/messages" : apiUrl + "/" + phoneNumberId + "/messages";
      Map<String, Object> response = whatsAppClient.sendMessage(bearerToken, request);

      if (response != null) {
        mensagem.setStatusMensagem(StatusMensagem.ENVIADA);
        mensagem.setDataEnvio(LocalDateTime.now());

        // Extrai o ID da mensagem da resposta
        if (response.containsKey("messages")) {
          @SuppressWarnings("unchecked")
          java.util.List<Map<String, Object>> messages = (java.util.List<Map<String, Object>>) response
              .get("messages");
          if (messages != null && !messages.isEmpty() && messages.get(0) != null) {
            mensagem.setIdExterno((String) messages.get(0).get("id"));
          }
        }
      } else {
        mensagem.setStatusMensagem(StatusMensagem.FALHA);
        mensagem.setMotivoFalha("Erro ao enviar mensagem para API do WhatsApp");
      }

    } catch (Exception e) {
      log.error("Erro ao enviar mensagem WhatsApp: {}", e.getMessage(), e);
      mensagem.setStatusMensagem(StatusMensagem.FALHA);
      mensagem.setMotivoFalha(e.getMessage());
    }

    return mensagem;
  }

  @Override
  public boolean validarWebhook(String payload, String signature) {
    return false;
  }

}
