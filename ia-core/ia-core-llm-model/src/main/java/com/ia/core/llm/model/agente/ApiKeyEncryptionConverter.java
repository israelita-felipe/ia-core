package com.ia.core.llm.model.agente;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cifra o token do provider ({@link Agente#getAcpApiKey()}) em repouso com
 * AES-GCM.
 * <p>
 * A chave de cifragem é lida da propriedade de sistema
 * {@code ia-core.llm.api-key.chave} ou da variável de ambiente
 * {@code ACP_API_KEY_ENCRYPTION_KEY} (Base64 de 16/24/32 bytes). Sem chave
 * configurada, o valor é persistido como está (compatibilidade), e o token
 * continua disponível para a aplicação.
 * <p>
 * Valores cifrados são prefixados com {@code enc:}; valores legados sem o
 * prefixo são lidos sem alteração.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Agente
 */
@Converter
public class ApiKeyEncryptionConverter implements AttributeConverter<String, String> {

  private static final String PREFIXO = "enc:";
  private static final String ALGORITMO = "AES/GCM/NoPadding";
  private static final int TAG_BITS = 128;
  private static final int IV_BYTES = 12;
  private static final String CHAVE_PROPRIEDADE = "ia-core.llm.api-key.chave";
  private static final String CHAVE_AMBIENTE = "ACP_API_KEY_ENCRYPTION_KEY";
  private static final SecureRandom RANDOM = new SecureRandom();

  @Override
  public String convertToDatabaseColumn(String attribute) {
    if (attribute == null || attribute.isBlank() || attribute.startsWith(PREFIXO)) {
      return attribute;
    }
    String chave = chave();
    if (chave == null) {
      return attribute;
    }
    try {
      byte[] iv = new byte[IV_BYTES];
      RANDOM.nextBytes(iv);
      Cipher cipher = Cipher.getInstance(ALGORITMO);
      cipher.init(Cipher.ENCRYPT_MODE, key(chave), new GCMParameterSpec(TAG_BITS, iv));
      byte[] cifrado = cipher.doFinal(attribute.getBytes(StandardCharsets.UTF_8));
      byte[] combinado = new byte[iv.length + cifrado.length];
      System.arraycopy(iv, 0, combinado, 0, iv.length);
      System.arraycopy(cifrado, 0, combinado, iv.length, cifrado.length);
      return PREFIXO + Base64.getEncoder().encodeToString(combinado);
    } catch (GeneralSecurityException | IllegalArgumentException e) {
      throw new IllegalStateException("Falha ao cifrar a chave do agente", e);
    }
  }

  @Override
  public String convertToEntityAttribute(String dbData) {
    if (dbData == null || !dbData.startsWith(PREFIXO)) {
      return dbData;
    }
    String chave = chave();
    if (chave == null) {
      throw new IllegalStateException(
          "Chave de cifragem ausente: configure " + CHAVE_PROPRIEDADE + " ou " + CHAVE_AMBIENTE);
    }
    try {
      byte[] combinado = Base64.getDecoder().decode(dbData.substring(PREFIXO.length()));
      byte[] iv = new byte[IV_BYTES];
      byte[] cifrado = new byte[combinado.length - IV_BYTES];
      System.arraycopy(combinado, 0, iv, 0, IV_BYTES);
      System.arraycopy(combinado, IV_BYTES, cifrado, 0, cifrado.length);
      Cipher cipher = Cipher.getInstance(ALGORITMO);
      cipher.init(Cipher.DECRYPT_MODE, key(chave), new GCMParameterSpec(TAG_BITS, iv));
      return new String(cipher.doFinal(cifrado), StandardCharsets.UTF_8);
    } catch (GeneralSecurityException | IllegalArgumentException e) {
      throw new IllegalStateException("Falha ao decifrar a chave do agente", e);
    }
  }

  private static String chave() {
    String chave = System.getProperty(CHAVE_PROPRIEDADE);
    if (chave == null || chave.isBlank()) {
      chave = System.getenv(CHAVE_AMBIENTE);
    }
    return chave != null && !chave.isBlank() ? chave : null;
  }

  private static SecretKeySpec key(String chaveBase64) {
    return new SecretKeySpec(Base64.getDecoder().decode(chaveBase64), "AES");
  }
}
