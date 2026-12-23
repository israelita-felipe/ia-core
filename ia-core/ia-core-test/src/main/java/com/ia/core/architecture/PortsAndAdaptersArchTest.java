package com.ia.core.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * ArchUnit tests for Ports and Adapters (Hexagonal Architecture) compliance.
 *
 * Based on ADR-104 and literature review (arXiv:2512.04273) which demonstrates that
 * without automated architectural linting, 80% of microservices violate Ports and Adapters,
 * creating circular dependencies between Domain and Infrastructure.
 *
 * These tests enforce the dependency inward rule: domain/service depends on ports;
 * infrastructure (JPA, Spring MVC, Vaadin) stays in adapters.
 */
public class PortsAndAdaptersArchTest {

    @Test
    public void services_should_not_depend_on_infrastructure_classes() {
        // Services should not import JPA, Spring MVC, or Vaadin classes directly
        // They should depend on RepositoryPort interfaces instead
        noClasses()
            .that().resideInAPackage("..service..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                "..repository..",  // Spring Data JPA repositories
                "..web..",         // Spring MVC controllers
                "..view..",        // Vaadin views
                "org.springframework.data.jpa..",
                "org.springframework.web..",
                "com.vaadin.."
            )
            .because("Services should depend on RepositoryPort, not JPA repositories directly (ADR-104)")
            .check(importClasses());
    }

    @Test
    public void repository_ports_should_not_depend_on_jpa_implementations() {
        // RepositoryPort interfaces should not depend on JPA implementations
        noClasses()
            .that().haveSimpleNameEndingWith("RepositoryPort")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..repository..")
            .because("RepositoryPort should be agnostic of JPA implementation (ADR-104)")
            .check(importClasses());
    }

    @Test
    public void domain_classes_should_not_depend_on_infrastructure() {
        // Domain entities, DTOs, and value objects should not depend on infrastructure
        noClasses()
            .that().resideInAPackage("..model..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                "org.springframework..",
                "jakarta.persistence..",
                "com.vaadin.."
            )
            .because("Domain should be isolated from infrastructure (ADR-104)")
            .check(importClasses());
    }

    @Test
    public void adapters_should_implement_ports() {
        // JPA adapters should implement RepositoryPort interfaces
        classes()
            .that().haveSimpleNameEndingWith("JpaRepositoryAdapter")
            .should()
            .implement(nomeTerminaCom("RepositoryPort"))
            .because("Adapters must implement the corresponding port (ADR-104)")
            .check(importClasses());
    }

    @Test
    public void use_case_feign_adapters_should_implement_use_cases() {
        // Feign adapters in view should implement UseCase interfaces
        classes()
            .that().haveSimpleNameEndingWith("UseCaseFeignAdapter")
            .should()
            .implement(nomeTerminaCom("UseCase"))
            .because("Feign adapters must implement the corresponding UseCase (ADR-104)")
            .check(importClasses());
    }

    @Test
    public void view_managers_should_not_implement_use_cases() {
        // View managers should consume UseCase via injection, not implement it
        noClasses()
            .that().haveSimpleNameEndingWith("Manager")
            .and().resideInAPackage("..view..")
            .should()
            .implement(nomeTerminaCom("UseCase"))
            .because("View managers should consume UseCase via injection, not implement it (ADR-104)")
            .check(importClasses());
    }

    private JavaClasses importClasses() {
        // Import all classes from ia-core modules
        return new ClassFileImporter()
            .importPackages("com.ia.core");
    }

  private static com.tngtech.archunit.base.DescribedPredicate<com.tngtech.archunit.core.domain.JavaClass>
      nomeTerminaCom(String sufixo) {
    return com.tngtech.archunit.base.DescribedPredicate.describe(
        "nome terminando com " + sufixo,
        classe -> classe.getSimpleName().endsWith(sufixo));
  }
}
