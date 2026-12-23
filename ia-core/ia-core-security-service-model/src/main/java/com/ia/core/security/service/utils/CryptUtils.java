package com.ia.core.security.service.utils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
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

    // LGPD encryption constants (AES-256-GCM)
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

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
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new RuntimeException(e.getLocalizedMessage(), e);
        }
    }

    /**
     * Descriptografa bytes com o algoritmo, a chave e o IV informados.
     *
     * @param algorithm  algoritmo de cifra
     * @param cipherText texto cifrado
     * @param key        chave secreta
     * @param iv         vetor de inicialização
     * @return texto em claro
     * @throws NoSuchPaddingException             se o padding não existir
     * @throws NoSuchAlgorithmException           se o algoritmo não existir
     * @throws InvalidAlgorithmParameterException se o IV for inválido
     * @throws InvalidKeyException                se a chave for inválida
     * @throws BadPaddingException                se o padding for inválido
     * @throws IllegalBlockSizeException          se o tamanho do bloco for inválido
     */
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
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new RuntimeException(e.getLocalizedMessage(), e);
        }
    }

    /**
     * Criptografa bytes com o algoritmo, a chave e o IV informados.
     *
     * @param algorithm algoritmo de cifra
     * @param input     bytes em claro
     * @param key       chave secreta
     * @param iv        vetor de inicialização
     * @return bytes cifrados
     * @throws NoSuchAlgorithmException           se o algoritmo não existir
     * @throws NoSuchPaddingException             se o padding não existir
     * @throws InvalidKeyException                se a chave for inválida
     * @throws InvalidAlgorithmParameterException se o IV for inválido
     * @throws IllegalBlockSizeException          se o tamanho do bloco for inválido
     * @throws BadPaddingException                se o padding for inválido
     */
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

    /**
     * Deriva uma chave AES a partir de senha e salt (PBKDF2WithHmacSHA256).
     *
     * @param password senha
     * @param salt     salt
     * @return chave secreta derivada
     * @throws NoSuchAlgorithmException se o algoritmo não existir
     * @throws InvalidKeySpecException  se a especificação da chave for inválida
     */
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

    /**
     * Criptografa um texto usando AES-256-GCM com chave fornecida em Base64.
     * <p>
     * Cada operação gera um IV aleatório de 12 bytes. O formato de saída é
     * {@code Base64(IV + ciphertext + authTag)}, compatível com
     * {@code AesGcmEncryptionService}.
     *
     * @param plaintext texto em claro a ser criptografado
     * @param keyBase64 chave de 256 bits em Base64
     * @return texto criptografado no formato Base64(IV + ciphertext + authTag)
     * @throws IllegalArgumentException se a chave for inválida
     */
    public static String encryptLgpd(String plaintext, String keyBase64) {
        if (plaintext == null) {
            return null;
        }
        if (keyBase64 == null || keyBase64.isBlank()) {
            throw new IllegalArgumentException("USER_ENCRYPTION_KEY não configurado");
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(keyBase64);
            if (decoded.length != 32) {
                throw new IllegalArgumentException(
                    "Chave deve ser 256 bits (32 bytes). Tamanho atual: " + decoded.length + " bytes"
                );
            }
            SecretKeySpec key = new SecretKeySpec(decoded, "AES");
            byte[] encrypted = encryptGcm(plaintext.getBytes(StandardCharsets.UTF_8), key);
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new RuntimeException("Falha ao criptografar dados LGPD", e);
        }
    }

    /**
     * Descriptografa um texto criptografado com AES-256-GCM usando chave em Base64.
     * <p>
     * Espera formato Base64(IV + ciphertext + authTag), compatível com
     * {@code AesGcmEncryptionService}.
     *
     * @param ciphertext texto criptografado em Base64
     * @param keyBase64  chave de 256 bits em Base64
     * @return texto em claro descriptografado
     * @throws IllegalArgumentException se a chave for inválida ou o texto estiver corrompido
     */
    public static String decryptLgpd(String ciphertext, String keyBase64) {
        if (ciphertext == null) {
            return null;
        }
        if (keyBase64 == null || keyBase64.isBlank()) {
            throw new IllegalArgumentException("USER_ENCRYPTION_KEY não configurado");
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(keyBase64);
            if (decoded.length != 32) {
                throw new IllegalArgumentException(
                    "Chave deve ser 256 bits (32 bytes). Tamanho atual: " + decoded.length + " bytes"
                );
            }
            SecretKeySpec key = new SecretKeySpec(decoded, "AES");
            byte[] data = Base64.getDecoder().decode(ciphertext);
            if (data.length < IV_LENGTH + 1) {
                throw new IllegalArgumentException("Ciphertext muito curto");
            }
            byte[] iv = new byte[IV_LENGTH];
            System.arraycopy(data, 0, iv, 0, IV_LENGTH);
            byte[] ciphertextAndTag = new byte[data.length - IV_LENGTH];
            System.arraycopy(data, IV_LENGTH, ciphertextAndTag, 0, ciphertextAndTag.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            byte[] plaintext = cipher.doFinal(ciphertextAndTag);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Falha ao descriptografar dados LGPD", e);
        }
    }

    /**
     * Rotaciona a chave de criptografia LGPD.
     * <p>
     * Valida se a nova chave tem o tamanho correto (256 bits).
     *
     * @param newKeyBase64 nova chave em Base64
     * @return a nova chave validada
     * @throws IllegalArgumentException se a chave for inválida
     */
    public static String rotateLgpdKey(String newKeyBase64) {
        if (newKeyBase64 == null || newKeyBase64.isBlank()) {
            throw new IllegalArgumentException("Nova chave não pode ser nula ou vazia");
        }
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(newKeyBase64);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Nova chave não é Base64 válido", e);
        }
        if (decoded.length != 32) {
            throw new IllegalArgumentException(
                "Nova chave deve ser 256 bits (32 bytes). Tamanho atual: " + decoded.length + " bytes"
            );
        }
        return newKeyBase64;
    }

    /**
     * Criptografa dados usando AES-256-GCM.
     *
     * @param plaintext dados em claro
     * @param key       chave secreta
     * @return dados criptografados (IV + ciphertext + authTag)
     * @throws GeneralSecurityException se ocorrer falha na criptografia
     */
    private static byte[] encryptGcm(byte[] plaintext, SecretKeySpec key) throws GeneralSecurityException {
        byte[] iv = new byte[IV_LENGTH];
        SECURE_RANDOM.nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] ciphertext = cipher.doFinal(plaintext);
        ByteBuffer buffer = ByteBuffer.allocate(IV_LENGTH + ciphertext.length);
        buffer.put(iv);
        buffer.put(ciphertext);
        return buffer.array();
    }
}
