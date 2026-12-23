package com.ia.core.llm.service.dialogo;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.chat.LlmChatResponseDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.llm.service.session.OntologiaSessaoService;
import com.ia.core.service.exception.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do {@link ConstrucaoOntologiaService} (F3): persistência em banco e
 * ausência de gravação de arquivos OWL.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Construção de ontologia por diálogo")
class ConstrucaoOntologiaServiceTest {

  @Mock
  private LlmChatService llmChatService;

  @Mock
  private EntendimentoOntologiaService entendimentoOntologiaService;

  @Mock
  private LlmSessionService llmSessionService;

  @Mock
  private OntologiaSessaoService ontologiaSessaoService;

  private ConstrucaoOntologiaService service;

  @BeforeEach
  void setUp() {
    service = new ConstrucaoOntologiaService(llmChatService,
        entendimentoOntologiaService, llmSessionService, ontologiaSessaoService);
  }

  @Test
  @DisplayName("iniciar cria a sessão de ontologia e retorna job em andamento")
  void iniciar_deveCriarSessaoDeOntologia() {
    when(llmSessionService.findBySessionId(anyString())).thenReturn(Optional.empty());

    ResultadoConstrucaoOntologiaDTO resultado = service.iniciar(
        RequisicaoConstrucaoOntologiaDTO.builder().domain("igreja").build());

    assertThat(resultado.getJobId()).isNotBlank();
    assertThat(resultado.getStatus()).isEqualTo(ConstrucaoOntologiaService.STATUS_EM_ANDAMENTO);
    verify(ontologiaSessaoService).createOntologySession(resultado.getJobId(), "sistema", "igreja");
  }

  @Test
  @DisplayName("conversar persiste os axiomas no banco e atualiza o entendimento")
  void conversar_devePersistirAxiomasNoBanco() {
    when(llmChatService.askWithSystemPrompt(eq("Oi"), anyString(), eq("job-1")))
        .thenReturn(LlmChatResponseDTO.builder()
            .resposta("Class: Pessoa\n\nObjectProperty: conhece\n")
            .build());
    when(llmSessionService.findBySessionId("job-1"))
        .thenReturn(Optional.of(LlmSessionDTO.builder().sessionId("job-1").build()));

    ResultadoConstrucaoOntologiaDTO resultado = service.conversar("job-1", "Oi");

    verify(ontologiaSessaoService).createOntologySession("job-1", "sistema", "dominio");
    verify(ontologiaSessaoService).updateOntology("job-1", "Class: Pessoa");
    verify(ontologiaSessaoService).updateOntology("job-1", "ObjectProperty: conhece");
    verify(entendimentoOntologiaService).atualizar(eq("job-1"), eq("Oi"), anyString());
    assertThat(resultado.getStatistics().getAxiomCount()).isEqualTo(2);
    assertThat(resultado.getMensagem()).contains("Class: Pessoa");
  }

  @Test
  @DisplayName("conversar após cancelar falha com ServiceException")
  void conversar_aposCancelar_deveFalhar() {
    when(llmSessionService.findBySessionId("job-2"))
        .thenReturn(Optional.of(LlmSessionDTO.builder().sessionId("job-2").build()));
    service.cancelar("job-2");

    assertThatThrownBy(() -> service.conversar("job-2", "Oi"))
        .isInstanceOf(ServiceException.class);
  }

  @Test
  @DisplayName("o serviço não usa APIs de escrita de arquivo OWL")
  void servicoNaoDeveGravarArquivosOwl() throws Exception {
    String source = Files.readString(Path.of(
        "src/main/java/com/ia/core/llm/service/dialogo/ConstrucaoOntologiaService.java"));

    assertThat(source)
        .doesNotContain("FileWriter", "FileOutputStream", "Files.write",
            "Files.newOutputStream", ".owl", ".ttl");
  }
}
