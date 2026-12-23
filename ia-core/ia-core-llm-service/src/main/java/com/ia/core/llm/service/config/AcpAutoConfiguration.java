package com.ia.core.llm.service.config;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.acp.AcpSdkClient;
import com.ia.core.service.translator.Translator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração automática do ACP (Agent Client Protocol) do módulo LLM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "ia-core.llm.acp", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AcpAutoConfiguration {

    /**
     * Cria o cliente ACP usando o builder de {@link RestClient}.
     *
     * @param restClientBuilder     builder do cliente HTTP
     * @param configurationProvider provedor da configuração LLM
     * @param translator            tradutor de mensagens
     * @return cliente ACP
     */
    @Bean
    @ConditionalOnMissingBean(name = "acpClient")
    public AcpClient acpClient(LlmConfigurationProvider configurationProvider,
                               Translator translator) {
        LlmModuleProperties.Acp acp = configurationProvider.getLlmModuleProperties().getAcp();
        String baseUrl = acp.getBaseUrl() != null && !acp.getBaseUrl().isBlank()
                ? acp.getBaseUrl()
                : "http://localhost:8080";
        // O token nunca é persistido: vem do ambiente ou do cadastro em memória.
        String apiKey = System.getenv().getOrDefault("ACP_API_KEY",
                acp.getApiKey() != null ? acp.getApiKey() : "");
        return new AcpSdkClient(configurationProvider, translator, baseUrl, apiKey);
    }

    /**
     * Cria o vector store em memória para os embeddings.
     *
     * @param embeddingModel modelo de embeddings
     * @return vector store
     */
    @Bean
    @ConditionalOnMissingBean(name = "vectorStore")
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel) {
        log.info("Configurando SimpleVectorStore com EmbeddingModel");
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
