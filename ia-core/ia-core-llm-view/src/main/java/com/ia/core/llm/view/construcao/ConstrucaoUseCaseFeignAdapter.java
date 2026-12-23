package com.ia.core.llm.view.construcao;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.llm.service.model.agente.ConstrucaoUseCase;
import com.ia.core.llm.service.model.agente.RequisicaoConstrucaoOntologiaDTO;
import com.ia.core.llm.service.model.agente.ResultadoConstrucaoOntologiaDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada Feign para o {@link ConstrucaoUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see ConstrucaoUseCase
 * @see ConstrucaoClient
 */
@Component
public class ConstrucaoUseCaseFeignAdapter implements ConstrucaoUseCase, ValidationUseCase<ResultadoConstrucaoOntologiaDTO> {

  private final ConstrucaoClient client;

  /**
   * @param client cliente Feign de construção
   */
  public ConstrucaoUseCaseFeignAdapter(ConstrucaoClient client) {
    this.client = client;
  }

  @Override
  public ResultadoConstrucaoOntologiaDTO iniciar(RequisicaoConstrucaoOntologiaDTO requisicao) {
    return client.iniciar(requisicao);
  }

  @Override
  public ResultadoConstrucaoOntologiaDTO conversar(String jobId, String mensagem) {
    return client.conversar(jobId, mensagem);
  }

  @Override
  public ResultadoConstrucaoOntologiaDTO progresso(String jobId) {
    return client.progresso(jobId);
  }

  @Override
  public ResultadoConstrucaoOntologiaDTO resultado(String jobId) {
    return client.resultado(jobId);
  }

  @Override
  public ResultadoConstrucaoOntologiaDTO cancelar(String jobId) {
    return client.cancelar(jobId);
  }

  @Override
  public ResultadoConstrucaoOntologiaDTO save(ResultadoConstrucaoOntologiaDTO toSave) {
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
  public ResultadoConstrucaoOntologiaDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public Page<ResultadoConstrucaoOntologiaDTO> findAll(SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(ResultadoConstrucaoOntologiaDTO dto) {
    return client.validate(dto);
  }
}
