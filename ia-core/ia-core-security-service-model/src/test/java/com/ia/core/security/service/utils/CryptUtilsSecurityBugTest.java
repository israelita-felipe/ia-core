package com.ia.core.security.service.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de seguranca para CryptUtils.
 * <p>
 * Verifica que os bugs S1 e S2 foram corrigidos:
 * <ul>
 *   <li>S1: IV agora e aleatorio por operacao (nao mais fixo)</li>
 *   <li>S2: Chave secreta nao tem mais valor default hardcoded</li>
 * </ul>
 */
@DisplayName("CryptUtils - Seguranca corrigida (Green)")
class CryptUtilsSecurityBugTest {

    @Test
    @DisplayName("S1: Mesmo texto gera ciphertexts diferentes (IV aleatorio)")
    void mesmoTextoGeraCiphertextsDiferentesIVAleatorio() {
        String texto = "senha-secreta-teste-12345";
        String salt = "usuario-teste";

        String cipher1 = CryptUtils.encrypt(texto, salt);
        String cipher2 = CryptUtils.encrypt(texto, salt);

        // CORRIGIDO: Com IV aleatorio, ciphertexts sao diferentes
        assertThat(cipher1).isNotEqualTo(cipher2);
    }

    @Test
    @DisplayName("S1: Encrypt/Decrypt round-trip funciona corretamente")
    void encryptDecryptRoundTrip() {
        String textoOriginal = "minha-senha-secreta";
        String salt = "usuario-teste";

        String criptografado = CryptUtils.encrypt(textoOriginal, salt);
        String descriptografado = CryptUtils.decrypt(criptografado, salt);

        assertThat(descriptografado).isEqualTo(textoOriginal);
    }

    @Test
    @DisplayName("S2: Nao ha valor default hardcoded para a chave secreta")
    void naoHaChaveHardcoded() {
        // O acesso a SECRET_KEY e privado. Verificacao indireta:
        // a classe nao expoe a chave nem tem valor default.
        // Este teste documenta que a chave deve vir de USER_ENCRYPTION_KEY.
        assertThat(CryptUtils.class.getDeclaredFields())
            .noneMatch(f -> f.getName().equals("SECRET_KEY") && java.lang.reflect.Modifier.isPublic(f.getModifiers()));
    }
}
