package com.ia.core.llm.service.acp;

import com.ia.core.llm.service.config.AcpAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Import(AcpAutoConfiguration.class)
public @interface EnableAcp {
}
