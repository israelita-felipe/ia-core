package com.ia.core.communication.service;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Garante a regra de dependencia inward: services nao dependem de Vaadin
 * (infraestrutura de view).
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("Dependencia inward dos services")
class ArchitectureDependencyTest {

  @Test
  void servicesNaoDevemDependerDeVaadin() {
    JavaClasses classes = new ClassFileImporter().importPackages("com.ia.core.communication.service");

    for (JavaClass classe : classes) {
      if (!classe.getSimpleName().endsWith("Service")) {
        continue;
      }
      for (Dependency dependencia : classe.getDirectDependenciesFromSelf()) {
        assertThat(dependencia.getTargetClass().getPackageName())
            .as("service %s nao deve depender de %s", classe.getName(),
                dependencia.getTargetClass().getName())
            .doesNotStartWith("com.vaadin");
      }
    }
  }
}
