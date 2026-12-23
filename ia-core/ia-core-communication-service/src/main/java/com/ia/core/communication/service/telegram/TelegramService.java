package com.ia.core.communication.service.telegram;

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

import java.util.HashMap;
import java.util.Map;

/**
 * Serviço para interação com a API do Telegram.
 * <p>
 * Implementa a interface MensagemProvider para envio de mensagens
 * através do canal Telegram. Utiliza Feign Client para maior
 * resiliência e integração com Resilience4j.
 * <p>
 * Principais funcionalidades:
 * <ul>
 *   <li>Envio de mensagens de texto</li>
 *   <li>Envio de mensagens em formato HTML</li>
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
public class TelegramService implements MensagemProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TelegramService.class);



  private final TelegramClient telegramClient;
  private final CommunicationConfigurationProvider communicationConfigurationProvider;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public ResultadoEnvio enviar(MensagemDTO mensagem) {
    return enviarTelegram(mensagem);
  }

  /**
   * Extrai credenciais do Telegram a partir do JSON de credenciais dinâmicas
   * ou das properties globais.
   *
   * @param mensagem mensagem com possíveis credenciais dinâmicas
   * @return mapa com botToken, chatId, apiUrl e parseMode resolvidos
   */
  private Map<String, String> extrairCredenciaisTelegram(MensagemDTO mensagem) {
    Map<String, String> credenciais = new HashMap<>();

    try {
      if (mensagem.getCredenciais() != null && !mensagem.getCredenciais().isBlank()) {
        Map<String, Object> json = objectMapper.readValue(mensagem.getCredenciais(), Map.class);
        credenciais.put("botToken", (String) json.getOrDefault("botToken", ""));
        credenciais.put("chatId", (String) json.getOrDefault("chatId", ""));
        credenciais.put("apiUrl", (String) json.getOrDefault("apiUrl", ""));
        credenciais.put("parseMode", (String) json.getOrDefault("parseMode", ""));
      }
    } catch (Exception e) {
      log.debug("Falha ao parsear credenciais Telegram, usando properties: {}", e.getMessage());
    }

    var properties = communicationConfigurationProvider.getCommunicationProperties().getTelegram();
    credenciais.putIfAbsent("botToken", properties.getBotToken());
    credenciais.putIfAbsent("chatId", properties.getChatId());
    credenciais.putIfAbsent("apiUrl", properties.getApiUrl());
    credenciais.putIfAbsent("parseMode", properties.isEnableHtml() ? "HTML" : "");

    return credenciais;
  }

  /**
   * Envia uma mensagem de texto pelo Telegram.
   *
   * @param mensagem dados da mensagem
   * @return resultado do envio
   */
  @Tool(description = "Envia uma mensagem de texto via Telegram Bot API para um destinatário específico. " +
             "Utiliza o campo telefoneDestinatario como chat_id do Telegram e corpoMensagem como conteúdo da mensagem. " +
             "Suporta modo de parseamento configurável (texto ou HTML). " +
             "Útil para notificações, alertas e interações com usuários via Telegram. " +
             "Retorna resultado do envio com message_id ou detalhes da falha.")
  @Resilient(ResilienceProfile.EXTERNAL_API)
  public ResultadoEnvio enviarTelegram(
          @ToolParam(description = "Dados da mensagem Telegram a ser enviada (MensagemDTO, obrigatório). " +
                          "Inclui telefoneDestinatario (chat_id) e corpoMensagem (conteúdo da mensagem).", required = true) MensagemDTO mensagem) {
    try {
      Map<String, String> credenciais = extrairCredenciaisTelegram(mensagem);

      String chatId = mensagem.getTelefoneDestinatario() != null
          ? mensagem.getTelefoneDestinatario()
          : credenciais.getOrDefault("chatId", "");

      String parseMode = credenciais.getOrDefault("parseMode", "");

      // Cria o request
      TelegramMessageRequest request = new TelegramMessageRequest(
          chatId, mensagem.getCorpoMensagem() != null ? mensagem.getCorpoMensagem() : "", parseMode);

      // Envia via Feign Client
      Map<String, Object> response = telegramClient.sendMessage(request);

      if (response != null) {
        Boolean ok = (Boolean) response.get("ok");
        if (Boolean.TRUE.equals(ok)) {
          Map<String, Object> result = (Map<String, Object>) response.get("result");
          if (result != null && result.get("message_id") != null) {
            Long messageId = ((Number) result.get("message_id")).longValue();
            log.info("Mensagem Telegram enviada com sucesso para {}: message_id={}",
                     chatId, messageId);
            return ResultadoEnvio.sucesso(String.valueOf(messageId));
          }
        } else {
          String errorDescription = response.get("description") != null
              ? response.get("description").toString() : "Erro desconhecido";
          log.error("Falha ao enviar mensagem Telegram: {}", errorDescription);
          return ResultadoEnvio.falha(errorDescription);
        }
      }

      return ResultadoEnvio.falha("Erro ao enviar mensagem Telegram");

    } catch (Exception e) {
      log.error("Erro ao enviar mensagem Telegram: {}", e.getMessage(), e);
      return ResultadoEnvio.falha(e.getMessage());
    }
  }

  /**
   * Envia uma mensagem HTML pelo Telegram.
   *
   * @param mensagem dados da mensagem
   * @return resultado do envio
   */
  @Tool(description = "Envia uma mensagem em formato HTML via Telegram Bot API para um destinatário específico. " +
             "Suporta formatação HTML rica no corpo da mensagem (negrito, itálico, links, etc.). " +
             "Utiliza o campo telefoneDestinatario como chat_id do Telegram e corpoMensagem como conteúdo HTML. " +
             "Útil para mensagens formatadas, newsletters e comunicações com estilo via Telegram. " +
             "Retorna resultado do envio com message_id ou detalhes da falha.")
  @Resilient(ResilienceProfile.EXTERNAL_API)
  public ResultadoEnvio enviarTelegramHtml(
          @ToolParam(description = "Dados da mensagem HTML Telegram a ser enviada (MensagemDTO, obrigatório). " +
                          "Inclui telefoneDestinatario (chat_id) e corpoMensagem (conteúdo HTML).", required = true) MensagemDTO mensagem) {
    try {
      Map<String, String> credenciais = extrairCredenciaisTelegram(mensagem);

      String chatId = mensagem.getTelefoneDestinatario() != null
          ? mensagem.getTelefoneDestinatario()
          : credenciais.getOrDefault("chatId", "");

      String parseMode = credenciais.getOrDefault("parseMode", "HTML");

      TelegramMessageRequest request = new TelegramMessageRequest(
          chatId, mensagem.getCorpoMensagem() != null ? mensagem.getCorpoMensagem() : "", parseMode);

      Map<String, Object> response = telegramClient.sendMessage(request);

      if (response != null) {
        Boolean ok = (Boolean) response.get("ok");
        if (Boolean.TRUE.equals(ok)) {
          Map<String, Object> result = (Map<String, Object>) response.get("result");
          if (result != null && result.get("message_id") != null) {
            Long messageId = ((Number) result.get("message_id")).longValue();
            return ResultadoEnvio.sucesso(String.valueOf(messageId));
          }
        }
      }

      return ResultadoEnvio.falha("Erro ao enviar mensagem HTML Telegram");

    } catch (Exception e) {
      log.error("Erro ao enviar mensagem HTML Telegram: {}",
                e.getMessage(), e);
      return ResultadoEnvio.falha(e.getMessage());
    }
  }

  @Override
  public boolean validarWebhook(String payload, String signature) {
    if (payload == null || payload.isBlank() || signature == null || signature.isBlank()) {
      log.warn("Webhook Telegram rejeitado: payload ou signature ausente");
      return false;
    }

    try {
      String secretToken = communicationConfigurationProvider.getCommunicationProperties().getTelegram().getBotToken();
      if (secretToken == null || secretToken.isBlank()) {
        log.error("Bot token não configurado para validação de webhook");
        return false;
      }

      javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
      javax.crypto.spec.SecretKeySpec keySpec = new javax.crypto.spec.SecretKeySpec(
          secretToken.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
      mac.init(keySpec);
      byte[] hmacBytes = mac.doFinal(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
      String computedSignature = java.util.HexFormat.of().formatHex(hmacBytes);

      boolean valid = java.security.MessageDigest.isEqual(
          computedSignature.getBytes(java.nio.charset.StandardCharsets.UTF_8),
          signature.getBytes(java.nio.charset.StandardCharsets.UTF_8));

      if (!valid) {
        log.warn("Webhook Telegram rejeitado: assinatura inválida");
      }
      return valid;
    } catch (Exception e) {
      log.error("Erro ao validar webhook Telegram: {}", e.getMessage());
      return false;
    }
  }

  /**
   * Envia mensagem usando o chat padrão configurado.
   *
   * @param mensagem mensagem a ser enviada
   * @return resultado do envio
   */
  /**
   * Envia uma mensagem para o chat padrão do Telegram.
   *
   * @param mensagem dados da mensagem
   * @return resultado do envio
   */
  @Tool(description = "Envia uma mensagem via Telegram para o chat padrão configurado no sistema. " +
             "Não requer especificar o chat_id pois utiliza o valor padrão da configuração. " +
             "Útil para notificações de sistema, alertas de monitoramento e broadcasts para canais fixos. " +
             "Retorna resultado do envio com message_id ou detalhes da falha.")
  @Resilient(ResilienceProfile.EXTERNAL_API)
  public ResultadoEnvio enviarParaChatDefault(
          @ToolParam(description = "Dados da mensagem Telegram a ser enviada (MensagemDTO, obrigatório). " +
                          "Inclui corpoMensagem (conteúdo da mensagem). O chat_id será o padrão configurado.", required = true) MensagemDTO mensagem) {
    String defaultChatId = communicationConfigurationProvider.getCommunicationProperties().getTelegram().getChatId();
    if (defaultChatId != null) {
      mensagem.setTelefoneDestinatario(defaultChatId);
    }
    return enviarTelegram(mensagem);
  }
}
