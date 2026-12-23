package com.ia.core.communication.service.twitter;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.estrategia.EstrategiaEnvio;
import com.ia.core.communication.service.mensagem.ResultadoEnvio;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Estratégia de envio pelo X (Twitter).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class EstrategiaTwitterX extends EstrategiaEnvio {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EstrategiaTwitterX.class);


    public EstrategiaTwitterX(TwitterXService provider) {
        super(provider);
    }

    @Override
    protected void validar(MensagemDTO dto) {
        validarNaoVazio(dto.getTelefoneDestinatario(),
                        "Telefone do destinatário é obrigatório");
        validarNaoVazio(dto.getCorpoMensagem(),
                        "Corpo da mensagem é obrigatório");
        if (dto.getTipoCanal() != null
            && dto.getTipoCanal() != TipoCanal.TWITTER_X) {
            throw new com.ia.core.model.exception.ValidationException("Canal incompatível com estratégia Twitter/X");
        }
    }

    @Override
    protected ResultadoEnvio enviar(MensagemDTO dto) {
        log.info("Enviando mensagem Twitter/X para {}",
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
            log.info("Mensagem Twitter/X enviada com sucesso: {}",
                     resultado.getMessageId());
        } else {
            dto.setStatusMensagem(StatusMensagem.FALHA);
            dto.setMotivoFalha(resultado.getErro());
            log.error("Falha ao enviar mensagem Twitter/X: {}",
                      resultado.getErro());
        }
        return dto;
    }
}
