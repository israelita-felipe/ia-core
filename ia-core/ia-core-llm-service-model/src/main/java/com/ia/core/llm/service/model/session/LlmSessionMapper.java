package com.ia.core.llm.service.model.session;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.model.session.SessionType;
import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.service.model.agente.AgenteMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.time.OffsetDateTime;

/**
 * Mapper para conversão entre entidades LlmSession e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link LlmSession} em {@link LlmSessionDTO} e vice-versa,
 * incluindo mapeamento do agente associado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmSession
 * @see LlmSessionDTO
 * @see LlmSessionStatus
 * @see SessionType
 */
@Mapper(componentModel = "spring", uses = {AgenteMapper.class}, imports = {Agente.class})
public interface LlmSessionMapper {

    LlmSessionMapper INSTANCE = Mappers.getMapper(LlmSessionMapper.class);

    /**
     * Converte uma entidade LlmSession para LlmSessionDTO completo.
     *
     * @param session a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "sessionId", source = "sessionId"),
        @Mapping(target = "tipoSessao", source = "tipoSessao"),
        @Mapping(target = "status", source = "status"),
        @Mapping(target = "usuarioId", source = "usuarioId"),
        @Mapping(target = "agenteId", expression = "java(session.getAgente() != null ? session.getAgente().getId() : null)"),
        @Mapping(target = "contextoInicial", source = "contextoInicial"),
        @Mapping(target = "contextoOntologia", source = "contextoOntologia"),
        @Mapping(target = "dominio", source = "dominio"),
        @Mapping(target = "historico", source = "historico"),
        @Mapping(target = "dataInicio", source = "dataInicio"),
        @Mapping(target = "dataFim", source = "dataFim"),
        @Mapping(target = "ultimaAtividade", source = "ultimaAtividade"),
        @Mapping(target = "totalAxiomasExtraidos", source = "totalAxiomasExtraidos"),
        @Mapping(target = "ontologiaConsistente", source = "ontologiaConsistente"),
        @Mapping(target = "inconsistenciasCorrigidas", source = "inconsistenciasCorrigidas")
    })
    LlmSessionDTO toDTO(LlmSession session);

    /**
     * Converte um LlmSessionDTO para entidade LlmSession.
     *
     * @param sessionDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "sessionId", source = "sessionId"),
        @Mapping(target = "tipoSessao", expression = "java(sessionDTO.getTipoSessao() != null ? SessionType.valueOf(sessionDTO.getTipoSessao()) : null)"),
        @Mapping(target = "status", expression = "java(sessionDTO.getStatus() != null ? LlmSessionStatus.valueOf(sessionDTO.getStatus()) : null)"),
        @Mapping(target = "usuarioId", source = "usuarioId"),
        @Mapping(target = "agente", expression = "java(sessionDTO.getAgenteId() != null ? com.ia.core.llm.model.agente.Agente.builder().id(sessionDTO.getAgenteId()).build() : null)"),
        @Mapping(target = "contextoInicial", source = "contextoInicial"),
        @Mapping(target = "contextoOntologia", source = "contextoOntologia"),
        @Mapping(target = "dominio", source = "dominio"),
        @Mapping(target = "historico", source = "historico"),
        @Mapping(target = "dataInicio", source = "dataInicio"),
        @Mapping(target = "dataFim", source = "dataFim"),
        @Mapping(target = "ultimaAtividade", source = "ultimaAtividade"),
        @Mapping(target = "totalAxiomasExtraidos", source = "totalAxiomasExtraidos"),
        @Mapping(target = "ontologiaConsistente", source = "ontologiaConsistente"),
        @Mapping(target = "inconsistenciasCorrigidas", source = "inconsistenciasCorrigidas")
    })
    LlmSession toEntity(LlmSessionDTO sessionDTO);

    /**
     * Atualiza uma entidade LlmSession existente com dados de um LlmSessionDTO.
     *
     * @param sessionDTO o DTO com os novos dados
     * @param session a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true)
    })
    LlmSession updateEntityFromDTO(LlmSessionDTO sessionDTO, @org.mapstruct.MappingTarget LlmSession session);
}
