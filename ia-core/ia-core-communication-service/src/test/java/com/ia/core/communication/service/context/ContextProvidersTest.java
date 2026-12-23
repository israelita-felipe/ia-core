package com.ia.core.communication.service.context;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemContextProvider;
import com.ia.core.communication.service.grupocontato.GrupoContatoContextProvider;
import com.ia.core.communication.service.mensagem.MensagemContextProvider;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemTranslator;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoTranslator;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemTranslator;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemTranslator;
import com.ia.core.communication.service.modelomensagem.ModeloMensagemContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Testes dos providers de contexto de autorização.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Providers de contexto")
class ContextProvidersTest {

  @SuppressWarnings("unchecked")
  private static <T extends java.io.Serializable> BaseEntityRepository<T> repository() {
    return (BaseEntityRepository<T>) mock(BaseEntityRepository.class);
  }

  @SuppressWarnings("unchecked")
  private static <T extends java.io.Serializable, D extends com.ia.core.service.dto.DTO<?>> Mapper<T, D> mapper() {
    return (Mapper<T, D>) mock(Mapper.class);
  }

  private static SearchRequestMapper searchRequestMapper() {
    return mock(SearchRequestMapper.class);
  }

  private static <D> Object extrair(ContextDefinition<D> definition, D dto) {
    return definition.extract(dto);
  }

  @Nested
  @DisplayName("MensagemContextProvider")
  class MensagemProvider {

    private MensagemContextProvider provider() {
      return new MensagemContextProvider(repository(), mapper(), searchRequestMapper());
    }

    @Test
    @DisplayName("deve expor nome do contexto e filtros")
    void deveExporContextoEFiltros() {
      MensagemContextProvider provider = provider();

      assertThat(provider.getContextName()).isEqualTo(MensagemTranslator.MENSAGEM);
      List<ContextDefinition<MensagemDTO>> filtros = provider.getContextFilters();
      assertThat(filtros).hasSize(5);
      assertThat(filtros).extracting(d -> d.getFilter().getKey())
          .containsExactly(MensagemDTO.CAMPOS.TELEFONE_DESTINATARIO,
              MensagemDTO.CAMPOS.NOME_DESTINATARIO, MensagemDTO.CAMPOS.TIPO_CANAL,
              MensagemDTO.CAMPOS.STATUS_MENSAGEM, MensagemDTO.CAMPOS.ID_EXTERNO);
    }

    @Test
    @DisplayName("deve extrair valores dos filtros")
    void deveExtrairValores() {
      MensagemDTO dto = MensagemDTO.builder()
          .telefoneDestinatario("11999999999")
          .nomeDestinatario("Ana")
          .tipoCanal(TipoCanal.SMS)
          .statusMensagem(StatusMensagem.ENVIADA)
          .idExterno("ext-1")
          .build();
      List<ContextDefinition<MensagemDTO>> filtros = provider().getContextFilters();

      assertThat(extrair(filtros.get(0), dto)).isEqualTo("11999999999");
      assertThat(extrair(filtros.get(1), dto)).isEqualTo("Ana");
      assertThat(extrair(filtros.get(2), dto)).isEqualTo("SMS");
      assertThat(extrair(filtros.get(3), dto)).isEqualTo("ENVIADA");
      assertThat(extrair(filtros.get(4), dto)).isEqualTo("ext-1");
    }

    @Test
    @DisplayName("deve extrair null para enums nulos")
    void deveExtrairNullParaEnumsNulos() {
      MensagemDTO dto = new MensagemDTO();
      List<ContextDefinition<MensagemDTO>> filtros = provider().getContextFilters();

      assertThat(extrair(filtros.get(2), dto)).isNull();
      assertThat(extrair(filtros.get(3), dto)).isNull();
    }
  }

  @Nested
  @DisplayName("GrupoContatoContextProvider")
  class GrupoContatoProvider {

    private GrupoContatoContextProvider provider() {
      return new GrupoContatoContextProvider(repository(), mapper(), searchRequestMapper());
    }

    @Test
    @DisplayName("deve expor nome do contexto e filtros")
    void deveExporContextoEFiltros() {
      GrupoContatoContextProvider provider = provider();

      assertThat(provider.getContextName()).isEqualTo(GrupoContatoTranslator.GRUPO_CONTATO);
      List<ContextDefinition<GrupoContatoDTO>> filtros = provider.getContextFilters();
      assertThat(filtros).hasSize(3);
      assertThat(filtros).extracting(d -> d.getFilter().getKey())
          .containsExactly(GrupoContatoDTO.CAMPOS.NOME, GrupoContatoDTO.CAMPOS.DESCRICAO,
              GrupoContatoDTO.CAMPOS.ATIVO);
    }

    @Test
    @DisplayName("deve extrair valores dos filtros")
    void deveExtrairValores() {
      GrupoContatoDTO dto = GrupoContatoDTO.builder()
          .nome("Equipe")
          .descricao("Contatos da equipe")
          .ativo(true)
          .build();
      List<ContextDefinition<GrupoContatoDTO>> filtros = provider().getContextFilters();

      assertThat(extrair(filtros.get(0), dto)).isEqualTo("Equipe");
      assertThat(extrair(filtros.get(1), dto)).isEqualTo("Contatos da equipe");
      assertThat(extrair(filtros.get(2), dto)).isEqualTo(true);
    }
  }

  @Nested
  @DisplayName("ModeloMensagemContextProvider")
  class ModeloMensagemProvider {

    private ModeloMensagemContextProvider provider() {
      return new ModeloMensagemContextProvider(repository(), mapper(), searchRequestMapper());
    }

    @Test
    @DisplayName("deve expor nome do contexto e filtros")
    void deveExporContextoEFiltros() {
      ModeloMensagemContextProvider provider = provider();

      assertThat(provider.getContextName()).isEqualTo(ModeloMensagemTranslator.MODELO_MENSAGEM);
      List<ContextDefinition<ModeloMensagemDTO>> filtros = provider.getContextFilters();
      assertThat(filtros).hasSize(4);
      assertThat(filtros).extracting(d -> d.getFilter().getKey())
          .containsExactly(ModeloMensagemDTO.CAMPOS.NOME, ModeloMensagemDTO.CAMPOS.DESCRICAO,
              ModeloMensagemDTO.CAMPOS.TIPO_CANAL, ModeloMensagemDTO.CAMPOS.ATIVO);
    }

    @Test
    @DisplayName("deve extrair valores dos filtros")
    void deveExtrairValores() {
      ModeloMensagemDTO dto = ModeloMensagemDTO.builder()
          .nome("Boas-vindas")
          .descricao("Modelo de boas-vindas")
          .tipoCanal(TipoCanal.EMAIL)
          .ativo(false)
          .build();
      List<ContextDefinition<ModeloMensagemDTO>> filtros = provider().getContextFilters();

      assertThat(extrair(filtros.get(0), dto)).isEqualTo("Boas-vindas");
      assertThat(extrair(filtros.get(1), dto)).isEqualTo("Modelo de boas-vindas");
      assertThat(extrair(filtros.get(2), dto)).isEqualTo("EMAIL");
      assertThat(extrair(filtros.get(3), dto)).isEqualTo(false);
    }

    @Test
    @DisplayName("deve extrair null para tipo de canal nulo")
    void deveExtrairNullParaCanalNulo() {
      List<ContextDefinition<ModeloMensagemDTO>> filtros = provider().getContextFilters();

      assertThat(extrair(filtros.get(2), new ModeloMensagemDTO())).isNull();
    }
  }

  @Nested
  @DisplayName("ContatoMensagemContextProvider")
  class ContatoMensagemProvider {

    private ContatoMensagemContextProvider provider() {
      return new ContatoMensagemContextProvider(repository(), mapper(), searchRequestMapper());
    }

    @Test
    @DisplayName("deve expor nome do contexto e filtros")
    void deveExporContextoEFiltros() {
      ContatoMensagemContextProvider provider = provider();

      assertThat(provider.getContextName()).isEqualTo(ContatoMensagemTranslator.CONTATO_MENSAGEM);
      List<ContextDefinition<ContatoMensagemDTO>> filtros = provider.getContextFilters();
      assertThat(filtros).hasSize(2);
      assertThat(filtros).extracting(d -> d.getFilter().getKey())
          .containsExactly(ContatoMensagemDTO.CAMPOS.TELEFONE, ContatoMensagemDTO.CAMPOS.NOME);
    }

    @Test
    @DisplayName("deve extrair valores dos filtros")
    void deveExtrairValores() {
      ContatoMensagemDTO dto = ContatoMensagemDTO.builder()
          .telefone("11999999999")
          .nome("Ana")
          .build();
      List<ContextDefinition<ContatoMensagemDTO>> filtros = provider().getContextFilters();

      assertThat(extrair(filtros.get(0), dto)).isEqualTo("11999999999");
      assertThat(extrair(filtros.get(1), dto)).isEqualTo("Ana");
    }
  }
}
