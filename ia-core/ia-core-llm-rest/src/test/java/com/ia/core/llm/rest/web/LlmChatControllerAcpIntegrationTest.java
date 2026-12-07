package com.ia.core.llm.rest.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração REST (MockMvc) para os endpoints de chat via ACP
 * expostos por {@link LlmChatController}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@WebMvcTest(LlmChatController.class)
class LlmChatControllerAcpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private LlmChatService llmChatService;

    @Test
    @DisplayName("Sucesso: requisição válida retorna 200 com resposta preenchida")
    void ask_validRequest_returns200WithResponse() throws Exception {
        LlmChatRequestDTO request = LlmChatRequestDTO.builder()
            .texto("Olá")
            .sessionId("session-1")
            .build();

        LlmChatResponseDTO response = LlmChatResponseDTO.builder()
            .resposta("Resposta do modelo")
            .sessionId("session-1")
            .build();

        when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/1/llm/chat/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.resposta").value("Resposta do modelo"))
            .andExpect(jsonPath("$.sessionId").value("session-1"));
    }

    @Test
    @DisplayName("Erro de validação: texto ausente retorna 400")
    void ask_missingText_returns400() throws Exception {
        LlmChatRequestDTO request = LlmChatRequestDTO.builder()
            .sessionId("session-1")
            .build();

        mockMvc.perform(post("/api/1/llm/chat/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Verifica que acpApiKey não aparece na resposta")
    void ask_responseDoesNotContainAcpApiKey() throws Exception {
        LlmChatRequestDTO request = LlmChatRequestDTO.builder()
            .texto("Olá")
            .sessionId("session-1")
            .build();

        LlmChatResponseDTO response = LlmChatResponseDTO.builder()
            .resposta("Resposta do modelo")
            .sessionId("session-1")
            .build();

        when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(response);

        String body = mockMvc.perform(post("/api/1/llm/chat/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();

        org.junit.jupiter.api.Assertions.assertFalse(body.contains("acpApiKey"));
    }
}
