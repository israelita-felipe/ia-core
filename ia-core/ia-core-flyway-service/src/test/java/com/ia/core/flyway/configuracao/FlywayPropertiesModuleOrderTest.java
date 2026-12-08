package com.ia.core.flyway.configuracao;

import com.ia.core.flyway.service.configuracao.FlywayProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlywayPropertiesModuleOrderTest {

    @Test
    void preservesModuleDeclarationOrderWhenBindingConfiguration() {
        Map<String, String> properties = new LinkedHashMap<>();
        properties.put("spring.flyway.modules.llm.module-name", "llm");
        properties.put("spring.flyway.modules.biblia.module-name", "biblia");

        FlywayProperties flywayProperties = new Binder(new MapConfigurationPropertySource(properties))
                .bind("spring.flyway", Bindable.of(FlywayProperties.class))
                .orElseThrow(() -> new IllegalStateException("Flyway properties were not bound"));

        assertEquals(List.of("llm", "biblia"), List.copyOf(flywayProperties.getModules().keySet()));
    }
}
