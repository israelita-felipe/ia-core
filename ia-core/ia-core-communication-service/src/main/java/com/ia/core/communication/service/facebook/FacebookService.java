package com.ia.core.communication.service.facebook;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.service.config.CommunicationConfigurationProvider;
import com.ia.core.communication.service.mensagem.MensagemProvider;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class FacebookService implements MensagemProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FacebookService.class);


    private final FacebookClient facebookClient;
    private final CommunicationConfigurationProvider communicationConfigurationProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ResultadoEnvio enviar(MensagemDTO mensagem) {
        try {
            Map<String, String> credenciais = extrairCredenciaisFacebook(mensagem);

            String apiUrl = credenciais.getOrDefault("apiUrl", "https://graph.facebook.com/v26.0");
            String accessToken = credenciais.getOrDefault("pageAccessToken", "");
            String pageId = credenciais.getOrDefault("pageId", "");

            if (accessToken.isBlank() || pageId.isBlank()) {
                mensagem.setStatusMensagem(StatusMensagem.FALHA);
                mensagem.setMotivoFalha("Credenciais Facebook não configuradas");
                return ResultadoEnvio.falha(mensagem.getMotivoFalha());
            }

            FacebookMessageRequest request = new FacebookMessageRequest(
                    mensagem.getCorpoMensagem() != null ? mensagem.getCorpoMensagem() : ""
            );

            Map<String, Object> response = facebookClient.publishPost("Bearer " + accessToken, request, pageId);

            if (response != null && Boolean.TRUE.equals(response.get("success"))) {
                mensagem.setStatusMensagem(StatusMensagem.ENVIADA);
                mensagem.setDataEnvio(LocalDateTime.now());
                mensagem.setIdExterno((String) response.get("id"));
                return ResultadoEnvio.sucesso(mensagem.getIdExterno());
            }

            mensagem.setStatusMensagem(StatusMensagem.FALHA);
            mensagem.setMotivoFalha("Erro ao publicar no Facebook");
            return ResultadoEnvio.falha(mensagem.getMotivoFalha());
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem Facebook: {}", e.getMessage(), e);
            return ResultadoEnvio.falha(e.getMessage());
        }
    }

    private Map<String, String> extrairCredenciaisFacebook(MensagemDTO mensagem) {
        Map<String, String> credenciais = new HashMap<>();

        try {
            if (mensagem.getCredenciais() != null && !mensagem.getCredenciais().isBlank()) {
                Map<String, Object> json = objectMapper.readValue(mensagem.getCredenciais(), Map.class);
                credenciais.put("pageId", (String) json.getOrDefault("pageId", ""));
                credenciais.put("pageAccessToken", (String) json.getOrDefault("pageAccessToken", ""));
                credenciais.put("apiUrl", (String) json.getOrDefault("apiUrl", ""));
            }
        } catch (Exception e) {
            log.debug("Falha ao parsear credenciais Facebook, usando properties: {}", e.getMessage());
        }

        var properties = communicationConfigurationProvider.getCommunicationProperties().getFacebook();
        credenciais.putIfAbsent("pageId", properties.getPageId());
        credenciais.putIfAbsent("pageAccessToken", properties.getPageAccessToken());
        credenciais.putIfAbsent("apiUrl", properties.getApiUrl());

        return credenciais;
    }

    @Override
    public boolean validarWebhook(String payload, String signature) {
        return false;
    }
}
