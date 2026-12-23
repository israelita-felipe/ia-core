package com.ia.core.service.configuracao;

import com.ia.core.model.CoreModel;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes para {@link CoreConfigurationProvider}.
 *
 * @author Israel Araújo
 */
@DisplayName("CoreConfigurationProvider")
class CoreConfigurationProviderTest {

    private CoreConfigurationProvider provider;

    @BeforeEach
    void setUp() {
        provider = new CoreConfigurationProvider();
    }

    private ConfiguracaoSistemaDTO<?> config(String chave, String valor) {
        return ConfigPropertyUtils.criarConfiguracao(
            CoreModel.NAME, chave, valor, TipoConfiguracao.STRING, "Armazenamento", "descrição", true);
    }

    @Nested
    @DisplayName("getModulo e getConfigurations")
    class TestesModuloEConfiguracoes {

        @Test
        @DisplayName("Deve retornar o nome do módulo core")
        void deveRetornarModuloCore() {
            assertThat(provider.getModulo()).isEqualTo(CoreModel.NAME);
        }

        @Test
        @DisplayName("Deve expor as configurações de armazenamento de anexos")
        void deveExporConfiguracoesDeArmazenamento() {
            Set<String> chaves = provider.getConfigurations().stream()
                .map(ConfiguracaoSistemaDTO::getChave)
                .collect(Collectors.toSet());

            assertThat(chaves).containsExactlyInAnyOrder(
                "attachment.storage.type",
                "attachment.storage.path",
                "attachment.storage.url",
                "attachment.storage.bucket",
                "attachment.storage.file-pattern");
        }

        @Test
        @DisplayName("Deve marcar todas as configurações como somente leitura e do tipo STRING")
        void deveMarcarTodasComoSomenteLeitura() {
            assertThat(provider.getConfigurations())
                .allSatisfy(c -> {
                    assertThat(c.isSomenteLeitura()).isTrue();
                    assertThat(c.getTipo()).isEqualTo(TipoConfiguracao.STRING);
                    assertThat(c.getModulo()).isEqualTo(CoreModel.NAME);
                });
        }
    }

    @Nested
    @DisplayName("validar")
    class TestesValidar {

        @Test
        @DisplayName("Não deve validar quando valor for null")
        void naoDeveValidarQuandoValorNull() {
            ConfiguracaoSistemaDTO<?> config = config("attachment.storage.path", "/tmp");
            config.setValor(null);

            assertThatCode(() -> provider.validar(config)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve aceitar chave desconhecida")
        void deveAceitarChaveDesconhecida() {
            assertThatCode(() -> provider.validar(config("outra.chave", "x")))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve aceitar tipos de storage válidos")
        void deveAceitarTiposDeStorageValidos() {
            for (String tipo : List.of("filesystem", "http", "s3")) {
                assertThatCode(() -> provider.validar(config("attachment.storage.type", tipo)))
                    .doesNotThrowAnyException();
            }
        }

        @Test
        @DisplayName("Deve rejeitar tipo de storage inválido")
        void deveRejeitarTipoDeStorageInvalido() {
            assertThatThrownBy(() -> provider.validar(config("attachment.storage.type", "ftp")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ftp");
        }

        @Test
        @DisplayName("Deve aceitar path absoluto")
        void deveAceitarPathAbsoluto() {
            assertThatCode(() -> provider.validar(config("attachment.storage.path", "/tmp/anexos")))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve rejeitar path em branco")
        void deveRejeitarPathEmBranco() {
            assertThatThrownBy(() -> provider.validar(config("attachment.storage.path", "  ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("vazio");
        }

        @Test
        @DisplayName("Deve rejeitar path com '..'")
        void deveRejeitarPathComParent() {
            assertThatThrownBy(() -> provider.validar(config("attachment.storage.path", "/tmp/../etc")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("..");
        }

        @Test
        @DisplayName("Deve rejeitar path relativo")
        void deveRejeitarPathRelativo() {
            assertThatThrownBy(() -> provider.validar(config("attachment.storage.path", "anexos")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("absoluto");
        }

        @Test
        @DisplayName("Deve aceitar url vazia quando storage é filesystem")
        void deveAceitarUrlVaziaQuandoFilesystem() {
            assertThatCode(() -> provider.validar(config("attachment.storage.url", "")))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve rejeitar url vazia quando storage é s3")
        void deveRejeitarUrlVaziaQuandoS3() {
            provider.getConfigurations().get(0).setValor("s3");

            assertThatThrownBy(() -> provider.validar(config("attachment.storage.url", " ")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("url");
        }

        @Test
        @DisplayName("Deve aceitar url preenchida quando storage é s3")
        void deveAceitarUrlPreenchidaQuandoS3() {
            provider.getConfigurations().get(0).setValor("s3");

            assertThatCode(() -> provider.validar(config("attachment.storage.url", "http://minio:9000")))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve rejeitar bucket vazio quando storage é s3")
        void deveRejeitarBucketVazioQuandoS3() {
            provider.getConfigurations().get(0).setValor("s3");

            assertThatThrownBy(() -> provider.validar(config("attachment.storage.bucket", "")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("bucket");
        }

        @Test
        @DisplayName("Deve aceitar bucket preenchido quando storage é s3")
        void deveAceitarBucketPreenchidoQuandoS3() {
            provider.getConfigurations().get(0).setValor("s3");

            assertThatCode(() -> provider.validar(config("attachment.storage.bucket", "anexos")))
                .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("aplicar")
    class TestesAplicar {

        @Test
        @DisplayName("Deve adicionar configuração aplicada à lista")
        void deveAdicionarConfiguracaoAplicada() {
            ConfiguracaoSistemaDTO<?> config = config("attachment.storage.type", "http");
            int tamanhoInicial = provider.getConfigurations().size();

            provider.aplicar(config);

            assertThat(provider.getConfigurations()).hasSize(tamanhoInicial + 1);
            assertThat(provider.getConfigurations()).contains(config);
        }

        @Test
        @DisplayName("Deve substituir configuração já existente na lista")
        void deveSubstituirConfiguracaoExistente() {
            ConfiguracaoSistemaDTO<?> config = config("attachment.storage.type", "http");
            provider.aplicar(config);
            int tamanhoAposAdicionar = provider.getConfigurations().size();

            provider.aplicar(config);

            assertThat(provider.getConfigurations()).hasSize(tamanhoAposAdicionar);
        }

        @Test
        @DisplayName("Não deve aplicar configuração inválida")
        void naoDeveAplicarConfiguracaoInvalida() {
            ConfiguracaoSistemaDTO<?> config = config("attachment.storage.path", "relativo");
            int tamanhoInicial = provider.getConfigurations().size();

            assertThatThrownBy(() -> provider.aplicar(config))
                .isInstanceOf(IllegalArgumentException.class);
            assertThat(provider.getConfigurations()).hasSize(tamanhoInicial);
        }
    }
}
