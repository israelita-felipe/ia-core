package com.ia.core.service.configuracao;

import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes para {@link ConfigPropertyUtils}.
 *
 * @author Israel Araújo
 */
@DisplayName("ConfigPropertyUtils")
class ConfigPropertyUtilsTest {

    private ConfiguracaoSistemaDTO<?> config(String chave, String valor) {
        return ConfigPropertyUtils.criarConfiguracao(
            "CORE", chave, valor, TipoConfiguracao.STRING, "Geral", "descrição", true);
    }

    @Nested
    @DisplayName("criarConfiguracao")
    class TestesCriarConfiguracao {

        @Test
        @DisplayName("Deve criar DTO com todos os campos informados")
        void deveCriarDTOComTodosOsCampos() {
            ConfiguracaoSistemaDTO<?> result = ConfigPropertyUtils.criarConfiguracao(
                "MOD", "chave.x", "valor", TipoConfiguracao.BOOLEAN, "Cat", "Desc", false);

            assertThat(result.getModulo()).isEqualTo("MOD");
            assertThat(result.getChave()).isEqualTo("chave.x");
            assertThat(result.getValor()).isEqualTo("valor");
            assertThat(result.getTipo()).isEqualTo(TipoConfiguracao.BOOLEAN);
            assertThat(result.getCategoria()).isEqualTo("Cat");
            assertThat(result.getDescricao()).isEqualTo("Desc");
            assertThat(result.isSomenteLeitura()).isFalse();
        }

        @Test
        @DisplayName("Deve converter valor nulo para string vazia")
        void deveConverterValorNuloParaStringVazia() {
            ConfiguracaoSistemaDTO<?> result = ConfigPropertyUtils.criarConfiguracao(
                "MOD", "chave.x", null, TipoConfiguracao.STRING, "Cat", "Desc", true);

            assertThat(result.getValor()).isEmpty();
        }
    }

    @Nested
    @DisplayName("convertValue")
    class TestesConvertValue {

        @Test
        @DisplayName("Deve retornar string vazia quando valor for null")
        void deveRetornarStringVaziaQuandoNull() {
            assertThat(ConfigPropertyUtils.convertValue(null)).isEmpty();
        }

        @Test
        @DisplayName("Deve converter valor não nulo para String")
        void deveConverterValorNaoNulo() {
            assertThat(ConfigPropertyUtils.convertValue(10)).isEqualTo("10");
            assertThat(ConfigPropertyUtils.convertValue(true)).isEqualTo("true");
        }
    }

    @Nested
    @DisplayName("aplicarConfiguracao")
    class TestesAplicarConfiguracao {

        @Test
        @DisplayName("Deve adicionar configuração quando não existir na lista")
        void deveAdicionarQuandoNaoExistir() {
            List<ConfiguracaoSistemaDTO<?>> configs = new ArrayList<>();
            ConfiguracaoSistemaDTO<?> nova = config("a.b", "1");

            ConfigPropertyUtils.aplicarConfiguracao(configs, nova);

            assertThat(configs).containsExactly(nova);
        }

        @Test
        @DisplayName("Deve substituir configuração quando já existir na lista")
        void deveSubstituirQuandoExistir() {
            ConfiguracaoSistemaDTO<?> original = config("a.b", "1");
            List<ConfiguracaoSistemaDTO<?>> configs = new ArrayList<>(List.of(original));

            ConfigPropertyUtils.aplicarConfiguracao(configs, original);

            assertThat(configs).hasSize(1);
            assertThat(configs.get(0)).isSameAs(original);
        }
    }

    @Nested
    @DisplayName("setProperty")
    class TestesSetProperty {

        @Test
        @DisplayName("Deve definir propriedade quando valor não for null")
        void deveDefinirQuandoValorNaoNulo() {
            Properties properties = new Properties();

            ConfigPropertyUtils.setProperty(properties, "chave", "valor");

            assertThat(properties.getProperty("chave")).isEqualTo("valor");
        }

        @Test
        @DisplayName("Não deve definir propriedade quando valor for null")
        void naoDeveDefinirQuandoValorNulo() {
            Properties properties = new Properties();

            ConfigPropertyUtils.setProperty(properties, "chave", null);

            assertThat(properties).isEmpty();
        }
    }

    @Nested
    @DisplayName("setBooleanProperty")
    class TestesSetBooleanProperty {

        @Test
        @DisplayName("Deve definir propriedade booleana como texto")
        void deveDefinirBooleana() {
            Properties properties = new Properties();

            ConfigPropertyUtils.setBooleanProperty(properties, "flag", true);

            assertThat(properties.getProperty("flag")).isEqualTo("true");
        }
    }

    @Nested
    @DisplayName("aplicarPropriedade")
    class TestesAplicarPropriedade {

        @Test
        @DisplayName("Deve aplicar valor no setter quando não vazio")
        void deveAplicarQuandoNaoVazio() {
            Properties properties = new Properties();
            AtomicReference<String> recebido = new AtomicReference<>();

            ConfigPropertyUtils.aplicarPropriedade(properties, "chave", "valor", recebido::set);

            assertThat(recebido.get()).isEqualTo("valor");
        }

        @Test
        @DisplayName("Não deve chamar setter quando valor for null")
        void naoDeveAplicarQuandoNull() {
            Properties properties = new Properties();
            AtomicReference<String> recebido = new AtomicReference<>();

            ConfigPropertyUtils.aplicarPropriedade(properties, "chave", null, recebido::set);

            assertThat(recebido.get()).isNull();
        }

        @Test
        @DisplayName("Não deve chamar setter quando valor for vazio")
        void naoDeveAplicarQuandoVazio() {
            Properties properties = new Properties();
            AtomicReference<String> recebido = new AtomicReference<>();

            ConfigPropertyUtils.aplicarPropriedade(properties, "chave", "", recebido::set);

            assertThat(recebido.get()).isNull();
        }
    }

    @Nested
    @DisplayName("getValue")
    class TestesGetValue {

        @Test
        @DisplayName("Deve retornar valor do supplier quando não for null")
        void deveRetornarValorDoSupplier() {
            assertThat(ConfigPropertyUtils.getValue(() -> "valor", "fallback"))
                .isEqualTo("valor");
        }

        @Test
        @DisplayName("Deve retornar fallback quando supplier retornar null")
        void deveRetornarFallbackQuandoNull() {
            assertThat(ConfigPropertyUtils.getValue(() -> null, "fallback"))
                .isEqualTo("fallback");
        }
    }

    @Nested
    @DisplayName("requireBoolean")
    class TestesRequireBoolean {

        @Test
        @DisplayName("Deve aceitar boolean válido")
        void deveAceitarBooleanValido() {
            assertThatCode(() -> ConfigPropertyUtils.requireBoolean("true"))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve aceitar valor null ou vazio")
        void deveAceitarNullOuVazio() {
            assertThatCode(() -> ConfigPropertyUtils.requireBoolean(null))
                .doesNotThrowAnyException();
            assertThatCode(() -> ConfigPropertyUtils.requireBoolean(""))
                .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("requireIntInRange")
    class TestesRequireIntInRange {

        @Test
        @DisplayName("Deve aceitar inteiro dentro do intervalo")
        void deveAceitarInteiroNoIntervalo() {
            assertThatCode(() -> ConfigPropertyUtils.requireIntInRange("5", 1, 10, "campo"))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve aceitar valor null ou vazio")
        void deveAceitarNullOuVazio() {
            assertThatCode(() -> ConfigPropertyUtils.requireIntInRange(null, 1, 10, "campo"))
                .doesNotThrowAnyException();
            assertThatCode(() -> ConfigPropertyUtils.requireIntInRange("", 1, 10, "campo"))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve lançar exceção quando valor abaixo do mínimo")
        void deveLancarQuandoAbaixoDoMinimo() {
            assertThatThrownBy(() -> ConfigPropertyUtils.requireIntInRange("0", 1, 10, "campo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("entre");
        }

        @Test
        @DisplayName("Deve lançar exceção quando valor acima do máximo")
        void deveLancarQuandoAcimaDoMaximo() {
            assertThatThrownBy(() -> ConfigPropertyUtils.requireIntInRange("11", 1, 10, "campo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("entre");
        }

        @Test
        @DisplayName("Deve lançar exceção quando valor não for numérico")
        void deveLancarQuandoNaoNumerico() {
            assertThatThrownBy(() -> ConfigPropertyUtils.requireIntInRange("abc", 1, 10, "campo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("campo");
        }
    }
}
