package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExtratorEntidadesRelacoesTest {

    @Mock
    private LlmChatService llmChatService;

    @InjectMocks
    private ExtratorEntidadesRelacoes service;

    @Test
    @DisplayName("extrairClasses com texto vazio retorna lista vazia")
    void extrairClasses_textoVazio() {
        List<String> resultado = service.extrairClasses("", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairClasses com texto nulo retorna lista vazia")
    void extrairClasses_textoNulo() {
        List<String> resultado = service.extrairClasses(null, "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairClasses com texto válido retorna classes")
    void extrairClasses_comTexto() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Pessoa\nAnimal\nVeiculo")
            .sessionId("session-1")
            .build());

        List<String> resultado = service.extrairClasses("Texto sobre pessoa e animal", "session-1");
        assertThat(resultado).hasSize(3);
        assertThat(resultado).contains("Pessoa", "Animal", "Veiculo");
    }

    @Test
    @DisplayName("extrairPropriedadesObjeto com texto vazio retorna lista vazia")
    void extrairPropriedadesObjeto_textoVazio() {
        List<String> resultado = service.extrairPropriedadesObjeto("", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairPropriedadesObjeto com texto válido retorna propriedades")
    void extrairPropriedadesObjeto_comTexto() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("temNome\ntemIdade\ntemEndereco")
            .sessionId("session-1")
            .build());

        List<String> resultado = service.extrairPropriedadesObjeto("Texto com propriedades", "session-1");
        assertThat(resultado).hasSize(3);
        assertThat(resultado).contains("temNome", "temIdade", "temEndereco");
    }

    @Test
    @DisplayName("extrairIndividuos com texto vazio retorna lista vazia")
    void extrairIndividuos_textoVazio() {
        List<String> resultado = service.extrairIndividuos("", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairIndividuos com texto válido retorna indivíduos")
    void extrairIndividuos_comTexto() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Joao\nMaria\nPedro")
            .sessionId("session-1")
            .build());

        List<String> resultado = service.extrairIndividuos("Texto com individuos", "session-1");
        assertThat(resultado).hasSize(3);
        assertThat(resultado).contains("Joao", "Maria", "Pedro");
    }

    @Test
    @DisplayName("extrairRelacoes com texto vazio retorna lista vazia")
    void extrairRelacoes_textoVazio() {
        List<String> resultado = service.extrairRelacoes("", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairRelacoes com texto válido retorna relações")
    void extrairRelacoes_comTexto() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Joao:temNome:Joao Silva\nMaria:temIdade:30")
            .sessionId("session-1")
            .build());

        List<String> resultado = service.extrairRelacoes("Texto com relacoes", "session-1");
        assertThat(resultado).hasSize(2);
        assertThat(resultado).contains("Joao:temNome:Joao Silva", "Maria:temIdade:30");
    }

    @Test
    @DisplayName("extrairRelacoes com linha sem dois pontos é ignorada")
    void extrairRelacoes_linhaSemDoisPontosIgnorada() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Joao:temNome:Joao Silva\nlinha sem dois pontos\nMaria:temIdade:30")
            .sessionId("session-1")
            .build());

        List<String> resultado = service.extrairRelacoes("Texto com relacoes", "session-1");
        assertThat(resultado).hasSize(2);
        assertThat(resultado).contains("Joao:temNome:Joao Silva", "Maria:temIdade:30");
    }

    @Test
    @DisplayName("extrairRelacoes com erro no LLM retorna lista vazia")
    void extrairRelacoes_erroLLM() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenThrow(new RuntimeException("Erro de conexão"));

        List<String> resultado = service.extrairRelacoes("Texto com relacoes", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairClasses com erro no LLM retorna lista vazia")
    void extrairClasses_erroLLM() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenThrow(new RuntimeException("Erro de conexão"));

        List<String> resultado = service.extrairClasses("Texto", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairPropriedadesObjeto com erro no LLM retorna lista vazia")
    void extrairPropriedadesObjeto_erroLLM() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenThrow(new RuntimeException("Erro de conexão"));

        List<String> resultado = service.extrairPropriedadesObjeto("Texto", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("extrairIndividuos com erro no LLM retorna lista vazia")
    void extrairIndividuos_erroLLM() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenThrow(new RuntimeException("Erro de conexão"));

        List<String> resultado = service.extrairIndividuos("Texto", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
    }
}
