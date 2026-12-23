package com.ia.core.llm.view.construcao.page;

import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.view.construcao.ConstrucaoManager;
import com.ia.core.view.CoreVaadinManagerBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes Vaadin do {@link ConstrucaoPageViewModel} (fluxo F3).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Construção de ontologia - view model")
class ConstrucaoPageViewModelTest extends CoreVaadinManagerBase {

  @Mock
  private ConstrucaoManager manager;

  private ConstrucaoPageViewModel viewModel;

  @BeforeEach
  void setUp() {
    viewModel = new ConstrucaoPageViewModel(manager);
  }

  @Test
  @DisplayName("iniciar define job e status a partir do manager")
  void iniciar_deveDefinirJobEStatus() {
    when(manager.iniciar(any(RequisicaoConstrucaoOntologiaDTO.class)))
        .thenReturn(ResultadoConstrucaoOntologiaDTO.builder()
            .jobId("job-1").status("EM_ANDAMENTO").build());

    viewModel.iniciar("igreja");

    ArgumentCaptor<RequisicaoConstrucaoOntologiaDTO> captor =
        ArgumentCaptor.forClass(RequisicaoConstrucaoOntologiaDTO.class);
    verify(manager).iniciar(captor.capture());
    assertThat(captor.getValue().getDomain()).isEqualTo("igreja");
    assertThat(viewModel.getJobId()).isEqualTo("job-1");
    assertThat(viewModel.getStatus()).isEqualTo("EM_ANDAMENTO");
  }

  @Test
  @DisplayName("sem job iniciado, enviar não chama o manager")
  void enviar_semJob_naoDeveChamarManager() {
    assertThat(viewModel.enviar("Oi")).isNull();
    verifyNoInteractions(manager);
  }

  @Test
  @DisplayName("enviar delega ao job atual")
  void enviar_deveDelegarAoJobAtual() {
    when(manager.iniciar(any(RequisicaoConstrucaoOntologiaDTO.class)))
        .thenReturn(ResultadoConstrucaoOntologiaDTO.builder().jobId("job-1").build());
    viewModel.iniciar("igreja");

    viewModel.enviar("Quero modelar escalas");

    verify(manager).conversar("job-1", "Quero modelar escalas");
  }

  @Test
  @DisplayName("cancelar delega e atualiza o status")
  void cancelar_deveDelegarEAtualizarStatus() {
    when(manager.iniciar(any(RequisicaoConstrucaoOntologiaDTO.class)))
        .thenReturn(ResultadoConstrucaoOntologiaDTO.builder().jobId("job-1").build());
    viewModel.iniciar("igreja");
    when(manager.cancelar("job-1"))
        .thenReturn(ResultadoConstrucaoOntologiaDTO.builder()
            .jobId("job-1").status("CANCELADO").build());

    viewModel.cancelar();

    assertThat(viewModel.getStatus()).isEqualTo("CANCELADO");
  }

  @Test
  @DisplayName("atualizarProgresso delega ao job atual")
  void atualizarProgresso_deveDelegar() {
    when(manager.iniciar(any(RequisicaoConstrucaoOntologiaDTO.class)))
        .thenReturn(ResultadoConstrucaoOntologiaDTO.builder().jobId("job-1").build());
    viewModel.iniciar("igreja");

    viewModel.atualizarProgresso();

    verify(manager).progresso("job-1");
  }

  @Test
  @DisplayName("sem job, atualizarProgresso e cancelar não chamam o manager")
  void semJob_atualizarECancelarNaoDevemChamarManager() {
    assertThat(viewModel.atualizarProgresso()).isNull();
    assertThat(viewModel.cancelar()).isNull();
    verifyNoInteractions(manager);
  }

  @Test
  @DisplayName("iniciar com resultado nulo mantém o estado vazio")
  void iniciarComResultadoNulo_deveManterEstadoVazio() {
    when(manager.iniciar(any(RequisicaoConstrucaoOntologiaDTO.class))).thenReturn(null);

    assertThat(viewModel.iniciar("igreja")).isNull();
    assertThat(viewModel.getJobId()).isNull();
    assertThat(viewModel.getStatus()).isNull();
    assertThat(viewModel.getUltimoResultado()).isNull();
  }

  @Test
  @DisplayName("readOnly é lido e escrito")
  void readOnly_deveSerLidoEEscrito() {
    assertThat(viewModel.isReadOnly()).isFalse();

    viewModel.setReadOnly(true);

    assertThat(viewModel.isReadOnly()).isTrue();
  }
}
