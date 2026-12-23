package com.ia.core.security.service.crypto;

import jakarta.annotation.PostConstruct;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Implementação de {@link EncryptionService} usando AES-256-GCM.
 * <p>
 * Utiliza chave de 256 bits lida da variável de ambiente {@code USER_ENCRYPTION_KEY}
 * (Base64). Cada operação de criptografia gera um IV de 12 bytes via {@link SecureRandom}.
 * O formato de saída é {@code Base64(IV + ciphertext + authTag)}.
 * <p>
 * Suporta migração de dados legados (AES-CBC com IV fixo) através de fallback no
 * método {@link #decrypt(String)}.
 * </p>
 *
 * @author Israel Araújo
 * @version 1.0.0
 * @since 1.0.0
 */
public class AesGcmEncryptionService implements EncryptionService {

    private static final int KEY_SIZE_BITS = 256;
    private static final int KEY_SIZE_BYTES = KEY_SIZE_BITS / 8;
    private static final int IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final String LEGACY_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String ENV_KEY_NAME = "USER_ENCRYPTION_KEY";
    private static final byte[] LEGACY_IV = {
        0, 1, 1, 1, 0, 0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 0
    };

    private final SecureRandom random = new SecureRandom();
    private SecretKeySpec key;
    private boolean initialized = false;

    /**
     * Inicializa a chave de criptografia a partir da variável de ambiente.
     * <p>
     * Lança {@code IllegalStateException} se a chave estiver ausente ou com tamanho incorreto.
     * </p>
     *
     * @throws IllegalStateException se chave ausente ou tamanho inválido
     */
    @PostConstruct
    public void init() {
        String keyBase64 = System.getenv(ENV_KEY_NAME);
        if (keyBase64 == null || keyBase64.isBlank()) {
            throw new IllegalStateException(ENV_KEY_NAME + " não configurado");
        }
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(keyBase64);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(ENV_KEY_NAME + " não é Base64 válido", e);
        }
        if (decoded.length != KEY_SIZE_BYTES) {
            throw new IllegalStateException(
                "Chave deve ser " + KEY_SIZE_BITS + " bits (" + KEY_SIZE_BYTES + " bytes). Tamanho atual: "
                + decoded.length + " bytes"
            );
        }
        this.key = new SecretKeySpec(decoded, "AES");
        this.initialized = true;
    }

    @Override
    public String encrypt(String plaintext) throws EncryptionException {
        ensureInitialized();
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);

            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            // Formato: IV (12 bytes) + ciphertext (inclui authTag anexada pelo doFinal)
            ByteBuffer buffer = ByteBuffer.allocate(IV_LENGTH + ciphertext.length);
            buffer.put(iv);
            buffer.put(ciphertext);

            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new EncryptionException("Falha ao criptografar dados", e);
        }
    }

    @Override
    public String decrypt(String ciphertext) throws EncryptionException {
        ensureInitialized();
        try {
            byte[] data = Base64.getDecoder().decode(ciphertext);

            // Tenta formato AES-GCM primeiro (IV de 12 bytes no início)
            if (data.length > IV_LENGTH) {
                try {
                    ByteBuffer buffer = ByteBuffer.wrap(data);
                    byte[] iv = new byte[IV_LENGTH];
                    buffer.get(iv);

                    byte[] ciphertextAndTag = new byte[buffer.remaining()];
                    buffer.get(ciphertextAndTag);

                    Cipher cipher = Cipher.getInstance(ALGORITHM);
                    GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
                    cipher.init(Cipher.DECRYPT_MODE, key, spec);

                    byte[] plaintext = cipher.doFinal(ciphertextAndTag);
                    return new String(plaintext, StandardCharsets.UTF_8);
                } catch (GeneralSecurityException | IllegalArgumentException | BufferUnderflowException gcmEx) {
                    // Se falhar e for formato legado, tenta AES-CBC
                    if (isLegacyFormat(ciphertext)) {
                        return decryptLegacy(ciphertext);
                    }
                    throw new EncryptionException("Falha ao descriptografar dados (tag de autenticação inválida)", gcmEx);
                }
            }

            // Se não houver IV suficiente para GCM, tenta legado
            if (isLegacyFormat(ciphertext)) {
                return decryptLegacy(ciphertext);
            }

            throw new EncryptionException("Formato de texto criptografado não reconhecido");
        } catch (EncryptionException e) {
            throw e;
        } catch (IllegalArgumentException | BufferUnderflowException e) {
            throw new EncryptionException("Falha ao descriptografar dados", e);
        }
    }

    @Override
    public void rotateKey(String newKeyBase64) throws EncryptionException {
        if (newKeyBase64 == null || newKeyBase64.isBlank()) {
            throw new EncryptionException("Nova chave não pode ser nula ou vazia");
        }
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(newKeyBase64);
        } catch (IllegalArgumentException e) {
            throw new EncryptionException("Nova chave não é Base64 válido", e);
        }
        if (decoded.length != KEY_SIZE_BYTES) {
            throw new EncryptionException(
                "Nova chave deve ser " + KEY_SIZE_BITS + " bits (" + KEY_SIZE_BYTES + " bytes). Tamanho atual: "
                + decoded.length + " bytes"
            );
        }
        this.key = new SecretKeySpec(decoded, "AES");
        this.initialized = true;
    }

    @Override
    public boolean isLegacyFormat(String ciphertext) {
        if (ciphertext == null || ciphertext.isBlank()) {
            return false;
        }
        try {
            byte[] data = Base64.getDecoder().decode(ciphertext);
            // Formato legado: não começa com IV de 12 bytes seguido de dados
            // Para simplificar, considera legado se não tiver tamanho compatível com GCM
            // (mínimo 12 bytes IV + 16 bytes tag + pelo menos 1 byte ciphertext)
            return data.length < (IV_LENGTH + GCM_TAG_LENGTH_BITS / 8 + 1);
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    /**
     * Descriptografa usando o algoritmo legado AES-CBC com IV fixo.
     *
     * @param ciphertextBase64 texto criptografado em Base64
     * @return texto em claro descriptografado
     * @throws EncryptionException se ocorrer falha
     */
    private String decryptLegacy(String ciphertextBase64) throws EncryptionException {
        try {
            IvParameterSpec ivSpec = new IvParameterSpec(LEGACY_IV);
            Cipher cipher = Cipher.getInstance(LEGACY_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
            byte[] plaintext = cipher.doFinal(Base64.getDecoder().decode(ciphertextBase64));
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new EncryptionException("Falha ao descriptografar dados no formato legado", e);
        }
    }

    private void ensureInitialized() throws EncryptionException {
        if (!initialized || key == null) {
            throw new EncryptionException("Serviço de criptografia não inicializado. "
                + "Verifique se " + ENV_KEY_NAME + " está configurado.");
        }
    }
}
