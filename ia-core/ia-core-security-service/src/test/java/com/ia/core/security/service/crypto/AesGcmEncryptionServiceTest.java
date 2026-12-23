package com.ia.core.security.service.crypto;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitários de {@link AesGcmEncryptionService}: ciclo
 * criptografar/descriptografar AES-GCM, rotação de chave, detecção e leitura
 * do formato legado AES-CBC, e tratamento de falhas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("AesGcmEncryptionService")
class AesGcmEncryptionServiceTest {

    private static final byte[] KEY_BYTES = new byte[32];
    private static final byte[] LEGACY_IV = {0, 1, 1, 1, 0, 0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 0};

    static {
        for (int i = 0; i < KEY_BYTES.length; i++) {
            KEY_BYTES[i] = (byte) (i + 1);
        }
    }

    private static final String KEY_BASE64 = Base64.getEncoder().encodeToString(KEY_BYTES);

    private AesGcmEncryptionService service;

    @BeforeEach
    void setUp() throws EncryptionException {
        service = new AesGcmEncryptionService();
        service.rotateKey(KEY_BASE64);
    }

    private static String legacyCiphertext(String plaintext) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY_BYTES, "AES"), new IvParameterSpec(LEGACY_IV));
        return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
    }

    @Nested
    @DisplayName("init")
    class InitTests {

        @Test
        @DisplayName("Sem USER_ENCRYPTION_KEY configurada lança IllegalStateException")
        void semVariavelDeAmbiente_deveLancarIllegalStateException() {
            Assumptions.assumeTrue(System.getenv("USER_ENCRYPTION_KEY") == null);

            AesGcmEncryptionService semChave = new AesGcmEncryptionService();

            assertThatThrownBy(semChave::init)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("USER_ENCRYPTION_KEY");
        }
    }

    @Nested
    @DisplayName("encrypt/decrypt")
    class RoundTripTests {

        @Test
        @DisplayName("Texto simples volta idêntico após criptografar e descriptografar")
        void roundTrip() throws EncryptionException {
            String plaintext = "dados pessoais sensíveis — ação, açúcar e 漢字";

            String ciphertext = service.encrypt(plaintext);

            assertThat(ciphertext).isNotEqualTo(plaintext);
            assertThat(service.decrypt(ciphertext)).isEqualTo(plaintext);
        }

        @Test
        @DisplayName("Duas cifragens do mesmo texto geram resultados diferentes (IV aleatório)")
        void ivAleatorio() throws EncryptionException {
            assertThat(service.encrypt("mesmo texto")).isNotEqualTo(service.encrypt("mesmo texto"));
        }

        @Test
        @DisplayName("Texto vazio é suportado")
        void textoVazio() throws EncryptionException {
            assertThat(service.decrypt(service.encrypt(""))).isEmpty();
        }

        @Test
        @DisplayName("Cifra adulterada falha com EncryptionException")
        void cifraAdulterada_deveFalhar() throws EncryptionException {
            byte[] data = Base64.getDecoder().decode(service.encrypt("conteúdo protegido"));
            data[data.length - 1] ^= 0x01;
            String adulterado = Base64.getEncoder().encodeToString(data);

            assertThatThrownBy(() -> service.decrypt(adulterado))
                .isInstanceOf(EncryptionException.class);
        }

        @Test
        @DisplayName("Cifra com outra chave falha com EncryptionException")
        void outraChave_deveFalhar() throws EncryptionException {
            String ciphertext = service.encrypt("conteúdo protegido");
            byte[] outraChave = new byte[32];
            for (int i = 0; i < outraChave.length; i++) {
                outraChave[i] = (byte) (100 + i);
            }
            service.rotateKey(Base64.getEncoder().encodeToString(outraChave));

            assertThatThrownBy(() -> service.decrypt(ciphertext))
                .isInstanceOf(EncryptionException.class);
        }

        @Test
        @DisplayName("Entrada que não é Base64 falha com EncryptionException")
        void base64Invalido_deveFalhar() {
            assertThatThrownBy(() -> service.decrypt("não-é-base64!!"))
                .isInstanceOf(EncryptionException.class);
        }

        @Test
        @DisplayName("Entrada curta demais para GCM e para o legado falha com EncryptionException")
        void entradaCurtaDemais_deveFalhar() {
            String curta = Base64.getEncoder().encodeToString(new byte[]{1, 2, 3, 4, 5});

            assertThatThrownBy(() -> service.decrypt(curta))
                .isInstanceOf(EncryptionException.class);
        }

        @Test
        @DisplayName("Serviço não inicializado não criptografa nem descriptografa")
        void naoInicializado_deveFalhar() {
            AesGcmEncryptionService semChave = new AesGcmEncryptionService();

            assertThatThrownBy(() -> semChave.encrypt("x"))
                .isInstanceOf(EncryptionException.class)
                .hasMessageContaining("não inicializado");
            assertThatThrownBy(() -> semChave.decrypt("x"))
                .isInstanceOf(EncryptionException.class)
                .hasMessageContaining("não inicializado");
        }
    }

    @Nested
    @DisplayName("formato legado")
    class LegadoTests {

        @Test
        @DisplayName("Descriptografa texto no formato legado AES-CBC")
        void decryptLegado() throws Exception {
            String legado = legacyCiphertext("texto legado");

            assertThat(service.isLegacyFormat(legado)).isTrue();
            assertThat(service.decrypt(legado)).isEqualTo("texto legado");
        }

        @Test
        @DisplayName("Formato legado inválido falha com EncryptionException")
        void decryptLegadoInvalido_deveFalhar() {
            String invalido = Base64.getEncoder().encodeToString(new byte[10]);

            assertThatThrownBy(() -> service.decrypt(invalido))
                .isInstanceOf(EncryptionException.class);
        }

        @Test
        @DisplayName("isLegacyFormat: nulo e vazio retornam false")
        void isLegacyFormat_nuloEVazio() {
            assertThat(service.isLegacyFormat(null)).isFalse();
            assertThat(service.isLegacyFormat("  ")).isFalse();
        }

        @Test
        @DisplayName("isLegacyFormat: Base64 inválido é considerado legado")
        void isLegacyFormat_base64Invalido() {
            assertThat(service.isLegacyFormat("não-é-base64!!")).isTrue();
        }

        @Test
        @DisplayName("isLegacyFormat: cifra GCM atual não é legado")
        void isLegacyFormat_gcmAtual() throws EncryptionException {
            assertThat(service.isLegacyFormat(service.encrypt("texto"))).isFalse();
        }
    }

    @Nested
    @DisplayName("rotateKey")
    class RotateKeyTests {

        @Test
        @DisplayName("Chave nula, vazia ou em branco é rejeitada")
        void chaveNulaOuVazia_deveFalhar() {
            assertThatThrownBy(() -> service.rotateKey(null)).isInstanceOf(EncryptionException.class);
            assertThatThrownBy(() -> service.rotateKey("")).isInstanceOf(EncryptionException.class);
            assertThatThrownBy(() -> service.rotateKey("   ")).isInstanceOf(EncryptionException.class);
        }

        @Test
        @DisplayName("Chave que não é Base64 é rejeitada")
        void chaveNaoBase64_deveFalhar() {
            assertThatThrownBy(() -> service.rotateKey("não-é-base64!!")).isInstanceOf(EncryptionException.class);
        }

        @Test
        @DisplayName("Chave com tamanho diferente de 32 bytes é rejeitada")
        void chaveTamanhoInvalido_deveFalhar() {
            String curta = Base64.getEncoder().encodeToString(new byte[16]);

            assertThatThrownBy(() -> service.rotateKey(curta))
                .isInstanceOf(EncryptionException.class)
                .hasMessageContaining("256");
        }
    }
}
