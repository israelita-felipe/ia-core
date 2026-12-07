package com.ia.core.communication.service.instagram;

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
public class InstagramService implements MensagemProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InstagramService.class);


    private final InstagramClient instagramClient;
    private final CommunicationConfigurationProvider communicationConfigurationProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ResultadoEnvio enviar(MensagemDTO mensagem) {
        try {
            Map<String, String> credenciais = extrairCredenciaisInstagram(mensagem);

            String apiUrl = credenciais.getOrDefault("apiUrl", "https://graph.facebook.com/v26.0");
            String accessToken = credenciais.getOrDefault("accessToken", "");
            String igUserId = credenciais.getOrDefault("igUserId", "");
            String pageId = credenciais.getOrDefault("pageId", "");

            if (accessToken.isBlank() || igUserId.isBlank()) {
                mensagem.setStatusMensagem(StatusMensagem.FALHA);
                mensagem.setMotivoFalha("Credenciais Instagram não configuradas");
                return ResultadoEnvio.falha(mensagem.getMotivoFalha());
            }

            InstagramMediaRequest mediaRequest = new InstagramMediaRequest(
                    pageId,
                    mensagem.getCorpoMensagem() != null ? mensagem.getCorpoMensagem() : ""
            );

            Map<String, Object> containerResponse = instagramClient.createContainer(
                    "Bearer " + accessToken, mediaRequest, igUserId);

            if (containerResponse == null || !Boolean.TRUE.equals(containerResponse.get("success"))) {
                mensagem.setStatusMensagem(StatusMensagem.FALHA);
                mensagem.setMotivoFalha("Erro ao criar container de mídia Instagram");
                return ResultadoEnvio.falha(mensagem.getMotivoFalha());
            }

            String containerId = (String) containerResponse.get("id");

            Map<String, Object> statusResponse = instagramClient.getMediaStatus(
                    "Bearer " + accessToken, containerId);

            if (statusResponse == null || !"FINISHED".equals(statusResponse.get("status_code"))) {
                mensagem.setStatusMensagem(StatusMensagem.FALHA);
                mensagem.setMotivoFalha("Container de mídia não finalizado");
                return ResultadoEnvio.falha(mensagem.getMotivoFalha());
            }

            InstagramPublishRequest publishRequest = new InstagramPublishRequest(containerId);
            Map<String, Object> publishResponse = instagramClient.publishMedia(
                    "Bearer " + accessToken, publishRequest, igUserId);

            if (publishResponse != null && Boolean.TRUE.equals(publishResponse.get("success"))) {
                mensagem.setStatusMensagem(StatusMensagem.ENVIADA);
                mensagem.setDataEnvio(LocalDateTime.now());
                mensagem.setIdExterno((String) publishResponse.get("id"));
                return ResultadoEnvio.sucesso(mensagem.getIdExterno());
            }

            mensagem.setStatusMensagem(StatusMensagem.FALHA);
            mensagem.setMotivoFalha("Erro ao publicar no Instagram");
            return ResultadoEnvio.falha(mensagem.getMotivoFalha());
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem Instagram: {}", e.getMessage(), e);
            return ResultadoEnvio.falha(e.getMessage());
        }
    }

    private Map<String, String> extrairCredenciaisInstagram(MensagemDTO mensagem) {
        Map<String, String> credenciais = new HashMap<>();

        try {
            if (mensagem.getCredenciais() != null && !mensagem.getCredenciais().isBlank()) {
                Map<String, Object> json = objectMapper.readValue(mensagem.getCredenciais(), Map.class);
                credenciais.put("igUserId", (String) json.getOrDefault("igUserId", ""));
                credenciais.put("accessToken", (String) json.getOrDefault("accessToken", ""));
                credenciais.put("pageId", (String) json.getOrDefault("pageId", ""));
                credenciais.put("apiUrl", (String) json.getOrDefault("apiUrl", ""));
            }
        } catch (Exception e) {
            log.debug("Falha ao parsear credenciais Instagram, usando properties: {}", e.getMessage());
        }

        var properties = communicationConfigurationProvider.getCommunicationProperties().getInstagram();
        credenciais.putIfAbsent("igUserId", properties.getIgUserId());
        credenciais.putIfAbsent("accessToken", properties.getAccessToken());
        credenciais.putIfAbsent("pageId", properties.getPageId());
        credenciais.putIfAbsent("apiUrl", properties.getApiUrl());

        return credenciais;
    }

    @Override
    public boolean validarWebhook(String payload, String signature) {
        return false;
    }
}
