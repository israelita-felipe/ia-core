package com.ia.core.owl.map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLOntology;

import java.util.NoSuchElementException;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OwlAxiomIteratorTest {

  private final OWLDataFactory df = OWLManager.getOWLDataFactory();
  private final OwlAxiomToFatoradoMapper mapper = new OwlAxiomToFatoradoMapper(df);
  private final OWLAxiom axiom = df.getOWLDeclarationAxiom(df.getOWLClass(IRI.create("http://example.com/A")));

  private OWLOntology ontologiaCom(Set<OWLAxiom> axiomas) {
    OWLOntology ontology = mock(OWLOntology.class);
    when(ontology.getAxioms()).thenReturn(axiomas);
    return ontology;
  }

  @Test
  @DisplayName("itera todos os axiomas da ontologia e mapeia cada um")
  void iteraAxiomas() {
    OwlAxiomIterator iterator = new OwlAxiomIterator(ontologiaCom(Set.of(axiom)), mapper);

    assertThat(iterator.hasNext()).isTrue();
    AxiomVectorPair pair = iterator.next();
    assertThat(pair.axiom()).isEqualTo(axiom);
    assertThat(pair.fatoradoVector()).isNotEmpty();
    assertThat(iterator.hasNext()).isFalse();
  }

  @Test
  @DisplayName("next lança NoSuchElementException quando não há mais axiomas")
  void nextSemAxiomas() {
    OwlAxiomIterator iterator = new OwlAxiomIterator(ontologiaCom(Set.of()), mapper);

    assertThat(iterator.hasNext()).isFalse();
    assertThatThrownBy(iterator::next).isInstanceOf(NoSuchElementException.class);
  }

  @Test
  @DisplayName("remove não é suportado")
  void removeNaoSuportado() {
    OwlAxiomIterator iterator = new OwlAxiomIterator(ontologiaCom(Set.of()), mapper);

    assertThatThrownBy(iterator::remove).isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  @DisplayName("construtor rejeita ontologia nula")
  void construtorOntologiaNula() {
    assertThatThrownBy(() -> new OwlAxiomIterator(null, mapper))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  @DisplayName("construtor rejeita mapper nulo")
  void construtorMapperNulo() {
    OWLOntology ontology = ontologiaCom(Set.of());
    assertThatThrownBy(() -> new OwlAxiomIterator(ontology, null))
        .isInstanceOf(NullPointerException.class);
  }
}
