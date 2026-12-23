package com.ia.core.llm.service.session;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.service.session.port.LlmSessionRepositoryPort;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.model.session.SessionType;
import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.service.agente.AgenteRepository;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LlmSessionServiceTest {

    @Mock
    private LlmSessionRepositoryPort llmSessionRepository;
    @Mock
    private AgenteRepository agenteRepository;

    @InjectMocks
    private LlmSessionService service;

    @Test
    @DisplayName("findBySessionId retorna empty quando não existe")
    void findBySessionId_empty() {
        when(llmSessionRepository.findBySessionId("x")).thenReturn(Optional.empty());
        assertThat(service.findBySessionId("x")).isEmpty();
    }

    @Test
    @DisplayName("findBySessionId retorna DTO quando existe")
    void findBySessionId_exists() {
        LlmSession session = LlmSession.builder()
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .build();
        when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(session));
        assertThat(service.findBySessionId("sid")).isPresent();
        assertThat(service.findBySessionId("sid").get().getSessionId()).isEqualTo("sid");
    }

    @Test
    @DisplayName("isSessionActive retorna false quando não existe")
    void isSessionActive_false() {
        when(llmSessionRepository.findBySessionId("x")).thenReturn(Optional.empty());
        assertThat(service.isSessionActive("x")).isFalse();
    }

    @Test
    @DisplayName("isSessionActive retorna true quando ATIVA")
    void isSessionActive_true() {
        LlmSession session = LlmSession.builder()
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .build();
        when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(session));
        assertThat(service.isSessionActive("sid")).isTrue();
    }

    @Test
    @DisplayName("isSessionActive retorna false quando ENCERRADA")
    void isSessionActive_false_encerrada() {
        LlmSession session = LlmSession.builder()
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ENCERRADA)
            .build();
        when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(session));
        assertThat(service.isSessionActive("sid")).isFalse();
    }

    @Test
    @DisplayName("endSession lança quando não existe")
    void endSession_notFound() {
        when(llmSessionRepository.findBySessionId("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.endSession("x"))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("endSession encerra sessão com sucesso")
    void endSession_success() {
        LlmSession session = LlmSession.builder()
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .build();
        when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(session));
        when(llmSessionRepository.save(any())).thenReturn(session);
        service.endSession("sid");
        assertThat(session.getStatus()).isEqualTo(LlmSessionStatus.ENCERRADA);
        assertThat(session.getDataFim()).isNotNull();
    }

    @Test
    @DisplayName("clearSessionHistory lança quando não existe")
    void clearSessionHistory_notFound() {
        when(llmSessionRepository.findBySessionId("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.clearSessionHistory("x"))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("clearSessionHistory limpa com sucesso")
    void clearSessionHistory_success() {
        LlmSession session = LlmSession.builder()
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .historico("historico antigo")
            .build();
        when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(session));
        when(llmSessionRepository.save(any())).thenReturn(session);
        service.clearSessionHistory("sid");
        assertThat(session.getHistorico()).isNull();
    }

    @Test
    @DisplayName("findByUsuarioId retorna lista")
    void findByUsuarioId() {
        when(llmSessionRepository.findByUsuarioId("u")).thenReturn(List.of());
        assertThat(service.findByUsuarioId("u")).isEmpty();
    }

    @Test
    @DisplayName("findByStatus retorna lista")
    void findByStatus() {
        when(llmSessionRepository.findByStatus(LlmSessionStatus.ATIVA)).thenReturn(List.of());
        assertThat(service.findByStatus("ATIVA")).isEmpty();
    }

    @Test
    @DisplayName("findByStatus lança com status inválido")
    void findByStatus_invalid() {
        assertThatThrownBy(() -> service.findByStatus("INVALIDO"))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("findByStatus lança com status nulo")
    void findByStatus_null() {
        assertThatThrownBy(() -> service.findByStatus(null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("findByStatus lança com status em branco")
    void findByStatus_blank() {
        assertThatThrownBy(() -> service.findByStatus("  "))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createSession lança quando sessionId já existe")
    void createSession_exists() {
        when(llmSessionRepository.existsBySessionId("sid")).thenReturn(true);
        assertThatThrownBy(() -> service.createSession("sid", "CHAT", "u", null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createSession lança quando tipoSessao nulo")
    void createSession_tipoNulo() {
        when(llmSessionRepository.existsBySessionId("sid")).thenReturn(false);
        assertThatThrownBy(() -> service.createSession("sid", null, "u", null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createSession lança quando tipoSessao inválido")
    void createSession_tipoInvalido() {
        when(llmSessionRepository.existsBySessionId("sid")).thenReturn(false);
        assertThatThrownBy(() -> service.createSession("sid", "INVALIDO", "u", null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createSession lança quando agente não encontrado")
    void createSession_agenteNaoEncontrado() {
        when(llmSessionRepository.existsBySessionId("sid")).thenReturn(false);
        when(agenteRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createSession("sid", "CHAT", "u", 1L))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createSession com sucesso sem agente")
    void createSession_semAgente() {
        LlmSession saved = LlmSession.builder()
            .id(1L)
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .build();
        when(llmSessionRepository.existsBySessionId("sid")).thenReturn(false);
        when(llmSessionRepository.save(any())).thenReturn(saved);
        LlmSessionDTO dto = service.createSession("sid", "CHAT", "u", null);
        assertThat(dto).isNotNull();
        assertThat(dto.getSessionId()).isEqualTo("sid");
        assertThat(dto.getTipoSessao()).isEqualTo("CHAT");
        assertThat(dto.getStatus()).isEqualTo("ATIVA");
    }

    @Test
    @DisplayName("createSession com sucesso com agente")
    void createSession_comAgente() {
        Agente agente = Agente.builder().id(1L).titulo("Agente").build();
        LlmSession saved = LlmSession.builder()
            .id(1L)
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .agente(agente)
            .build();
        when(llmSessionRepository.existsBySessionId("sid")).thenReturn(false);
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));
        when(llmSessionRepository.save(any())).thenReturn(saved);
        LlmSessionDTO dto = service.createSession("sid", "CHAT", "u", 1L);
        assertThat(dto).isNotNull();
        assertThat(dto.getAgenteId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("ensureSessionExists cria quando não existe")
    void ensureSessionExists_cria() {
        LlmSession saved = LlmSession.builder()
            .id(1L)
            .sessionId("novosid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .build();
        when(llmSessionRepository.findBySessionId("novosid")).thenReturn(Optional.empty());
        when(llmSessionRepository.save(any())).thenReturn(saved);
        LlmSessionDTO dto = service.ensureSessionExists("novosid", "u");
        assertThat(dto).isNotNull();
        assertThat(dto.getSessionId()).isEqualTo("novosid");
    }

    @Test
    @DisplayName("ensureSessionExists retorna existente")
    void ensureSessionExists_existe() {
        LlmSession existente = LlmSession.builder()
            .id(1L)
            .sessionId("existe")
            .tipoSessao(SessionType.AGENTE)
            .usuarioId("u")
            .status(LlmSessionStatus.ATIVA)
            .build();
        when(llmSessionRepository.findBySessionId("existe")).thenReturn(Optional.of(existente));
        LlmSessionDTO dto = service.ensureSessionExists("existe", "u");
        assertThat(dto).isNotNull();
        assertThat(dto.getTipoSessao()).isEqualTo("AGENTE");
    }

    @Test
    @DisplayName("getContextoEntendimento retorna o contexto da sessão")
    void getContextoEntendimento() {
        LlmSession session = LlmSession.builder()
            .sessionId("sid")
            .tipoSessao(SessionType.CONVERSA_ONTOLOGIA)
            .contextoEntendimento("contexto")
            .build();
        when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(session));
        assertThat(service.getContextoEntendimento("sid")).isEqualTo("contexto");
    }

    @Test
    @DisplayName("getContextoEntendimento retorna null quando a sessão não existe")
    void getContextoEntendimentoInexistente() {
        when(llmSessionRepository.findBySessionId("x")).thenReturn(Optional.empty());
        assertThat(service.getContextoEntendimento("x")).isNull();
    }

    @Test
    @DisplayName("updateContextoEntendimento atualiza e salva a sessão")
    void updateContextoEntendimento() {
        LlmSession session = LlmSession.builder()
            .id(1L)
            .sessionId("sid")
            .tipoSessao(SessionType.CONVERSA_ONTOLOGIA)
            .build();
        when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(session));
        when(llmSessionRepository.save(session)).thenReturn(session);

        LlmSessionDTO dto = service.updateContextoEntendimento("sid", "novo contexto");

        assertThat(dto.getContextoEntendimento()).isEqualTo("novo contexto");
        assertThat(session.getUltimaAtividade()).isNotNull();
    }

    @Test
    @DisplayName("updateContextoEntendimento lança quando a sessão não existe")
    void updateContextoEntendimentoInexistente() {
        when(llmSessionRepository.findBySessionId("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateContextoEntendimento("x", "contexto"))
            .isInstanceOf(Exception.class);
    }
}
