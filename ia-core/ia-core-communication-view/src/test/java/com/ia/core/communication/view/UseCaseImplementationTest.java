package com.ia.core.communication.view;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Garante que os managers da view consomem UseCases em vez de implementa-los.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@DisplayName("Managers da view nao implementam UseCase")
class UseCaseImplementationTest {

  @Test
  void managersNaoDevemImplementarUseCase() {
    JavaClasses classes = new ClassFileImporter().importPackages("com.ia.core.communication.view");

    for (JavaClass classe : classes) {
      if (classe.getSimpleName().endsWith("Manager") && !classe.isInterface()) {
        assertThat(classe.getAllRawInterfaces())
            .as("manager %s", classe.getName())
            .noneMatch(iface -> iface.getSimpleName().endsWith("UseCase"));
      }
    }
  }
}
