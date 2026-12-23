package com.ia.core.llm.view.agente;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.llm.service.model.agente.AgenteDTO;
import com.ia.core.llm.service.model.agente.AgenteUseCase;
import com.ia.core.model.filter.FieldType;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adapter de entrada Feign para o {@link AgenteUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see AgenteUseCase
 * @see AgenteClient
 */
@Component
public class AgenteUseCaseFeignAdapter implements AgenteUseCase, ValidationUseCase<AgenteDTO> {

  private final AgenteClient client;

  /**
   * @param client cliente Feign de agentes
   */
  public AgenteUseCaseFeignAdapter(AgenteClient client) {
    this.client = client;
  }

  @Override
  public Optional<AgenteDTO> findByIdentificador(String identificador) {
    return buscarUm(AgenteDTO.CAMPOS.IDENTIFICADOR, FieldType.STRING, identificador);
  }

  @Override
  public List<AgenteDTO> listAtivos() {
    return client.findAll(filtro(AgenteDTO.CAMPOS.ATIVO, FieldType.BOOLEAN, true)).getContent();
  }

  private Optional<AgenteDTO> buscarUm(String chave, FieldType tipo, Object valor) {
    return client.findAll(filtro(chave, tipo, valor)).getContent().stream().findFirst();
  }

  private SearchRequestDTO filtro(String chave, FieldType tipo, Object valor) {
    SearchRequestDTO search = AgenteDTO.getSearchRequest();
    search.setFilters(List.of(FilterRequestDTO.builder()
        .key(chave)
        .fieldType(tipo)
        .operator(OperatorDTO.EQUAL)
        .value(valor)
        .build()));
    search.setPage(0);
    search.setSize(1);
    return search;
  }

  @Override
  public AgenteDTO save(AgenteDTO toSave) {
    return client.save(toSave);
  }

  @Override
  public void delete(Long id) {
    client.delete(id);
  }

  @Override
  public int count(SearchRequestDTO requestDTO) {
    return client.count(requestDTO);
  }

  @Override
  public AgenteDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<AgenteDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(AgenteDTO dto) {
    return client.validate(dto);
  }
}
