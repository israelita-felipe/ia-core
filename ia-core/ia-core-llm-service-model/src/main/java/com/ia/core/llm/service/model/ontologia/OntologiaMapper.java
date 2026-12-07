package com.ia.core.llm.service.model.ontologia;

import com.ia.core.llm.model.ontologia.Ontologia;
import com.ia.core.llm.model.ontologia.OntologyFormat;
import com.ia.core.llm.service.model.ontologia.EstatisticasOntologiaDTO;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * Mapper para conversão entre entidades Ontologia e DTOs.
 * <p>
 * Fornece métodos para converter objetos {@link Ontologia} em {@link OntologiaDTO} e vice-versa,
 * incluindo mapeamento de estatísticas.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see Ontologia
 * @see OntologiaDTO
 * @see OntologyFormat
 * @see EstatisticasOntologiaDTO
 */
@Mapper(componentModel = "spring")
public interface OntologiaMapper {

    OntologiaMapper INSTANCE = Mappers.getMapper(OntologiaMapper.class);

    /**
     * Converte uma entidade Ontologia para OntologiaDTO completo.
     *
     * @param ontologia a entidade a ser convertida
     * @return o DTO correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "iri", source = "iri"),
        @Mapping(target = "nome", source = "nome"),
        @Mapping(target = "descricao", source = "descricao"),
        @Mapping(target = "versao", source = "versao"),
        @Mapping(target = "prefixo", source = "prefixo"),
        @Mapping(target = "namespace", source = "namespace"),
        @Mapping(target = "formato", source = "formato"),
        @Mapping(target = "conteudo", source = "conteudo"),
        @Mapping(target = "consistente", source = "consistente"),
        @Mapping(target = "ultimaModificacao", source = "ultimaModificacao"),
        @Mapping(target = "dataCriacao", source = "dataCriacao")
    })
    OntologiaDTO toDTO(Ontologia ontologia);

    /**
     * Define os campos herdados (id, version) após a construção do DTO.
     */
    @AfterMapping
    default void setInheritedFields(Ontologia ontologia, @MappingTarget OntologiaDTO dto) {
        dto.setId(ontologia.getId());
        dto.setVersion(ontologia.getVersion());
    }

    /**
     * Converte um OntologiaDTO para entidade Ontologia.
     * <p>
     * Ignora o campo 'estatisticas' que existe apenas no DTO.
     *
     * @param ontologiaDTO o DTO a ser convertido
     * @return a entidade correspondente, ou null se a entrada for null
     */
    @Mappings({
        @Mapping(target = "iri", source = "iri"),
        @Mapping(target = "nome", source = "nome"),
        @Mapping(target = "descricao", source = "descricao"),
        @Mapping(target = "versao", source = "versao"),
        @Mapping(target = "prefixo", source = "prefixo"),
        @Mapping(target = "namespace", source = "namespace"),
        @Mapping(target = "formato", source = "formato"),
        @Mapping(target = "conteudo", source = "conteudo"),
        @Mapping(target = "consistente", source = "consistente"),
        @Mapping(target = "ultimaModificacao", source = "ultimaModificacao"),
        @Mapping(target = "dataCriacao", source = "dataCriacao")
    })
    Ontologia toEntity(OntologiaDTO ontologiaDTO);

    /**
     * Define os campos herdados (id, version) na entidade após o mapeamento.
     */
    @AfterMapping
    default void setEntityInheritedFields(OntologiaDTO ontologiaDTO, @MappingTarget Ontologia ontologia) {
        ontologia.setId(ontologiaDTO.getId());
        ontologia.setVersion(ontologiaDTO.getVersion());
    }

    /**
     * Atualiza uma entidade Ontologia existente com dados de um OntologiaDTO.
     * <p>
     * Ignora o campo 'estatisticas' que existe apenas no DTO.
     *
     * @param ontologiaDTO o DTO com os novos dados
     * @param ontologia a entidade a ser atualizada
     * @return a entidade atualizada
     */
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "version", ignore = true)
    })
    Ontologia updateEntityFromDTO(OntologiaDTO ontologiaDTO, @MappingTarget Ontologia ontologia);
}
