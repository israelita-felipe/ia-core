package com.ia.core.llm.service.dialogo;

import com.ia.core.llm.service.session.LlmSessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do {@link EntendimentoOntologiaService} (F2).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Ontologia de entendimento")
class EntendimentoOntologiaServiceTest {

  @Mock
  private LlmSessionService llmSessionService;

  private EntendimentoOntologiaService service;

  @BeforeEach
  void setUp() {
    service = new EntendimentoOntologiaService(llmSessionService);
  }

  @Test
  @DisplayName("extrai assuntos sem stopwords nem duplicatas")
  void extrairAssuntos_deveFiltrarStopwordsEDuplicatas() {
    Set<String> assuntos = service.extrairAssuntos(
        "Quero criar uma ontologia sobre escalas de louvor, escalas e integrantes");

    assertThat(assuntos).contains("ontologia", "escalas", "louvor", "integrantes");
    assertThat(assuntos).doesNotContain("uma", "sobre", "de");
  }

  @Test
  @DisplayName("primeiro turno cria classes, fluxo e assuntos")
  void atualizar_primeiroTurno_deveCriarEstrutura() {
    when(llmSessionService.getContextoEntendimento("s1")).thenReturn(null);

    service.atualizar("s1", "Quero criar uma ontologia de escalas", "Vamos começar por escalas");

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(llmSessionService).updateContextoEntendimento(eq("s1"), captor.capture());
    String ontologia = captor.getValue();
    assertThat(ontologia).contains("Class: Assunto", "Class: Fluxo");
    assertThat(ontologia).contains("Individual: fluxo_1");
    assertThat(ontologia).contains("Types: Fluxo");
    assertThat(ontologia).contains("tratou assunto_escalas");
  }

  @Test
  @DisplayName("segundo turno incrementa o fluxo e não duplica assuntos")
  void atualizar_segundoTurno_deveIncrementarFluxoSemDuplicar() {
    String existente = "Prefix: : <http://ia-core.org/entendimento#>\n\nClass: Assunto\nClass: Fluxo\n\n"
        + "Individual: fluxo_1\n  Types: Fluxo\n\n"
        + "Individual: assunto_escalas\n  Types: Assunto\n\n";
    when(llmSessionService.getContextoEntendimento("s1")).thenReturn(existente);

    service.atualizar("s1", "Falando de escalas de novo", "Certo");

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(llmSessionService).updateContextoEntendimento(eq("s1"), captor.capture());
    String ontologia = captor.getValue();
    assertThat(ontologia).contains("Individual: fluxo_2");
    assertThat(ontologia.split("Individual: assunto_escalas", -1)).hasSize(2);
  }

  @Test
  @DisplayName("texto sem assuntos não atualiza a sessão")
  void atualizar_semAssuntos_naoDeveAtualizar() {
    service.atualizar("s1", "a de o", "e");

    verify(llmSessionService, org.mockito.Mockito.never()).updateContextoEntendimento(anyString(), anyString());
  }
}
