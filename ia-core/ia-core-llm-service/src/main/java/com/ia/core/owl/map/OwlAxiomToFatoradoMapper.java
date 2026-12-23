package com.ia.core.owl.map;

import com.ia.core.nlp.model.Node;
import com.ia.core.nlp.model.NodeCreator;
import com.ia.core.nlp.model.NodeOperator;
import org.semanticweb.owlapi.model.OWLAnnotationAssertionAxiom;
import org.semanticweb.owlapi.model.OWLAnnotationPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLAnnotationPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLAxiomVisitorEx;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassAssertionAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLDataPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLDataPropertyExpression;
import org.semanticweb.owlapi.model.OWLDataPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLDatatypeDefinitionAxiom;
import org.semanticweb.owlapi.model.OWLDeclarationAxiom;
import org.semanticweb.owlapi.model.OWLDifferentIndividualsAxiom;
import org.semanticweb.owlapi.model.OWLDisjointClassesAxiom;
import org.semanticweb.owlapi.model.OWLDisjointDataPropertiesAxiom;
import org.semanticweb.owlapi.model.OWLDisjointUnionAxiom;
import org.semanticweb.owlapi.model.OWLEquivalentClassesAxiom;
import org.semanticweb.owlapi.model.OWLFunctionalDataPropertyAxiom;
import org.semanticweb.owlapi.model.OWLFunctionalObjectPropertyAxiom;
import org.semanticweb.owlapi.model.OWLHasKeyAxiom;
import org.semanticweb.owlapi.model.OWLIndividual;
import org.semanticweb.owlapi.model.OWLInverseFunctionalObjectPropertyAxiom;
import org.semanticweb.owlapi.model.OWLInverseObjectPropertiesAxiom;
import org.semanticweb.owlapi.model.OWLIrreflexiveObjectPropertyAxiom;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLNegativeDataPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLNegativeObjectPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLObjectAllValuesFrom;
import org.semanticweb.owlapi.model.OWLObjectComplementOf;
import org.semanticweb.owlapi.model.OWLObjectHasSelf;
import org.semanticweb.owlapi.model.OWLObjectIntersectionOf;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLObjectPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyExpression;
import org.semanticweb.owlapi.model.OWLObjectPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLObjectSomeValuesFrom;
import org.semanticweb.owlapi.model.OWLReflexiveObjectPropertyAxiom;
import org.semanticweb.owlapi.model.OWLSameIndividualAxiom;
import org.semanticweb.owlapi.model.OWLSubAnnotationPropertyOfAxiom;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;
import org.semanticweb.owlapi.model.OWLSubDataPropertyOfAxiom;
import org.semanticweb.owlapi.model.OWLSubObjectPropertyOfAxiom;
import org.semanticweb.owlapi.model.OWLSubPropertyChainOfAxiom;
import org.semanticweb.owlapi.model.OWLSymmetricObjectPropertyAxiom;
import org.semanticweb.owlapi.model.OWLTransitiveObjectPropertyAxiom;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapeador de axiomas OWL 2 DL para notação matricial fatorada.
 *
 * <p>Converte cada construtor OWL 2 DL em sua representação de vetores
 * matriciais fatorados sobre nós {@link Node[g, a, t, c]}, seguindo os
 * preceitos:
 * <ul>
 *   <li>{@code ^} (AND/conjunção) → multiplicação matricial {@code M₁ × M₂}</li>
 *   <li>{@code v} (OR/disjunção) → lista/cláusula de fatores {@code [M₁, M₂, ...]}</li>
 *   <li>{@code ~} (NOT/negação) → negação de nó {@code -M}</li>
 *   <li>{@code ->} (implicação) → cláusula {@code [-M_A, M_B]} onde {@code A -> B ≡ ~A v B}</li>
 * </ul>
 *
 * <p>Cada entidade (classe, propriedade, indivíduo) é representada por TODOS
 * os nós gerados por {@link NodeCreator#fromWordImplication(String)}, não apenas
 * um único nó. Cada nó da palavra é um fator separado na lista de disjunção,
 * e cada combinação de nós é representada como um produto matricial separado.
 *
 * @author DevAssist
 * @since 1.0.0
 */
public class OwlAxiomToFatoradoMapper {

    /** Nó identidade para uso como ⊤ (topo/verdadeiro universal). */
    private static final Node IDENTITY = NodeOperator.IDENTITY;

    /** Nó variável existencial (representa "existe algum indivíduo não especificado"). */
    private static final Node EXISTENTIAL_VAR = Node.existentialVariable();

    /** Cache de nós por IRI para evitar recriação. */
    private final Map<String, List<Node>> nodeCache = new HashMap<>();

    private final OWLDataFactory dataFactory;

    /**
     * Constrói o mapeador com a fábrica de dados OWL fornecida.
     *
     * @param dataFactory fábrica de dados OWL (não pode ser null)
     */
    public OwlAxiomToFatoradoMapper(OWLDataFactory dataFactory) {
        this.dataFactory = Objects.requireNonNull(dataFactory, "dataFactory cannot be null");
    }

    /**
     * Converte um axioma OWL 2 DL para sua forma matricial fatorada.
     *
     * <p>Cada elemento da lista retornada é um fator da disjunção (cláusula).
     * A lista representa a disjunção {@code v} entre seus elementos.
     * Cada elemento é um nó simples ou um produto matricial
     * (conjunção {@code ^} entre nós).
     *
     * @param axiom axioma OWL 2 DL (não pode ser null)
     * @return lista de fatores matriciais representando o axioma
     * @throws IllegalArgumentException se o axioma for null
     * @throws UnsupportedOperationException se o tipo de axioma não for suportado
     */
    public List<Node> fromAxiomImplication(OWLAxiom axiom) {
        Objects.requireNonNull(axiom, "axiom cannot be null");
        return axiom.accept(new OwlAxiomToFatoradoVisitorEx());
    }

    // ========================================================================
    // Conversão de expressões de classe para listas de nós
    // ========================================================================

    /**
     * Converte uma expressão de classe OWL para uma lista de nós matriciais.
     *
     * <p>Para classes nomeadas, retorna TODOS os nós gerados por
     * {@link NodeCreator#fromWordImplication(String)}.
     * Para expressões complexas, decompõe recursivamente.
     *
     * @param expression expressão de classe OWL (não pode ser null)
     * @return lista de nós matriciais representando a expressão
     * @throws UnsupportedOperationException se o tipo de expressão não for suportado
     */
    private List<Node> classExpressionToNodes(OWLClassExpression expression) {
        Objects.requireNonNull(expression, "expression cannot be null");

        if (expression.isOWLThing()) {
            return Collections.singletonList(IDENTITY);
        }
        if (expression.isOWLNothing()) {
            return Collections.singletonList(IDENTITY.negate());
        }

        switch (expression.getClassExpressionType()) {
            case OWL_CLASS:
                return getOrCreateNodes(expression.asOWLClass().getIRI().toString());
            case OBJECT_COMPLEMENT_OF:
                return classExpressionToNodes(
                        ((OWLObjectComplementOf) expression).getOperand())
                        .stream()
                        .map(Node::negate)
                        .collect(Collectors.toList());
            case OBJECT_INTERSECTION_OF:
                return intersectionToNodes((OWLObjectIntersectionOf) expression);
            case OBJECT_UNION_OF:
                throw new UnsupportedOperationException(
                        "ObjectUnionOf deve ser tratado via unionToList()");
            case OBJECT_SOME_VALUES_FROM:
                return someValuesFromToNodes((OWLObjectSomeValuesFrom) expression);
            case OBJECT_ALL_VALUES_FROM:
                return allValuesFromToNodes((OWLObjectAllValuesFrom) expression);
            case OBJECT_ONE_OF:
                throw new UnsupportedOperationException(
                        "ObjectOneOf deve ser tratado via oneOfToList()");
            case OBJECT_HAS_SELF:
                return Collections.singletonList(propertyToNode(((OWLObjectHasSelf) expression).getProperty()));
            case OBJECT_MIN_CARDINALITY:
            case OBJECT_MAX_CARDINALITY:
            case OBJECT_EXACT_CARDINALITY:
            case DATA_EXACT_CARDINALITY:
            case DATA_MAX_CARDINALITY:
            case DATA_MIN_CARDINALITY:
            case DATA_SOME_VALUES_FROM:
            case DATA_ALL_VALUES_FROM:
            case DATA_HAS_VALUE:
            case OBJECT_HAS_VALUE:
            default:
                throw new UnsupportedOperationException(
                        "Expressão de classe não suportada: " + expression.getClassExpressionType());
        }
    }

    /**
     * Converte uma interseção de expressões de classe em uma lista de nós.
     *
     * <p>{@code C₁ ^ C₂ ^ ... ^ Cₙ} → produto cartesiano de todos os nós de cada
     * expressão, multiplicados matricialmente.
     */
    private List<Node> intersectionToNodes(OWLObjectIntersectionOf intersection) {
        List<OWLClassExpression> operands = new ArrayList<>(intersection.getOperands());
        if (operands.isEmpty()) {
            return Collections.singletonList(IDENTITY);
        }

        List<List<Node>> allNodesList = new ArrayList<>();
        for (OWLClassExpression operand : operands) {
            allNodesList.add(classExpressionToNodes(operand));
        }

        return cartesianProduct(allNodesList);
    }

    /**
     * Converte uma restrição existencial em uma lista de nós.
     *
     * <p>{@code ∃R.C} → {@code M_R × M_∃ × M_C} (produto cartesiano de todos os nós)
     */
    private List<Node> someValuesFromToNodes(OWLObjectSomeValuesFrom expression) {
        List<Node> propNodeList = propertyToNodes(expression.getProperty());
        List<Node> fillerNodeList = classExpressionToNodes(expression.getFiller());

        List<List<Node>> operands = new ArrayList<>();
        operands.add(propNodeList);
        operands.add(Collections.singletonList(EXISTENTIAL_VAR));
        operands.add(fillerNodeList);

        return cartesianProduct(operands);
    }

    /**
     * Converte uma restrição universal em uma lista de nós.
     *
     * <p>{@code ∀R.C} ≡ ¬M_R v M_C → todos os nós de R negados + todos os nós de C positivos
     */
    private List<Node> allValuesFromToNodes(OWLObjectAllValuesFrom expression) {
        List<Node> propNodes = propertyToNodes(expression.getProperty());
        List<Node> fillerNodes = classExpressionToNodes(expression.getFiller());

        List<Node> result = new ArrayList<>();
        for (Node p : propNodes) {
            result.add(p.negate());
        }
        result.addAll(fillerNodes);
        return result;
    }

    /**
     * Converte uma propriedade de objeto em uma lista de nós (todos nós da palavra).
     */
    private List<Node> propertyToNodes(OWLObjectPropertyExpression property) {
        if (property instanceof OWLObjectProperty namedProp) {
            return getOrCreateNodes(namedProp.getIRI().toString());
        }
        // Propriedade anônima: retornar identidade
        return Collections.singletonList(IDENTITY);
    }

    /**
     * Converte uma expressão de classe OWL em um nó matricial (primeiro nó).
     *
     * <p>Usa {@link #classExpressionToNodes(OWLClassExpression)} e retorna o
     * primeiro nó da lista, ou {@link #IDENTITY} se a lista estiver vazia.
     *
     * @param expression expressão de classe OWL (não pode ser null)
     * @return primeiro nó matricial representando a expressão
     */
    private Node classExpressionToNode(OWLClassExpression expression) {
        List<Node> nodes = classExpressionToNodes(expression);
        if (nodes.isEmpty()) {
            return IDENTITY;
        }
        return nodes.get(0);
    }

    // ========================================================================
    // Busca/criação de nós por IRI
    // ========================================================================

    /**
     * Busca ou cria todos os nós para o IRI informado, usando cache.
     * Extrai o nome local do IRI (parte após o último '#' ou '/').
     * Usa NodeCreator.fromWordImplication para gerar TODOS os nós da palavra.
     */
    private List<Node> getOrCreateNodes(String iri) {
        String localName = iri;
        int hash = iri.lastIndexOf('#');
        if (hash >= 0) {
            localName = iri.substring(hash + 1);
        } else {
            int slash = iri.lastIndexOf('/');
            if (slash >= 0) {
                localName = iri.substring(slash + 1);
            }
        }
        return nodeCache.computeIfAbsent(localName, key -> {
            Node[] nodes = NodeCreator.fromWordImplication(key);
            List<Node> result = new ArrayList<>();
            Collections.addAll(result, nodes);
            return result;
        });
    }

    /**
     * Busca ou cria nós para o IRI informado, retornando o primeiro nó.
     *
     * @param iri IRI da entidade (não pode ser null ou vazio)
     * @return primeiro nó matricial representando a entidade
     */
    private Node getOrCreateNode(String iri) {
        List<Node> nodes = getOrCreateNodes(iri);
        if (nodes.isEmpty()) {
            return IDENTITY;
        }
        return nodes.get(0);
    }

    // ========================================================================
    // Operações auxiliares
    // ========================================================================

    /**
     * Calcula o produto cartesiano de listas de nós, multiplicando matricialmente
     * cada combinação.
     *
     * <p>Seja entrada = [[a₁,a₂], [b₁,b₂,b₃], [c₁]].
     * Saída = [a₁×b₁×c₁, a₁×b₂×c₁, a₁×b₃×c₁, a₂×b₁×c₁, a₂×b₂×c₁, a₂×b₃×c₁].
     *
     * @param operands listas de nós para cada operando
     * @return lista de produtos matriciais para todas as combinações
     */
    private List<Node> cartesianProduct(List<List<Node>> operands) {
        if (operands.isEmpty()) {
            return Collections.singletonList(IDENTITY);
        }

        List<Node> result = new ArrayList<>();
        cartesianProductRecursive(operands, 0, IDENTITY, result);
        return result;
    }

    private void cartesianProductRecursive(
            List<List<Node>> operands, int index, Node current, List<Node> result) {
        if (index == operands.size()) {
            result.add(current);
            return;
        }
        for (Node node : operands.get(index)) {
            cartesianProductRecursive(operands, index + 1, current.multiply(node), result);
        }
    }

    // ========================================================================
    // Visitor de axiomas OWL
    // ========================================================================

    /**
     * Visitor interno que implementa OWLAxiomVisitorEx<List<Node>> para converter
     * cada tipo de axioma em sua forma matricial fatorada, retornando diretamente
     * a lista de fatores.
     */
    private class OwlAxiomToFatoradoVisitorEx implements OWLAxiomVisitorEx<List<Node>> {

        @Override
        public List<Node> visit(OWLSubClassOfAxiom axiom) {
            // A ⊑ B  ≡  A -> B  ≡  ~A v B
            // Resultado: todos os nós de A negados + todos os nós de B positivos
            List<Node> subNodes = classExpressionToNodes(axiom.getSubClass());
            List<Node> supNodes = classExpressionToNodes(axiom.getSuperClass());
            List<Node> fatores = new ArrayList<>();
            for (Node sub : subNodes) {
                fatores.add(sub.negate());
            }
            fatores.addAll(supNodes);
            return fatores;
        }

        @Override
        public List<Node> visit(OWLEquivalentClassesAxiom axiom) {
            // A ≡ B  ≡  (A -> B) ^ (B -> A)
            // = (~A v B) ^ (~B v A)
            // = [(~A×~B), (~A×A), (B×~B), (B×A)]
            // Produto cartesiano de todos os nós de A com todos os nós de B
            Set<OWLClass> classesSet = axiom.getNamedClasses();
            if (classesSet.size() != 2) {
                throw new UnsupportedOperationException(
                        "EquivalentClasses com mais de 2 classes não suportado diretamente");
            }
            List<OWLClass> classList = new ArrayList<>(classesSet);
            Node[] aNodes = classExpressionToNodes(classList.get(0)).toArray(Node[]::new);
            Node[] bNodes = classExpressionToNodes(classList.get(1)).toArray(Node[]::new);

            List<Node> fatores = new ArrayList<>();
            // ~A × ~B
            for (Node a : aNodes) {
                for (Node b : bNodes) {
                    fatores.add(a.negate().multiply(b.negate()));
                }
            }
            // ~A × A
            for (Node a : aNodes) {
                for (Node b : bNodes) {
                    fatores.add(a.negate().multiply(b));
                }
            }
            // B × ~B
            for (Node a : aNodes) {
                for (Node b : bNodes) {
                    fatores.add(b.multiply(a.negate()));
                }
            }
            // B × A
            for (Node a : aNodes) {
                for (Node b : bNodes) {
                    fatores.add(b.multiply(a));
                }
            }
            return fatores;
        }

        @Override
        public List<Node> visit(OWLDisjointClassesAxiom axiom) {
            // A ⊓ B ⊑ ⊥  ≡  A -> ~B  ≡  ~A v ~B
            Set<OWLClassExpression> classes = axiom.getClassExpressions();
            if (classes.size() != 2) {
                throw new UnsupportedOperationException(
                        "DisjointClasses com mais de 2 classes não suportado diretamente");
            }
            List<OWLClassExpression> classList = new ArrayList<>(classes);
            List<Node> aNodes = classExpressionToNodes(classList.get(0));
            List<Node> bNodes = classExpressionToNodes(classList.get(1));
            List<Node> resultado = new ArrayList<>();
            for (Node a : aNodes) {
                resultado.add(a.negate());
            }
            for (Node b : bNodes) {
                resultado.add(b.negate());
            }
            return resultado;
        }

        @Override
        public List<Node> visit(OWLClassAssertionAxiom axiom) {
            // a : A  →  M_A × M_a (produto cartesiano de todos os nós)
            List<Node> classNodes = classExpressionToNodes(axiom.getClassExpression());
            List<Node> individualNodes = getOrCreateNodes(
                    axiom.getIndividual().asOWLNamedIndividual().getIRI().toString());
            return cartesianProduct(
                    List.of(classNodes, individualNodes));
        }

        @Override
        public List<Node> visit(OWLObjectPropertyAssertionAxiom axiom) {
            // P(a, b)  →  M_P × M_a × M_b (produto cartesiano de todos os nós)
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> subjectNodes = getOrCreateNodes(
                    axiom.getSubject().asOWLNamedIndividual().getIRI().toString());
            List<Node> objectNodes = getOrCreateNodes(
                    axiom.getObject().asOWLNamedIndividual().getIRI().toString());
            return cartesianProduct(
                    List.of(propNodes, subjectNodes, objectNodes));
        }

        @Override
        public List<Node> visit(OWLInverseObjectPropertiesAxiom axiom) {
            // P⁻ ≡ Q  ≡  (P -> Q⁻) ^ (Q⁻ -> P)
            // = [¬P×¬Q⁻, ¬P×Q⁻, ¬Q⁻×P, Q⁻×P]
            List<Node> propPNodes = propertyToNodes(axiom.getFirstProperty());
            List<Node> propQNodes = propertyToNodes(axiom.getSecondProperty());
            List<Node> factors = new ArrayList<>();
            // ¬P × ¬Q⁻
            for (Node p : propPNodes) {
                for (Node q : propQNodes) {
                    factors.add(p.negate().multiply(q.negate()));
                }
            }
            // ¬P × Q⁻
            for (Node p : propPNodes) {
                for (Node q : propQNodes) {
                    factors.add(p.negate().multiply(q));
                }
            }
            // ¬Q⁻ × P
            for (Node q : propQNodes) {
                for (Node p : propPNodes) {
                    factors.add(q.negate().multiply(p));
                }
            }
            // Q⁻ × P
            for (Node q : propQNodes) {
                for (Node p : propPNodes) {
                    factors.add(q.multiply(p));
                }
            }
            return factors;
        }

        @Override
        public List<Node> visit(OWLTransitiveObjectPropertyAxiom axiom) {
            // TransitiveObjectProperty(P)  ≡  P ∘ P -> P
            // ≡  ¬(P ^ P) v P  →  [-(M_P × M_P), M_P]
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> result = new ArrayList<>();
            // -(M_P × M_P) para todos os pares de nós de P
            for (Node p1 : propNodes) {
                for (Node p2 : propNodes) {
                    result.add(p1.multiply(p2).negate());
                }
            }
            // + M_P para todos os nós de P
            result.addAll(propNodes);
            return result;
        }

        @Override
        public List<Node> visit(OWLSymmetricObjectPropertyAxiom axiom) {
            // SymmetricObjectProperty(P)  ≡  P -> P⁻
            // ≡  ¬P v P⁻ → todos os nós de P negados + todos os nós de P⁻ negados
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> result = new ArrayList<>();
            for (Node p : propNodes) {
                result.add(p.negate());
            }
            // P⁻ inverte componentes t e c, depois nega
            for (Node p : propNodes) {
                Node pInverso = Node.valueOf(
                        p.getG(), p.getT(), p.getA(), p.getC()
                );
                result.add(pInverso.negate());
            }
            return result;
        }

        @Override
        public List<Node> visit(OWLReflexiveObjectPropertyAxiom axiom) {
            // ReflexiveObjectProperty(P)  ≡  P(x,x)  →  M_P × I = M_P
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            return new ArrayList<>(propNodes);
        }

        @Override
        public List<Node> visit(OWLIrreflexiveObjectPropertyAxiom axiom) {
            // IrreflexiveObjectProperty(P)  ≡  ¬P(x,x)  →  ¬M_P
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> result = new ArrayList<>();
            for (Node p : propNodes) {
                result.add(p.negate());
            }
            return result;
        }

        @Override
        public List<Node> visit(OWLFunctionalObjectPropertyAxiom axiom) {
            // FunctionalObjectProperty(P)  ≡  (P ^ P) -> Eq
            // ≡  ¬(P ^ P) v I  →  [-(M_P × M_P), I]
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> result = new ArrayList<>();
            for (Node p1 : propNodes) {
                for (Node p2 : propNodes) {
                    result.add(p1.multiply(p2).negate());
                }
            }
            result.add(IDENTITY);
            return result;
        }

        @Override
        public List<Node> visit(OWLInverseFunctionalObjectPropertyAxiom axiom) {
            // InverseFunctionalObjectProperty(P)  ≡  (P⁻ ^ P⁻) -> Eq
            // ≡  [-(M_P⁻ × M_P⁻), I]
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> propInversos = new ArrayList<>();
            for (Node p : propNodes) {
                propInversos.add(Node.valueOf(
                        p.getG(), p.getT(), p.getA(), p.getC()
                ));
            }
            List<Node> result = new ArrayList<>();
            for (Node p1 : propInversos) {
                for (Node p2 : propInversos) {
                    result.add(p1.multiply(p2).negate());
                }
            }
            result.add(IDENTITY);
            return result;
        }

        @Override
        public List<Node> visit(OWLHasKeyAxiom axiom) {
            // HasKey(A (P₁ P₂ ... Pₙ))  ≡  (A ^ P₁ ^ ... ^ Pₙ) -> Eq
            // ≡  ¬(A ^ P₁ ^ ... ^ Pₙ) v I  →  [-(M_A × M_P₁ × ... × M_Pn), I]
            List<Node> classNodes = classExpressionToNodes(axiom.getClassExpression());
            List<List<Node>> operandLists = new ArrayList<>();
            operandLists.add(classNodes);
            for (OWLObjectPropertyExpression prop : axiom.getObjectPropertyExpressions()) {
                operandLists.add(propertyToNodes(prop));
            }
            List<Node> products = cartesianProduct(operandLists);
            List<Node> result = new ArrayList<>();
            for (Node p : products) {
                result.add(p.negate());
            }
            result.add(IDENTITY);
            return result;
        }

        @Override
        public List<Node> visit(OWLSubObjectPropertyOfAxiom axiom) {
            // P₁ ⊑ P₂  ≡  P₁ -> P₂  ≡  ¬P₁ v P₂
            List<Node> subNodes = propertyToNodes(axiom.getSubProperty());
            List<Node> superNodes = propertyToNodes(axiom.getSuperProperty());
            List<Node> result = new ArrayList<>();
            for (Node s : subNodes) {
                result.add(s.negate());
            }
            result.addAll(superNodes);
            return result;
        }

        @Override
        public List<Node> visit(OWLSubPropertyChainOfAxiom axiom) {
            // SubPropertyChainOf(P₁, P₂, ..., Pₙ, Q)  ≡  P₁ ∘ ... ∘ Pₙ -> Q
            // ≡  ¬(P₁ ^ ... ^ Pₙ) v Q
            List<OWLObjectPropertyExpression> chain = axiom.getPropertyChain();
            List<List<Node>> operandLists = new ArrayList<>();
            for (int i = 0; i < chain.size() - 1; i++) {
                operandLists.add(propertyToNodes(chain.get(i)));
            }
            List<Node> products = cartesianProduct(operandLists);
            List<Node> superNodes = propertyToNodes(chain.get(chain.size() - 1));
            List<Node> result = new ArrayList<>();
            for (Node p : products) {
                result.add(p.negate());
            }
            result.addAll(superNodes);
            return result;
        }

        @Override
        public List<Node> visit(OWLDisjointUnionAxiom axiom) {
            // DisjointUnion(C (D₁, D₂, ..., Dₙ))  ≡  C ≡ D₁ v D₂ v ... v Dₙ
            List<Node> classNode = classExpressionToNodes(axiom.getOWLClass());
            List<OWLClassExpression> operands = new ArrayList<>(axiom.getClassExpressions());
            List<Node> factors = new ArrayList<>(classNode);
            for (OWLClassExpression operand : operands) {
                factors.addAll(classExpressionToNodes(operand));
            }
            return factors;
        }

        @Override
        public List<Node> visit(OWLObjectPropertyDomainAxiom axiom) {
            // P domain C  ≡  P -> C  ≡  ¬P v C
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> domainNodes = classExpressionToNodes(axiom.getDomain());
            List<Node> result = new ArrayList<>();
            for (Node p : propNodes) {
                result.add(p.negate());
            }
            result.addAll(domainNodes);
            return result;
        }

        @Override
        public List<Node> visit(OWLObjectPropertyRangeAxiom axiom) {
            // P range C  ≡  ¬P v C
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> rangeNodes = classExpressionToNodes(axiom.getRange());
            List<Node> result = new ArrayList<>();
            for (Node p : propNodes) {
                result.add(p.negate());
            }
            result.addAll(rangeNodes);
            return result;
        }

        @Override
        public List<Node> visit(OWLDataPropertyAssertionAxiom axiom) {
            // P(a, "valor")  →  M_P × M_a × M_valor
            List<Node> propNodes = getOrCreateNodes(
                    axiom.getProperty().asOWLDataProperty().getIRI().toString());
            List<Node> subjectNodes = getOrCreateNodes(
                    axiom.getSubject().asOWLNamedIndividual().getIRI().toString());
            Node literalNode = literalToNode(
                    axiom.getObject().toString(),
                    axiom.getObject().getDatatype().getIRI().toString());
            List<List<Node>> operands = new ArrayList<>();
            operands.add(propNodes);
            operands.add(subjectNodes);
            operands.add(Collections.singletonList(literalNode));
            return cartesianProduct(operands);
        }

        @Override
        public List<Node> visit(OWLDataPropertyDomainAxiom axiom) {
            // P domain D  ≡  ¬P v D
            List<Node> propNodes = getOrCreateNodes(
                    axiom.getProperty().asOWLDataProperty().getIRI().toString());
            List<Node> domainNodes = classExpressionToNodes(axiom.getDomain());
            List<Node> result = new ArrayList<>();
            for (Node p : propNodes) {
                result.add(p.negate());
            }
            result.addAll(domainNodes);
            return result;
        }

        @Override
        public List<Node> visit(OWLDataPropertyRangeAxiom axiom) {
            // P range D  ≡  ¬P v D
            List<Node> propNodes = getOrCreateNodes(
                    axiom.getProperty().asOWLDataProperty().getIRI().toString());
            Node rangeNode = literalToNode(axiom.getRange().toString(),
                    "http://www.w3.org/2001/XMLSchema#");
            List<Node> result = new ArrayList<>();
            for (Node p : propNodes) {
                result.add(p.negate());
            }
            result.add(rangeNode);
            return result;
        }

        @Override
        public List<Node> visit(OWLFunctionalDataPropertyAxiom axiom) {
            // FunctionalDataProperty(P)  ≡  [-(M_P × M_P), I]
            List<Node> propNodes = getOrCreateNodes(
                    axiom.getProperty().asOWLDataProperty().getIRI().toString());
            List<Node> result = new ArrayList<>();
            for (Node p1 : propNodes) {
                for (Node p2 : propNodes) {
                    result.add(p1.multiply(p2).negate());
                }
            }
            result.add(IDENTITY);
            return result;
        }

        @Override
        public List<Node> visit(OWLSubDataPropertyOfAxiom axiom) {
            // P₁ ⊑ P₂  ≡  [-M_P1, M_P2]
            List<Node> subProp = getOrCreateNodes(
                    axiom.getSubProperty().asOWLDataProperty().getIRI().toString());
            List<Node> superProp = getOrCreateNodes(
                    axiom.getSuperProperty().asOWLDataProperty().getIRI().toString());
            List<Node> result = new ArrayList<>();
            for (Node s : subProp) {
                result.add(s.negate());
            }
            result.addAll(superProp);
            return result;
        }

        @Override
        public List<Node> visit(OWLDisjointDataPropertiesAxiom axiom) {
            // DisjointDataProperties(P₁, P₂)  ≡  [-M_P1, -M_P2]
            Set<OWLDataPropertyExpression> props = axiom.getProperties();
            if (props.size() != 2) {
                throw new UnsupportedOperationException(
                        "DisjointDataProperties com mais de 2 propriedades não suportado");
            }
            List<OWLDataPropertyExpression> propsList = new ArrayList<>(props);
            List<Node> p1Nodes = getOrCreateNodes(
                    propsList.get(0).asOWLDataProperty().getIRI().toString());
            List<Node> p2Nodes = getOrCreateNodes(
                    propsList.get(1).asOWLDataProperty().getIRI().toString());
            List<Node> result = new ArrayList<>();
            for (Node p : p1Nodes) {
                result.add(p.negate());
            }
            for (Node p : p2Nodes) {
                result.add(p.negate());
            }
            return result;
        }

        @Override
        public List<Node> visit(OWLSameIndividualAxiom axiom) {
            // SameIndividual(a₁, a₂, ...)  ≡  a₁ ≈ a₂ ≈ ...  →  M_a1 × M_a2 × ...
            Set<OWLIndividual> individuals = axiom.getIndividuals();
            if (individuals.size() < 2) {
                return Collections.singletonList(IDENTITY);
            }
            List<OWLNamedIndividual> namedIndividuals = new ArrayList<>();
            for (OWLIndividual ind : individuals) {
                namedIndividuals.add(ind.asOWLNamedIndividual());
            }
            List<List<Node>> operandLists = new ArrayList<>();
            for (OWLNamedIndividual ind : namedIndividuals) {
                operandLists.add(getOrCreateNodes(ind.getIRI().toString()));
            }
            return cartesianProduct(operandLists);
        }

        @Override
        public List<Node> visit(OWLDifferentIndividualsAxiom axiom) {
            // DifferentIndividuals(a₁, a₂, ...)  ≡  ¬[a₁ ≈ a₂]  para cada par
            Set<OWLIndividual> individuals = axiom.getIndividuals();
            if (individuals.size() < 2) {
                return Collections.singletonList(IDENTITY);
            }
            List<OWLNamedIndividual> namedIndividuals = new ArrayList<>();
            for (OWLIndividual ind : individuals) {
                namedIndividuals.add(ind.asOWLNamedIndividual());
            }
            List<Node> aNodes = getOrCreateNodes(
                    namedIndividuals.get(0).getIRI().toString());
            List<Node> bNodes = getOrCreateNodes(
                    namedIndividuals.get(1).getIRI().toString());
            List<Node> result = new ArrayList<>();
            for (Node a : aNodes) {
                for (Node b : bNodes) {
                    result.add(a.multiply(b).negate());
                }
            }
            return result;
        }

        @Override
        public List<Node> visit(OWLNegativeObjectPropertyAssertionAxiom axiom) {
            // NegativeObjectPropertyAssertion(P a b)  ≡  ¬(M_P × M_a × M_b)
            List<Node> propNodes = propertyToNodes(axiom.getProperty());
            List<Node> subjectNodes = getOrCreateNodes(
                    axiom.getSubject().asOWLNamedIndividual().getIRI().toString());
            List<Node> objectNodes = getOrCreateNodes(
                    axiom.getObject().asOWLNamedIndividual().getIRI().toString());
            List<List<Node>> operands = new ArrayList<>();
            operands.add(propNodes);
            operands.add(subjectNodes);
            operands.add(objectNodes);
            List<Node> products = cartesianProduct(operands);
            List<Node> result = new ArrayList<>();
            for (Node p : products) {
                result.add(p.negate());
            }
            return result;
        }

        @Override
        public List<Node> visit(OWLNegativeDataPropertyAssertionAxiom axiom) {
            // NegativeDataPropertyAssertion(P a "valor")  ≡  ¬(M_P × M_a × M_valor)
            List<Node> propNodes = getOrCreateNodes(
                    axiom.getProperty().asOWLDataProperty().getIRI().toString());
            List<Node> subjectNodes = getOrCreateNodes(
                    axiom.getSubject().asOWLNamedIndividual().getIRI().toString());
            Node literalNode = literalToNode(
                    axiom.getObject().toString(),
                    axiom.getObject().getDatatype().getIRI().toString());
            List<List<Node>> operands = new ArrayList<>();
            operands.add(propNodes);
            operands.add(subjectNodes);
            operands.add(Collections.singletonList(literalNode));
            List<Node> products = cartesianProduct(operands);
            List<Node> result = new ArrayList<>();
            for (Node p : products) {
                result.add(p.negate());
            }
            return result;
        }

        @Override
        public List<Node> visit(OWLDeclarationAxiom axiom) {
            // Declaração não afeta a lógica, retornar identidade
            return Collections.singletonList(IDENTITY);
        }

        @Override
        public List<Node> visit(OWLDatatypeDefinitionAxiom axiom) {
            // Definição de datatype não mapeada diretamente
            return Collections.singletonList(IDENTITY);
        }

        @Override
        public List<Node> visit(OWLSubAnnotationPropertyOfAxiom axiom) {
            // Anotação não afeta a lógica
            return Collections.singletonList(IDENTITY);
        }

        @Override
        public List<Node> visit(OWLAnnotationAssertionAxiom axiom) {
            // Anotação não afeta a lógica
            return Collections.singletonList(IDENTITY);
        }

        @Override
        public List<Node> visit(OWLAnnotationPropertyDomainAxiom axiom) {
            return Collections.singletonList(IDENTITY);
        }

        @Override
        public List<Node> visit(OWLAnnotationPropertyRangeAxiom axiom) {
            return Collections.singletonList(IDENTITY);
        }
    }

    // ========================================================================
    // Literal e nó auxiliar
    // ========================================================================

    /**
     * Converte um literal (valor de datatype) em um nó.
     *
     * <p>Usa hash determinístico sobre datatypeIRI + "#" + valor para gerar
     * os 4 componentes BigDecimal.
     */
    private Node literalToNode(String literalValue, String datatypeIRI) {
        Objects.requireNonNull(literalValue, "literalValue cannot be null");
        Objects.requireNonNull(datatypeIRI, "datatypeIRI cannot be null");

        String key = datatypeIRI + "#" + literalValue;
        int hash = key.hashCode();
        BigDecimal g = BigDecimal.valueOf((hash & 0xFF) / 255.0);
        BigDecimal a = BigDecimal.valueOf(((hash >> 8) & 0xFF) / 255.0);
        BigDecimal t = BigDecimal.valueOf(((hash >> 16) & 0xFF) / 255.0);
        BigDecimal c = BigDecimal.valueOf(((hash >> 24) & 0xFF) / 255.0);
        return Node.valueOf(g, a, t, c).normalize();
    }

    /**
     * Converte uma propriedade de objeto em um nó (primeiro nó).
     *
     * @param property expressão de propriedade de objeto (não pode ser null)
     * @return primeiro nó matricial representando a propriedade
     */
    private Node propertyToNode(OWLObjectPropertyExpression property) {
        List<Node> nodes = propertyToNodes(property);
        if (nodes.isEmpty()) {
            return IDENTITY;
        }
        return nodes.get(0);
    }
}
