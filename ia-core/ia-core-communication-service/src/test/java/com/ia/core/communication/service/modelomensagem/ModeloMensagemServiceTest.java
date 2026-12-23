package com.ia.core.communication.service.modelomensagem;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemMapper;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemRepository;
import com.ia.core.communication.service.mensagem.MensagemService;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link ModeloMensagemService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ModeloMensagemService")
class ModeloMensagemServiceTest {

  @Mock
  private BaseEntityRepository<ModeloMensagem> repository;
  @Mock
  private Mapper<ModeloMensagem, ModeloMensagemDTO> mapper;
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
  private IServiceValidator<ModeloMensagemDTO> validator;
  @Mock
  private ApplicationEventPublisher eventPublisher;
  @Mock
  private MensagemService mensagemService;
  @Mock
  private ContatoMensagemRepository contatoMensagemRepository;
  @Mock
  private ProcessadorVariaveis processadorVariaveis;
  @Mock
  private ContatoMensagemMapper contatoMensagemMapper;

  private TestModeloMensagemService service;

  /**
   * Serviço que permite controlar o resultado de {@code find}.
   */
  static class TestModeloMensagemService extends ModeloMensagemService {
    private ModeloMensagemDTO modelo;

    TestModeloMensagemService(ModeloMensagemServiceConfig config) {
      super(config);
    }

    void setModelo(ModeloMensagemDTO modelo) {
      this.modelo = modelo;
    }

    @Override
    public ModeloMensagemDTO find(Long id) {
      return modelo;
    }
  }

  @BeforeEach
  void setUp() {
    ModeloMensagemServiceConfig config = new ModeloMensagemServiceConfig(repository,
        mapper, searchRequestMapper, translator, authorizationManager,
        logOperationService, lgpdAuditHandler, auditHandlerChain, contextBuilder,
        List.of(validator), eventPublisher, mensagemService,
        contatoMensagemRepository, processadorVariaveis, contatoMensagemMapper);
    service = new TestModeloMensagemService(config);
  }

  private ModeloMensagemDTO modelo(String corpo) {
    return ModeloMensagemDTO.builder()
        .corpoModelo(corpo)
        .tipoCanal(TipoCanal.EMAIL)
        .build();
  }

  @Nested
  @DisplayName("aplicarTemplate")
  class AplicarTemplate {

    @Test
    @DisplayName("deve substituir parâmetros no corpo")
    void deveSubstituirParametros() {
      service.setModelo(modelo("Olá {{nome}}, bem-vindo!"));

      String resultado = service.aplicarTemplate(1L, Map.of("nome", "Ana"));

      assertThat(resultado).isEqualTo("Olá Ana, bem-vindo!");
    }

    @Test
    @DisplayName("deve retornar corpo quando parâmetros são nulos")
    void deveRetornarCorpoSemParametros() {
      service.setModelo(modelo("Olá {{nome}}"));

      assertThat(service.aplicarTemplate(1L, null)).isEqualTo("Olá {{nome}}");
    }

    @Test
    @DisplayName("deve retornar string vazia quando corpo é nulo")
    void deveRetornarVazioSemCorpo() {
      service.setModelo(modelo(null));

      assertThat(service.aplicarTemplate(1L, Map.of("nome", "Ana"))).isEmpty();
    }

    @Test
    @DisplayName("deve tratar valor nulo e chave nula")
    void deveTratarValorEChaveNulos() {
      service.setModelo(modelo("Olá {{nome}} {{outro}}"));
      Map<String, String> parametros = new HashMap<>();
      parametros.put("nome", null);
      parametros.put(null, "ignorado");
      parametros.put("outro", "Ok");

      assertThat(service.aplicarTemplate(1L, parametros)).isEqualTo("Olá  Ok");
    }

    @Test
    @DisplayName("deve falhar quando modelo não existe")
    void deveFalharModeloInexistente() {
      service.setModelo(null);

      assertThatThrownBy(() -> service.aplicarTemplate(1L, Map.of()))
          .isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Modelo não encontrado");
    }
  }

  @Nested
  @DisplayName("enviarParaGrupo")
  class EnviarParaGrupo {

    @Test
    @DisplayName("deve delegar para o envio em lote")
    void deveDelegarParaEnvioEmLote() {
      service.enviarParaGrupo(1L, 2L);

      verify(mensagemService).enviarBatch(1L, 2L);
    }
  }

  @Nested
  @DisplayName("enviarParaContato")
  class EnviarParaContato {

    @Test
    @DisplayName("deve processar variáveis e enviar mensagem")
    void deveEnviarMensagem() {
      service.setModelo(modelo("Olá {{nome}}"));
      ContatoMensagem contato = ContatoMensagem.builder()
          .telefone("11999999999")
          .nome("Ana")
          .build();
      ContatoMensagemDTO contatoDTO = new ContatoMensagemDTO();
      when(contatoMensagemRepository.findById(5L)).thenReturn(Optional.of(contato));
      when(contatoMensagemMapper.toDTO(contato)).thenReturn(contatoDTO);
      when(processadorVariaveis.processar(eq("Olá {{nome}}"), eq(contatoDTO)))
          .thenReturn("Olá Ana");

      service.enviarParaContato(1L, 5L);

      verify(mensagemService).enviar(any(MensagemDTO.class));
    }

    @Test
    @DisplayName("deve usar corpo vazio quando modelo não tem corpo")
    void deveUsarCorpoVazio() {
      service.setModelo(modelo(null));
      ContatoMensagem contato = ContatoMensagem.builder().telefone("1").build();
      when(contatoMensagemRepository.findById(5L)).thenReturn(Optional.of(contato));
      when(contatoMensagemMapper.toDTO(contato)).thenReturn(new ContatoMensagemDTO());
      when(processadorVariaveis.processar(eq(""), any(com.ia.core.communication.service.model.modelomensagem.dto.HasVariavel.class))).thenReturn("");

      service.enviarParaContato(1L, 5L);

      verify(mensagemService).enviar(any(MensagemDTO.class));
    }

    @Test
    @DisplayName("deve usar telefone vazio quando contato não tem telefone")
    void deveUsarTelefoneVazio() {
      service.setModelo(modelo("corpo"));
      ContatoMensagem contato = ContatoMensagem.builder().build();
      when(contatoMensagemRepository.findById(5L)).thenReturn(Optional.of(contato));
      when(contatoMensagemMapper.toDTO(contato)).thenReturn(new ContatoMensagemDTO());
      when(processadorVariaveis.processar(anyString(), any(com.ia.core.communication.service.model.modelomensagem.dto.HasVariavel.class))).thenReturn("corpo");

      service.enviarParaContato(1L, 5L);

      org.mockito.ArgumentCaptor<MensagemDTO> captor =
          org.mockito.ArgumentCaptor.forClass(MensagemDTO.class);
      verify(mensagemService).enviar(captor.capture());
      assertThat(captor.getValue().getTelefoneDestinatario()).isEmpty();
    }

    @Test
    @DisplayName("deve falhar quando modelo não existe")
    void deveFalharModeloInexistente() {
      service.setModelo(null);

      assertThatThrownBy(() -> service.enviarParaContato(1L, 5L))
          .isInstanceOf(ServiceException.class)
          .hasMessageContaining("Modelo não encontrado");
    }

    @Test
    @DisplayName("deve falhar quando contato não existe")
    void deveFalharContatoInexistente() {
      service.setModelo(modelo("corpo"));
      when(contatoMensagemRepository.findById(5L)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> service.enviarParaContato(1L, 5L))
          .isInstanceOf(ServiceException.class)
          .hasMessageContaining("Contato não encontrado");
    }
  }

  @Test
  @DisplayName("deve expor o tipo de funcionalidade")
  void deveExporTipoFuncionalidade() {
    assertThat(service.getFunctionalityTypeName())
        .isEqualTo(com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemTranslator.MODELO_MENSAGEM);
  }

  @Test
  @DisplayName("getConfig deve retornar a configuração tipada")
  void getConfigTipada() {
    assertThat(service.getConfig().getMensagemService()).isSameAs(mensagemService);
    assertThat(service.getConfig().getContatoMensagemRepository())
        .isSameAs(contatoMensagemRepository);
    assertThat(service.getConfig().getProcessadorVariaveis()).isSameAs(processadorVariaveis);
    assertThat(service.getConfig().getContatoMensagemMapper()).isSameAs(contatoMensagemMapper);
  }
}
