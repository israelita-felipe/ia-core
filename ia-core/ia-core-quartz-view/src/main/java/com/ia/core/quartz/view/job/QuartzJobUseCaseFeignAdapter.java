package com.ia.core.quartz.view.job;

import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.quartz.service.model.job.QuartzJobUseCase;
import com.ia.core.quartz.service.model.job.dto.QuartzJobDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobInstanceDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobTriggerDTO;
import java.util.Collection;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adapter de entrada Feign para o {@link QuartzJobUseCase}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 * @see QuartzJobUseCase
 */
@Component
public class QuartzJobUseCaseFeignAdapter implements QuartzJobUseCase, ValidationUseCase<QuartzJobDTO> {

  private final QuartzJobClient client;

  /**
   * @param client cliente Feign de jobs do Quartz
   */
  public QuartzJobUseCaseFeignAdapter(QuartzJobClient client) {
    this.client = client;
  }

  @Override
  public List<QuartzJobDTO> findAllJobs() {
    return client.findAllJobs();
  }

  @Override
  public QuartzJobDTO findJob(String jobName, String jobGroup) {
    return client.findJob(jobName, jobGroup);
  }

  @Override
  public boolean pauseJob(String jobName, String jobGroup) throws SchedulerException {
    return Boolean.TRUE.equals(client.pauseJob(jobName, jobGroup));
  }

  @Override
  public boolean resumeJob(String jobName, String jobGroup) throws SchedulerException {
    return Boolean.TRUE.equals(client.resumeJob(jobName, jobGroup));
  }

  @Override
  public boolean deleteJob(String jobName, String jobGroup) throws SchedulerException {
    return Boolean.TRUE.equals(client.deleteJob(jobName, jobGroup));
  }

  @Override
  public boolean triggerJob(String jobName, String jobGroup) throws SchedulerException {
    return Boolean.TRUE.equals(client.triggerJob(jobName, jobGroup));
  }

  @Override
  public List<QuartzJobTriggerDTO> findTriggersOfJob(String jobName, String jobGroup) {
    return client.findTriggersOfJob(jobName, jobGroup);
  }

  @Override
  public List<QuartzJobInstanceDTO> findCurrentlyExecutingJobs() {
    return client.findCurrentlyExecutingJobs();
  }

  @Override
  public boolean pauseTrigger(String triggerName, String triggerGroup) {
    return Boolean.TRUE.equals(client.pauseTrigger(triggerName, triggerGroup));
  }

  @Override
  public boolean resumeTrigger(String triggerName, String triggerGroup) {
    return Boolean.TRUE.equals(client.resumeTrigger(triggerName, triggerGroup));
  }

  @Override
  public Collection<String> validate(QuartzJobDTO dto) {
    return client.validate(dto);
  }
}
