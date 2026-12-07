package com.ia.core.quartz.service;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.PersistJobDataAfterExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalTime;

/**
 * Job de verificação do scheduler.
 * <p>
 * Job de exemplo que verifica e loga a execução do scheduler.
 * Utiliza as anotações {@link DisallowConcurrentExecution} e {@link PersistJobDataAfterExecution}
 * para controle de concorrência e persistência de dados.
 *
 * @author Israel Araújo
 * @since 1.0
 * @see AbstractJob
 */
public final class JobSchedulerChecker extends AbstractJob {

  private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(JobSchedulerChecker.class);

  @Override
  protected void executeJob(JobExecutionContext context)
    throws JobExecutionException {
    log.info("JobSchedulerChecker executed at {} {}", LocalTime.now(),
             context.getJobDetail().getDescription());
  }

}
