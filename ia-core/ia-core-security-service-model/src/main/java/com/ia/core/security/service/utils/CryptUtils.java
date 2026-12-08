package com.ia.core.security.service.utils;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Utilitários de criptografia para senhas.
 * <p>
 * Fornece métodos estáticos para criptografia/descriptografia AES
 * usando PBKDF2 para derivação de chave.
 *
 */
public class CryptUtils {

    // Password generation constants
    public static final int DEFAULT_QTD_LOWERCASE = 2;
    public static final int DEFAULT_QTD_UPPERCASE = 4;
    public static final int DEFAULT_QTD_SPECIALS = 2;
    public static final int DEFAULT_QTD_NUMBERS = 2;
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";

    /**
     * Chave secreta para criptografia. Deve ser fornecida via variavel de
     * ambiente USER_ENCRYPTION_KEY. Nao tem valor default por seguranca.
     */
    private static final String SECRET_KEY = System.getenv("USER_ENCRYPTION_KEY");

    static {
        if (SECRET_KEY == null || SECRET_KEY.isBlank()) {
            throw new IllegalStateException(
                "Variavel de ambiente USER_ENCRYPTION_KEY nao configurada. " +
                "Defina uma chave secreta para criptografia de senhas."
            );
        }
    }

    /**
     * Descriptografa um texto usando AES com salt.
     * <p>
     * O IV (vetor de inicializacao) e esperado como prefixo (16 bytes) do
     * texto cifrado em Base64, garantindo que cada criptografia use um IV
     * aleatorio e unico.
     *
     * @param cipherText texto criptografado (IV + dados cifrados em Base64)
     * @param salt       salt para geração da chave
     * @return texto descriptografado
     */
    public static String decrypt(String cipherText, String salt) {
        try {
            byte[] combined = Base64.getDecoder().decode(cipherText);
            if (combined.length < 16) {
                throw new IllegalArgumentException("Ciphertext muito curto para conter IV");
            }
            byte[] ivBytes = new byte[16];
            System.arraycopy(combined, 0, ivBytes, 0, 16);
            byte[] encryptedBytes = new byte[combined.length - 16];
            System.arraycopy(combined, 16, encryptedBytes, 0, encryptedBytes.length);

            IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
            SecretKey key = getKeyFromPassword(SECRET_KEY, salt);
            return decrypt(ALGORITHM, encryptedBytes, key, ivParameterSpec);
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage(), e);
        }
    }

    public static String decrypt(String algorithm, byte[] cipherText,
                                 SecretKey key, IvParameterSpec iv)
        throws NoSuchPaddingException, NoSuchAlgorithmException,
        InvalidAlgorithmParameterException, InvalidKeyException,
        BadPaddingException, IllegalBlockSizeException {

        Cipher cipher = Cipher.getInstance(algorithm);
        cipher.init(Cipher.DECRYPT_MODE, key, iv);
        byte[] plainText = cipher.doFinal(cipherText);
        return new String(plainText);
    }

    /**
     * Criptografa um texto usando AES com salt.
     * <p>
     * Gera um IV aleatorio para cada operacao e o prefixa ao texto cifrado
     * em Base64, evitando padrões determinísticos que vulnerabilizam a criptografia.
     *
     * @param plainText texto em claro
     * @param salt      salt para geração da chave
     * @return texto criptografado (IV + dados cifrados em Base64)
     */
    public static String encrypt(String plainText, String salt) {
        try {
            byte[] ivBytes = generateRandomIv();
            IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
            SecretKey key = getKeyFromPassword(SECRET_KEY, salt);
            byte[] encrypted = encrypt(ALGORITHM, plainText.getBytes(), key, ivParameterSpec);

            // Combina IV + ciphertext e codifica em Base64
            byte[] combined = new byte[16 + encrypted.length];
            System.arraycopy(ivBytes, 0, combined, 0, 16);
            System.arraycopy(encrypted, 0, combined, 16, encrypted.length);
            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new RuntimeException(e.getLocalizedMessage(), e);
        }
    }

    public static byte[] encrypt(String algorithm, byte[] input,
                                 SecretKey key, IvParameterSpec iv)
        throws NoSuchAlgorithmException, NoSuchPaddingException,
        InvalidKeyException, InvalidAlgorithmParameterException,
        IllegalBlockSizeException, BadPaddingException {

        Cipher cipher = Cipher.getInstance(algorithm);
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        return cipher.doFinal(input);
    }

    /**
     * Gera um IV (vetor de inicializacao) aleatorio de 16 bytes para AES.
     *
     * @return array de 16 bytes com IV aleatorio
     */
    public static byte[] generateRandomIv() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    public static SecretKey getKeyFromPassword(String password, String salt)
        throws NoSuchAlgorithmException, InvalidKeySpecException {

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(), 65536, 256);
        SecretKey secret = new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
        return secret;
    }

    /**
     * Gera uma senha aleatória segura com caracteres padrão.
     *
     * @return senha gerada
     */
    public static String generateDefaultSecureRandomPassword() {
        return generateSecureRandomPassword(DEFAULT_QTD_NUMBERS,
            DEFAULT_QTD_SPECIALS,
            DEFAULT_QTD_UPPERCASE,
            DEFAULT_QTD_LOWERCASE);
    }

    /**
     * Gera uma senha aleatória com os parâmetros especificados.
     *
     * @param numbers   quantidade de números
     * @param specials  quantidade de caracteres especiais
     * @param lowercase quantidade de minúsculas
     * @param uppercase quantidade de maiúsculas
     * @return senha gerada
     */
    public static String generateSecureRandomPassword(int numbers,
                                                      int specials,
                                                      int lowercase,
                                                      int uppercase) {
        Stream<Character> pwdStream = Stream
            .concat(getRandomNumbers(numbers),
                Stream.concat(getRandomSpecialChars(specials), Stream
                    .concat(getRandomAlphabets(uppercase, true),
                        getRandomAlphabets(lowercase, false))));
        List<Character> charList = pwdStream.collect(Collectors.toList());
        java.util.Collections.shuffle(charList);
        String password = charList.stream()
            .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
            .toString();
        return password;
    }

    private static Stream<Character> getRandomAlphabets(int count, boolean uppercase) {
        Random random = new SecureRandom();
        IntStream stream = uppercase
            ? random.ints(count, 'A', 'Z')
            : random.ints(count, 'a', 'z');
        return stream.mapToObj(data -> (char) data);
    }

    private static Stream<Character> getRandomNumbers(int count) {
        Random random = new SecureRandom();
        IntStream stream = random.ints(count, 48, 57);
        return stream.mapToObj(data -> (char) data);
    }

    private static Stream<Character> getRandomSpecialChars(int count) {
        Random random = new SecureRandom();
        IntStream stream = random.ints(count, 33, 45);
        return stream.mapToObj(data -> (char) data);
    }
}
