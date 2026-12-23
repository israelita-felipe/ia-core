package com.ia.core.service.configuracao;

import com.ia.core.model.configuracao.ConfiguracaoSistema;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes para {@link AbstractConfiguracaoService} e {@link ConfiguracaoServiceConfig}.
 *
 * @author Israel Araújo
 */
@DisplayName("AbstractConfiguracaoService")
class AbstractConfiguracaoServiceTest {

    private ConfiguracaoRepository<TestConfiguracao> repository;
    private ConfiguracaoMapper<TestConfiguracao, TestConfiguracaoDTO> mapper;
    private SearchRequestMapper searchRequestMapper;
    private Translator translator;
    private ConfigurationProvider provider;
    private TestConfiguracaoService service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        repository = mock(ConfiguracaoRepository.class);
        mapper = mock(ConfiguracaoMapper.class);
        searchRequestMapper = mock(SearchRequestMapper.class);
        translator = mock(Translator.class);
        provider = mock(ConfigurationProvider.class);
        ConfiguracaoServiceConfig<TestConfiguracao, TestConfiguracaoDTO> config =
            new ConfiguracaoServiceConfig<>(repository, mapper, searchRequestMapper, translator,
                List.of(), List.of(provider));
        service = new TestConfiguracaoService(config);
    }

    private TestConfiguracao entity(String chave) {
        TestConfiguracao entity = new TestConfiguracao();
        entity.setChave(chave);
        entity.setModulo("MOD");
        return entity;
    }

    private TestConfiguracaoDTO dto(String chave, String categoria) {
        TestConfiguracaoDTO dto = new TestConfiguracaoDTO();
        dto.setId(1L);
        dto.setChave(chave);
        dto.setValor("valor");
        dto.setModulo("MOD");
        dto.setCategoria(categoria);
        dto.setTipo(TipoConfiguracao.STRING);
        return dto;
    }

    @Nested
    @DisplayName("getConfig")
    class TestesGetConfig {

        @Test
        @DisplayName("Deve retornar configuração com providers")
        void deveRetornarConfiguracaoComProviders() {
            assertThat(service.getConfig().getProviders()).containsExactly(provider);
        }
    }

    @Nested
    @DisplayName("findProvider")
    class TestesFindProvider {

        @Test
        @DisplayName("Deve encontrar provider do módulo")
        void deveEncontrarProvider() {
            when(provider.getModulo()).thenReturn("MOD");

            assertThat(service.findProvider("MOD")).contains(provider);
        }

        @Test
        @DisplayName("Deve retornar vazio quando provider não existir")
        void deveRetornarVazioQuandoNaoExistir() {
            when(provider.getModulo()).thenReturn("MOD");

            assertThat(service.findProvider("OUTRO")).isEmpty();
        }
    }

    @Nested
    @DisplayName("save")
    class TestesSave {

        @Test
        @DisplayName("Deve salvar e aplicar configuração no provider do módulo")
        void deveSalvarEAplicarNoProvider() {
            TestConfiguracaoDTO toSave = dto("a.b", "Geral");
            toSave.setId(null);
            TestConfiguracao entity = entity("a.b");
            TestConfiguracaoDTO saved = dto("a.b", "Geral");
            when(mapper.toModel(toSave)).thenReturn(entity);
            when(repository.save(entity)).thenReturn(entity);
            when(mapper.toDTO(entity)).thenReturn(saved);
            when(provider.getModulo()).thenReturn("MOD");

            TestConfiguracaoDTO result = service.save(toSave);

            assertThat(result).isSameAs(saved);
            verify(provider).aplicar(saved);
        }

        @Test
        @DisplayName("Não deve aplicar quando DTO salvo não tiver módulo")
        void naoDeveAplicarQuandoSemModulo() {
            TestConfiguracaoDTO toSave = dto("a.b", "Geral");
            toSave.setId(null);
            TestConfiguracao entity = entity("a.b");
            TestConfiguracaoDTO saved = dto("a.b", "Geral");
            saved.setModulo(null);
            when(mapper.toModel(toSave)).thenReturn(entity);
            when(repository.save(entity)).thenReturn(entity);
            when(mapper.toDTO(entity)).thenReturn(saved);

            TestConfiguracaoDTO result = service.save(toSave);

            assertThat(result).isSameAs(saved);
            verify(provider, never()).aplicar(any());
        }

        @Test
        @DisplayName("Deve ignorar erro do provider ao aplicar configuração")
        void deveIgnorarErroDoProvider() {
            TestConfiguracaoDTO toSave = dto("a.b", "Geral");
            toSave.setId(null);
            TestConfiguracao entity = entity("a.b");
            TestConfiguracaoDTO saved = dto("a.b", "Geral");
            when(mapper.toModel(toSave)).thenReturn(entity);
            when(repository.save(entity)).thenReturn(entity);
            when(mapper.toDTO(entity)).thenReturn(saved);
            when(provider.getModulo()).thenReturn("MOD");
            doThrow(new IllegalStateException("erro ao aplicar")).when(provider).aplicar(saved);

            TestConfiguracaoDTO result = service.save(toSave);

            assertThat(result).isSameAs(saved);
        }

        @Test
        @DisplayName("Deve retornar null quando criação não for permitida")
        void deveRetornarNullQuandoCriacaoNaoPermitida() {
            TestConfiguracaoService semCriacao = new TestConfiguracaoService(service.getConfig()) {
                @Override
                public boolean canCreate(TestConfiguracaoDTO dto) {
                    return false;
                }
            };
            TestConfiguracaoDTO toSave = dto("a.b", "Geral");
            toSave.setId(null);
            when(mapper.toModel(toSave)).thenReturn(entity("a.b"));

            assertThat(semCriacao.save(toSave)).isNull();
            verify(repository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("findByModulo")
    class TestesFindByModulo {

        @Test
        @DisplayName("Deve retornar configurações do módulo ordenadas por categoria")
        void deveRetornarOrdenadasPorCategoria() {
            TestConfiguracao entity1 = entity("b");
            TestConfiguracao entity2 = entity("a");
            when(repository.findByModulo("MOD")).thenReturn(List.of(entity1, entity2));
            when(mapper.toDTO(entity1)).thenReturn(dto("b", "Zeta"));
            when(mapper.toDTO(entity2)).thenReturn(dto("a", "Alfa"));

            List<TestConfiguracaoDTO> result = service.findByModulo("MOD");

            assertThat(result).extracting(ConfiguracaoSistemaDTO::getCategoria)
                .containsExactly("Alfa", "Zeta");
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando repositório for null")
        void deveRetornarVaziaQuandoRepositorioNull() {
            TestConfiguracaoService semRepositorio = new TestConfiguracaoService(service.getConfig()) {
                @Override
                protected ConfiguracaoRepository<TestConfiguracao> getConfiguracaoRepository() {
                    return null;
                }
            };

            assertThat(semRepositorio.findByModulo("MOD")).isEmpty();
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando mapper for null")
        void deveRetornarVaziaQuandoMapperNull() {
            TestConfiguracaoService semMapper = new TestConfiguracaoService(service.getConfig()) {
                @Override
                public <M extends Mapper<TestConfiguracao, TestConfiguracaoDTO>> M getMapper() {
                    return null;
                }
            };

            assertThat(semMapper.findByModulo("MOD")).isEmpty();
        }
    }

    @Nested
    @DisplayName("findModulos")
    class TestesFindModulos {

        @Test
        @DisplayName("Deve retornar módulos do repositório")
        void deveRetornarModulos() {
            when(repository.findAllModulos()).thenReturn(List.of("MOD", "OUTRO"));

            assertThat(service.findModulos()).containsExactly("MOD", "OUTRO");
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando repositório for null")
        void deveRetornarVaziaQuandoRepositorioNull() {
            TestConfiguracaoService semRepositorio = new TestConfiguracaoService(service.getConfig()) {
                @Override
                protected ConfiguracaoRepository<TestConfiguracao> getConfiguracaoRepository() {
                    return null;
                }
            };

            assertThat(semRepositorio.findModulos()).isEmpty();
        }
    }

    @Nested
    @DisplayName("ConfiguracaoServiceConfig")
    class TestesConfiguracaoServiceConfig {

        @Test
        @DisplayName("Deve criar configuração com event publisher")
        void deveCriarComEventPublisher() {
            ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
            ConfiguracaoServiceConfig<TestConfiguracao, TestConfiguracaoDTO> config =
                new ConfiguracaoServiceConfig<>(repository, mapper, searchRequestMapper, translator,
                    List.of(), publisher, List.of(provider));

            assertThat(config.getEventPublisher()).isSameAs(publisher);
            assertThat(config.getProviders()).containsExactly(provider);
        }

        @Test
        @DisplayName("Deve criar configuração sem event publisher")
        void deveCriarSemEventPublisher() {
            ConfiguracaoServiceConfig<TestConfiguracao, TestConfiguracaoDTO> config =
                new ConfiguracaoServiceConfig<>(repository, mapper, searchRequestMapper, translator,
                    List.of(), List.of(provider));

            assertThat(config.getEventPublisher()).isNull();
            assertThat(config.getProviders()).containsExactly(provider);
        }
    }

    static class TestConfiguracaoService
        extends AbstractConfiguracaoService<TestConfiguracao, TestConfiguracaoDTO> {

        TestConfiguracaoService(ConfiguracaoServiceConfig<TestConfiguracao, TestConfiguracaoDTO> config) {
            super(config);
        }
    }

    static class TestConfiguracao extends ConfiguracaoSistema {
        private static final long serialVersionUID = 1L;
    }

    static class TestConfiguracaoDTO extends ConfiguracaoSistemaDTO<TestConfiguracao> {
        private static final long serialVersionUID = 1L;
    }
}
