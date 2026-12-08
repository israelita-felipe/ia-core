package com.ia.core.llm.service.config;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.acp.AcpClientImpl;
import com.ia.core.service.translator.Translator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Configuração de injeção de dependências para o cliente ACP (Agent Communication Protocol).
 * <p>
 * Registra {@link AcpClient} como bean Spring a partir de {@link AcpClientImpl},
 * utilizando {@link RestClient} para transporte HTTP síncrono e {@link LlmConfig}
 * para parâmetros de timeout e retry.
 * <p>
 * A URL base e a chave de API do agente ACP são lidas das propriedades
 * {@code ia-core.llm.acp.base-url} e {@code ia-core.llm.acp.api-key}. A chave
 * de API é tratada internamente por {@link AcpClientImpl}, que a mascara em logs
 * e mensagens de erro (nunca exposta em texto claro).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AcpClient
 * @see AcpClientImpl
 * @see LlmConfig
 * @see Translator
 */
@Configuration
public class AcpClientConfig {

    /**
     * Cria um {@link RestClient} genérico para comunicação com agentes ACP.
     * <p>
     * A URL base é definida internamente por {@link AcpClientImpl} a partir da
     * propriedade {@code acpBaseUrl}; este bean apenas provê a instância base.
     *
     * @return instância de {@link RestClient} configurada
     */
    @Bean
    public RestClient acpRestClient() {
        return RestClient.builder().build();
    }

    /**
     * Cria um tradutor simples para mensagens de erro do cliente ACP.
     * <p>
     * Utilizado em caminhos de erro de {@link AcpClientImpl}; em operação
     * normal o tradutor não é consultado.
     *
     * @return tradutor que retorna a chave de tradução como mensagem
     */
    @Bean
    public Translator acpTranslator() {
        return new Translator() {
            @Override
            public List<Locale> getProvidedLocales() {
                return Collections.singletonList(Locale.of("pt", "BR"));
            }

            @Override
            public String getTranslation(String key, Locale locale, Object... params) {
                return key != null ? key : "";
            }
        };
    }

    /**
     * Cria o bean {@link AcpClient} com implementação baseada em {@link RestClient}.
     *
     * @param restClient  cliente REST para transporte HTTP; não pode ser {@code null}
     * @param llmConfig   configuração do módulo LLM (timeout, retry); não pode ser {@code null}
     * @param translator  tradutor para mensagens de erro; não pode ser {@code null}
     * @param acpBaseUrl  URL base do endpoint ACP (propriedade {@code ia-core.llm.acp.base-url})
     * @param acpApiKey   chave de API do endpoint ACP (propriedade {@code ia-core.llm.acp.api-key});
     *                      mascarada em logs pelo {@link AcpClientImpl}
     * @return instância de {@link AcpClient} configurada
     */
    @Bean
    public AcpClient acpClient(RestClient restClient,
                               LlmConfig llmConfig,
                               Translator translator,
                               @Value("${ia-core.llm.acp.base-url:http://localhost:8080}") String acpBaseUrl,
                               @Value("${ia-core.llm.acp.api-key:default-acp-key}") String acpApiKey) {
        return new AcpClientImpl(restClient, llmConfig, translator, acpBaseUrl, acpApiKey);
    }
}
