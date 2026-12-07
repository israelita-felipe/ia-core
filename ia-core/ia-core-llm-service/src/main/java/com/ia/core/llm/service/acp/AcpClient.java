package com.ia.core.llm.service.acp;

import com.ia.core.llm.service.model.acp.AcpChatRequest;
import com.ia.core.llm.service.model.acp.AcpChatResponse;

/**
 * Cliente de comunicação com agentes via protocolo ACP (Agent Communication Protocol).
 * <p>
 * Define o contrato para envio de requisições de chat a um agente ACP e obtenção
 * da respectiva resposta. Implementações concretas são responsáveis pelo transporte
 * (HTTP, gRPC, etc.) e devem ser isentas de dependência do Spring AI ou Ollama,
 * de modo que a camada de serviço permaneça desacoplada de qualquer provedor específico.
 *
 * <p>Exemplo de uso:</p>
 * <pre>{@code
 *   AcpClient client = new AcpClientRestImpl(baseUrl, apiKey);
 *   AcpChatResponse resposta = client.send(requisicao);
 * }</pre>
 *
 * @see AcpChatRequest
 * @see AcpChatResponse
 * @see AcpCommunicationException
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AcpClient {

    /**
     * Envia uma requisição de chat ao agente via ACP e retorna a resposta gerada.
     *
     * @param request requisição de chat contendo texto, sessão e parâmetros do modelo;
     *                não pode ser {@code null}
     * @return resposta gerada pelo agente, nunca {@code null}
     * @throws AcpCommunicationException em caso de falha de conexão, timeout ou erro
     *                                   de protocolo na comunicação com o agente
     * @throws IllegalArgumentException  se {@code request} for {@code null}
     */
    AcpChatResponse send(AcpChatRequest request);
}
