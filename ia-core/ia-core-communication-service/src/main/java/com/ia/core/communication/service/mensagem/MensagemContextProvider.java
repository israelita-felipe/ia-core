package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.model.filter.FieldType;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.model.mensagem.dto.MensagemTranslator;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provider de contexto de autorização para {@code Mensagem}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class MensagemContextProvider extends AbstractContextProvider<Mensagem, MensagemDTO> {

    public MensagemContextProvider(BaseEntityRepository<Mensagem> repository, Mapper<Mensagem, MensagemDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return MensagemTranslator.MENSAGEM;
    }

    @Override
    public List<ContextDefinition<MensagemDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<MensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(MensagemDTO.CAMPOS.TELEFONE_DESTINATARIO)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(MensagemDTO::getTelefoneDestinatario)
                .build(),
            ContextDefinition.<MensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(MensagemDTO.CAMPOS.NOME_DESTINATARIO)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(MensagemDTO::getNomeDestinatario)
                .build(),
            ContextDefinition.<MensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(MensagemDTO.CAMPOS.TIPO_CANAL)
                    .fieldType(FieldType.ENUM)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(dto -> dto.getTipoCanal() != null ? dto.getTipoCanal().name() : null)
                .build(),
            ContextDefinition.<MensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(MensagemDTO.CAMPOS.STATUS_MENSAGEM)
                    .fieldType(FieldType.ENUM)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(dto -> dto.getStatusMensagem() != null ? dto.getStatusMensagem().name() : null)
                .build(),
            ContextDefinition.<MensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(MensagemDTO.CAMPOS.ID_EXTERNO)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(MensagemDTO::getIdExterno)
                .build());
    }

}
