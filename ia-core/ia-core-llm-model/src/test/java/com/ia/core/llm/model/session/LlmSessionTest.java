package com.ia.core.llm.model.session;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para {@link LlmSession}.
 */
class LlmSessionTest {

    @Test
    @DisplayName("Builder cria sessão com status ATIVA por padrão")
    void builderDefaultStatus() {
        LlmSession s = LlmSession.builder()
            .sessionId("sid")
            .tipoSessao(SessionType.CHAT)
            .usuarioId("u1")
            .build();
        assertThat(s.getSessionId()).isEqualTo("sid");
        assertThat(s.getTipoSessao()).isEqualTo(SessionType.CHAT);
        assertThat(s.getStatus()).isEqualTo(LlmSessionStatus.ATIVA);
        assertThat(s.getUsuarioId()).isEqualTo("u1");
    }

    @Test
    @DisplayName("Setters funcionam")
    void setters() {
        LlmSession s = new LlmSession();
        s.setSessionId("x");
        s.setStatus(LlmSessionStatus.ENCERRADA);
        assertThat(s.getSessionId()).isEqualTo("x");
        assertThat(s.getStatus()).isEqualTo(LlmSessionStatus.ENCERRADA);
    }

    @Test
    @DisplayName("Enums possuem valores")
    void enums() {
        assertThat(SessionType.values()).isNotEmpty();
        assertThat(LlmSessionStatus.values()).isNotEmpty();
    }
}
