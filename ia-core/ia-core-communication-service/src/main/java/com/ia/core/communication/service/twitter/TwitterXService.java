package com.ia.core.communication.service.twitter;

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
public class TwitterXService implements MensagemProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TwitterXService.class);


    private final TwitterXClient twitterXClient;
    private final CommunicationConfigurationProvider communicationConfigurationProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ResultadoEnvio enviar(MensagemDTO mensagem) {
        try {
            Map<String, String> credenciais = extrairCredenciaisTwitterX(mensagem);

            String accessToken = credenciais.getOrDefault("accessToken", "");
            if (accessToken.isBlank()) {
                mensagem.setStatusMensagem(StatusMensagem.FALHA);
                mensagem.setMotivoFalha("Credenciais Twitter/X não configuradas");
                return ResultadoEnvio.falha(mensagem.getMotivoFalha());
            }

            TwitterXMessageRequest request = new TwitterXMessageRequest(
                    mensagem.getCorpoMensagem() != null ? mensagem.getCorpoMensagem() : ""
            );

            Map<String, Object> response = twitterXClient.createTweet("Bearer " + accessToken, request);

            if (response != null && Boolean.TRUE.equals(response.get("data"))) {
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                String id = data != null ? (String) data.get("id") : null;
                mensagem.setStatusMensagem(StatusMensagem.ENVIADA);
                mensagem.setDataEnvio(LocalDateTime.now());
                mensagem.setIdExterno(id);
                return ResultadoEnvio.sucesso(id);
            }

            mensagem.setStatusMensagem(StatusMensagem.FALHA);
            mensagem.setMotivoFalha("Erro ao criar tweet");
            return ResultadoEnvio.falha(mensagem.getMotivoFalha());
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem Twitter/X: {}", e.getMessage(), e);
            return ResultadoEnvio.falha(e.getMessage());
        }
    }

    private Map<String, String> extrairCredenciaisTwitterX(MensagemDTO mensagem) {
        Map<String, String> credenciais = new HashMap<>();

        try {
            if (mensagem.getCredenciais() != null && !mensagem.getCredenciais().isBlank()) {
                Map<String, Object> json = objectMapper.readValue(mensagem.getCredenciais(), Map.class);
                credenciais.put("accessToken", (String) json.getOrDefault("accessToken", ""));
                credenciais.put("apiUrl", (String) json.getOrDefault("apiUrl", ""));
                credenciais.put("version", (String) json.getOrDefault("version", ""));
            }
        } catch (Exception e) {
            log.debug("Falha ao parsear credenciais Twitter/X, usando properties: {}", e.getMessage());
        }

        var properties = communicationConfigurationProvider.getCommunicationProperties().getTwitterX();
        credenciais.putIfAbsent("accessToken", properties.getAccessToken());
        credenciais.putIfAbsent("apiUrl", properties.getApiUrl());
        credenciais.putIfAbsent("version", properties.getApiVersion());

        return credenciais;
    }

    @Override
    public boolean validarWebhook(String payload, String signature) {
        return false;
    }
}
