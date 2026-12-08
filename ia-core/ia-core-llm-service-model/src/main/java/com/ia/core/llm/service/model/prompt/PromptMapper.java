package com.ia.core.llm.service.model.prompt;

import com.ia.core.llm.model.prompt.Prompt;
import com.ia.core.llm.model.prompt.FinalidadePromptEnum;
import com.ia.core.llm.model.template.Template;
import com.ia.core.llm.service.model.template.TemplateDTO;
import com.ia.core.llm.service.model.template.TemplateMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * Mapper para conversão entre entidades Prompt e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link Prompt} em {@link PromptDTO} e vice-versa,
 * incluindo mapeamento do template associado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Prompt
 * @see PromptDTO
 * @see FinalidadePromptEnum
 * @see Template
 * @see TemplateDTO
 */
@Mapper(componentModel = "spring", uses = {TemplateMapper.class})
public interface PromptMapper {

    PromptMapper INSTANCE = Mappers.getMapper(PromptMapper.class);

    /**
     * Converte uma entidade Prompt para PromptDTO completo.
     *
     * @param prompt a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "template", source = "template"),
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "finalidade", source = "finalidade"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "entrada", source = "entrada")
    })
    PromptDTO toDTO(Prompt prompt);

    /**
     * Converte um PromptDTO para entidade Prompt.
     *
     * @param promptDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "template", source = "template"),
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "finalidade", source = "finalidade"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "entrada", source = "entrada")
    })
    Prompt toEntity(PromptDTO promptDTO);

    /**
     * Atualiza uma entidade Prompt existente com dados de um PromptDTO.
     *
     * @param promptDTO o DTO com os novos dados
     * @param prompt a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true)
    })
    Prompt updateEntityFromDTO(PromptDTO promptDTO, @org.mapstruct.MappingTarget Prompt prompt);
}
