package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemMapper;
import com.ia.core.communication.service.grupocontato.port.GrupoContatoRepositoryPort;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.communication.service.modelomensagem.port.ModeloMensagemRepositoryPort;
import com.ia.core.service.exception.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link MensagemBatchProcessor}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MensagemBatchProcessor")
class MensagemBatchProcessorTest {

  @Mock
  private GrupoContatoRepositoryPort grupoContatoRepository;
  @Mock
  private ModeloMensagemRepositoryPort modeloMensagemRepository;
  @Mock
  private ContatoMensagemMapper contatoMensagemMapper;
  @Mock
  private ProcessadorVariaveis processadorVariaveis;
  @Mock
  private MensagemService mensagemService;

  private MensagemBatchProcessor processor;

  @BeforeEach
  void setUp() {
    processor = new MensagemBatchProcessor(grupoContatoRepository,
        modeloMensagemRepository, contatoMensagemMapper, processadorVariaveis,
        mensagemService);
  }

  private static ModeloMensagem modelo() {
    return ModeloMensagem.builder()
        .nome("Modelo")
        .corpoModelo("Olá {{nome}}")
        .tipoCanal(TipoCanal.EMAIL)
        .build();
  }

  private static ContatoMensagem contato(String telefone) {
    return ContatoMensagem.builder().telefone(telefone).nome("Ana").build();
  }

  private static GrupoContato grupo(List<ContatoMensagem> contatos) {
    return GrupoContato.builder().nome("Grupo").contatos(contatos).build();
  }

  private void stubModeloEGrupo(GrupoContato grupo) {
    when(modeloMensagemRepository.findById(1L)).thenReturn(Optional.of(modelo()));
    when(grupoContatoRepository.findById(2L)).thenReturn(Optional.of(grupo));
  }

  @Nested
  @DisplayName("Pré-condições")
  class PreCondicoes {

    @Test
    @DisplayName("deve rejeitar modelo nulo")
    void deveRejeitarModeloNulo() {
      assertThatThrownBy(() -> processor.enviarBatch(null, 2L))
          .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("deve rejeitar grupo nulo")
    void deveRejeitarGrupoNulo() {
      assertThatThrownBy(() -> processor.enviarBatch(1L, null))
          .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("deve reportar repositórios não inicializados")
    void deveReportarRepositoriosNaoInicializados() {
      MensagemBatchProcessor semRepos = new MensagemBatchProcessor(null,
          modeloMensagemRepository, contatoMensagemMapper, processadorVariaveis,
          mensagemService);

      assertThat(semRepos.enviarBatch(1L, 2L))
          .isEqualTo("Erros de configuração: repositórios não inicializados");
    }

    @Test
    @DisplayName("deve falhar quando modelo não existe")
    void deveFalharModeloInexistente() {
      when(modeloMensagemRepository.findById(1L)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> processor.enviarBatch(1L, 2L))
          .isInstanceOf(ServiceException.class)
          .hasMessageContaining("Modelo de mensagem não encontrado");
    }

    @Test
    @DisplayName("deve falhar quando grupo não existe")
    void deveFalharGrupoInexistente() {
      when(modeloMensagemRepository.findById(1L)).thenReturn(Optional.of(modelo()));
      when(grupoContatoRepository.findById(2L)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> processor.enviarBatch(1L, 2L))
          .isInstanceOf(ServiceException.class)
          .hasMessageContaining("Grupo não encontrado");
    }
  }

  @Nested
  @DisplayName("Processamento")
  class Processamento {

    @Test
    @DisplayName("deve retornar sucesso quando grupo não tem contatos")
    void deveRetornarSucessoSemContatos() {
      stubModeloEGrupo(grupo(new ArrayList<>()));

      assertThat(processor.enviarBatch(1L, 2L))
          .isEqualTo("Batch enviado com sucesso (nenhum contato no grupo)");
    }

    @Test
    @DisplayName("deve retornar sucesso quando lista de contatos é nula")
    void deveRetornarSucessoComContatosNulos() {
      stubModeloEGrupo(grupo(null));

      assertThat(processor.enviarBatch(1L, 2L))
          .isEqualTo("Batch enviado com sucesso (nenhum contato no grupo)");
    }

    @Test
    @DisplayName("deve processar variáveis e enviar cada contato")
    void deveProcessarEVEnviarContatos() {
      stubModeloEGrupo(grupo(List.of(contato("1"), contato("2"))));
      ContatoMensagemDTO contatoDTO = new ContatoMensagemDTO();
      when(contatoMensagemMapper.toDTO(any())).thenReturn(contatoDTO);
      when(processadorVariaveis.processar(anyString(), eq(contatoDTO)))
          .thenReturn("Olá Ana");

      String resultado = processor.enviarBatch(1L, 2L);

      assertThat(resultado).isEqualTo("Batch enviado com sucesso");
      verify(mensagemService, org.mockito.Mockito.times(2)).enviar(any(MensagemDTO.class));
    }

    @Test
    @DisplayName("deve usar corpo do modelo quando processador é nulo")
    void deveUsarCorpoQuandoProcessadorNulo() {
      MensagemBatchProcessor semProcessador = new MensagemBatchProcessor(
          grupoContatoRepository, modeloMensagemRepository, contatoMensagemMapper,
          null, mensagemService);
      stubModeloEGrupo(grupo(List.of(contato("1"))));
      when(contatoMensagemMapper.toDTO(any())).thenReturn(new ContatoMensagemDTO());

      String resultado = semProcessador.enviarBatch(1L, 2L);

      assertThat(resultado).isEqualTo("Batch enviado com sucesso");
      verify(mensagemService).enviar(any(MensagemDTO.class));
    }

    @Test
    @DisplayName("deve usar corpo vazio quando modelo não tem corpo")
    void deveUsarCorpoVazio() {
      ModeloMensagem modelo = ModeloMensagem.builder()
          .tipoCanal(TipoCanal.EMAIL)
          .build();
      when(modeloMensagemRepository.findById(1L)).thenReturn(Optional.of(modelo));
      when(grupoContatoRepository.findById(2L))
          .thenReturn(Optional.of(grupo(List.of(contato("1")))));
      when(contatoMensagemMapper.toDTO(any())).thenReturn(new ContatoMensagemDTO());
      when(processadorVariaveis.processar(eq(""), any(com.ia.core.communication.service.model.modelomensagem.dto.HasVariavel.class))).thenReturn("");

      assertThat(processor.enviarBatch(1L, 2L)).isEqualTo("Batch enviado com sucesso");
    }

    @Test
    @DisplayName("deve registrar falha quando mapper é nulo")
    void deveRegistrarFalhaSemMapper() {
      MensagemBatchProcessor semMapper = new MensagemBatchProcessor(
          grupoContatoRepository, modeloMensagemRepository, null,
          processadorVariaveis, mensagemService);
      stubModeloEGrupo(grupo(List.of(contato("1"))));

      String resultado = semMapper.enviarBatch(1L, 2L);

      assertThat(resultado).startsWith("Batch com falhas:")
          .contains("Contato sem mapper: 1");
    }

    @Test
    @DisplayName("deve registrar falha quando mapper retorna nulo")
    void deveRegistrarFalhaMapperNulo() {
      stubModeloEGrupo(grupo(List.of(contato("1"))));
      when(contatoMensagemMapper.toDTO(any())).thenReturn(null);

      String resultado = processor.enviarBatch(1L, 2L);

      assertThat(resultado).startsWith("Batch com falhas:");
    }

    @Test
    @DisplayName("deve usar telefone vazio quando contato não tem telefone")
    void deveUsarTelefoneVazio() {
      stubModeloEGrupo(grupo(List.of(contato(null))));
      when(contatoMensagemMapper.toDTO(any())).thenReturn(new ContatoMensagemDTO());
      when(processadorVariaveis.processar(anyString(), any(com.ia.core.communication.service.model.modelomensagem.dto.HasVariavel.class))).thenReturn("Olá");

      processor.enviarBatch(1L, 2L);

      org.mockito.ArgumentCaptor<MensagemDTO> captor =
          org.mockito.ArgumentCaptor.forClass(MensagemDTO.class);
      verify(mensagemService).enviar(captor.capture());
      assertThat(captor.getValue().getTelefoneDestinatario()).isEmpty();
    }

    @Test
    @DisplayName("deve acumular falha quando envio lança exceção")
    void deveAcumularFalhaDeEnvio() {
      stubModeloEGrupo(grupo(List.of(contato("1"))));
      when(contatoMensagemMapper.toDTO(any())).thenReturn(new ContatoMensagemDTO());
      when(processadorVariaveis.processar(anyString(), any(com.ia.core.communication.service.model.modelomensagem.dto.HasVariavel.class))).thenReturn("Olá");
      doThrow(new IllegalStateException("canal fora")).when(mensagemService)
          .enviar(any(MensagemDTO.class));

      String resultado = processor.enviarBatch(1L, 2L);

      assertThat(resultado).startsWith("Batch com falhas:")
          .contains("Contato 1: canal fora");
    }
  }
}
