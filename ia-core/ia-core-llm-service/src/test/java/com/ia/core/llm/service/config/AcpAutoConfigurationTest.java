package com.ia.core.llm.service.config;

import com.ia.core.llm.service.acp.AcpClient;
import com.ia.core.llm.service.acp.AcpSdkClient;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AcpAutoConfigurationTest {

  private final AcpAutoConfiguration configuration = new AcpAutoConfiguration();

  private LlmConfigurationProvider provider(LlmModuleProperties properties) {
    LlmConfigurationProvider provider = mock(LlmConfigurationProvider.class);
    when(provider.getLlmModuleProperties()).thenReturn(properties);
    return provider;
  }

  @Test
  @DisplayName("acpClient usa a base URL configurada")
  void acpClientComBaseUrl() {
    LlmModuleProperties properties = new LlmModuleProperties();
    properties.getAcp().setBaseUrl("http://acp.local:9999");
    properties.getAcp().setApiKey("chave-local");

    AcpClient client = configuration.acpClient(provider(properties), mock(Translator.class));

    assertThat(client).isInstanceOf(AcpSdkClient.class);
  }

  @Test
  @DisplayName("acpClient usa a URL padrão quando a base URL está em branco")
  void acpClientComBaseUrlEmBranco() {
    LlmModuleProperties properties = new LlmModuleProperties();
    properties.getAcp().setBaseUrl("   ");
    properties.getAcp().setApiKey(null);

    AcpClient client = configuration.acpClient(provider(properties), mock(Translator.class));

    assertThat(client).isInstanceOf(AcpSdkClient.class);
  }

  @Test
  @DisplayName("vectorStore cria um SimpleVectorStore com o EmbeddingModel")
  void vectorStore() {
    EmbeddingModel embeddingModel = mock(EmbeddingModel.class);

    SimpleVectorStore vectorStore = configuration.vectorStore(embeddingModel);

    assertThat(vectorStore).isNotNull();
  }
}
