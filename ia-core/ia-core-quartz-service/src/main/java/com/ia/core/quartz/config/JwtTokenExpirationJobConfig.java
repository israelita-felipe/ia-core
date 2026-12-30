package com.ia.core.quartz.config;

import com.ia.core.quartz.service.job.JwtTokenExpirationJob;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra o job de expiração de tokens JWT no scheduler Quartz.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Configuration
public class JwtTokenExpirationJobConfig {

    @Bean
    public JobDetail jwtTokenExpirationJobDetail() {
        return JobBuilder.newJob(JwtTokenExpirationJob.class)
                .withIdentity("jwtTokenExpirationJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger jwtTokenExpirationJobTrigger(JobDetail jwtTokenExpirationJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(jwtTokenExpirationJobDetail)
                .withIdentity("jwtTokenExpirationTrigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInMinutes(1)
                        .repeatForever())
                .build();
    }
}
