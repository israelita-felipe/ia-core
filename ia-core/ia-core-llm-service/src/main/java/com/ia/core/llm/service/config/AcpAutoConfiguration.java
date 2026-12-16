package com.ia.core.llm.service.config;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.acp.AcpClientImpl;
import com.ia.core.service.translator.Translator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "ia-core.llm.acp", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AcpAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "acpClient")
    public AcpClient acpClient(RestClient.Builder restClientBuilder,
                               LlmConfigurationProvider configurationProvider,
                               Translator translator) {
        LlmModuleProperties.Acp acp = configurationProvider.getLlmModuleProperties().getAcp();

        String baseUrl = acp.getWorkingDirectory() != null ? acp.getWorkingDirectory() : "http://localhost:8080";
        String apiKey = ""; // ACP não usa API key no modelo atual

        try {
            return new AcpClientImpl(
                    restClientBuilder.build(),
                    configurationProvider,
                    translator,
                    baseUrl,
                    apiKey
            );
        }
        catch (Exception e) {
            log.warn("Erro ao configurar cliente ACP: {}", e.getMessage());
            throw new RuntimeException("Falha ao configurar cliente ACP", e);
        }
    }

    @Bean
    @ConditionalOnMissingBean(name = "vectorStore")
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel) {
        log.info("Configurando SimpleVectorStore com EmbeddingModel");
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
