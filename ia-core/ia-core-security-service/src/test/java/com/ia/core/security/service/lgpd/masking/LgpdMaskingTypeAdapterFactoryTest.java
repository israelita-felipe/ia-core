package com.ia.core.security.service.lgpd.masking;

import com.google.gson.Gson;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link LgpdMaskingTypeAdapterFactory}: mascaramento apenas dos
 * campos anotados, preservação dos demais, herança, aninhamento, coleções e
 * desserialização intacta.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("LgpdMaskingTypeAdapterFactory")
class LgpdMaskingTypeAdapterFactoryTest {

    private final Gson gson = LgpdMaskingTypeAdapterFactory.maskingGson();

    static class ContatoLog {
        @LgpdPersonalData(description = "E-mail", mask = MaskType.EMAIL)
        private String email;
        private String telefone;

        ContatoLog() {
        }

        ContatoLog(String email, String telefone) {
            this.email = email;
            this.telefone = telefone;
        }
    }

    static class UsuarioBaseLog {
        @LgpdPersonalData(description = "Documento", mask = MaskType.DOCUMENT)
        private String documento;

        UsuarioBaseLog() {
        }

        UsuarioBaseLog(String documento) {
            this.documento = documento;
        }

        String documento() {
            return documento;
        }
    }

    static class UsuarioLog extends UsuarioBaseLog {
        @LgpdPersonalData(description = "Nome", mask = MaskType.PARTIAL)
        private String nome;
        @LgpdPersonalData(description = "Nascimento", mask = MaskType.FULL)
        private LocalDate nascimento;
        private ContatoLog contato;
        private String codigo;

        UsuarioLog() {
        }

        UsuarioLog(String nome, String codigo, String documento, ContatoLog contato, LocalDate nascimento) {
            super(documento);
            this.nome = nome;
            this.codigo = codigo;
            this.contato = contato;
            this.nascimento = nascimento;
        }
    }

    static class SemAnotacaoLog {
        private String email = "joao@exemplo.com";
        private String codigo = "COD";
    }

    @Nested
    @DisplayName("serialização")
    class Serializacao {

        @Test
        @DisplayName("mascara apenas os campos anotados e preserva os demais")
        void mascaraApenasAnotados() {
            String json = gson.toJson(new ContatoLog("joao@exemplo.com", "11999998888"));

            assertThat(json)
                .contains("\"email\":\"j***@exemplo.com\"")
                .contains("\"telefone\":\"11999998888\"")
                .doesNotContain("joao@exemplo.com");
        }

        @Test
        @DisplayName("mascara campo herdado de superclasse")
        void mascaraHerdado() {
            String json = gson.toJson(new UsuarioLog("João Silva", "COD",
                "12345678901", new ContatoLog("joao@exemplo.com", null), null));

            assertThat(json).contains("\"documento\":\"***.***.***-01\"");
        }

        @Test
        @DisplayName("mascara DTO aninhado e preserva campos não anotados")
        void mascaraAninhado() {
            String json = gson.toJson(new UsuarioLog("João Silva", "COD",
                "12345678901", new ContatoLog("joao@exemplo.com", "1199"), null));

            assertThat(json)
                .contains("\"nome\":\"Jo******va\"")
                .contains("\"codigo\":\"COD\"")
                .contains("\"email\":\"j***@exemplo.com\"")
                .contains("\"telefone\":\"1199\"")
                .doesNotContain("joao@exemplo.com")
                .doesNotContain("João Silva");
        }

        @Test
        @DisplayName("mascara cada elemento de uma coleção")
        void mascaraColecao() {
            String json = gson.toJson(List.of(
                new ContatoLog("ana@exemplo.com", "1"),
                new ContatoLog("bia@exemplo.com", "2")));

            assertThat(json)
                .contains("\"email\":\"a**@exemplo.com\"")
                .contains("\"email\":\"b**@exemplo.com\"")
                .doesNotContain("ana@exemplo.com")
                .doesNotContain("bia@exemplo.com");
        }

        @Test
        @DisplayName("campo anotado de tipo não textual é preservado com advertência")
        void tipoNaoTextual() {
            String json = gson.toJson(new UsuarioLog(null, null, null, null, LocalDate.of(2026, 1, 2)));

            assertThat(json).contains("\"nascimento\":\"2026-01-02\"");
        }

        @Test
        @DisplayName("DTO sem anotação não é alterado")
        void semAnotacaoNaoAltera() {
            SemAnotacaoLog dto = new SemAnotacaoLog();

            assertThat(gson.toJson(dto)).isEqualTo(new Gson().toJson(dto));
        }
    }

    @Nested
    @DisplayName("desserialização")
    class Desserializacao {

        @Test
        @DisplayName("mantém o valor real recebido, sem mascarar")
        void mantemValorRecebido() {
            ContatoLog contato = gson.fromJson(
                "{\"email\":\"real@exemplo.com\",\"telefone\":\"1199\"}", ContatoLog.class);

            assertThat(contato.email).isEqualTo("real@exemplo.com");
            assertThat(contato.telefone).isEqualTo("1199");
        }

        @Test
        @DisplayName("campo herdado é desserializado normalmente")
        void herdado() {
            UsuarioLog usuario = gson.fromJson("{\"documento\":\"12345678901\"}", UsuarioLog.class);

            assertThat(usuario.documento()).isEqualTo("12345678901");
        }
    }
}
