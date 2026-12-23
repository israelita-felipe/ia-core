package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemMapper;
import com.ia.core.communication.service.estrategia.EstrategiaEnvio;
import com.ia.core.communication.service.estrategia.EstrategiaEnvioFactory;
import com.ia.core.communication.service.grupocontato.port.GrupoContatoRepositoryPort;
import com.ia.core.communication.service.contatomensagem.port.ContatoMensagemRepositoryPort;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemRequestDTO;
import com.ia.core.communication.service.model.enviomensagem.dto.EnvioMensagemResponseDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.communication.service.modelomensagem.port.ModeloMensagemRepositoryPort;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import com.ia.core.communication.service.mensagem.port.MensagemRepositoryPort;

/**
 * Testes dos fluxos de envio de {@link MensagemService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MensagemService - envio")
class MensagemServiceEnvioTest {

  @Mock
  private MensagemRepositoryPort repository;
  @Mock
  private Mapper<Mensagem, MensagemDTO> mapper;
  @Mock
  private SearchRequestMapper searchRequestMapper;
  @Mock
  private Translator translator;
  @Mock
  private CoreAuthorizationManager authorizationManager;
  @Mock
  private LogOperationService logOperationService;
  @Mock
  private LgpdAuditHandler lgpdAuditHandler;
  @Mock
  private AuditHandlerChain auditHandlerChain;
  @Mock
  private ContextBuilder contextBuilder;
  @Mock
  private ApplicationEventPublisher eventPublisher;
  @Mock
  private IServiceValidator<MensagemDTO> validator;
  @Mock
  private EstrategiaEnvioFactory estrategiaEnvioFactory;
  @Mock
  private GrupoContatoRepositoryPort grupoContatoRepository;
  @Mock
  private ContatoMensagemRepositoryPort contatoMensagemRepository;
  @Mock
  private ModeloMensagemRepositoryPort modeloMensagemRepository;
  @Mock
  private ProcessadorVariaveis processadorVariaveis;
  @Mock
  private ContatoMensagemMapper contatoMensagemMapper;
  @Mock
  private MensagemProvider mensagemProvider;

  private MensagemDTO mensagem() {
    return MensagemDTO.builder()
        .telefoneDestinatario("destino")
        .corpoMensagem("corpo")
        .tipoCanal(TipoCanal.EMAIL)
        .build();
  }

  private MensagemServiceConfig config(EstrategiaEnvioFactory factory,
      GrupoContatoRepositoryPort grupoRepo, ModeloMensagemRepositoryPort modeloRepo,
      ContatoMensagemMapper contatoMapper, ProcessadorVariaveis processador) {
    return new MensagemServiceConfig(repository, mapper, searchRequestMapper, translator,
        authorizationManager, logOperationService, lgpdAuditHandler, auditHandlerChain,
        contextBuilder, List.of(validator), eventPublisher, factory, grupoRepo,
        contatoMensagemRepository, modeloRepo, processador, contatoMapper);
  }

  private MensagemServiceConfig config() {
    return config(estrategiaEnvioFactory, grupoContatoRepository,
        modeloMensagemRepository, contatoMensagemMapper, processadorVariaveis);
  }

  private EstrategiaEnvio estrategiaQueRetorna(ResultadoEnvio resultado) {
    return new EstrategiaEnvio(mensagemProvider) {
      @Override
      protected void validar(MensagemDTO dto) {
        // fake sem validação
      }

      @Override
      protected ResultadoEnvio enviar(MensagemDTO dto) {
        return resultado;
      }

      @Override
      protected MensagemDTO processarResultado(MensagemDTO dto, ResultadoEnvio envio) {
        dto.setStatusMensagem(envio.isSucesso() ? StatusMensagem.ENVIADA : StatusMensagem.FALHA);
        dto.setMotivoFalha(envio.getErro());
        return dto;
      }
    };
  }

  /**
   * Serviço que intercepta o save para não acionar a cadeia de segurança.
   */
  static class SaveInterceptorService extends MensagemService {
    final List<StatusMensagem> statusSalvos = new ArrayList<>();

    SaveInterceptorService(MensagemServiceConfig config) {
      super(config);
    }

    @Override
    public MensagemDTO save(MensagemDTO dto) {
      statusSalvos.add(dto.getStatusMensagem());
      return dto;
    }
  }

  /**
   * Serviço que intercepta o envio individual para testar o envio em massa.
   */
  static class EnvioInterceptorService extends MensagemService {
    final List<MensagemDTO> enviadas = new ArrayList<>();
    private final String telefoneComFalha;

    EnvioInterceptorService(MensagemServiceConfig config, String telefoneComFalha) {
      super(config);
      this.telefoneComFalha = telefoneComFalha;
    }

    @Override
    public MensagemDTO enviar(MensagemDTO dto) {
      if (dto.getTelefoneDestinatario().equals(telefoneComFalha)) {
        throw new IllegalStateException("falha no telefone " + telefoneComFalha);
      }
      enviadas.add(dto);
      return dto;
    }
  }

  @Nested
  @DisplayName("enviar")
  class Enviar {

    @Test
    @DisplayName("deve marcar falha quando factory não está configurada")
    void deveMarcarFalhaSemFactory() {
      SaveInterceptorService service = new SaveInterceptorService(config(null,
          grupoContatoRepository, modeloMensagemRepository, contatoMensagemMapper,
          processadorVariaveis));

      MensagemDTO resultado = service.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).contains("EstrategiaEnvioFactory");
    }

    @Test
    @DisplayName("deve marcar falha quando o canal é inválido")
    void deveMarcarFalhaCanalInvalido() {
      when(estrategiaEnvioFactory.criarEstrategia(any()))
          .thenThrow(new IllegalArgumentException("canal inválido"));
      SaveInterceptorService service = new SaveInterceptorService(config());

      MensagemDTO resultado = service.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("canal inválido");
    }

    @Test
    @DisplayName("deve marcar falha quando a preparação lança exceção genérica")
    void deveMarcarFalhaGenerica() {
      when(estrategiaEnvioFactory.criarEstrategia(any()))
          .thenThrow(new IllegalStateException("erro inesperado"));
      SaveInterceptorService service = new SaveInterceptorService(config());

      MensagemDTO resultado = service.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("erro inesperado");
    }

    @Test
    @DisplayName("deve salvar PENDENTE antes e ENVIADA depois do envio")
    void deveSalvarPendenteEEnviada() {
      when(estrategiaEnvioFactory.criarEstrategia(any()))
          .thenReturn(estrategiaQueRetorna(ResultadoEnvio.sucesso("ID-1")));
      SaveInterceptorService service = new SaveInterceptorService(config());

      MensagemDTO resultado = service.enviar(mensagem());

      assertThat(service.statusSalvos)
          .containsExactly(StatusMensagem.PENDENTE, StatusMensagem.ENVIADA);
      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.ENVIADA);
    }

    @Test
    @DisplayName("deve marcar falha quando a estratégia lança exceção")
    void deveMarcarFalhaNaEstrategia() {
      EstrategiaEnvio estrategiaComErro = new EstrategiaEnvio(mensagemProvider) {
        @Override
        protected void validar(MensagemDTO dto) {
          // fake sem validação
        }

        @Override
        protected ResultadoEnvio enviar(MensagemDTO dto) {
          throw new IllegalStateException("provedor fora");
        }

        @Override
        protected MensagemDTO processarResultado(MensagemDTO dto, ResultadoEnvio resultado) {
          return dto;
        }
      };
      when(estrategiaEnvioFactory.criarEstrategia(any())).thenReturn(estrategiaComErro);
      SaveInterceptorService service = new SaveInterceptorService(config());

      MensagemDTO resultado = service.enviar(mensagem());

      assertThat(resultado.getStatusMensagem()).isEqualTo(StatusMensagem.FALHA);
      assertThat(resultado.getMotivoFalha()).isEqualTo("provedor fora");
      assertThat(service.statusSalvos)
          .containsExactly(StatusMensagem.PENDENTE, StatusMensagem.FALHA);
    }
  }

  @Nested
  @DisplayName("enviarEmMassa")
  class EnviarEmMassa {

    @Test
    @DisplayName("deve rejeitar request nulo")
    void deveRejeitarRequestNulo() {
      EnvioInterceptorService service = new EnvioInterceptorService(config(), "x");

      assertThatThrownBy(() -> service.enviarEmMassa(null))
          .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("deve rejeitar lista de telefones nula")
    void deveRejeitarTelefonesNulos() {
      EnvioInterceptorService service = new EnvioInterceptorService(config(), "x");
      EnvioMensagemRequestDTO request = EnvioMensagemRequestDTO.builder()
          .tipoCanal(TipoCanal.EMAIL)
          .corpoMensagem("corpo")
          .build();

      assertThatThrownBy(() -> service.enviarEmMassa(request))
          .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("deve retornar sucesso quando todos os envios funcionam")
    void deveRetornarSucesso() {
      EnvioInterceptorService service = new EnvioInterceptorService(config(), "x");
      EnvioMensagemRequestDTO request = EnvioMensagemRequestDTO.builder()
          .tipoCanal(TipoCanal.EMAIL)
          .corpoMensagem("corpo")
          .telefones(List.of("1", "2"))
          .build();

      EnvioMensagemResponseDTO resposta = service.enviarEmMassa(request);

      assertThat(resposta.getTotalEnviados()).isEqualTo(2);
      assertThat(resposta.getTotalFalhas()).isZero();
      assertThat(service.enviadas).hasSize(2);
    }

    @Test
    @DisplayName("deve retornar falhas parciais")
    void deveRetornarFalhasParciais() {
      EnvioInterceptorService service = new EnvioInterceptorService(config(), "1");
      EnvioMensagemRequestDTO request = EnvioMensagemRequestDTO.builder()
          .tipoCanal(TipoCanal.EMAIL)
          .corpoMensagem("corpo")
          .telefones(List.of("1", "2"))
          .build();

      EnvioMensagemResponseDTO resposta = service.enviarEmMassa(request);

      assertThat(resposta.getTotalEnviados()).isEqualTo(1);
      assertThat(resposta.getTotalFalhas()).isEqualTo(1);
      assertThat(resposta.getMensagensFalhas()).hasSize(1);
    }
  }

  @Nested
  @DisplayName("enviarBatch")
  class EnviarBatch {

    @Test
    @DisplayName("deve rejeitar ids nulos")
    void deveRejeitarIdsNulos() {
      SaveInterceptorService service = new SaveInterceptorService(config());

      assertThatThrownBy(() -> service.enviarBatch(null, 2L))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> service.enviarBatch(1L, null))
          .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("deve reportar repositórios não inicializados")
    void deveReportarRepositoriosNaoInicializados() {
      SaveInterceptorService service = new SaveInterceptorService(config(
          estrategiaEnvioFactory, null, modeloMensagemRepository,
          contatoMensagemMapper, processadorVariaveis));

      assertThat(service.enviarBatch(1L, 2L))
          .isEqualTo("Erros de configuração: repositórios não inicializados");
    }

    @Test
    @DisplayName("deve falhar quando modelo não existe")
    void deveFalharModeloInexistente() {
      when(modeloMensagemRepository.findById(1L)).thenReturn(Optional.empty());
      SaveInterceptorService service = new SaveInterceptorService(config());

      assertThatThrownBy(() -> service.enviarBatch(1L, 2L))
          .isInstanceOf(ServiceException.class)
          .hasMessageContaining("Modelo de mensagem não encontrado");
    }

    @Test
    @DisplayName("deve falhar quando grupo não existe")
    void deveFalharGrupoInexistente() {
      when(modeloMensagemRepository.findById(1L))
          .thenReturn(Optional.of(ModeloMensagem.builder().build()));
      when(grupoContatoRepository.findById(2L)).thenReturn(Optional.empty());
      SaveInterceptorService service = new SaveInterceptorService(config());

      assertThatThrownBy(() -> service.enviarBatch(1L, 2L))
          .isInstanceOf(ServiceException.class)
          .hasMessageContaining("Grupo não encontrado");
    }

    @Test
    @DisplayName("deve retornar sucesso quando grupo não tem contatos")
    void deveRetornarSucessoSemContatos() {
      when(modeloMensagemRepository.findById(1L))
          .thenReturn(Optional.of(ModeloMensagem.builder().build()));
      when(grupoContatoRepository.findById(2L))
          .thenReturn(Optional.of(GrupoContato.builder()
              .contatos(new ArrayList<>()).build()));
      SaveInterceptorService service = new SaveInterceptorService(config());

      assertThat(service.enviarBatch(1L, 2L))
          .isEqualTo("Batch enviado com sucesso (nenhum contato no grupo)");
    }

    @Test
    @DisplayName("deve processar contatos e enviar mensagens")
    void deveProcessarContatos() {
      when(modeloMensagemRepository.findById(1L)).thenReturn(Optional.of(
          ModeloMensagem.builder().corpoModelo("Olá {{nome}}").tipoCanal(TipoCanal.EMAIL).build()));
      when(grupoContatoRepository.findById(2L)).thenReturn(Optional.of(
          GrupoContato.builder().contatos(List.of(
              ContatoMensagem.builder().telefone("1").build())).build()));
      when(contatoMensagemMapper.toDTO(any())).thenReturn(new ContatoMensagemDTO());
      when(processadorVariaveis.processar(anyString(), any(com.ia.core.communication.service.model.modelomensagem.dto.HasVariavel.class))).thenReturn("Olá Ana");
      EnvioInterceptorService service = new EnvioInterceptorService(config(), "x");

      assertThat(service.enviarBatch(1L, 2L)).isEqualTo("Batch enviado com sucesso");
      assertThat(service.enviadas).hasSize(1);
      assertThat(service.enviadas.get(0).getCorpoMensagem()).isEqualTo("Olá Ana");
    }

    @Test
    @DisplayName("deve registrar falha quando mapper é nulo")
    void deveRegistrarFalhaSemMapper() {
      when(modeloMensagemRepository.findById(1L))
          .thenReturn(Optional.of(ModeloMensagem.builder().build()));
      when(grupoContatoRepository.findById(2L)).thenReturn(Optional.of(
          GrupoContato.builder().contatos(List.of(
              ContatoMensagem.builder().telefone("1").build())).build()));
      SaveInterceptorService service = new SaveInterceptorService(config(
          estrategiaEnvioFactory, grupoContatoRepository, modeloMensagemRepository,
          null, processadorVariaveis));

      assertThat(service.enviarBatch(1L, 2L))
          .isEqualTo("Batch com falhas: Contato sem mapper: 1");
    }

    @Test
    @DisplayName("deve acumular falha quando envio lança exceção")
    void deveAcumularFalhaDeEnvio() {
      when(modeloMensagemRepository.findById(1L)).thenReturn(Optional.of(
          ModeloMensagem.builder().corpoModelo("corpo").tipoCanal(TipoCanal.EMAIL).build()));
      when(grupoContatoRepository.findById(2L)).thenReturn(Optional.of(
          GrupoContato.builder().contatos(List.of(
              ContatoMensagem.builder().telefone("1").build())).build()));
      when(contatoMensagemMapper.toDTO(any())).thenReturn(new ContatoMensagemDTO());
      when(processadorVariaveis.processar(anyString(), any(com.ia.core.communication.service.model.modelomensagem.dto.HasVariavel.class))).thenReturn("corpo");
      EnvioInterceptorService service = new EnvioInterceptorService(config(), "1");

      assertThat(service.enviarBatch(1L, 2L))
          .startsWith("Batch com falhas:")
          .contains("falha no telefone 1");
    }
  }

  @Test
  @DisplayName("findByIdExterno delega para o repositório")
  void findByIdExternoDelega() {
    Mensagem mensagem = new Mensagem();
    when(repository.findByIdExterno("ext")).thenReturn(Optional.of(mensagem));
    SaveInterceptorService service = new SaveInterceptorService(config());

    assertThat(service.findByIdExterno("ext")).contains(mensagem);
  }
}
