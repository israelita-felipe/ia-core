package com.ia.core.security.service.lgpd;

import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Serviço para validação de transferência internacional de dados pessoais
 * conforme Artigo 33 da LGPD.
 * <p>
 * Valida se uma transferência internacional atende a uma das hipóteses do
 * Artigo 33: país com nível de proteção adequado, garantias contratuais,
 * regras corporativas vinculantes, selos, certificações, autorização da ANPD,
 * acordo internacional, política pública ou consentimento específico.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Service
public class LgpdTransferService {

  /**
   * Valida se uma transferência internacional é permitida conforme Artigo 33.
   *
   * @param destinationCountry país de destino
   * @param hypothesis           hipótese legal aplicável
   * @param hasSafeguards        se há garantias contratuais
   * @return true se a transferência é permitida
   */
  @TransactionalReadOnly
  public boolean validateTransfer(String destinationCountry,
                                  TransferHypothesis hypothesis,
                                  boolean hasSafeguards) {
    // País com nível de proteção adequado sempre permite
    if (hypothesis == TransferHypothesis.ADEQUACY) {
      return true;
    }

    // Outras hipóteses requerem garantias
    if (hasSafeguards) {
      return true;
    }

    // Consentimento específico não requer garantias adicionais
    if (hypothesis == TransferHypothesis.EXPLICIT_CONSENT) {
      return true;
    }

    return false;
  }

  /**
   * Registra uma transferência internacional de dados.
   *
   * @param destinationCountry país de destino
   * @param hypothesis           hipótese legal aplicável
   * @param dataSubjectId        identificador do titular
   * @return registro de transferência
   */
  @TransactionalWrite
  public TransferRecord recordTransfer(String destinationCountry,
                                       TransferHypothesis hypothesis,
                                       String dataSubjectId) {
    TransferRecord record = new TransferRecord(
        destinationCountry, hypothesis, dataSubjectId, LocalDateTime.now());
    return record;
  }

  /**
   * Hipóteses de transferência internacional conforme Artigo 33 da LGPD.
   */
  public enum TransferHypothesis {
    ADEQUACY,                    // País com nível de proteção adequado
    CONTRACTUAL_CLAUSES,         // Cláusulas contratuais padrão
    BCR,                         // Regras corporativas vinculantes
    SEALS_CERTIFICATES,          // Selos e certificações
    ANPD_AUTHORIZATION,          // Autorização da ANPD
    INTERNATIONAL_AGREEMENT,     // Acordo internacional de cooperação
    PUBLIC_POLICY,               // Política pública
    EXPLICIT_CONSENT,            // Consentimento específico do titular
    LEGAL_BASIS_ART7             // Base legal do Artigo 7º
  }

  /**
   * Registro de transferência internacional de dados.
   */
  @Getter
  @RequiredArgsConstructor
  public static class TransferRecord {
    private final String destinationCountry;
    private final TransferHypothesis hypothesis;
    private final String dataSubjectId;
    private final LocalDateTime transferDate;
  }
}
