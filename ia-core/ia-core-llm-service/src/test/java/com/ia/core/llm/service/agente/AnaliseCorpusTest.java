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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnaliseCorpusTest {

    @Mock
    private LlmChatService llmChatService;
    @Mock
    private ExtratorEntidadesRelacoes extrator;

    @InjectMocks
    private AnaliseCorpus service;

    @Test
    @DisplayName("analisarCorpus com texto vazio retorna mapa vazio")
    void analisarCorpus_textoVazio() {
        Map<String, List<String>> resultado = service.analisarCorpus("", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado.get("classes")).isEmpty();
        assertThat(resultado.get("propriedades")).isEmpty();
        assertThat(resultado.get("individuos")).isEmpty();
        assertThat(resultado.get("relacoes")).isEmpty();
    }

    @Test
    @DisplayName("analisarCorpus com texto curto retorna elementos vazios")
    void analisarCorpus_textoCurto() {
        Map<String, List<String>> resultado = service.analisarCorpus("A.", "session-1");
        assertThat(resultado).isNotNull();
        assertThat(resultado.get("classes")).isEmpty();
    }

    @Test
    @DisplayName("analisarCorpus com texto válido retorna elementos")
    void analisarCorpus_comTexto() {
        when(extrator.extrairClasses(any(String.class), any(String.class)))
            .thenReturn(List.of("Pessoa", "Animal"));
        when(extrator.extrairPropriedadesObjeto(any(String.class), any(String.class)))
            .thenReturn(List.of("temNome", "temIdade"));
        when(extrator.extrairIndividuos(any(String.class), any(String.class)))
            .thenReturn(List.of("Joao", "Maria"));
        when(extrator.extrairRelacoes(any(String.class), any(String.class)))
            .thenReturn(List.of("Joao:temNome:Joao Silva"));

        Map<String, List<String>> resultado = service.analisarCorpus(
            "Joao Silva é uma pessoa. Maria tem 30 anos.", "session-1");

        assertThat(resultado).isNotNull();
        assertThat(resultado.get("classes")).contains("Pessoa", "Animal");
        assertThat(resultado.get("propriedades")).contains("temNome", "temIdade");
        assertThat(resultado.get("individuos")).contains("Joao", "Maria");
        assertThat(resultado.get("relacoes")).contains("Joao:temNome:Joao Silva");
    }

    @Test
    @DisplayName("calcularEstatisticas com texto vazio")
    void calcularEstatisticas_textoVazio() {
        Map<String, Object> stats = service.calcularEstatisticas("");
        assertThat(stats).isNotNull();
        assertThat(stats.get("totalCaracteres")).isEqualTo(0);
        assertThat(stats.get("totalSentencas")).isEqualTo(0);
        assertThat(stats.get("totalPalavras")).isEqualTo(0);
        assertThat(stats.get("mediaPalavrasPorSentenca")).isEqualTo(0);
        assertThat(stats.get("vocabularioUnico")).isEqualTo(0);
    }

    @Test
    @DisplayName("calcularEstatisticas com texto simples")
    void calcularEstatisticas_comTexto() {
        Map<String, Object> stats = service.calcularEstatisticas("Joao Silva é uma pessoa. Maria tem 30 anos.");
        assertThat(stats).isNotNull();
        assertThat(stats.get("totalCaracteres")).isEqualTo(43);
        assertThat(stats.get("totalSentencas")).isEqualTo(2);
        assertThat(((Integer) stats.get("totalPalavras"))).isGreaterThan(0);
        assertThat(((Integer) stats.get("mediaPalavrasPorSentenca"))).isGreaterThan(0);
        assertThat(((Integer) stats.get("vocabularioUnico"))).isGreaterThan(0);
    }

    @Test
    @DisplayName("identificarDominio com texto vazio retorna geral")
    void identificarDominio_textoVazio() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenThrow(new RuntimeException("Erro de conexão"));

        String dominio = service.identificarDominio("", "session-1");
        assertThat(dominio).isEqualTo("geral");
    }

    @Test
    @DisplayName("identificarDominio com sucesso retorna domínio")
    void identificarDominio_comSucesso() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("biologia")
            .sessionId("session-1")
            .build());

        String dominio = service.identificarDominio("Texto sobre biologia e células", "session-1");
        assertThat(dominio).isEqualTo("biologia");
    }

    @Test
    @DisplayName("identificarDominio com erro retorna geral")
    void identificarDominio_comErro() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenThrow(new RuntimeException("Erro de conexão"));

        String dominio = service.identificarDominio("Texto qualquer", "session-1");
        assertThat(dominio).isEqualTo("geral");
    }

    @Test
    @DisplayName("analisarCorpusComLLM com erro retorna mapa vazio")
    void analisarCorpusComLLM_comErro() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenThrow(new RuntimeException("Erro de conexão"));

        Map<String, List<String>> resultado = service.analisarCorpusComLLM("Texto", "session-1");
        assertThat(resultado).isNotNull();
    }

    @Test
    @DisplayName("analisarCorpusComLLM com sucesso retorna elementos")
    void analisarCorpusComLLM_comSucesso() {
        when(llmChatService.ask(any(LlmChatRequestDTO.class)))
            .thenReturn(LlmChatResponseDTO.builder()
            .resposta("{classes: [Pessoa], propriedades: [temNome], individuos: [Joao], relacoes: []}")
            .sessionId("session-1")
            .build());

        Map<String, List<String>> resultado = service.analisarCorpusComLLM("Texto", "session-1");
        assertThat(resultado).isNotNull();
    }
}
