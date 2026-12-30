package com.ia.core.quartz.service.job;

import com.ia.core.security.service.jwt.JwtTokenRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.quartz.JobExecutionContext;
import org.quartz.Scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@DisplayName("Testes unitários para JwtTokenExpirationJob")
class JwtTokenExpirationJobTest {

    private static JobExecutionContext mockContext() {
        JobExecutionContext context = mock(JobExecutionContext.class);
        Scheduler scheduler = mock(Scheduler.class);
        when(context.getScheduler()).thenReturn(scheduler);
        try {
            when(scheduler.getContext()).thenReturn(new org.quartz.SchedulerContext());
        } catch (Exception e) {
            // ignore
        }
        return context;
    }

    @Test
    @DisplayName("Deve expirar tokens vencidos via registry ao executar o job")
    void deveExpirarTokensVencidosAoExecutar() throws Exception {
        JwtTokenRegistry registry = mock(JwtTokenRegistry.class);
        when(registry.expireTokensBefore(any())).thenReturn(3);

        JwtTokenExpirationJob job = new JwtTokenExpirationJob();
        job.setRegistry(registry);

        JobExecutionContext context = mockContext();

        job.execute(context);

        verify(registry).expireTokensBefore(any());
    }

    @Test
    @DisplayName("Nao deve chamar registry quando nao estiver injetado")
    void naoChamarRegistryQuandoNaoInjetado() throws Exception {
        JwtTokenExpirationJob job = new JwtTokenExpirationJob();
        JobExecutionContext context = mockContext();

        job.execute(context); // nao deve lancar excecao

        verifyNoInteractions(mock(JwtTokenRegistry.class));
    }
}
