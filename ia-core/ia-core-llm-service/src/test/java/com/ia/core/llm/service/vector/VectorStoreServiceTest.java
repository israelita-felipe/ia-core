package com.ia.core.llm.service.vector;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class VectorStoreServiceTest {

  private final VectorStore vectorStore = mock(VectorStore.class);
  private final VectorStoreService service = new VectorStoreService(vectorStore);

  @Test
  @DisplayName("getQuestionAnswerAdvisor cria advisor com o VectorStore")
  void getQuestionAnswerAdvisor() {
    QuestionAnswerAdvisor advisor = service.getQuestionAnswerAdvisor();
    assertThat(advisor).isNotNull();
  }

  @Test
  @DisplayName("getSimilarityThreshold retorna o limiar padrão")
  void getSimilarityThreshold() {
    assertThat(service.getSimilarityThreshold()).isCloseTo(0.85, within(0.0001));
  }

  @Test
  @DisplayName("learn divide o texto e envia os documentos ao VectorStore")
  @SuppressWarnings("unchecked")
  void learn() {
    StringBuilder texto = new StringBuilder();
    for (int i = 0; i < 200; i++) {
      texto.append("Ontologia de exemplo com regras de negócio. ");
    }

    service.learn(texto.toString());

    ArgumentCaptor<List<Document>> captor = ArgumentCaptor.forClass(List.class);
    verify(vectorStore).accept(captor.capture());
    assertThat(captor.getValue()).isNotEmpty();
  }
}
