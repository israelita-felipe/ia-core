package com.ia.core.llm.service.agente;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.llm.model.skill.Skill;
import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.LlmAgentDTO;
import com.ia.core.llm.service.model.chat.LlmChatRequestDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.ferramenta.FerramentaRepository;
import com.ia.core.llm.service.skill.SkillRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LlmAgentServiceTest {

    @Mock
    private LlmChatService llmChatService;
    @Mock
    private LlmSessionService llmSessionService;
    @Mock
    private AgenteRepository agenteRepository;
    @Mock
    private FerramentaRepository ferramentaRepository;
    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private LlmAgentService service;

    @Test
    @DisplayName("createAgente com nome blank lança")
    void createAgenteBlank() {
        assertThatThrownBy(() -> service.createAgente("", null, null, null, null, null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createAgente com nome null lança")
    void createAgenteNull() {
        assertThatThrownBy(() -> service.createAgente(null, null, null, null, null, null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createAgente com nome apenas espaços lança")
    void createAgenteApenasEspacos() {
        assertThatThrownBy(() -> service.createAgente("   ", null, null, null, null, null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createAgente com sucesso")
    void createAgente_sucesso() {
        when(agenteRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        LlmAgentDTO dto = service.createAgente("Meu Agente", "instrucoes", "gpt-4", true, null, null);

        assertThat(dto).isNotNull();
        assertThat(dto.getNome()).isEqualTo("Meu Agente");
        assertThat(dto.getAtivo()).isTrue();
        assertThat(dto.getModelo()).isEqualTo("gpt-4");
    }

    @Test
    @DisplayName("createAgente com ativo null assume true")
    void createAgenteAtivoNull() {
        when(agenteRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        LlmAgentDTO dto = service.createAgente("Meu Agente", "instrucoes", "gpt-4", null, null, null);

        assertThat(dto.getAtivo()).isTrue();
    }

    @Test
    @DisplayName("createAgente com ferramenta não encontrada lança")
    void createAgente_ferramentaNaoEncontrada() {
        when(ferramentaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createAgente("Agente", null, null, true, List.of(1L), null))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("createAgente com skill não encontrada lança")
    void createAgente_skillNaoEncontrada() {
        when(skillRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createAgente("Agente", null, null, true, null, List.of(1L)))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("findById retorna empty quando id null")
    void findById_null() {
        assertThat(service.findById(null)).isEmpty();
    }

    @Test
    @DisplayName("findById retorna empty quando não existe")
    void findById_naoExiste() {
        when(agenteRepository.findById(1L)).thenReturn(Optional.empty());
        assertThat(service.findById(1L)).isEmpty();
    }

    @Test
    @DisplayName("findById retorna DTO quando existe")
    void findById_existe() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .instrucoes("instrucoes")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));

        Optional<LlmAgentDTO> result = service.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getNome()).isEqualTo("Agente 1");
        assertThat(result.get().getAtivo()).isTrue();
    }

    @Test
    @DisplayName("listAtivos retorna lista vazia quando não há agentes")
    void listAtivos_vazio() {
        when(agenteRepository.findByAtivoTrue()).thenReturn(List.of());
        assertThat(service.listAtivos()).isEmpty();
    }

    @Test
    @DisplayName("listAtivos retorna lista com agentes ativos")
    void listAtivos_comAgentes() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findByAtivoTrue()).thenReturn(List.of(agente));

        List<LlmAgentDTO> result = service.listAtivos();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNome()).isEqualTo("Agente 1");
    }

    @Test
    @DisplayName("run com agente não encontrado lança")
    void run_agenteNaoEncontrado() {
        when(agenteRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.run(1L, "mensagem", "sid"))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("run com agente inativo lança")
    void run_agenteInativo() {
        Agente inativo = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .ativo(false)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(inativo));
        assertThatThrownBy(() -> service.run(1L, "mensagem", "sid"))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("run com sucesso")
    void run_sucesso() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .instrucoes("instrucoes")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));

        LlmChatResponseDTO resposta = LlmChatResponseDTO.builder()
            .resposta("resposta")
            .sessionId("sid")
            .build();
        when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(resposta);

        LlmChatResponseDTO result = service.run(1L, "mensagem", "sid");

        assertThat(result).isNotNull();
        assertThat(result.getResposta()).isEqualTo("resposta");
    }

    @Test
    @DisplayName("run com sessionId null gera novo")
    void run_sessionIdNull() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .instrucoes("instrucoes")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));

        LlmChatResponseDTO resposta = LlmChatResponseDTO.builder()
            .resposta("resposta")
            .sessionId("qualquer")
            .build();
        when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(resposta);

        LlmChatResponseDTO result = service.run(1L, "mensagem", null);

        assertThat(result).isNotNull();
        assertThat(result.getSessionId()).isNotNull();
    }

    @Test
    @DisplayName("run com sessionId em branco gera novo")
    void run_sessionIdEmBranco() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .instrucoes("instrucoes")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));

        LlmChatResponseDTO resposta = LlmChatResponseDTO.builder()
            .resposta("resposta")
            .sessionId("qualquer")
            .build();
        when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(resposta);

        LlmChatResponseDTO result = service.run(1L, "mensagem", "   ");

        assertThat(result).isNotNull();
        assertThat(result.getSessionId()).isNotNull();
    }

    @Test
    @DisplayName("confirm com execução pendente e confirmado true")
    void confirm_sucesso() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .instrucoes("instrucoes")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));

        LlmChatResponseDTO resposta = LlmChatResponseDTO.builder()
            .resposta("[[CONFIRM]] confirmar esta ação")
            .sessionId("sid-pendente")
            .build();
        when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(resposta);

        service.run(1L, "mensagem", "sid-pendente");
        LlmChatResponseDTO result = service.confirm(1L, "sid-pendente", true);
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("confirm com execução pendente e confirmado false")
    void confirm_cancelado() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .instrucoes("instrucoes")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));

        LlmChatResponseDTO resposta = LlmChatResponseDTO.builder()
            .resposta("[[CONFIRM]] confirmar esta ação")
            .sessionId("sid-pendente-2")
            .build();
        when(llmChatService.ask(any(LlmChatRequestDTO.class))).thenReturn(resposta);

        service.run(1L, "mensagem", "sid-pendente-2");
        LlmChatResponseDTO result = service.confirm(1L, "sid-pendente-2", false);
        assertThat(result).isNotNull();
        assertThat(result.getResposta()).contains("cancelada");
    }

    @Test
    @DisplayName("confirm sem execução pendente")
    void confirm_semPendencia() {
        LlmChatResponseDTO result = service.confirm(1L, "sid-inexistente", true);
        assertThat(result).isNotNull();
        assertThat(result.getResposta()).contains("expirada");
    }

    @Test
    @DisplayName("associarFerramentas com sucesso")
    void associarFerramentas_sucesso() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .ativo(true)
            .build();
        Ferramenta ferramenta = Ferramenta.builder()
            .id(1L)
            .identificador("ferr-1")
            .titulo("Ferramenta 1")
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));
        when(ferramentaRepository.findById(1L)).thenReturn(Optional.of(ferramenta));

        service.associarFerramentas(1L, List.of(1L));
    }

    @Test
    @DisplayName("associarFerramentas com agente não encontrado lança")
    void associarFerramentas_agenteNaoEncontrado() {
        when(agenteRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.associarFerramentas(1L, List.of(1L)))
            .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("desassociarFerramentas com sucesso")
    void desassociarFerramentas_sucesso() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .ativo(true)
            .build();
        Ferramenta ferramenta = Ferramenta.builder()
            .id(1L)
            .identificador("ferr-1")
            .titulo("Ferramenta 1")
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));
        when(ferramentaRepository.findById(1L)).thenReturn(Optional.of(ferramenta));

        service.desassociarFerramentas(1L, List.of(1L));
    }

    @Test
    @DisplayName("toDTO converte agente corretamente")
    void toDTO_converte() {
        Agente agente = Agente.builder()
            .id(1L)
            .identificador("agente-1")
            .titulo("Agente 1")
            .instrucoes("instrucoes")
            .modelo("gpt-4")
            .ativo(true)
            .build();
        when(agenteRepository.findById(1L)).thenReturn(Optional.of(agente));

        Optional<LlmAgentDTO> result = service.findById(1L);
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
        assertThat(result.get().getNome()).isEqualTo("Agente 1");
        assertThat(result.get().getInstrucoes()).isEqualTo("instrucoes");
        assertThat(result.get().getModelo()).isEqualTo("gpt-4");
    }
}
