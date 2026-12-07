package com.ia.core.llm.service.model.agente;

import com.ia.core.llm.model.agente.Agente;
import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.llm.model.skill.Skill;
import com.ia.core.llm.service.model.ferramenta.FerramentaDTO;
import com.ia.core.llm.service.model.skill.SkillDTO;
import com.ia.core.llm.service.model.skill.SkillMapper;
import com.ia.core.llm.service.model.tool.LlmToolDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Mapper para conversão entre entidades Agente e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link Agente} em {@link AgenteDTO} e vice-versa,
 * bem como conversão para {@link LlmAgentDTO} para operações simplificadas de LLM.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Agente
 * @see AgenteDTO
 * @see LlmAgentDTO
 */
@Mapper(componentModel = "spring", uses = {
    com.ia.core.llm.service.model.ferramenta.FerramentaMapper.class,
    SkillMapper.class
})
public interface AgenteMapper {

    AgenteMapper INSTANCE = Mappers.getMapper(AgenteMapper.class);

    /**
     * Converte uma entidade Agente para AgenteDTO completo.
     *
     * @param agente a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "ferramentas", source = "ferramentas"),
        @Mapping(target = "skills", source = "skills")
    })
    AgenteDTO toDTO(Agente agente);

    /**
     * Converte um AgenteDTO para entidade Agente.
     *
     * @param agenteDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "ferramentas", source = "ferramentas"),
        @Mapping(target = "skills", source = "skills")
    })
    Agente toEntity(AgenteDTO agenteDTO);

    /**
     * Converte uma entidade Agente para LlmAgentDTO simplificado.
     *
     * @param agente a entidade a ser convertida
     * @return o DTO simplificado, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "nome", source = "titulo"),
        @Mapping(target = "instrucoes", source = "instrucoes"),
        @Mapping(target = "modelo", source = "modelo"),
        @Mapping(target = "ativo", source = "ativo"),
        @Mapping(target = "ferramentas", expression = "java(mapFerramentasToLlmToolDTOs(agente.getFerramentas()))"),
        @Mapping(target = "skills", expression = "java(mapSkillsToSkillDTOs(agente.getSkills()))")
    })
    LlmAgentDTO toLlmAgentDTO(Agente agente);

    /**
     * Converte um conjunto de ferramentas para lista de LlmToolDTO.
     *
     * @param ferramentas o conjunto de ferramentas
     * @return lista de LlmToolDTO
     */
    @Named("mapFerramentasToLlmToolDTOs")
    default List<LlmToolDTO> mapFerramentasToLlmToolDTOs(Set<Ferramenta> ferramentas) {
        if (ferramentas == null) {
            return Collections.emptyList();
        }
        return ferramentas.stream()
            .map(f -> {
                LlmToolDTO dto = new LlmToolDTO();
                dto.setId(f.getId() != null ? f.getId().toString() : null);
                dto.setNome(f.getTitulo());
                dto.setDescricao(f.getDescricao());
                dto.setTipo(f.getTipo() != null ? f.getTipo().name() : null);
                return dto;
            })
            .toList();
    }

    /**
     * Converte um conjunto de skills para lista de SkillDTO.
     *
     * @param skills o conjunto de skills
     * @return lista de SkillDTO
     */
    @Named("mapSkillsToSkillDTOs")
    default List<SkillDTO> mapSkillsToSkillDTOs(Set<Skill> skills) {
        if (skills == null) {
            return Collections.emptyList();
        }
        return skills.stream()
            .map(SkillMapper.INSTANCE::toDTO)
            .toList();
    }

    /**
     * Atualiza uma entidade Agente existente com dados de um AgenteDTO.
     *
     * @param agenteDTO o DTO com os novos dados
     * @param agente a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true),
        @Mapping(target = "ferramentas", ignore = true),
        @Mapping(target = "skills", ignore = true)
    })
    Agente updateEntityFromDTO(AgenteDTO agenteDTO, @org.mapstruct.MappingTarget Agente agente);
}
