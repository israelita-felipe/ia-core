package com.ia.core.service.configuracao;

import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes para os métodos default de {@link ConfigurationProvider}.
 *
 * @author Israel Araújo
 */
@DisplayName("ConfigurationProvider")
class ConfigurationProviderTest {

    private ConfiguracaoSistemaDTO<?> config(String chave, String valor) {
        return ConfigPropertyUtils.criarConfiguracao(
            "TEST", chave, valor, TipoConfiguracao.STRING, "Geral", "descrição", false);
    }

    @Test
    @DisplayName("Deve adicionar configuração quando não existir na lista")
    void deveAdicionarConfiguracaoQuandoNaoExistir() {
        TestProvider provider = new TestProvider();
        ConfiguracaoSistemaDTO<?> config = config("a.b", "1");

        provider.aplicar(config);

        assertThat(provider.getConfigurations()).containsExactly(config);
        assertThat(provider.getUltimaValidada()).isSameAs(config);
    }

    @Test
    @DisplayName("Deve substituir configuração existente na lista")
    void deveSubstituirConfiguracaoExistente() {
        TestProvider provider = new TestProvider();
        ConfiguracaoSistemaDTO<?> config = config("a.b", "1");
        provider.getConfigurations().add(config);

        provider.aplicar(config);

        assertThat(provider.getConfigurations()).hasSize(1);
        assertThat(provider.getConfigurations().get(0)).isSameAs(config);
    }

    /**
     * Implementação simples de {@link ConfigurationProvider} para os testes.
     */
    static class TestProvider implements ConfigurationProvider {

        private final List<ConfiguracaoSistemaDTO<?>> configurations = new ArrayList<>();
        private ConfiguracaoSistemaDTO<?> ultimaValidada;

        @Override
        public String getModulo() {
            return "TEST";
        }

        @Override
        public void validar(ConfiguracaoSistemaDTO<?> config) {
            this.ultimaValidada = config;
        }

        @Override
        public List<ConfiguracaoSistemaDTO<?>> getConfigurations() {
            return configurations;
        }

        ConfiguracaoSistemaDTO<?> getUltimaValidada() {
            return ultimaValidada;
        }
    }
}
