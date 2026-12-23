package com.ia.core.security.service.model.lgpd.masking;

import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link LgpdMaskingIntrospector}: herança, caminho aninhado, cache e
 * leitura/escrita de valores.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("LgpdMaskingIntrospector")
class LgpdMaskingIntrospectorTest {

    static class ContatoDTO {
        @LgpdPersonalData(description = "E-mail", category = LgpdPersonalData.Category.CONTACT, mask = MaskType.EMAIL)
        private String email;
        private String telefone;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTelefone() {
            return telefone;
        }

        public void setTelefone(String telefone) {
            this.telefone = telefone;
        }
    }

    static class BaseDTO {
        @LgpdPersonalData(description = "Documento", mask = MaskType.DOCUMENT)
        private String documento;

        public String getDocumento() {
            return documento;
        }

        public void setDocumento(String documento) {
            this.documento = documento;
        }
    }

    static class ClienteDTO extends BaseDTO {
        @LgpdPersonalData(description = "Nome", mask = MaskType.PARTIAL)
        private String nome;
        private ContatoDTO contato;
        @LgpdPersonalData(description = "Nascimento", mask = MaskType.FULL)
        private LocalDate nascimento;
        private String codigo;

        public String getNome() {
            return nome;
        }

        public ContatoDTO getContato() {
            return contato;
        }

        public void setContato(ContatoDTO contato) {
            this.contato = contato;
        }

        public LocalDate getNascimento() {
            return nascimento;
        }

        public void setNascimento(LocalDate nascimento) {
            this.nascimento = nascimento;
        }

        public String getCodigo() {
            return codigo;
        }
    }

    @BeforeEach
    void setUp() {
        LgpdMaskingIntrospector.clearCache();
    }

    @Nested
    @DisplayName("metadados")
    class Metadados {

        @Test
        @DisplayName("resolve campos da classe e de superclasse")
        void resolveHeranca() {
            var fields = LgpdMaskingIntrospector.maskingFields(ClienteDTO.class);

            assertThat(fields).containsEntry("nome", MaskType.PARTIAL)
                .containsEntry("documento", MaskType.DOCUMENT)
                .containsEntry("nascimento", MaskType.FULL)
                .doesNotContainKey("codigo");
        }

        @Test
        @DisplayName("resolver caminho aninhado de bean")
        void resolveCaminhoAninhado() {
            assertThat(LgpdMaskingIntrospector.maskTypeFor(ClienteDTO.class, "contato.email"))
                .contains(MaskType.EMAIL);
            assertThat(LgpdMaskingIntrospector.maskTypeFor(ClienteDTO.class, "contato.telefone"))
                .isEmpty();
            assertThat(LgpdMaskingIntrospector.maskTypeFor(ClienteDTO.class, "inexistente.email"))
                .isEmpty();
            assertThat(LgpdMaskingIntrospector.maskTypeFor(ClienteDTO.class, " ")).isEmpty();
        }

        @Test
        @DisplayName("cacheia os metadados por classe")
        void cacheia() {
            assertThat(LgpdMaskingIntrospector.maskingFields(ClienteDTO.class))
                .isSameAs(LgpdMaskingIntrospector.maskingFields(ClienteDTO.class));
            assertThat(LgpdMaskingIntrospector.maskedFields(ClienteDTO.class))
                .isSameAs(LgpdMaskingIntrospector.maskedFields(ClienteDTO.class));
        }

        @Test
        @DisplayName("expõe os campos anotados para a serialização")
        void expoeCamposAnotados() {
            var fields = LgpdMaskingIntrospector.maskedFields(ContatoDTO.class);

            assertThat(fields).hasSize(1);
            assertThat(fields.getFirst().field().getName()).isEqualTo("email");
            assertThat(fields.getFirst().maskType()).isEqualTo(MaskType.EMAIL);
        }

        @Test
        @DisplayName("classe nula ou sem anotação retorna vazio")
        void semMetadados() {
            assertThat(LgpdMaskingIntrospector.maskingFields(null)).isEmpty();
            assertThat(LgpdMaskingIntrospector.maskingFields(String.class)).isEmpty();
            assertThat(LgpdMaskingIntrospector.maskedFields(null)).isEmpty();
            assertThat(LgpdMaskingIntrospector.hasMaskedFields(String.class)).isFalse();
        }
    }

    @Nested
    @DisplayName("valores")
    class Valores {

        @Test
        @DisplayName("lê valor aninhado via getters")
        void leAninhado() {
            ClienteDTO cliente = new ClienteDTO();
            ContatoDTO contato = new ContatoDTO();
            contato.setEmail("joao@exemplo.com");
            cliente.setContato(contato);

            assertThat(LgpdMaskingIntrospector.readStringValue(cliente, "contato.email"))
                .isEqualTo("joao@exemplo.com");
            assertThat(LgpdMaskingIntrospector.readStringValue(cliente, "contato.inexistente")).isNull();
            assertThat(LgpdMaskingIntrospector.readStringValue(null, "contato.email")).isNull();
        }

        @Test
        @DisplayName("campo de tipo não textual é convertido com advertência única")
        void tipoNaoTextual() {
            ClienteDTO cliente = new ClienteDTO();
            var data = LocalDate.of(2026, 1, 2);
            cliente.setNascimento(data);

            assertThat(LgpdMaskingIntrospector.readStringValue(cliente, "nascimento"))
                .isEqualTo(String.valueOf(data));
        }

        @Test
        @DisplayName("escreve valor aninhado via setter")
        void escreveAninhado() {
            ClienteDTO cliente = new ClienteDTO();
            cliente.setContato(new ContatoDTO());

            assertThat(LgpdMaskingIntrospector.writeValue(cliente, "contato.email", "real@exemplo.com"))
                .isTrue();
            assertThat(cliente.getContato().getEmail()).isEqualTo("real@exemplo.com");
            assertThat(LgpdMaskingIntrospector.writeValue(cliente, "inexistente.valor", "x"))
                .isFalse();
        }
    }
}
