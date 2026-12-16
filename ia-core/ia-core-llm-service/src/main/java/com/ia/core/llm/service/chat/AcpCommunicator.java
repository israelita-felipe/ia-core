package com.ia.core.llm.service.chat;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.config.LlmConfigurationProvider;
import com.ia.core.llm.service.exception.AcpCommunicationException;
import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Comunicador ACP (Agent Communication Protocol) gerenciado pelo Spring.
 * <p>
 * Substitui {@code LLMCommunicator}, que não era bean Spring e dependia
 * diretamente do Ollama (incluindo {@code OllamaChatOptions} e temperatura
 * fixa 0.1). {@code AcpCommunicator} é anotado como {@link @Component}
 * e delega a comunicação ao {@link AcpClient}, desacoplando o serviço de
 * chat de qualquer provedor específico de LLM.
 * <p>
 * Utiliza {@link LlmConfigurationProvider} para valores padrão de temperatura e número
 * máximo de tokens quando não informados na requisição.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AcpClient
 * @see LlmConfigurationProvider
 * @see AcpChatRequest
 * @see AcpChatResponse
 * @see AcpCommunicationException
 * @see com.ia.core.owl.service.LLMCommunicator
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AcpCommunicator {

    private final AcpClient acpClient;
    private final LlmConfigurationProvider llmConfigurationProvider;

    /**
     * Envia uma requisição de chat via ACP para o agente.
     * <p>
     * Delega o envio ao {@link AcpClient#send(AcpChatRequest)} e retorna
     * a resposta gerada pelo agente.
     *
     * @param request requisição de chat contendo texto, sessão e parâmetros;
     *                não pode ser {@code null}
     * @return resposta gerada pelo agente, nunca {@code null}
     * @throws AcpCommunicationException em caso de falha de comunicação com o agente
     * @throws NullPointerException      se {@code request} for {@code null}
     * @see AcpClient#send(AcpChatRequest)
     */
    public AcpChatResponse send(AcpChatRequest request) {
        Objects.requireNonNull(request, "Requisição ACP não pode ser null");
        log.debug("Enviando requisição ACP via AcpCommunicator: sessionId={}, modelo={}",
            request.getSessionId(), request.getModelo());
        return acpClient.send(request);
    }

    /**
     * Constrói e envia uma requisição de chat simples via ACP.
     * <p>
     * Monta um {@link AcpChatRequest} a partir dos parâmetros informados,
     * usando valores padrão de {@link LlmConfigurationProvider} para temperatura e
     * maxTokens quando não informados, e delega o envio ao
     * {@link AcpClient}.
     *
     * @param texto      texto da mensagem do usuário (não pode ser null ou em branco)
     * @param sessionId  identificador da sessão de chat (não pode ser null ou em branco)
     * @param modelo     modelo LLM a ser utilizado (opcional; se null, usa o padrão do agente)
     * @param temperatura temperatura para geração (opcional; se null, usa
     *                    {@link LlmConfigurationProvider#getLlmModuleProperties()})
     * @param maxTokens  número máximo de tokens na resposta (opcional; se null, usa
     *                   {@link LlmConfigurationProvider#getLlmModuleProperties()})
     * @return resposta gerada pelo agente
     * @throws AcpCommunicationException em caso de falha de comunicação
     * @throws NullPointerException      se texto ou sessionId for null
     * @see #send(AcpChatRequest)
     * @see LlmConfigurationProvider#getLlmModuleProperties()
     */
    public AcpChatResponse sendChat(String texto, String sessionId,
                                    String modelo, Double temperatura, Integer maxTokens) {
        Objects.requireNonNull(texto, "Texto da mensagem não pode ser null");
        Objects.requireNonNull(sessionId, "ID da sessão não pode ser null");

        AcpChatRequest request = AcpChatRequest.builder()
            .texto(texto)
            .sessionId(sessionId)
            .modelo(modelo)
            .temperatura(temperatura != null ? temperatura : llmConfigurationProvider.getLlmModuleProperties().getTemperature())
            .maxTokens(maxTokens != null ? maxTokens : llmConfigurationProvider.getLlmModuleProperties().getMaxTokens())
            .build();

        return send(request);
    }
}
