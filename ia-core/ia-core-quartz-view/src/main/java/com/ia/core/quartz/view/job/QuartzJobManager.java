package com.ia.core.quartz.view.job;

import com.ia.core.quartz.service.model.job.QuartzJobUseCase;
import com.ia.core.quartz.service.model.job.dto.QuartzJobDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobInstanceDTO;
import com.ia.core.quartz.service.model.job.dto.QuartzJobTriggerDTO;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigTranslator;
import com.ia.core.security.view.manager.DefaultSecuredViewBaseManager;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Manager para operações de Jobs do Quartz.
 *
 * @author Israel Araújo
 */

@Service
public class QuartzJobManager
  extends DefaultSecuredViewBaseManager<QuartzJobDTO> {

  /**
   * @param config Configuração do manager
   */
  public QuartzJobManager(QuartzJobManagerConfig config) {
    super(config);
  }

  @Override
  public String getFunctionalityTypeName() {
    return SchedulerConfigTranslator.SCHEDULER_CONFIG;
  }

  @Override
  public QuartzJobUseCase getUseCase() {
    return (QuartzJobUseCase) super.getUseCase();
  }

  /**
   * Lista todos os jobs do scheduler.
   *
   * @return Lista de jobs
   */
  public List<QuartzJobDTO> findAllJobs() {
    return getUseCase().findAllJobs();
  }

  /**
   * Busca um job específico.
   *
   * @param jobName  Nome do job
   * @param jobGroup Grupo do job
   * @return Job encontrado
   */
  public QuartzJobDTO findJob(String jobName, String jobGroup) {
    return getUseCase().findJob(jobName, jobGroup);
  }

  /**
   * Pausa um job.
   *
   * @param jobName  Nome do job
   * @param jobGroup Grupo do job
   * @return true se pausado com sucesso
   */
  public boolean pauseJob(String jobName, String jobGroup) {
    return execute(() -> getUseCase().pauseJob(jobName, jobGroup));
  }

  /**
   * Resume um job pausado.
   *
   * @param jobName  Nome do job
   * @param jobGroup Grupo do job
   * @return true se resumido com sucesso
   */
  public boolean resumeJob(String jobName, String jobGroup) {
    return execute(() -> getUseCase().resumeJob(jobName, jobGroup));
  }

  /**
   * Remove um job.
   *
   * @param jobName  Nome do job
   * @param jobGroup Grupo do job
   * @return true se removido com sucesso
   */
  public boolean deleteJob(String jobName, String jobGroup) {
    return execute(() -> getUseCase().deleteJob(jobName, jobGroup));
  }

  /**
   * Dispara um job para execução imediata.
   *
   * @param jobName  Nome do job
   * @param jobGroup Grupo do job
   * @return true se disparado com sucesso
   */
  public boolean triggerJob(String jobName, String jobGroup) {
    return execute(() -> getUseCase().triggerJob(jobName, jobGroup));
  }

  /**
   * Lista os triggers de um job.
   *
   * @param jobName  Nome do job
   * @param jobGroup Grupo do job
   * @return Lista de triggers
   */
  public List<QuartzJobTriggerDTO> findTriggersOfJob(String jobName,
                                                     String jobGroup) {
    return getUseCase().findTriggersOfJob(jobName, jobGroup);
  }

  /**
   * Lista os jobs em execução.
   *
   * @return Lista de jobs em execução
   */
  public List<QuartzJobInstanceDTO> findCurrentlyExecutingJobs() {
    return getUseCase().findCurrentlyExecutingJobs();
  }

  /**
   * Pausa um trigger.
   *
   * @param triggerName  Nome do trigger
   * @param triggerGroup Grupo do trigger
   * @return true se pausado com sucesso
   */
  public boolean pauseTrigger(String triggerName, String triggerGroup) {
    return getUseCase().pauseTrigger(triggerName, triggerGroup);
  }

  /**
   * Resume um trigger.
   *
   * @param triggerName  Nome do trigger
   * @param triggerGroup Grupo do trigger
   * @return true se resumido com sucesso
   */
  public boolean resumeTrigger(String triggerName, String triggerGroup) {
    return getUseCase().resumeTrigger(triggerName, triggerGroup);
  }

  /**
   * Executa uma operação do scheduler convertendo a exceção marcada em erro de
   * estado.
   *
   * @param operation operação a ser executada
   * @return resultado da operação
   */
  private boolean execute(JobOperation operation) {
    try {
      return operation.execute();
    } catch (SchedulerException e) {
      throw new IllegalStateException("Erro ao operar o job do Quartz", e);
    }
  }

  /**
   * Operação do scheduler que pode lançar {@link SchedulerException}.
   */
  @FunctionalInterface
  private interface JobOperation {
    /**
     * @return resultado da operação
     * @throws SchedulerException em caso de erro do scheduler
     */
    boolean execute() throws SchedulerException;
  }
}
