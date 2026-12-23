package com.ia.core.service.configuracao;

import com.ia.core.model.configuracao.ConfiguracaoSistema;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes para {@link ConfigurationRegistry}.
 *
 * @author Israel Araújo
 */
@DisplayName("ConfigurationRegistry")
class ConfigurationRegistryTest {

    private ConfigurationProvider provider;
    private ConfiguracaoRepository<TestConfiguracao> repository;
    private ConfiguracaoMapper<TestConfiguracao, TestConfiguracaoDTO> mapper;
    private TestRegistry registry;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        provider = mock(ConfigurationProvider.class);
        repository = mock(ConfiguracaoRepository.class);
        mapper = mock(ConfiguracaoMapper.class);
        registry = new TestRegistry(List.of(provider), repository, mapper);
        when(provider.getModulo()).thenReturn("MOD");
    }

    private ConfiguracaoSistemaDTO<?> providerConfig(String chave, boolean somenteLeitura) {
        return ConfigPropertyUtils.criarConfiguracao(
            "MOD", chave, "valor", TipoConfiguracao.STRING, "Geral", "descrição", somenteLeitura);
    }

    private TestConfiguracao entity(String chave, boolean somenteLeitura) {
        TestConfiguracao config = new TestConfiguracao();
        config.setChave(chave);
        config.setValor("valor");
        config.setModulo("MOD");
        config.setCategoria("Geral");
        config.setTipo(TipoConfiguracao.STRING);
        config.setSomenteLeitura(somenteLeitura);
        return config;
    }

    @Nested
    @DisplayName("registry")
    class TestesRegistry {

        @Test
        @DisplayName("Deve ignorar configurações somente leitura")
        void deveIgnorarSomenteLeitura() {
            when(provider.getConfigurations())
                .thenReturn(new ArrayList<>(List.of(providerConfig("a.b", true))));
            when(repository.findAllModulos()).thenReturn(List.of());

            registry.registry();

            verify(repository, never()).findByChave(any());
            verify(provider, never()).aplicar(any());
        }

        @Test
        @DisplayName("Deve salvar configuração inexistente e aplicar no provider")
        void deveSalvarConfiguracaoInexistente() {
            ConfiguracaoSistemaDTO<?> config = providerConfig("a.b", false);
            when(provider.getConfigurations()).thenReturn(new ArrayList<>(List.of(config)));
            when(repository.findByChave("a.b")).thenReturn(List.of());
            TestConfiguracao entity = entity("a.b", false);
            when(mapper.toModel(any(TestConfiguracaoDTO.class))).thenReturn(entity);
            when(repository.save(entity)).thenReturn(entity);
            TestConfiguracaoDTO savedDto = new TestConfiguracaoDTO();
            savedDto.setChave("a.b");
            when(mapper.toDTO(entity)).thenReturn(savedDto);
            when(repository.findAllModulos()).thenReturn(List.of());

            registry.registry();

            verify(repository).save(entity);
            verify(provider).aplicar(savedDto);
        }

        @Test
        @DisplayName("Deve aplicar configuração já existente sem salvar")
        void deveAplicarConfiguracaoExistente() {
            ConfiguracaoSistemaDTO<?> config = providerConfig("a.b", false);
            when(provider.getConfigurations()).thenReturn(new ArrayList<>(List.of(config)));
            TestConfiguracao existing = entity("a.b", false);
            when(repository.findByChave("a.b")).thenReturn(List.of(existing));
            TestConfiguracaoDTO existingDto = new TestConfiguracaoDTO();
            existingDto.setChave("a.b");
            when(mapper.toDTO(existing)).thenReturn(existingDto);
            when(repository.findAllModulos()).thenReturn(List.of());

            registry.registry();

            verify(repository, never()).save(any());
            verify(provider).aplicar(existingDto);
        }

        @Test
        @DisplayName("Não deve aplicar quando mapper retornar null")
        void naoDeveAplicarQuandoMapperRetornarNull() {
            ConfiguracaoSistemaDTO<?> config = providerConfig("a.b", false);
            when(provider.getConfigurations()).thenReturn(new ArrayList<>(List.of(config)));
            TestConfiguracao existing = entity("a.b", false);
            when(repository.findByChave("a.b")).thenReturn(List.of(existing));
            when(mapper.toDTO(existing)).thenReturn(null);
            when(repository.findAllModulos()).thenReturn(List.of());

            registry.registry();

            verify(provider, never()).aplicar(any());
        }

        @Test
        @DisplayName("Deve continuar processando quando uma configuração falhar")
        void deveContinuarQuandoConfiguracaoFalhar() {
            ConfiguracaoSistemaDTO<?> comErro = providerConfig("erro", false);
            ConfiguracaoSistemaDTO<?> ok = providerConfig("ok", false);
            when(provider.getConfigurations())
                .thenReturn(new ArrayList<>(List.of(comErro, ok)));
            when(repository.findByChave("erro")).thenThrow(new IllegalStateException("falha"));
            when(repository.findByChave("ok")).thenReturn(List.of());
            TestConfiguracao entity = entity("ok", false);
            when(mapper.toModel(any(TestConfiguracaoDTO.class))).thenReturn(entity);
            when(repository.save(entity)).thenReturn(entity);
            TestConfiguracaoDTO savedDto = new TestConfiguracaoDTO();
            when(mapper.toDTO(entity)).thenReturn(savedDto);
            when(repository.findAllModulos()).thenReturn(List.of());

            registry.registry();

            verify(provider).aplicar(savedDto);
        }

        @Test
        @DisplayName("Deve remover configurações órfãs e manter somente leitura e válidas")
        void deveRemoverConfiguracoesOrfas() {
            when(provider.getConfigurations())
                .thenReturn(new ArrayList<>(List.of(providerConfig("mantida", true))));
            TestConfiguracao somenteLeituraOrfa = entity("orfa-readonly", true);
            TestConfiguracao orfa = entity("orfa", false);
            TestConfiguracao mantida = entity("mantida", false);
            when(repository.findAllModulos()).thenReturn(List.of("MOD"));
            when(repository.findByModulo("MOD"))
                .thenReturn(List.of(somenteLeituraOrfa, orfa, mantida));

            registry.registry();

            verify(repository).delete(orfa);
            verify(repository, never()).delete(somenteLeituraOrfa);
            verify(repository, never()).delete(mantida);
        }
    }

    @Test
    @DisplayName("Deve construir DTO a partir da configuração do provider")
    void deveConstruirDto() {
        ConfiguracaoSistemaDTO<?> config = providerConfig("a.b", false);

        TestConfiguracaoDTO result = registry.build(config);

        assertThat(result.getChave()).isEqualTo("a.b");
        assertThat(result.getValor()).isEqualTo("valor");
    }

    static class TestRegistry
        extends ConfigurationRegistry<TestConfiguracao, TestConfiguracaoDTO> {

        TestRegistry(List<ConfigurationProvider> providers,
                     ConfiguracaoRepository<TestConfiguracao> repository,
                     ConfiguracaoMapper<TestConfiguracao, TestConfiguracaoDTO> mapper) {
            super(providers, repository, mapper);
        }

        @Override
        protected TestConfiguracaoDTO build(ConfiguracaoSistemaDTO<?> configDto) {
            TestConfiguracaoDTO dto = new TestConfiguracaoDTO();
            dto.setChave(configDto.getChave());
            dto.setValor(configDto.getValor());
            dto.setModulo(configDto.getModulo());
            dto.setCategoria(configDto.getCategoria());
            dto.setTipo(configDto.getTipo());
            dto.setSomenteLeitura(configDto.isSomenteLeitura());
            return dto;
        }
    }

    static class TestConfiguracao extends ConfiguracaoSistema {
        private static final long serialVersionUID = 1L;
    }

    static class TestConfiguracaoDTO extends ConfiguracaoSistemaDTO<TestConfiguracao> {
        private static final long serialVersionUID = 1L;
    }
}
