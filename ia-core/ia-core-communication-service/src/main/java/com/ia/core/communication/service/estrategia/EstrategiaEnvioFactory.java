package com.ia.core.communication.service.estrategia;

import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.email.EstrategiaEmail;
import com.ia.core.communication.service.facebook.EstrategiaFacebook;
import com.ia.core.communication.service.instagram.EstrategiaInstagram;
import com.ia.core.communication.service.sms.EstrategiaSms;
import com.ia.core.communication.service.telegram.EstrategiaTelegram;
import com.ia.core.communication.service.twitter.EstrategiaTwitterX;
import com.ia.core.communication.service.whatsapp.EstrategiaWhatsApp;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Fábrica de estratégias de envio por canal.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
@Component
public class EstrategiaEnvioFactory {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EstrategiaEnvioFactory.class);


  /** Estratégia de envio para WhatsApp */
  private final EstrategiaWhatsApp estrategiaWhatsApp;
  /** Estratégia de envio para SMS */
  private final EstrategiaSms estrategiaSms;
  /** Estratégia de envio para E-mail */
  private final EstrategiaEmail estrategiaEmail;
  /** Estratégia de envio para Telegram */
  private final EstrategiaTelegram estrategiaTelegram;
  /** Estratégia de envio para Facebook */
  private final EstrategiaFacebook estrategiaFacebook;
  /** Estratégia de envio para Twitter/X */
  private final EstrategiaTwitterX estrategiaTwitterX;
  /** Estratégia de envio para Instagram */
  private final EstrategiaInstagram estrategiaInstagram;

  /**
   * Cria a estratégia do canal informado.
   *
   * @param tipoCanal canal de envio
   * @return estratégia correspondente
   */
  public EstrategiaEnvio criarEstrategia(TipoCanal tipoCanal) {
    log.debug("Criando estratégia para o canal: {}", tipoCanal);

    if (tipoCanal == null) {
      throw new IllegalArgumentException("Tipo de canal não pode ser nulo");
    }

    return switch (tipoCanal) {
    case WHATSAPP -> estrategiaWhatsApp;
    case SMS -> estrategiaSms;
    case EMAIL -> estrategiaEmail;
    case TELEGRAM -> estrategiaTelegram;
    case FACEBOOK -> estrategiaFacebook;
    case TWITTER_X -> estrategiaTwitterX;
    case INSTAGRAM -> estrategiaInstagram;
    case WEBHOOK -> throw new IllegalArgumentException("Canal WEBHOOK não suportado para envio");
    };
  }

  /**
   * Verifica se o canal é suportado.
   *
   * @param tipoCanal canal de envio
   * @return {@code true} se suportado
   */
  public boolean isCanalSuportado(TipoCanal tipoCanal) {
    return tipoCanal != null && tipoCanal != TipoCanal.WEBHOOK;
  }
}
