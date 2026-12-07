package com.ia.core.quartz.config;

import com.ia.core.quartz.service.AbstractJob;
import org.junit.jupiter.api.Test;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.impl.JobDetailImpl;
import org.quartz.impl.triggers.SimpleTriggerImpl;
import org.quartz.spi.TriggerFiredBundle;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertSame;

class CoreSpringBeanJobFactoryTest {

    @Test
    void createsConstructorInjectedJobThroughQuartzFactory() throws Exception {
        TestDependency dependency = new TestDependency();
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(TestDependency.class, () -> dependency);
            context.refresh();

            ExposedCoreSpringBeanJobFactory factory = new ExposedCoreSpringBeanJobFactory();
            factory.setApplicationContext(context);

            JobDetail jobDetail = new JobDetailImpl("constructor-job", ConstructorInjectedJob.class);
            SimpleTriggerImpl trigger = new SimpleTriggerImpl("constructor-trigger");
            TriggerFiredBundle bundle = new TriggerFiredBundle(
                    jobDetail, trigger, null, false, null, null, null, null);

            ConstructorInjectedJob job = (ConstructorInjectedJob) factory.create(bundle);

            assertSame(dependency, job.dependency);
        }
    }

    private static class ExposedCoreSpringBeanJobFactory extends CoreSpringBeanJobFactory {
        Object create(TriggerFiredBundle bundle) throws Exception {
            return createJobInstance(bundle);
        }
    }

    public static class ConstructorInjectedJob extends AbstractJob {
        private final TestDependency dependency;

        public ConstructorInjectedJob(TestDependency dependency) {
            this.dependency = dependency;
        }

        @Override
        protected void executeJob(JobExecutionContext context) throws JobExecutionException {
        }
    }

    private static class TestDependency {
    }
}
