package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.service.estrategia.EstrategiaEnvio;
import com.ia.core.communication.service.estrategia.EstrategiaEnvioFactory;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;

/**
 * Enviador de mensagens individuais.
 * <p>
 * Responsável por coordenar o envio de uma única mensagem:
 * validação de canal, seleção de estratégia, persistência e execução do envio.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Slf4j
@RequiredArgsConstructor
public class MensagemSender {


    private final EstrategiaEnvioFactory estrategiaEnvioFactory;
    private final Function<MensagemDTO, MensagemDTO> saveFunction;

    /**
     * Envia uma mensagem através do canal especificado.
     *
     * @param dto dados da mensagem
     * @return mensagem com status atualizado
     */
    @Resilient(ResilienceProfile.EXTERNAL_API)
    public MensagemDTO enviar(MensagemDTO dto) {
        log.info("Enviando mensagem via {} para {}", dto.getTipoCanal(),
                dto.getTelefoneDestinatario());

        EstrategiaEnvio estrategia = null;
        // Usa a factory de estratégias para validar e obter estratégia
        try {
            if (estrategiaEnvioFactory == null) {
                log.error("EstrategiaEnvioFactory não configurada");
                dto.setStatusMensagem(StatusMensagem.FALHA);
                dto.setMotivoFalha("EstrategiaEnvioFactory não configurada");
                return saveFunction.apply(dto);
            }
            estrategia = estrategiaEnvioFactory.criarEstrategia(dto.getTipoCanal());
            // Validação acontece durante a obtenção da estratégia
        } catch (IllegalArgumentException e) {
            log.error("Canal não suportado: {}", dto.getTipoCanal());
            dto.setStatusMensagem(StatusMensagem.FALHA);
            dto.setMotivoFalha(e.getMessage());
            return saveFunction.apply(dto);
        } catch (Exception e) {
            log.error("Erro ao preparar mensagem: {}", e.getMessage());
            dto.setStatusMensagem(StatusMensagem.FALHA);
            dto.setMotivoFalha(e.getMessage());
            return saveFunction.apply(dto);
        }

        // Marca como pendente antes de salvar
        dto.setStatusMensagem(StatusMensagem.PENDENTE);
        MensagemDTO saved = saveFunction.apply(dto);

        // Executa o envio usando a entidade persistida
        try {
            saved = estrategia.executar(saved);
            saved = saveFunction.apply(saved);
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem: {}", e.getMessage());
            saved.setStatusMensagem(StatusMensagem.FALHA);
            saved.setMotivoFalha(e.getMessage());
            saved = saveFunction.apply(saved);
        }
        return saved;
    }
}