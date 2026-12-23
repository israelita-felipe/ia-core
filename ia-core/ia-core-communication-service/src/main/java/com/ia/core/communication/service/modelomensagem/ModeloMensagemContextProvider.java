package com.ia.core.communication.service.modelomensagem;

import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemDTO;
import com.ia.core.communication.service.model.modelomensagem.dto.ModeloMensagemTranslator;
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
 * Provider de contexto de autorização para {@code ModeloMensagem}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ModeloMensagemContextProvider extends AbstractContextProvider<ModeloMensagem, ModeloMensagemDTO> {

    public ModeloMensagemContextProvider(BaseEntityRepository<ModeloMensagem> repository, Mapper<ModeloMensagem, ModeloMensagemDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return ModeloMensagemTranslator.MODELO_MENSAGEM;
    }

    @Override
    public List<ContextDefinition<ModeloMensagemDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<ModeloMensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(ModeloMensagemDTO.CAMPOS.NOME)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(ModeloMensagemDTO::getNome)
                .build(),
            ContextDefinition.<ModeloMensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(ModeloMensagemDTO.CAMPOS.DESCRICAO)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(ModeloMensagemDTO::getDescricao)
                .build(),
            ContextDefinition.<ModeloMensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(ModeloMensagemDTO.CAMPOS.TIPO_CANAL)
                    .fieldType(FieldType.ENUM)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(dto -> dto.getTipoCanal() != null ? dto.getTipoCanal().name() : null)
                .build(),
            ContextDefinition.<ModeloMensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(ModeloMensagemDTO.CAMPOS.ATIVO)
                    .fieldType(FieldType.BOOLEAN)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(ModeloMensagemDTO::getAtivo)
                .build());
    }

}
