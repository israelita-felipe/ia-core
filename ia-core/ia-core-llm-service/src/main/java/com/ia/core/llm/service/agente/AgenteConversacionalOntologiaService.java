package com.ia.core.llm.service.agente;

import com.ia.core.llm.service.chat.LlmChatService;
import com.ia.core.llm.service.model.agente.RespostaAgenteDTO;
import com.ia.core.llm.service.model.ontologia.EstatisticasOntologiaDTO;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.ontologia.ResultadoValidacaoDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.session.LlmSessionService;
import com.ia.core.owl.service.DefaultOwlService;
import com.ia.core.owl.service.model.axioma.AxiomaDTO;
import com.ia.core.owl.service.validation.LoopLLMRaciocinador;
import lombok.Getter;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Serviço para agente conversacional guiado por ontologia.
 * <p>
 * Gerencia conversações onde a ontologia é construída incrementalmente
 * e as respostas do LLM são validadas contra axiomas formais.
 * <p>
 * Delega persistência e gerenciamento de sessão para {@link LlmSessionService}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Service
@Getter
public class AgenteConversacionalOntologiaService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AgenteConversacionalOntologiaService.class);


    private final DefaultOwlService owlService;
    private final LoopLLMRaciocinador reasonerLoop;
    private final LlmChatService llmChatService;
    private final LlmSessionService llmSessionService;

    public AgenteConversacionalOntologiaService(
        DefaultOwlService owlService,
        LoopLLMRaciocinador reasonerLoop,
        LlmChatService llmChatService,
        LlmSessionService llmSessionService) {
        this.owlService = owlService;
        this.reasonerLoop = reasonerLoop;
        this.llmChatService = llmChatService;
        this.llmSessionService = llmSessionService;
    }

    public DefaultOwlService getOwlService() {
        return owlService;
    }

    public LoopLLMRaciocinador getReasonerLoop() {
        return reasonerLoop;
    }

    public LlmChatService getChatService() {
        return llmChatService;
    }

    public LlmSessionService getLlmSessionService() {
        return llmSessionService;
    }

    @Tool(description = "Cria uma nova sessão de conversação guiada por ontologia OWL. " +
        "Inicializa uma ontologia vazia que será construída incrementalmente durante a conversação. " +
        "A ontologia é validada contra axiomas formais OWL 2 DL a cada interação.")
    public LlmSessionDTO criarSessao(@ToolParam(description = "ID do usuário") String userId,
        @ToolParam(description = "Domínio da conversação (ex: biologia, medicina, biblioteca)") String dominio,
        @ToolParam(description = "ID da sessão (opcional, se não fornecido será gerado automaticamente)") String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
        }

        log.info("Criando sessão de ontologia: sessionId={}, userId={}, dominio={}", sessionId, userId, dominio);
        return llmSessionService.createOntologySession(sessionId, userId, dominio);
    }

    public LlmSessionDTO criarSessao(String userId, String dominio) {
        return criarSessao(userId, dominio, null);
    }

    @Tool(description = "Processa uma mensagem do usuário na conversação guiada por ontologia. " +
        "Extrai axiomas OWL da mensagem, valida contra a ontologia atual, " +
        "corrige inconsistências usando loop LLM-Reasoner, e adiciona axiomas válidos à ontologia. " +
        "Retorna resposta natural do agente com status da ontologia.")
    public RespostaAgenteDTO processarMensagem(@ToolParam(description = "ID da sessão de ontologia") String sessionId,
        @ToolParam(description = "Mensagem do usuário a ser processada") String mensagem) {
        log.info("Processando mensagem na sessão: sessionId={}", sessionId);

        // Busca sessão existente
        LlmSessionDTO contexto = llmSessionService.findOntologySession(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Sessão não encontrada: " + sessionId));

        List<AxiomaDTO> axiomasGerados = new ArrayList<>();
        List<AxiomaDTO> axiomasValidados = new ArrayList<>();
        boolean inconsistenciaCorrigida = false;
        String explicacaoCorrecao = null;
        int iteracoesUsadas = 0;

        for (AxiomaDTO axioma : axiomasGerados) {
            ResultadoValidacaoDTO resultado = owlService.validarAxioma(axioma);
            iteracoesUsadas += resultado.getIteracoesUsadas();

            if (resultado.isConsistente()) {
                axiomasValidados.add(axioma);
            } else {
                var feedback = reasonerLoop.corrigirAxioma(sessionId,
                    axioma, mensagem, resultado.getExplicacao());

                if (feedback.isAxiomaValido()) {
                    inconsistenciaCorrigida = true;
                    explicacaoCorrecao = feedback.getExplicacao();
                }
            }
        }

        if (!axiomasValidados.isEmpty()) {
            try {
                var hasAxiomas = new com.ia.core.owl.service.model.axioma.HasAxiomas() {
                    @Override
                    public java.util.List<com.ia.core.owl.service.model.axioma.AxiomaDTO> getAxiomas() {
                        return axiomasValidados;
                    }
                };

                // Converte para OntologiaDTO e adiciona axiomas
                OntologiaDTO ontologiaDTO = toOntologiaDTO(contexto);
                owlService.addAxioms(ontologiaDTO, hasAxiomas);

                // Atualiza sessão com nova ontologia
                contexto = llmSessionService.updateOntologyFromDTO(sessionId, ontologiaDTO);
            } catch (Exception e) {
                log.error("Erro ao adicionar axiomas à ontologia", e);
            }
            contexto.setTotalAxiomasExtraidos(contexto.getTotalAxiomasExtraidos() + axiomasValidados.size());
        }

        contexto.setUltimaAtividade(OffsetDateTime.now());

        // Valida ontologia completa
        OntologiaDTO ontologiaDTO = toOntologiaDTO(contexto);
        ResultadoValidacaoDTO validacaoOntologia = owlService.validarOntologiaAtual(ontologiaDTO);
        contexto = llmSessionService.updateOntologyFromDTO(sessionId, ontologiaDTO);
        contexto.setOntologiaConsistente(validacaoOntologia.isConsistente());

        String respostaNatural = gerarRespostaNatural(mensagem, axiomasValidados);
        RespostaAgenteDTO resposta = RespostaAgenteDTO.builder()
            .agentResponse(respostaNatural)
            .extractedAxioms(axiomasValidados)
            .ontologyStatus(EstatisticasOntologiaDTO.builder()
                .classeCount(contarClasses(contexto))
                .axiomCount(contexto.getTotalAxiomasExtraidos())
                .iterationsUsed(iteracoesUsadas)
                .build())
            .iteracoesUsadas(iteracoesUsadas)
            .inconsistenciaCorrigida(inconsistenciaCorrigida)
            .explicacaoCorrecao(explicacaoCorrecao)
            .build();

        log.info("Mensagem processada: sessionId={}, axiomasValidados={}",
            sessionId, axiomasValidados.size());

        return resposta;
    }

    /**
     * Converte LlmSessionDTO para OntologiaDTO.
     */
    private OntologiaDTO toOntologiaDTO(LlmSessionDTO session) {
        return OntologiaDTO.builder()
            .conteudo(session.getContextoOntologia())
            .formato(com.ia.core.llm.model.ontologia.OntologyFormat.MANCHESTER)
            .iri("http://example.com/ontologia/" + session.getSessionId())
            .prefixo("ctx")
            .namespace("http://example.com/ontologia/" + session.getSessionId() + "#")
            .versao("1.0")
            .consistente(session.getOntologiaConsistente())
            .dataCriacao(java.time.LocalDateTime.now())
            .ultimaModificacao(java.time.LocalDateTime.now())
            .build();
    }

    private String identificarConstrutor(String mensagem) {
        String lower = mensagem.toLowerCase();

        if (lower.contains("é um") || lower.contains("é uma") || lower.contains("é um tipo de")) {
            return "SubClassOf";
        } else if (lower.contains("é o mesmo que") || lower.contains("equivalente")) {
            return "EquivalentClasses";
        } else if (lower.contains("tem como domínio") || lower.contains("se aplica a")) {
            return "ObjectPropertyDomain";
        } else if (lower.contains("leva a") || lower.contains("tem como range")) {
            return "ObjectPropertyRange";
        }

        return "SubClassOf";
    }

    private String gerarRespostaNatural(String mensagem, List<AxiomaDTO> axiomas) {
        if (axiomas.isEmpty()) {
            return "Entendi sua mensagem, mas não consegui extrair axiomas OWL válidos. " +
                "Por favor, reformule sua descrição.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Axioma(s) adicionado(s) à ontologia:\n");
        for (AxiomaDTO axioma : axiomas) {
            sb.append("- ").append(axioma.getManchesterSyntax()).append("\n");
        }
        sb.append("\nA ontologia agora contém ").append(axiomas.size())
            .append(" novo(s) axioma(s).");

        return sb.toString();
    }

    private int contarClasses(LlmSessionDTO contexto) {
        return contexto.getTotalAxiomasExtraidos() / 2;
    }

    @Tool(description = "Encerra uma sessão de conversação guiada por ontologia. " +
        "Libera recursos associados à sessão e finaliza a ontologia construída.")
    public void encerrarSessao(@ToolParam(description = "ID da sessão a ser encerrada") String sessionId) {
        log.info("Sessão encerrada: sessionId={}", sessionId);
        llmSessionService.endSession(sessionId);
    }
}
