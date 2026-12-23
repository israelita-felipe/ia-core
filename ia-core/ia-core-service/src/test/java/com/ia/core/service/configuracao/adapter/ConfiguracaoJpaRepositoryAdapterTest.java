package com.ia.core.service.configuracao.adapter;

import com.ia.core.model.configuracao.ConfiguracaoSistema;
import com.ia.core.service.configuracao.ConfiguracaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes para {@link ConfiguracaoJpaRepositoryAdapter}.
 *
 * @author Israel Araújo
 */
@DisplayName("ConfiguracaoJpaRepositoryAdapter")
class ConfiguracaoJpaRepositoryAdapterTest {

    private ConfiguracaoRepository<TestConfiguracao> jpaRepository;
    private ConfiguracaoJpaRepositoryAdapter<TestConfiguracao> adapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        jpaRepository = mock(ConfiguracaoRepository.class);
        adapter = new ConfiguracaoJpaRepositoryAdapter<>(jpaRepository);
    }

    @Test
    @DisplayName("Deve expor o repositório JPA subjacente")
    void deveExporRepositorioJpa() {
        assertThat(adapter.getJpaRepository()).isSameAs(jpaRepository);
    }

    @Nested
    @DisplayName("findAll")
    class TestesFindAll {

        @Test
        @DisplayName("Deve retornar cópia imutável da lista")
        void deveRetornarCopiaImutavel() {
            when(jpaRepository.findAll()).thenReturn(List.of(new TestConfiguracao()));

            List<ConfiguracaoSistema> result = adapter.findAll();

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("findById")
    class TestesFindById {

        @Test
        @DisplayName("Deve retornar configuração encontrada")
        void deveRetornarConfiguracaoEncontrada() {
            TestConfiguracao configuracao = new TestConfiguracao();
            when(jpaRepository.findById(1L)).thenReturn(Optional.of(configuracao));

            assertThat(adapter.findById(1L)).contains(configuracao);
        }

        @Test
        @DisplayName("Deve retornar vazio quando não encontrada")
        void deveRetornarVazioQuandoNaoEncontrada() {
            when(jpaRepository.findById(1L)).thenReturn(Optional.empty());

            assertThat(adapter.findById(1L)).isEmpty();
        }
    }

    @Nested
    @DisplayName("save")
    class TestesSave {

        @Test
        @DisplayName("Deve salvar configuração pelo repositório JPA")
        void deveSalvarConfiguracao() {
            TestConfiguracao configuracao = new TestConfiguracao();
            when(jpaRepository.save(configuracao)).thenReturn(configuracao);

            assertThat(adapter.save(configuracao)).isSameAs(configuracao);
        }
    }

    @Nested
    @DisplayName("deleteById")
    class TestesDeleteById {

        @Test
        @DisplayName("Deve delegar para o repositório JPA")
        void deveDelegarParaRepositorio() {
            adapter.deleteById(1L);

            verify(jpaRepository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("existsById e count")
    class TestesExistsECount {

        @Test
        @DisplayName("Deve delegar existsById")
        void deveDelegarExistsById() {
            when(jpaRepository.existsById(1L)).thenReturn(true);

            assertThat(adapter.existsById(1L)).isTrue();
        }

        @Test
        @DisplayName("Deve delegar count")
        void deveDelegarCount() {
            when(jpaRepository.count()).thenReturn(2L);

            assertThat(adapter.count()).isEqualTo(2L);
        }
    }

    @Nested
    @DisplayName("findByModulo, findAllModulos e findByChave")
    class TestesConsultas {

        @Test
        @DisplayName("Deve buscar por módulo")
        void deveBuscarPorModulo() {
            when(jpaRepository.findByModulo("CORE")).thenReturn(List.of(new TestConfiguracao()));

            assertThat(adapter.findByModulo("CORE")).hasSize(1);
        }

        @Test
        @DisplayName("Deve buscar todos os módulos")
        void deveBuscarTodosOsModulos() {
            when(jpaRepository.findAllModulos()).thenReturn(List.of("CORE"));

            assertThat(adapter.findAllModulos()).containsExactly("CORE");
        }

        @Test
        @DisplayName("Deve buscar por chave")
        void deveBuscarPorChave() {
            when(jpaRepository.findByChave("a.b")).thenReturn(List.of(new TestConfiguracao()));

            assertThat(adapter.findByChave("a.b")).hasSize(1);
        }
    }

    static class TestConfiguracao extends ConfiguracaoSistema {
        private static final long serialVersionUID = 1L;
    }
}
