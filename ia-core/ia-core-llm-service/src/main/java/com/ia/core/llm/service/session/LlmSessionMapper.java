package com.ia.core.llm.service.session;

import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.service.model.session.LlmSessionDTO;

/**
 * Conversão entre a entidade {@link LlmSession} e o {@link LlmSessionDTO}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class LlmSessionMapper {

  private LlmSessionMapper() {
  }

  /**
   * Converte a entidade para o DTO correspondente.
   *
   * @param session entidade a converter
   * @return DTO preenchido, ou {@code null} se a entidade for nula
   */
  public static LlmSessionDTO toDTO(LlmSession session) {
    if (session == null) {
      return null;
    }
    return LlmSessionDTO.builder()
        .id(session.getId())
        .sessionId(session.getSessionId())
        .tipoSessao(session.getTipoSessao() != null ? session.getTipoSessao().name() : null)
        .status(session.getStatus() != null ? session.getStatus().name() : null)
        .usuarioId(session.getUsuarioId())
        .agenteId(session.getAgente() != null ? session.getAgente().getId() : null)
        .contextoInicial(session.getContextoInicial())
        .contextoOntologia(session.getContextoOntologia())
        .contextoEntendimento(session.getContextoEntendimento())
        .dominio(session.getDominio())
        .historico(session.getHistorico())
        .dataInicio(session.getDataInicio())
        .dataFim(session.getDataFim())
        .ultimaAtividade(session.getUltimaAtividade())
        .totalAxiomasExtraidos(session.getTotalAxiomasExtraidos())
        .ontologiaConsistente(session.getOntologiaConsistente())
        .inconsistenciasCorrigidas(session.getInconsistenciasCorrigidas())
        .build();
  }
}
