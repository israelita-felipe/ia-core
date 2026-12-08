package com.ia.core.llm.service.model.ferramenta;

import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.llm.model.template.Template;
import com.ia.core.llm.service.model.template.TemplateDTO;
import com.ia.core.llm.service.model.template.TemplateMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper para conversão entre entidades Ferramenta e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link Ferramenta} em {@link FerramentaDTO} e vice-versa,
 * incluindo mapeamento de sub-ferramentas e templates associados.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Ferramenta
 * @see FerramentaDTO
 * @see TemplateDTO
 */
@Mapper(componentModel = "spring", uses = {TemplateMapper.class})
public interface FerramentaMapper {

    FerramentaMapper INSTANCE = Mappers.getMapper(FerramentaMapper.class);

    /**
     * Converte uma entidade Ferramenta para FerramentaDTO completo.
     *
     * @param ferramenta a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "subFerramentas", source = "subFerramentas"),
        @Mapping(target = "template", source = "template"),
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "descricao", source = "descricao"),
        @Mapping(target = "tipo", source = "tipo"),
        @Mapping(target = "identificador", source = "identificador"),
        @Mapping(target = "moduloOrigem", source = "moduloOrigem"),
        @Mapping(target = "ativo", source = "ativo"),
        @Mapping(target = "descobertaAutomatica", source = "descobertaAutomatica"),
        @Mapping(target = "instrucoes", source = "instrucoes")
    })
    FerramentaDTO toDTO(Ferramenta ferramenta);

    /**
     * Converte um FerramentaDTO para entidade Ferramenta.
     *
     * @param ferramentaDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "subFerramentas", source = "subFerramentas"),
        @Mapping(target = "template", source = "template"),
        @Mapping(target = "id", source = "id"),
        @Mapping(target = "version", source = "version"),
        @Mapping(target = "titulo", source = "titulo"),
        @Mapping(target = "descricao", source = "descricao"),
        @Mapping(target = "tipo", source = "tipo"),
        @Mapping(target = "identificador", source = "identificador"),
        @Mapping(target = "moduloOrigem", source = "moduloOrigem"),
        @Mapping(target = "ativo", source = "ativo"),
        @Mapping(target = "descobertaAutomatica", source = "descobertaAutomatica"),
        @Mapping(target = "instrucoes", source = "instrucoes")
    })
    Ferramenta toEntity(FerramentaDTO ferramentaDTO);

    /**
     * Converte uma lista de entidades Ferramenta para lista de FerramentaDTO.
     *
     * @param ferramentas a lista de entidades
     * @return lista de DTOs
     */
    List<FerramentaDTO> toDTOs(List<Ferramenta> ferramentas);

    /**
     * Converte uma lista de FerramentaDTO para lista de entidades Ferramenta.
     *
     * @param ferramentaDTOs a lista de DTOs
     * @return lista de entidades
     */
    List<Ferramenta> toEntities(List<FerramentaDTO> ferramentaDTOs);

    /**
     * Atualiza uma entidade Ferramenta existente com dados de um FerramentaDTO.
     *
     * @param ferramentaDTO o DTO com os novos dados
     * @param ferramenta a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true),
        @Mapping(target = "subFerramentas", ignore = true)
    })
    Ferramenta updateEntityFromDTO(FerramentaDTO ferramentaDTO, @org.mapstruct.MappingTarget Ferramenta ferramenta);
}
