package com.ia.core.quartz.view.quartz;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.service.model.scheduler.SchedulerUseCase;
import java.util.Collection;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Adapter de entrada Feign para o {@link SchedulerUseCase}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see SchedulerUseCase
 * @see QuartzClient
 */
@Component
public class SchedulerUseCaseFeignAdapter implements SchedulerUseCase, ValidationUseCase<SchedulerConfigDTO> {

  private final QuartzClient client;

  /**
   * @param client cliente Feign do Quartz
   */
  public SchedulerUseCaseFeignAdapter(QuartzClient client) {
    this.client = client;
  }

  @Override
  public List<SchedulerConfigDTO> findAtivos() {
    return client.findAtivos();
  }

  @Override
  public void verificarAtualizacoes() throws SchedulerException {
    client.verificarAtualizacoes();
  }

  @Override
  public void iniciarJobs() throws SchedulerException {
    client.iniciarJobs();
  }

  @Override
  public Map<String, String> getAvaliableJobClasses() {
    return client.getAvaliableJobClasses();
  }

  @Override
  public SchedulerConfigDTO save(SchedulerConfigDTO toSave) {
    return client.save(toSave);
  }

  @Override
  public void delete(Long id) {
    client.delete(id);
  }

  @Override
  public int count(com.ia.core.service.dto.request.SearchRequestDTO requestDTO) {
    return client.count(requestDTO);
  }

  @Override
  public SchedulerConfigDTO find(Long id) {
    return client.find(id);
  }

  @Override
  public org.springframework.data.domain.Page<SchedulerConfigDTO> findAll(
      com.ia.core.service.dto.request.SearchRequestDTO requestDTO) {
    return client.findAll(requestDTO);
  }

  @Override
  public Collection<String> validate(SchedulerConfigDTO dto) {
    return client.validate(dto);
  }
}
