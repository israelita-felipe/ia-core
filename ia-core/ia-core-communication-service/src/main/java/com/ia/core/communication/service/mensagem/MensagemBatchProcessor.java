package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemMapper;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemRepository;
import com.ia.core.communication.service.grupocontato.GrupoContatoRepository;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.communication.service.modelomensagem.ModeloMensagemRepository;
import com.ia.core.resilience4j.annotation.Resilient;
import com.ia.core.resilience4j.profile.ResilienceProfile;
import com.ia.core.service.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Processador de envio de mensagens em lote (batch).
 * <p>
 * Responsável por processar o envio de mensagens para todos os contatos de um grupo,
 * utilizando um modelo de mensagem com processamento de variáveis personalizadas por contato.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class MensagemBatchProcessor {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MensagemBatchProcessor.class);


    private final GrupoContatoRepository grupoContatoRepository;
    private final ModeloMensagemRepository modeloMensagemRepository;
    private final ContatoMensagemMapper contatoMensagemMapper;
    private final ProcessadorVariaveis processadorVariaveis;
    private final MensagemService mensagemService;

    public MensagemBatchProcessor(GrupoContatoRepository grupoContatoRepository,
                                  ModeloMensagemRepository modeloMensagemRepository,
                                  ContatoMensagemMapper contatoMensagemMapper,
                                  ProcessadorVariaveis processadorVariaveis,
                                  MensagemService mensagemService) {
        this.grupoContatoRepository = grupoContatoRepository;
        this.modeloMensagemRepository = modeloMensagemRepository;
        this.contatoMensagemMapper = contatoMensagemMapper;
        this.processadorVariaveis = processadorVariaveis;
        this.mensagemService = mensagemService;
    }

    /**
     * Envia mensagens em lote para todos os contatos de um grupo usando um modelo.
     *
     * @param modeloId ID do modelo de mensagem
     * @param grupoId  ID do grupo de contatos
     * @return mensagem de sucesso ou detalhes das falhas
     */
    @Resilient(ResilienceProfile.EXTERNAL_API)
    public String enviarBatch(Long modeloId, Long grupoId) {
        Objects.requireNonNull(modeloId, "Modelo ID não pode ser null");
        Objects.requireNonNull(grupoId, "Grupo ID não pode ser null");

        if (grupoContatoRepository == null || modeloMensagemRepository == null) {
            return "Erros de configuração: repositórios não inicializados";
        }

        ModeloMensagem modeloMensagem = modeloMensagemRepository.findById(modeloId)
                .orElseThrow(() -> new ServiceException("Modelo de mensagem não encontrado"));

        GrupoContato grupo = grupoContatoRepository.findById(grupoId)
                .orElseThrow(() -> new ServiceException("Grupo não encontrado"));

        List<String> falhas = new ArrayList<>();

        List<ContatoMensagem> contatos = grupo.getContatos();
        if (contatos == null || contatos.isEmpty()) {
            return "Batch enviado com sucesso (nenhum contato no grupo)";
        }

        String corpoModelo = modeloMensagem.getCorpoModelo() != null ? modeloMensagem.getCorpoModelo() : "";

        for (ContatoMensagem contato : contatos) {
            try {
                // Converter entidade para DTO (que implementa HasVariavel)
                ContatoMensagemDTO contatoDTO = contatoMensagemMapper != null ? contatoMensagemMapper.toDTO(contato) : null;
                if (contatoDTO == null) {
                    falhas.add("Contato sem mapper: " + (contato != null ? contato.getTelefone() : "null"));
                    continue;
                }

                // Processar variáveis usando o DTO
                String conteudoProcessado;
                if (processadorVariaveis != null) {
                    conteudoProcessado = processadorVariaveis.processar(corpoModelo, contatoDTO);
                } else {
                    conteudoProcessado = corpoModelo;
                }

                // Criar e enviar mensagem
                MensagemDTO mensagemDTO = new MensagemDTO();
                mensagemDTO.setTipoCanal(modeloMensagem.getTipoCanal());
                mensagemDTO.setTelefoneDestinatario(contato.getTelefone() != null ? contato.getTelefone() : "");
                mensagemDTO.setCorpoMensagem(conteudoProcessado);
                mensagemService.enviar(mensagemDTO);
            } catch (Exception e) {
                falhas.add("Contato " + contato.getTelefone() + ": " + e.getMessage());
            }
        }

        return falhas.isEmpty() ? "Batch enviado com sucesso" : "Batch com falhas: " + String.join(", ", falhas);
    }
}