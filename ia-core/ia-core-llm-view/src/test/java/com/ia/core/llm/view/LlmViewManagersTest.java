package com.ia.core.llm.view;

import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.service.model.agente.AgenteUseCase;
import com.ia.core.llm.service.model.agente.ConstrucaoUseCase;
import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.dialogo.DialogoUseCase;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaUseCase;
import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.llm.service.model.ontologia.ValidacaoUseCase;
import com.ia.core.llm.view.agente.AgenteManager;
import com.ia.core.llm.view.agente.AgenteManagerConfig;
import com.ia.core.llm.view.construcao.ConstrucaoManager;
import com.ia.core.llm.view.construcao.ConstrucaoManagerConfig;
import com.ia.core.llm.view.dialogo.DialogoManagerConfig;
import com.ia.core.llm.view.ontologia.OntologiaManager;
import com.ia.core.llm.view.ontologia.OntologiaManagerConfig;
import com.ia.core.llm.view.validacao.ValidacaoManager;
import com.ia.core.llm.view.validacao.ValidacaoManagerConfig;
import com.ia.core.view.CoreVaadinManagerBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes dos managers e configurações de manager do módulo de view LLM.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("Managers e configurações da view LLM")
class LlmViewManagersTest extends CoreVaadinManagerBase {

  @Mock
  private AgenteUseCase agenteUseCase;

  @Mock
  private OntologiaUseCase ontologiaUseCase;

  @Mock
  private ValidacaoUseCase validacaoUseCase;

  @Mock
  private DialogoUseCase dialogoUseCase;

  @Mock
  private ConstrucaoUseCase construcaoUseCase;

  @Test
  @DisplayName("AgenteManager delega a busca ao caso de uso")
  void agenteManager_deveDelegar() {
    AgenteDTO dto = AgenteDTO.builder().build();
    when(agenteUseCase.find(1L)).thenReturn(dto);
    AgenteManager manager = new AgenteManager(new AgenteManagerConfig(agenteUseCase));

    assertThat(manager.find(1L)).isSameAs(dto);
    assertThat(manager.getUseCase()).isSameAs(agenteUseCase);
  }

  @Test
  @DisplayName("OntologiaManager delega a busca ao caso de uso")
  void ontologiaManager_deveDelegar() {
    OntologiaDTO dto = OntologiaDTO.builder().build();
    when(ontologiaUseCase.find(2L)).thenReturn(dto);
    OntologiaManager manager = new OntologiaManager(new OntologiaManagerConfig(ontologiaUseCase));

    assertThat(manager.find(2L)).isSameAs(dto);
    assertThat(manager.getUseCase()).isSameAs(ontologiaUseCase);
  }

  @Test
  @DisplayName("ValidacaoManager delega a busca ao caso de uso")
  void validacaoManager_deveDelegar() {
    ResultadoValidacaoDTO dto = ResultadoValidacaoDTO.builder().build();
    when(validacaoUseCase.find(3L)).thenReturn(dto);
    ValidacaoManager manager = new ValidacaoManager(new ValidacaoManagerConfig(validacaoUseCase));

    assertThat(manager.find(3L)).isSameAs(dto);
    assertThat(manager.getUseCase()).isSameAs(validacaoUseCase);
  }

  @Test
  @DisplayName("DialogoManagerConfig expõe o caso de uso")
  void dialogoManagerConfig_deveExporUseCase() {
    DialogoManagerConfig config = new DialogoManagerConfig(dialogoUseCase);

    assertThat(config.getUseCase()).isSameAs(dialogoUseCase);
  }

  @Test
  @DisplayName("ConstrucaoManager delega todas as operações do job")
  void construcaoManager_deveDelegarOperacoes() {
    ConstrucaoManager manager = new ConstrucaoManager(new ConstrucaoManagerConfig(construcaoUseCase));
    RequisicaoConstrucaoOntologiaDTO requisicao =
        RequisicaoConstrucaoOntologiaDTO.builder().domain("igreja").build();
    ResultadoConstrucaoOntologiaDTO resultado =
        ResultadoConstrucaoOntologiaDTO.builder().jobId("job-1").build();
    when(construcaoUseCase.iniciar(requisicao)).thenReturn(resultado);
    when(construcaoUseCase.conversar("job-1", "msg")).thenReturn(resultado);
    when(construcaoUseCase.progresso("job-1")).thenReturn(resultado);
    when(construcaoUseCase.resultado("job-1")).thenReturn(resultado);
    when(construcaoUseCase.cancelar("job-1")).thenReturn(resultado);

    assertThat(manager.iniciar(requisicao)).isSameAs(resultado);
    assertThat(manager.conversar("job-1", "msg")).isSameAs(resultado);
    assertThat(manager.progresso("job-1")).isSameAs(resultado);
    assertThat(manager.resultado("job-1")).isSameAs(resultado);
    assertThat(manager.cancelar("job-1")).isSameAs(resultado);
    assertThat(manager.getUseCase()).isSameAs(construcaoUseCase);
  }

  @Test
  @DisplayName("ConstrucaoManagerConfig expõe o caso de uso")
  void construcaoManagerConfig_deveExporUseCase() {
    ConstrucaoManagerConfig config = new ConstrucaoManagerConfig(construcaoUseCase);

    assertThat(config.getUseCase()).isSameAs(construcaoUseCase);
  }
}
