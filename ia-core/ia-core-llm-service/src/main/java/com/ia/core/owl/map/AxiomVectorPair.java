package com.ia.core.owl.map;

import com.ia.core.nlp.model.Node;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.List;

/**
 * Par contendo um axioma OWL e sua representação matricial fatorada.
 *
 * <p>Cada instância representa um par {@code (axioma, vetorFatorado)}
 * onde o vetor é a lista de fatores matriciais resultante da conversão
 * do axioma via {@link OwlAxiomToFatoradoMapper}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public record AxiomVectorPair(
        OWLAxiom axiom,
        List<Node> fatoradoVector
) {}
