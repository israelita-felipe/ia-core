package com.ia.core.communication.service.contatomensagem;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemTranslator;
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
 * Provider de contexto de autorização para {@code ContatoMensagem}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class ContatoMensagemContextProvider extends AbstractContextProvider<ContatoMensagem, ContatoMensagemDTO> {

    public ContatoMensagemContextProvider(BaseEntityRepository<ContatoMensagem> repository, Mapper<ContatoMensagem, ContatoMensagemDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return ContatoMensagemTranslator.CONTATO_MENSAGEM;
    }

    @Override
    public List<ContextDefinition<ContatoMensagemDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<ContatoMensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(ContatoMensagemDTO.CAMPOS.TELEFONE)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(ContatoMensagemDTO::getTelefone)
                .build(),
            ContextDefinition.<ContatoMensagemDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(ContatoMensagemDTO.CAMPOS.NOME)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(ContatoMensagemDTO::getNome)
                .build());
    }

}
