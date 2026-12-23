package com.ia.core.security.service;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Garante que as portas de persistência não dependem de repositórios JPA nem
 * de classes de infraestrutura.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("Portas não dependem de JPA")
class PortAdapterComplianceTest {

  @Test
  void portsNaoDevemDependerDeRepositoriosJpa() {
    JavaClasses classes = new ClassFileImporter()
        .importPackages("com.ia.core.security.service");

    for (JavaClass classe : classes) {
      if (!classe.getPackageName().endsWith(".port") || !classe.isInterface()) {
        continue;
      }
      for (Dependency dependencia : classe.getDirectDependenciesFromSelf()) {
        JavaClass alvo = dependencia.getTargetClass();
        assertThat(alvo.getSimpleName())
            .as("porta %s não deve depender de %s", classe.getName(), alvo.getName())
            .doesNotEndWith("Repository");
        assertThat(alvo.getPackageName()).doesNotStartWith("org.springframework.data");
        assertThat(alvo.getPackageName()).doesNotStartWith("jakarta.persistence");
      }
    }
  }
}
