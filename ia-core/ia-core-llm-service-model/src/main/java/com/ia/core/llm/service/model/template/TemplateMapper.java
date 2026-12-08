package com.ia.core.llm.service.model.template;

import com.ia.core.llm.model.template.Template;
import com.ia.core.llm.model.template.TemplateParameter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para conversão entre entidades Template e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link Template} em {@link TemplateDTO} e vice-versa,
 * incluindo mapeamento de parâmetros do template.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Template
 * @see TemplateDTO
 * @see TemplateParameter
 * @see TemplateParameterDTO
 */
@Mapper(componentModel = "spring", uses = {TemplateParameterMapper.class})
public interface TemplateMapper {

    TemplateMapper INSTANCE = Mappers.getMapper(TemplateMapper.class);

    /**
     * Converte uma entidade Template para TemplateDTO completo.
     *
     * @param template a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "parametros", source = "parametros"),
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "identificador", source = "identificador"),
        @Mapping(target = "conteudo", source = "conteudo"),
        @Mapping(target = "exigeContexto", source = "exigeContexto")
    })
    TemplateDTO toDTO(Template template);

    /**
     * Converte um TemplateDTO para entidade Template.
     *
     * @param templateDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "parametros", source = "parametros"),
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "identificador", source = "identificador"),
        @Mapping(target = "conteudo", source = "conteudo"),
        @Mapping(target = "exigeContexto", source = "exigeContexto")
    })
    Template toEntity(TemplateDTO templateDTO);

    /**
     * Converte uma lista de entidades Template para lista de TemplateDTO.
     *
     * @param templates a lista de entidades
     * @return lista de DTOs
     */
    List<TemplateDTO> toDTOs(List<Template> templates);

    /**
     * Converte uma lista de TemplateDTO para lista de entidades Template.
     *
     * @param templateDTOs a lista de DTOs
     * @return lista de entidades
     */
    List<Template> toEntities(List<TemplateDTO> templateDTOs);

    /**
     * Atualiza uma entidade Template existente com dados de um TemplateDTO.
     *
     * @param templateDTO o DTO com os novos dados
     * @param template a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true),
        @Mapping(target = "parametros", ignore = true)
    })
    Template updateEntityFromDTO(TemplateDTO templateDTO, @org.mapstruct.MappingTarget Template template);
}
