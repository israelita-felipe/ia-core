package com.ia.core.owl.map;

import com.ia.core.nlp.model.Node;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLOntology;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Iterador lazy sobre axiomas de uma ontologia OWL.
 *
 * <p>Carrega uma ontologia e permite iterar sobre seus axiomas um por um,
 * retornando um par {@link AxiomVectorPair} contendo o axioma original e
 * sua representação matricial fatorada. A conversão é feita sob demanda
 * (lazy), ou seja, apenas quando {@link #next()} é chamado.
 *
 * <p>Exemplo de uso:
 * <pre>
 *   OWLOntology ontology = ...; // ontologia carregada
 *   OWLDataFactory df = ontology.getOWLOntologyManager().getOWLDataFactory();
 *   OwlAxiomToFatoradoMapper mapper = new OwlAxiomToFatoradoMapper(df);
 *   OwlAxiomIterator iterator = new OwlAxiomIterator(ontology, mapper);
 *   while (iterator.hasNext()) {
 *       AxiomVectorPair pair = iterator.next();
 *       System.out.println("Axioma: " + pair.axiom());
 *       System.out.println("Fatorado: " + pair.fatoradoVector());
 *   }
 * </pre>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class OwlAxiomIterator implements Iterator<AxiomVectorPair> {

  private final Iterator<OWLAxiom> axiomIterator;
  private final OwlAxiomToFatoradoMapper mapper;
  private AxiomVectorPair nextPair;
  private boolean nextComputed = false;

  /**
   * Constrói o iterador sobre os axiomas de uma ontologia OWL.
   *
   * @param ontology ontologia OWL cujos axiomas serão iterados (não pode ser null)
   * @param mapper mapeador de axiomas para notação matricial fatorada (não pode ser null)
   */
  public OwlAxiomIterator(OWLOntology ontology, OwlAxiomToFatoradoMapper mapper) {
    Objects.requireNonNull(ontology, "ontology cannot be null");
    Objects.requireNonNull(mapper, "mapper cannot be null");
    this.axiomIterator = ontology.getAxioms().iterator();
    this.mapper = mapper;
  }

  /**
   * Verifica se existe o próximo axioma na ontologia.
   *
   * @return {@code true} se há mais axiomas, {@code false} caso contrário
   */
  @Override
  public boolean hasNext() {
    if (!nextComputed) {
      if (axiomIterator.hasNext()) {
        OWLAxiom axiom = axiomIterator.next();
        java.util.List<Node> fatorado = mapper.fromAxiomImplication(axiom);
        nextPair = new AxiomVectorPair(axiom, fatorado);
        nextComputed = true;
      }
    }
    return nextComputed;
  }

  /**
   * Retorna o próximo par (axioma, vetor matricial fatorado).
   *
   * @return o próximo {@link AxiomVectorPair}
   * @throws NoSuchElementException se não houver mais axiomas
   */
  @Override
  public AxiomVectorPair next() {
    if (!hasNext()) {
      throw new NoSuchElementException("Não há mais axiomas na ontologia");
    }
    nextComputed = false;
    return nextPair;
  }

  /**
   * Remove o elemento atual do iterador subjacente.
   * <p>Não suportado nesta implementação.
   *
   * @throws UnsupportedOperationException sempre
   */
  @Override
  public void remove() {
    throw new UnsupportedOperationException("Remove não suportado");
  }
}
