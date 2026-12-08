package com.ia.core.security.service.crypto;

/**
 * Serviço de criptografia simétrica para dados sensíveis.
 * <p>
 * Define o contrato para criptografia/descriptografia usando algoritmo seguro
 * com suporte a rotação de chave e detecção de formato legado.
 * </p>
 *
 * @author Israel Araújo
 * @version 1.0.0
 * @since 1.0.0
 */
public interface EncryptionService {

    /**
     * Criptografa um texto em claro.
     *
     * @param plaintext texto em claro a ser criptografado
     * @return texto criptografado no formato Base64(IV + ciphertext + authTag)
     * @throws EncryptionException se ocorrer falha na criptografia
     */
    String encrypt(String plaintext) throws EncryptionException;

    /**
     * Descriptografa um texto criptografado.
     * <p>
     * Suporta fallback para formato legado (AES-CBC) quando o formato
     * AES-GCM não for reconhecido, permitindo migração transparente de dados antigos.
     * </p>
     *
     * @param ciphertext texto criptografado no formato Base64
     * @return texto em claro descriptografado
     * @throws EncryptionException se ocorrer falha na descriptografia
     */
    String decrypt(String ciphertext) throws EncryptionException;

    /**
     * Rotaciona a chave de criptografia.
     *
     * @param newKeyBase64 nova chave em Base64 (256 bits / 32 bytes)
     * @throws EncryptionException se a nova chave for inválida
     */
    void rotateKey(String newKeyBase64) throws EncryptionException;

    /**
     * Verifica se uma string está no formato legado (AES-CBC).
     * <p>
     * Retorna <code>true</code> quando o texto não segue o formato
     * Base64(IV + ciphertext + authTag) do AES-GCM, indicando dado
     * encriptado com o algoritmo legado.
     * </p>
     *
     * @param ciphertext texto a ser verificado
     * @return <code>true</code> se for formato legado, <code>false</code> caso contrário
     */
    boolean isLegacyFormat(String ciphertext);
}
