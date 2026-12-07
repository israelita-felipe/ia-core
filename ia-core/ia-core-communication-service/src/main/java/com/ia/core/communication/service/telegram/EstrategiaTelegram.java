package com.ia.core.communication.service.telegram;


import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.estrategia.EstrategiaEnvio;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Estratégia de envio para Telegram.
 * <p>
 * Implementa a estratégia específica para envio de mensagens através
 * do canal Telegram, validando os requisitos específicos deste canal
 * e processando o resultado do envio.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class EstrategiaTelegram
  extends EstrategiaEnvio {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EstrategiaTelegram.class);


  public EstrategiaTelegram(TelegramService provider) {
    super(provider);
  }

  @Override
  protected void validar(MensagemDTO dto) {
    validarNaoVazio(dto.getTelefoneDestinatario(),
                    "Chat ID do Telegram é obrigatório");
    validarNaoVazio(dto.getCorpoMensagem(),
                    "Corpo da mensagem é obrigatório");
    if (dto.getTipoCanal() != null
        && dto.getTipoCanal() != TipoCanal.TELEGRAM) {
      throw new com.ia.core.model.exception.ValidationException("Canal incompatível com estratégia Telegram");
    }
  }

  @Override
  protected ResultadoEnvio enviar(MensagemDTO dto) {
    log.info("Enviando mensagem Telegram para {}",
             dto.getTelefoneDestinatario());
    return provider.enviar(dto);
  }

  @Override
  protected MensagemDTO processarResultado(MensagemDTO dto,
                                           ResultadoEnvio resultado) {
    if (resultado.isSucesso()) {
      dto.setIdExterno(resultado.getMessageId());
      dto.setStatusMensagem(StatusMensagem.ENVIADA);
      dto.setDataEnvio(LocalDateTime.now());
      log.info("Mensagem Telegram enviada com sucesso: {}",
               resultado.getMessageId());
    } else {
      dto.setStatusMensagem(StatusMensagem.FALHA);
      dto.setMotivoFalha(resultado.getErro());
      log.error("Falha ao enviar mensagem Telegram: {}",
                resultado.getErro());
    }
    return dto;
  }
}
