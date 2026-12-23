package com.ia.core.owl.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenlletReasonerServiceTest {

  private final OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
  private final OWLDataFactory df = manager.getOWLDataFactory();
  private final DefaultOwlService owlService = new DefaultOwlService();

  private OWLClass cls(String nome) {
    return df.getOWLClass(IRI.create("http://example.com/" + nome));
  }

  private OWLOntology ontologiaConsistenteComHierarquia() throws Exception {
    OWLOntology ontology = manager.createOntology();
    manager.addAxiom(ontology, df.getOWLSubClassOfAxiom(cls("Gato"), cls("Animal")));
    manager.addAxiom(ontology, df.getOWLDeclarationAxiom(cls("Animal")));
    return ontology;
  }

  private OWLOntology ontologiaInconsistente() throws Exception {
    OWLOntology ontology = manager.createOntology();
    OWLClass a = cls("A");
    OWLClass b = cls("B");
    OWLNamedIndividual x = df.getOWLNamedIndividual(IRI.create("http://example.com/x"));
    manager.addAxiom(ontology, df.getOWLDisjointClassesAxiom(a, b));
    manager.addAxiom(ontology, df.getOWLClassAssertionAxiom(a, x));
    manager.addAxiom(ontology, df.getOWLClassAssertionAxiom(b, x));
    return ontology;
  }

  private OWLOntology ontologiaComClasseInsatisfativel() throws Exception {
    OWLOntology ontology = manager.createOntology();
    OWLClass a = cls("A");
    OWLClass b = cls("B");
    manager.addAxiom(ontology, df.getOWLSubClassOfAxiom(a, b));
    manager.addAxiom(ontology, df.getOWLSubClassOfAxiom(a, df.getOWLObjectComplementOf(b)));
    return ontology;
  }

  @Test
  @DisplayName("construtor rejeita owlService nulo")
  void construtorRejeitaServicoNulo() {
    assertThatThrownBy(() -> new OpenlletReasonerService(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  @DisplayName("refreshReasoner rejeita ontologia nula")
  void refreshRejeitaOntologiaNula() {
    OpenlletReasonerService service = new OpenlletReasonerService(owlService);
    assertThatThrownBy(() -> service.refreshReasoner(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  @DisplayName("sem reasoner carregado as operações lançam IllegalStateException")
  void semReasonerCarregado() throws Exception {
    OpenlletReasonerService service = new OpenlletReasonerService(owlService);

    assertThatThrownBy(service::isConsistent).isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(service::getUnsatisfiableClasses).isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(service::classify).isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> service.detectInconsistencies(manager.createOntology()))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> service.performInferences(manager.createOntology()))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("Reasoner not loaded");
    assertThat(service.getReasoner()).isNull();
  }

  @Test
  @DisplayName("refreshReasoner carrega a ontologia e expõe inferências e geradores padrão")
  void refreshCarregaOntologia() throws Exception {
    OpenlletReasonerService service = new OpenlletReasonerService(owlService);
    service.refreshReasoner(ontologiaConsistenteComHierarquia());

    assertThat(service.isConsistent()).isTrue();
    assertThat(service.getReasoner()).isNotNull();
    assertThat(service.getInferenceTypes()).isNotEmpty();
    assertThat(service.getAxiomGenerators()).isNotEmpty();
    assertThat(service.getUnsatisfiableClasses()).isEmpty();

    service.classify();
    assertThat(service.performInferences(manager.getOntologies().iterator().next())).isNotEmpty();
    assertThat(service.detectInconsistencies(manager.getOntologies().iterator().next())).isEmpty();

    service.dispose();
    assertThat(service.getReasoner()).isNull();
  }

  @Test
  @DisplayName("detecta inconsistência global")
  void detectaInconsistenciaGlobal() throws Exception {
    OpenlletReasonerService service = new OpenlletReasonerService(owlService);
    OWLOntology ontology = ontologiaInconsistente();
    service.refreshReasoner(ontology);

    assertThat(service.isConsistent()).isFalse();
    List<String> inconsistencias = service.detectInconsistencies(ontology);
    assertThat(inconsistencias).anyMatch(m -> m.contains("inconsistente"));

    assertThatThrownBy(() -> service.performInferences(ontology))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("inconsistente");
  }

  @Test
  @DisplayName("detecta classe insatisfatível")
  void detectaClasseInsatisfativel() throws Exception {
    OpenlletReasonerService service = new OpenlletReasonerService(owlService);
    service.refreshReasoner(ontologiaComClasseInsatisfativel());

    assertThat(service.getUnsatisfiableClasses()).isNotEmpty();
    assertThat(service.isConsistent()).isTrue();
  }
}
