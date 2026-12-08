package com.ia.core.llm.service.model.skill;

import com.ia.core.llm.model.skill.Skill;
import com.ia.core.llm.model.skill.SkillTipo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * Mapper para conversão entre entidades Skill e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link Skill} em {@link SkillDTO} e vice-versa.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Skill
 * @see SkillDTO
 * @see SkillTipo
 */
@Mapper(componentModel = "spring")
public interface SkillMapper {

    SkillMapper INSTANCE = Mappers.getMapper(SkillMapper.class);

    /**
     * Converte uma entidade Skill para SkillDTO.
     *
     * @param skill a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "identificador", source = "identificador"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "descricao", source = "descricao"),
        @Mapping(target = "tipo", source = "tipo"),
        @Mapping(target = "ativo", source = "ativo"),
        @Mapping(target = "moduloOrigem", source = "moduloOrigem")
    })
    SkillDTO toDTO(Skill skill);

    /**
     * Converte um SkillDTO para entidade Skill.
     *
     * @param skillDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "identificador", source = "identificador"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "descricao", source = "descricao"),
        @Mapping(target = "tipo", source = "tipo"),
        @Mapping(target = "ativo", source = "ativo"),
        @Mapping(target = "moduloOrigem", source = "moduloOrigem")
    })
    Skill toEntity(SkillDTO skillDTO);

    /**
     * Atualiza uma entidade Skill existente com dados de um SkillDTO.
     *
     * @param skillDTO o DTO com os novos dados
     * @param skill a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true)
    })
    Skill updateEntityFromDTO(SkillDTO skillDTO, @org.mapstruct.MappingTarget Skill skill);
}
