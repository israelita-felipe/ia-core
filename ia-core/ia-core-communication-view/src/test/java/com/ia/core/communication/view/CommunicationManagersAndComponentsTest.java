package com.ia.core.communication.view;

import com.ia.core.communication.service.model.contatomensagem.ContatoMensagemUseCase;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.grupocontato.GrupoContatoUseCase;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.mensagem.MensagemUseCase;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.ModeloMensagemUseCase;
import com.ia.core.communication.service.model.modelomensagem.dto.VariavelTemplate;
import com.ia.core.communication.view.contatomensagem.ContatoMensagemClient;
import com.ia.core.communication.view.contatomensagem.ContatoMensagemManager;
import com.ia.core.communication.view.contatomensagem.ContatoMensagemManagerConfig;
import com.ia.core.communication.view.contatomensagem.ContatoMensagemUseCaseFeignAdapter;
import com.ia.core.communication.view.grupocontato.GrupoContatoClient;
import com.ia.core.communication.view.grupocontato.GrupoContatoManager;
import com.ia.core.communication.view.grupocontato.GrupoContatoManagerConfig;
import com.ia.core.communication.view.grupocontato.GrupoContatoUseCaseFeignAdapter;
import com.ia.core.communication.view.mensagem.MensagemManager;
import com.ia.core.communication.view.mensagem.MensagemManagerConfig;
import com.ia.core.communication.view.mensagem.component.VariableSidebarComponent;
import com.ia.core.communication.view.modelomensagem.ModeloMensagemManager;
import com.ia.core.communication.view.modelomensagem.ModeloMensagemManagerConfig;
import com.ia.core.communication.view.support.CommunicationViewTestSupport;
import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.html.Div;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos managers, dos adapters Feign e do componente de variáveis da view
 * de comunicação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Managers, adapters e componentes da view de comunicação")
class CommunicationManagersAndComponentsTest extends CommunicationViewTestSupport {

  @Mock
  private ContatoMensagemClient contatoMensagemClient;
  @Mock
  private GrupoContatoClient grupoContatoClient;
  @Mock
  private CoreSecurityAuthorizationManager authorizationManager;
  @Mock
  private ContatoMensagemUseCase contatoMensagemUseCase;
  @Mock
  private GrupoContatoUseCase grupoContatoUseCase;
  @Mock
  private ModeloMensagemUseCase modeloMensagemUseCase;
  @Mock
  private ContatoMensagemManagerConfig contatoMensagemManagerConfig;
  @Mock
  private GrupoContatoManagerConfig grupoContatoManagerConfig;
  @Mock
  private ModeloMensagemManagerConfig modeloMensagemManagerConfig;
  @Mock
  private MensagemManagerConfig mensagemManagerConfig;
  @Mock
  private MensagemUseCase mensagemUseCase;

  @Test
  @DisplayName("Managers expõem o caso de uso e o nome da funcionalidade")
  void managers_devemDelegarAoCliente() {
    doReturn(contatoMensagemUseCase).when(contatoMensagemManagerConfig).getUseCase();
    doReturn(grupoContatoUseCase).when(grupoContatoManagerConfig).getUseCase();
    doReturn(modeloMensagemUseCase).when(modeloMensagemManagerConfig).getUseCase();

    ContatoMensagemManager contatoManager = new ContatoMensagemManager(contatoMensagemManagerConfig);
    GrupoContatoManager grupoManager = new GrupoContatoManager(grupoContatoManagerConfig);
    ModeloMensagemManager modeloManager = new ModeloMensagemManager(modeloMensagemManagerConfig);

    assertThat(contatoManager.getUseCase()).isSameAs(contatoMensagemUseCase);
    assertThat(contatoManager.getConfig()).isSameAs(contatoMensagemManagerConfig);
    assertThat(contatoManager.getFunctionalityTypeName()).isNotBlank();
    assertThat(grupoManager.getUseCase()).isSameAs(grupoContatoUseCase);
    assertThat(grupoManager.getConfig()).isSameAs(grupoContatoManagerConfig);
    assertThat(grupoManager.getFunctionalityTypeName()).isNotBlank();
    assertThat(modeloManager.getUseCase()).isSameAs(modeloMensagemUseCase);
    assertThat(modeloManager.getConfig()).isSameAs(modeloMensagemManagerConfig);
    assertThat(modeloManager.getFunctionalityTypeName()).isNotBlank();
  }

  @Test
  @DisplayName("ManagerConfig expõe o caso de uso")
  void managerConfig_deveExporCliente() {
    assertThat(new ContatoMensagemManagerConfig(contatoMensagemUseCase, authorizationManager)
        .getUseCase()).isSameAs(contatoMensagemUseCase);
    assertThat(new GrupoContatoManagerConfig(grupoContatoUseCase, authorizationManager)
        .getUseCase()).isSameAs(grupoContatoUseCase);
    assertThat(new ModeloMensagemManagerConfig(modeloMensagemUseCase, authorizationManager)
        .getUseCase()).isSameAs(modeloMensagemUseCase);
    assertThat(new MensagemManagerConfig(mensagemUseCase, authorizationManager)
        .getUseCase()).isSameAs(mensagemUseCase);
  }

  @Test
  @DisplayName("ModeloMensagemManager aplica template e envia com validação de ids")
  void modeloMensagemManager_deveAplicarEEnviar() {
    doReturn(modeloMensagemUseCase).when(modeloMensagemManagerConfig).getUseCase();
    when(modeloMensagemUseCase.aplicarTemplate(1L, Map.of("k", "v"))).thenReturn("texto");
    ModeloMensagemManager manager = new ModeloMensagemManager(modeloMensagemManagerConfig);

    assertThat(manager.aplicarTemplate(1L, Map.of("k", "v"))).isEqualTo("texto");
    manager.enviarParaGrupo(1L, 2L);
    manager.enviarParaContato(1L, 3L);
    manager.enviarParaGrupo(null, 2L);
    manager.enviarParaContato(1L, null);

    verify(modeloMensagemUseCase).enviarParaGrupo(1L, 2L);
    verify(modeloMensagemUseCase).enviarParaContato(1L, 3L);
    verify(modeloMensagemUseCase, never()).enviarParaGrupo(null, 2L);
    verify(modeloMensagemUseCase, never()).enviarParaContato(1L, null);
  }

  @Test
  @DisplayName("MensagemManager delega envio ao caso de uso")
  void mensagemManager_deveDelegarEnvio() {
    doReturn(mensagemUseCase).when(mensagemManagerConfig).getUseCase();
    MensagemManager manager = new MensagemManager(mensagemManagerConfig);
    MensagemDTO dto = MensagemDTO.builder().build();

    manager.enviar(dto);
    manager.enviarEmMassa(null);
    manager.enviarBatch(1L, 2L);

    verify(mensagemUseCase).enviar(dto);
    verify(mensagemUseCase).enviarEmMassa(null);
    verify(mensagemUseCase).enviarBatch(1L, 2L);
    assertThat(manager.getUseCase()).isSameAs(mensagemUseCase);
    assertThat(manager.getConfig()).isSameAs(mensagemManagerConfig);
    assertThat(manager.getFunctionalityTypeName()).isNotBlank();
  }

  @Test
  @DisplayName("Adapters Feign de grupo e contato delegam todas as operações")
  void adapters_deveDelegar() {
    GrupoContatoUseCaseFeignAdapter grupoAdapter =
        new GrupoContatoUseCaseFeignAdapter(grupoContatoClient);
    ContatoMensagemUseCaseFeignAdapter contatoAdapter =
        new ContatoMensagemUseCaseFeignAdapter(contatoMensagemClient);
    GrupoContatoDTO grupo = GrupoContatoDTO.builder().nome("g").build();
    ContatoMensagemDTO contato = ContatoMensagemDTO.builder().nome("c").build();
    SearchRequestDTO request = SearchRequestDTO.builder().build();
    when(grupoContatoClient.save(grupo)).thenReturn(grupo);
    when(grupoContatoClient.find(1L)).thenReturn(grupo);
    when(grupoContatoClient.count(request)).thenReturn(3);
    when(grupoContatoClient.findAll(request)).thenReturn(Page.empty());
    when(contatoMensagemClient.save(contato)).thenReturn(contato);
    when(contatoMensagemClient.find(2L)).thenReturn(contato);
    when(contatoMensagemClient.count(any())).thenReturn(4);
    when(contatoMensagemClient.findAll(request)).thenReturn(Page.empty());

    assertThat(grupoAdapter.save(grupo)).isSameAs(grupo);
    assertThat(grupoAdapter.find(1L)).isSameAs(grupo);
    assertThat(grupoAdapter.count(request)).isEqualTo(3);
    assertThat(grupoAdapter.findAll(request)).isEmpty();
    grupoAdapter.delete(1L);

    assertThat(contatoAdapter.save(contato)).isSameAs(contato);
    assertThat(contatoAdapter.find(2L)).isSameAs(contato);
    assertThat(contatoAdapter.count(request)).isEqualTo(4);
    assertThat(contatoAdapter.findAll(request)).isEmpty();
    contatoAdapter.delete(2L);

    verify(grupoContatoClient).delete(1L);
    verify(contatoMensagemClient).delete(2L);
  }

  @Test
  @DisplayName("VariableSidebarComponent exibe badges e notifica inserção ao clicar")
  void variableSidebar_deveExibirBadgesENotificarClique() {
    List<String> inseridas = new ArrayList<>();
    VariableSidebarComponent sidebar = new VariableSidebarComponent(
        () -> List.of(VariavelTemplate.NOME, VariavelTemplate.TELEFONE));
    sidebar.setVariableInsertListener(inseridas::add);
    addToUI(sidebar);

    List<Div> containers = sidebar.getChildren()
        .map(component -> (Div) component)
        .toList();
    assertThat(containers).hasSize(2);

    containers.forEach(container -> ComponentUtil.fireEvent(container, new ClickEvent<>(container)));

    assertThat(inseridas).containsExactly(VariavelTemplate.NOME.getChave(),
        VariavelTemplate.TELEFONE.getChave());
  }

  @Test
  @DisplayName("VariableSidebarComponent sem listener não falha ao clicar")
  void variableSidebar_semListener_naoDeveFalhar() {
    VariableSidebarComponent sidebar = new VariableSidebarComponent(
        () -> List.of(VariavelTemplate.NOME));
    addToUI(sidebar);

    Div container = (Div) sidebar.getChildren().findFirst().orElseThrow();
    ComponentUtil.fireEvent(container, new ClickEvent<>(container));

    assertThat(sidebar.getChildren()).hasSize(1);
  }
}
