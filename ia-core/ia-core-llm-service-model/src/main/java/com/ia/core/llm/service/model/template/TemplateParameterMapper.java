package com.ia.core.llm.service.model.template;

import com.ia.core.llm.model.template.Template;
import com.ia.core.llm.model.template.TemplateParameter;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * Mapper para conversão entre entidades TemplateParameter e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link TemplateParameter} em {@link TemplateParameterDTO} e vice-versa.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TemplateParameter
 * @see TemplateParameterDTO
 * @see Template
 * @see TemplateDTO
 */
@Mapper(componentModel = "spring")
public interface TemplateParameterMapper {

    TemplateParameterMapper INSTANCE = Mappers.getMapper(TemplateParameterMapper.class);

    /**
     * Converte uma entidade TemplateParameter para TemplateParameterDTO.
     *
     * @param parameter a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "nome", source = "nome")
    })
    TemplateParameterDTO toDTO(TemplateParameter parameter);

    /**
     * Define os campos herdados (id, version) após a construção do DTO.
     */
    @AfterMapping
    default void setInheritedFields(TemplateParameter parameter, @MappingTarget TemplateParameterDTO dto) {
        dto.setId(parameter.getId());
        dto.setVersion(parameter.getVersion());
    }

    /**
     * Converte um TemplateParameterDTO para entidade TemplateParameter.
     *
     * @param parameterDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "nome", source = "nome")
    })
    TemplateParameter toEntity(TemplateParameterDTO parameterDTO);

    /**
     * Define os campos herdados (id, version) na entidade após o mapeamento.
     */
    @AfterMapping
    default void setEntityInheritedFields(TemplateParameterDTO parameterDTO, @MappingTarget TemplateParameter parameter) {
        parameter.setId(parameterDTO.getId());
        parameter.setVersion(parameterDTO.getVersion());
    }

    /**
     * Atualiza uma entidade TemplateParameter existente com dados de um TemplateParameterDTO.
     *
     * @param parameterDTO o DTO com os novos dados
     * @param parameter a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true),
        @Mapping(target = "template", ignore = true)
    })
    TemplateParameter updateEntityFromDTO(TemplateParameterDTO parameterDTO, @MappingTarget TemplateParameter parameter);
}
