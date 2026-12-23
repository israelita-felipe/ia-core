package com.ia.core.quartz.service.model.scheduler;

import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.service.usecase.CrudUseCase;

import java.util.List;
import org.quartz.SchedulerException;

/**
 * Interface de Use Case para Scheduler (Agendamento).
 * <p>
 * Define as operações específicas do domínio de agendamento de jobs
 * conforme definido no caso de uso Manter-Scheduler.
 *
 * @author Israel Araújo
 */
public interface SchedulerUseCase extends CrudUseCase<SchedulerConfigDTO> {


    /**
     * Busca jobs ativos.
     *
     * @return lista de jobs ativos
     */
    List<SchedulerConfigDTO> findAtivos();

    /**
     * Verifica atualizações nos jobs.
     *
     * @throws SchedulerException se ocorrer erro no scheduler
     */
    void verificarAtualizacoes() throws SchedulerException;

    /**
     * Inicia todos os jobs ativos no scheduler.
     *
     * @throws SchedulerException se ocorrer erro no scheduler
     */
    void iniciarJobs() throws SchedulerException;

  /**
   * @return classes de job disponíveis por nome
   */
  java.util.Map<String, String> getAvaliableJobClasses();
}
