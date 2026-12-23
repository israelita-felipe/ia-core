package com.ia.core.communication.service.grupocontato;

import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoTranslator;
import com.ia.core.model.filter.FieldType;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provider de contexto de autorização para {@code GrupoContato}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class GrupoContatoContextProvider extends AbstractContextProvider<GrupoContato, GrupoContatoDTO> {

    public GrupoContatoContextProvider(BaseEntityRepository<GrupoContato> repository, Mapper<GrupoContato, GrupoContatoDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return GrupoContatoTranslator.GRUPO_CONTATO;
    }

    @Override
    public List<ContextDefinition<GrupoContatoDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<GrupoContatoDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(GrupoContatoDTO.CAMPOS.NOME)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(GrupoContatoDTO::getNome)
                .build(),
            ContextDefinition.<GrupoContatoDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(GrupoContatoDTO.CAMPOS.DESCRICAO)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(GrupoContatoDTO::getDescricao)
                .build(),
            ContextDefinition.<GrupoContatoDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(GrupoContatoDTO.CAMPOS.ATIVO)
                    .fieldType(FieldType.BOOLEAN)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(GrupoContatoDTO::getAtivo)
                .build());
    }

}
