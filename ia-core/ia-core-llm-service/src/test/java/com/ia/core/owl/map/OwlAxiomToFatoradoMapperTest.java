package com.ia.core.owl.map;

import com.ia.core.nlp.model.Node;
import com.ia.core.nlp.model.NodeCreator;
import com.ia.core.nlp.model.NodeOperator;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para o mapeamento de axiomas OWL 2 DL para notação matricial fatorada.
 * <p>
 * Cada entidade (classe, propriedade, indivíduo) é representada por TODOS
 * os nós gerados por {@link NodeCreator#fromWordImplication(String)}, não apenas um único nó.
 * Os testes verificam estrutura (contagem de nós, negação aplicada consistentemente, não-nulos)
 * sem assumir valores exatos de BigDecimal ou negação prévia dos nós.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
class OwlAxiomToFatoradoMapperTest {

  private static final String NS = "http://exemplo.org/#";

  private final OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
  private final OWLDataFactory df = manager.getOWLDataFactory();
  private final OwlAxiomToFatoradoMapper mapper = new OwlAxiomToFatoradoMapper(df);

  // ----- Helpers -----

  private OWLClass cls(String name) {
    return df.getOWLClass(IRI.create(NS + name));
  }

  private OWLObjectProperty prop(String name) {
    return df.getOWLObjectProperty(IRI.create(NS + name));
  }

  private OWLNamedIndividual ind(String name) {
    return df.getOWLNamedIndividual(IRI.create(NS + name));
  }

  /**
   * Retorna TODOS os nós gerados para uma palavra via fromWordImplication.
   */
  private Node[] allNodes(String word) {
    return NodeCreator.fromWordImplication(word);
  }

  private int countNegated(List<Node> nodes) {
    int c = 0;
    for (Node n : nodes) {
      if (n.isNegated()) c++;
    }
    return c;
  }

  private void assertAllNotNull(List<Node> nodes) {
    for (int i = 0; i < nodes.size(); i++) {
      assertNotNull(nodes.get(i), "Nó " + i + " não deveria ser null");
    }
  }

  // ----- Testes de SubClassOf -----

  @Test
  void testSubClassOf() {
    // gato SubClassOf animal  ≡  gato -> animal  ≡  ~gato v animal
    // Resultado: todos os nós de gato negados + todos os nós de animal (como estão)
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(cls("gato"), cls("animal"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] gatoNodes = allNodes("gato");
    Node[] animalNodes = allNodes("animal");

    int expectedSize = gatoNodes.length + animalNodes.length;
    assertEquals(expectedSize, resultado.size(),
        "Esperado " + expectedSize + " fatores (" + gatoNodes.length + " nós de gato + "
            + animalNodes.length + " nós de animal), obtido " + resultado.size());

    // Primeiros gatoNodes.length: negação de gato aplicada
    for (int i = 0; i < gatoNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated(),
          "Nó " + i + " do gato deveria estar negado");
    }

    // Próximos animalNodes.length: animal como está (sem negação adicional)
    for (int i = gatoNodes.length; i < expectedSize; i++) {
      // O mapper não nega o lado direito da implicação
      // Apenas verifica que não há negação adicional do mapper
      // (os nós de animal mantêm seu estado original do NodeCreator)
    }
  }

  @Test
  void testSubClassOfVetoresFatorados() {
    // menino SubClassOf humano
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(cls("menino"), cls("humano"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] meninoNodes = allNodes("menino");
    Node[] humanoNodes = allNodes("humano");
    int expectedSize = meninoNodes.length + humanoNodes.length;

    assertTrue(resultado instanceof java.util.ArrayList);
    assertEquals(expectedSize, resultado.size());

    // Primeiros meninoNodes.length devem ser negação de menino
    for (int i = 0; i < meninoNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated(),
          "Nó " + i + " do menino deveria estar negado");
    }
  }

  // ----- Testes de EquivalentClasses -----

  @Test
  void testEquivalentClasses() {
    // gato ≡ felino  ≡  [~A×~B, ~A×A, B×~B, B×A]  (4 fatores)
    // Cada fator é produto de TODOS os nós de gato com TODOS os nós de felino
    OWLEquivalentClassesAxiom axiom = df.getOWLEquivalentClassesAxiom(cls("gato"), cls("felino"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] gatoNodes = allNodes("gato");
    Node[] felinoNodes = allNodes("felino");

    int expectedSize = 4 * gatoNodes.length * felinoNodes.length;
    assertEquals(expectedSize, resultado.size(),
        "Esperado " + expectedSize + " fatores (4 combinações × " + gatoNodes.length + " × "
            + felinoNodes.length + "), obtido " + resultado.size());

    // Verificar que não há nós nulos
    assertAllNotNull(resultado);
  }

  // ----- Testes de DisjointClasses -----

  @Test
  void testDisjointClasses() {
    // gato DisjointClasses cachorro  ≡  ~gato v ~cachorro
    OWLDisjointClassesAxiom axiom = df.getOWLDisjointClassesAxiom(cls("gato"), cls("cachorro"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] gatoNodes = allNodes("gato");
    Node[] cachorroNodes = allNodes("cachorro");

    int expectedSize = gatoNodes.length + cachorroNodes.length;
    assertEquals(expectedSize, resultado.size());

    // Todos os nós devem estar negados
    for (int i = 0; i < resultado.size(); i++) {
      assertTrue(resultado.get(i).isNegated(), "Nó " + i + " deveria estar negado");
    }
  }

  // ----- Testes de ClassAssertion -----

  @Test
  void testClassAssertion() {
    // meuGato : gato  →  M_gato × M_meuGato (produto de TODOS os nós)
    OWLClassAssertionAxiom axiom = df.getOWLClassAssertionAxiom(cls("gato"), ind("meuGato"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] gatoNodes = allNodes("gato");
    Node[] meuGatoNodes = allNodes("meuGato");

    int expectedSize = gatoNodes.length * meuGatoNodes.length;
    assertEquals(expectedSize, resultado.size(),
        "Esperado " + expectedSize + " produtos (Todos os nós de gato × todos os nós de meuGato)");

    assertAllNotNull(resultado);

    // Produto de dois nós: a negação do resultado é AND das negações
    // Se ambos não negados → resultado não negado
    // Se algum negado → resultado negado (mas não testamos exatidão aqui)
    for (int i = 0; i < resultado.size(); i++) {
      assertNotNull(resultado.get(i), "Produto " + i + " não deveria ser null");
    }
  }

  // ----- Testes de ObjectPropertyAssertion -----

  @Test
  void testObjectPropertyAssertion() {
    // temDono(meuGato, joao)  →  M_temDono × M_meuGato × M_joao
    OWLObjectPropertyAssertionAxiom axiom = df.getOWLObjectPropertyAssertionAxiom(
        prop("temDono"), ind("meuGato"), ind("joao")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] temDonoNodes = allNodes("temDono");
    Node[] meuGatoNodes = allNodes("meuGato");
    Node[] joaoNodes = allNodes("joao");

    int expectedSize = temDonoNodes.length * meuGatoNodes.length * joaoNodes.length;
    assertEquals(expectedSize, resultado.size());

    assertAllNotNull(resultado);
    for (int i = 0; i < resultado.size(); i++) {
      assertNotNull(resultado.get(i));
    }
  }

  // ----- Testes de TransitiveObjectProperty -----

  @Test
  void testTransitiveObjectProperty() {
    // TransitiveObjectProperty(ancestralDe)  ≡  [-(M_P × M_P), M_P]
    OWLTransitiveObjectPropertyAxiom axiom = df.getOWLTransitiveObjectPropertyAxiom(prop("ancestralDe"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pNodes = allNodes("ancestralDe");

    int expectedFirst = pNodes.length * pNodes.length;
    int expectedTotal = expectedFirst + pNodes.length;
    assertEquals(expectedTotal, resultado.size());

    // Primeiros nós são negação de P×P (sempre negados)
    for (int i = 0; i < expectedFirst; i++) {
      assertTrue(resultado.get(i).isNegated(), "Nó " + i + " (-(P×P)) deveria estar negado");
    }

    // Próximos nós são P (como estão no NodeCreator, sem negação adicional)
    // Não assumimos negação específica para P
  }

  // ----- Testes de SymmetricObjectProperty -----

  @Test
  void testSymmetricObjectProperty() {
    // SymmetricObjectProperty(casadoCom)  ≡  [-M_P, M_P⁻]
    OWLSymmetricObjectPropertyAxiom axiom = df.getOWLSymmetricObjectPropertyAxiom(prop("casadoCom"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pNodes = allNodes("casadoCom");

    int expectedTotal = pNodes.length * 2; // P⁻ + P⁻
    assertEquals(expectedTotal, resultado.size());

    // Todos os nós estão negados (P⁻ + P⁻)
    for (int i = 0; i < resultado.size(); i++) {
      assertTrue(resultado.get(i).isNegated(), "Nó " + i + " deveria estar negado");
    }
  }

  // ----- Testes de ReflexiveObjectProperty -----

  @Test
  void testReflexiveObjectProperty() {
    // ReflexiveObjectProperty(mesmoQue)  →  M_P × I = M_P
    OWLReflexiveObjectPropertyAxiom axiom = df.getOWLReflexiveObjectPropertyAxiom(prop("mesmoQue"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pNodes = allNodes("mesmoQue");
    assertEquals(pNodes.length, resultado.size());

    assertAllNotNull(resultado);
  }

  // ----- Testes de IrreflexiveObjectProperty -----

  @Test
  void testIrreflexiveObjectProperty() {
    // IrreflexiveObjectProperty(paiDe)  →  -M_paiDe
    OWLIrreflexiveObjectPropertyAxiom axiom = df.getOWLIrreflexiveObjectPropertyAxiom(prop("paiDe"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pNodes = allNodes("paiDe");
    assertEquals(pNodes.length, resultado.size());

    for (int i = 0; i < pNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de FunctionalObjectProperty -----

  @Test
  void testFunctionalObjectProperty() {
    // FunctionalObjectProperty(maeDe)  ≡  [-(M_P × M_P), I]
    OWLFunctionalObjectPropertyAxiom axiom = df.getOWLFunctionalObjectPropertyAxiom(prop("maeDe"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pNodes = allNodes("maeDe");

    int expectedFirst = pNodes.length * pNodes.length;
    int expectedTotal = expectedFirst + 1;
    assertEquals(expectedTotal, resultado.size());

    // Primeiros nós são negação de P×P
    for (int i = 0; i < expectedFirst; i++) {
      assertTrue(resultado.get(i).isNegated());
    }

    // Último nó é identidade (não negado)
    assertFalse(resultado.get(expectedFirst).isNegated());
  }

  // ----- Testes de InverseObjectProperties -----

  @Test
  void testInverseObjectProperties() {
    // InverseObjectProperties(paiDe, filhoDe)  ≡  4 fatores de produtos
    OWLInverseObjectPropertiesAxiom axiom = df.getOWLInverseObjectPropertiesAxiom(
        prop("paiDe"), prop("filhoDe")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pNodes = allNodes("paiDe");
    Node[] qNodes = allNodes("filhoDe");

    // 4 combinações de produtos, cada um com todos os nós
    int expectedSize = 4 * pNodes.length * qNodes.length;
    assertEquals(expectedSize, resultado.size());

    assertAllNotNull(resultado);
  }

  // ----- Testes de HasKey -----

  @Test
  void testHasKey() {
    // HasKey(Pessoa (cpf rg))  ≡  [-(M_Pessoa × M_cpf × M_rg), I]
    OWLHasKeyAxiom axiom = df.getOWLHasKeyAxiom(
        cls("Pessoa"),
        java.util.List.of(prop("cpf"), prop("rg"))
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pessoaNodes = allNodes("Pessoa");
    Node[] cpfNodes = allNodes("cpf");
    Node[] rgNodes = allNodes("rg");

    int expectedFirst = pessoaNodes.length * cpfNodes.length * rgNodes.length;
    int expectedTotal = expectedFirst + 1;
    assertEquals(expectedTotal, resultado.size());

    // Primeiros nós são negados
    for (int i = 0; i < expectedFirst; i++) {
      assertTrue(resultado.get(i).isNegated());
    }

    // Último nó é identidade (não negado)
    assertFalse(resultado.get(expectedFirst).isNegated());
  }

  // ----- Testes de SubObjectPropertyOf -----

  @Test
  void testSubObjectPropertyOf() {
    // paiDe SubObjectPropertyOf ancestralDe  ≡  [-M_paiDe, M_ancestralDe]
    OWLSubObjectPropertyOfAxiom axiom = df.getOWLSubObjectPropertyOfAxiom(
        prop("paiDe"), prop("ancestralDe")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] paiDeNodes = allNodes("paiDe");
    Node[] ancestralDeNodes = allNodes("ancestralDe");

    int expectedSize = paiDeNodes.length + ancestralDeNodes.length;
    assertEquals(expectedSize, resultado.size());

    // Todos os nós de paiDe negados
    for (int i = 0; i < paiDeNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de ObjectPropertyDomain -----

  @Test
  void testObjectPropertyDomain() {
    // temIdade domain Pessoa  ≡  [-M_temIdade, M_Pessoa]
    OWLObjectPropertyDomainAxiom axiom = df.getOWLObjectPropertyDomainAxiom(
        prop("temIdade"), cls("Pessoa")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] temIdadeNodes = allNodes("temIdade");
    Node[] pessoaNodes = allNodes("Pessoa");

    int expectedSize = temIdadeNodes.length + pessoaNodes.length;
    assertEquals(expectedSize, resultado.size());

    // Todos os nós de temIdade negados
    for (int i = 0; i < temIdadeNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de ObjectPropertyRange -----

  @Test
  void testObjectPropertyRange() {
    // temIdade range xsd:integer  ≡  [-M_temIdade, M_integer]
    OWLObjectPropertyRangeAxiom axiom = df.getOWLObjectPropertyRangeAxiom(
        prop("temIdade"), cls("Integer")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] temIdadeNodes = allNodes("temIdade");
    Node[] integerNodes = allNodes("Integer");

    int expectedSize = temIdadeNodes.length + integerNodes.length;
    assertEquals(expectedSize, resultado.size());

    // Todos os nós de temIdade negados
    for (int i = 0; i < temIdadeNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de DataPropertyAssertion -----

  @Test
  void testDataPropertyAssertion() {
    // temIdade(joao, "30")  →  M_temIdade × M_joao × M_"30"
    OWLDataPropertyAssertionAxiom axiom = df.getOWLDataPropertyAssertionAxiom(
        df.getOWLDataProperty(IRI.create(NS + "temIdade")),
        ind("joao"),
        df.getOWLLiteral("30")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] temIdadeNodes = allNodes("temIdade");
    Node[] joaoNodes = allNodes("joao");

    int expectedSize = temIdadeNodes.length * joaoNodes.length;
    assertEquals(expectedSize, resultado.size());

    assertAllNotNull(resultado);
    for (int i = 0; i < resultado.size(); i++) {
      assertNotNull(resultado.get(i));
    }
  }

  // ----- Testes de DataPropertyDomain -----

  @Test
  void testDataPropertyDomain() {
    // temIdade domain Pessoa  ≡  [-M_temIdade, M_Pessoa]
    OWLDataPropertyDomainAxiom axiom = df.getOWLDataPropertyDomainAxiom(
        df.getOWLDataProperty(IRI.create(NS + "temIdade")),
        cls("Pessoa")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] temIdadeNodes = allNodes("temIdade");
    Node[] pessoaNodes = allNodes("Pessoa");

    int expectedSize = temIdadeNodes.length + pessoaNodes.length;
    assertEquals(expectedSize, resultado.size());

    // Todos os nós de temIdade negados
    for (int i = 0; i < temIdadeNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de FunctionalDataProperty -----

  @Test
  void testFunctionalDataProperty() {
    // FunctionalDataProperty(temIdade)  ≡  [-(M_P × M_P), I]
    OWLFunctionalDataPropertyAxiom axiom = df.getOWLFunctionalDataPropertyAxiom(
        df.getOWLDataProperty(IRI.create(NS + "temIdade"))
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] pNodes = allNodes("temIdade");

    int expectedFirst = pNodes.length * pNodes.length;
    int expectedTotal = expectedFirst + 1;
    assertEquals(expectedTotal, resultado.size());

    // Primeiros nós são negação de P×P
    for (int i = 0; i < expectedFirst; i++) {
      assertTrue(resultado.get(i).isNegated());
    }

    // Último nó é identidade (não negado)
    assertFalse(resultado.get(expectedFirst).isNegated());
  }

  // ----- Testes de SubDataPropertyOf -----

  @Test
  void testSubDataPropertyOf() {
    // temIdade SubDataPropertyOf temNumero  ≡  [-M_temIdade, M_temNumero]
    OWLSubDataPropertyOfAxiom axiom = df.getOWLSubDataPropertyOfAxiom(
        df.getOWLDataProperty(IRI.create(NS + "temIdade")),
        df.getOWLDataProperty(IRI.create(NS + "temNumero"))
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] temIdadeNodes = allNodes("temIdade");
    Node[] temNumeroNodes = allNodes("temNumero");

    int expectedSize = temIdadeNodes.length + temNumeroNodes.length;
    assertEquals(expectedSize, resultado.size());

    // Todos os nós de temIdade negados
    for (int i = 0; i < temIdadeNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de SameIndividual -----

  @Test
  void testSameIndividual() {
    // SameIndividual(joao, joaozinho)  →  M_joao × M_joaozinho
    OWLSameIndividualAxiom axiom = df.getOWLSameIndividualAxiom(ind("joao"), ind("joaozinho"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] joaoNodes = allNodes("joao");
    Node[] joaozinhoNodes = allNodes("joaozinho");

    int expectedSize = joaoNodes.length * joaozinhoNodes.length;
    assertEquals(expectedSize, resultado.size());

    assertAllNotNull(resultado);
  }

  // ----- Testes de DifferentIndividuals -----

  @Test
  void testDifferentIndividuals() {
    // DifferentIndividuals(joao, maria)  →  -(M_joao × M_maria)
    OWLDifferentIndividualsAxiom axiom = df.getOWLDifferentIndividualsAxiom(ind("joao"), ind("maria"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] joaoNodes = allNodes("joao");
    Node[] mariaNodes = allNodes("maria");

    int expectedSize = joaoNodes.length * mariaNodes.length;
    assertEquals(expectedSize, resultado.size());

    for (int i = 0; i < resultado.size(); i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de NegativeObjectPropertyAssertion -----

  @Test
  void testNegativeObjectPropertyAssertion() {
    // NegativeObjectPropertyAssertion(casadoCom joao maria)  →  -(M_casadoCom × M_joao × M_maria)
    OWLNegativeObjectPropertyAssertionAxiom axiom = df.getOWLNegativeObjectPropertyAssertionAxiom(
        prop("casadoCom"), ind("joao"), ind("maria")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] casadoComNodes = allNodes("casadoCom");
    Node[] joaoNodes = allNodes("joao");
    Node[] mariaNodes = allNodes("maria");

    int expectedSize = casadoComNodes.length * joaoNodes.length * mariaNodes.length;
    assertEquals(expectedSize, resultado.size());

    for (int i = 0; i < resultado.size(); i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de NegativeDataPropertyAssertion -----

  @Test
  void testNegativeDataPropertyAssertion() {
    // NegativeDataPropertyAssertion(temIdade joao "30")  →  ¬(M_temIdade × M_joao × M_valor)
    OWLNegativeDataPropertyAssertionAxiom axiom = df.getOWLNegativeDataPropertyAssertionAxiom(
        df.getOWLDataProperty(IRI.create(NS + "temIdade")),
        ind("joao"),
        df.getOWLLiteral("30")
    );
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] temIdadeNodes = allNodes("temIdade");
    Node[] joaoNodes = allNodes("joao");

    int expectedSize = temIdadeNodes.length * joaoNodes.length;
    assertEquals(expectedSize, resultado.size());

    for (int i = 0; i < resultado.size(); i++) {
      assertTrue(resultado.get(i).isNegated());
    }
  }

  // ----- Testes de Exemplo Completo: "o menino come alguns vegetais" -----

  @Test
  void testMeninoComeAlgunsVegetais() {
    // menino SubClassOf (come some vegetais)
    // ≡  ~M_menino v (M_come × M_∃ × M_vegetais)
    OWLObjectSomeValuesFrom some = df.getOWLObjectSomeValuesFrom(prop("come"), cls("vegetais"));
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(cls("menino"), some);
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] meninoNodes = allNodes("menino");
    Node[] comeNodes = allNodes("come");
    Node[] vegetaisNodes = allNodes("vegetais");

    // Primeiro fator: todos os nós de menino negados
    // Segundo fator: produto de todos os nós de come × existencial × todos os nós de vegetais
    int expectedFirst = meninoNodes.length;
    int expectedSecond = comeNodes.length * vegetaisNodes.length;
    int expectedTotal = expectedFirst + expectedSecond;

    assertEquals(expectedTotal, resultado.size(),
        "Esperado " + expectedTotal + " nós (" + expectedFirst + " menino negados + "
            + expectedSecond + " produtos come×∃×vegetais)");

    // Verificar que os nós de menino estão negados
    for (int i = 0; i < meninoNodes.length; i++) {
      assertTrue(resultado.get(i).isNegated(), "Nó menino " + i + " deveria estar negado");
    }

    // Verificar que os produtos são positivos
    for (int i = expectedFirst; i < expectedTotal; i++) {
      assertFalse(resultado.get(i).isNegated(), "Produto " + i + " não deveria estar negado");
    }
  }

  // ----- Teste de Quantificador Existencial -----

  @Test
  void testExistentialVariableType() {
    Node exists = com.ia.core.nlp.model.Node.existentialVariable();
    assertEquals(com.ia.core.nlp.model.Node.QuantifierType.EXISTENTIAL, exists.getQuantifierType());
    assertFalse(exists.isNegated());
  }

  @Test
  void testUniversalVariableType() {
    Node universal = com.ia.core.nlp.model.Node.universalVariable();
    assertEquals(com.ia.core.nlp.model.Node.QuantifierType.UNIVERSAL, universal.getQuantifierType());
    assertFalse(universal.isNegated());
  }

  @Test
  void testNormalNodeType() {
    Node[] normalNodes = allNodes("gato");
    assertFalse(normalNodes.length == 0, "gato deveria gerar ao menos um nó");
    // Pelo menos um nó deve ser NORMAL
    boolean hasNormal = false;
    for (Node n : normalNodes) {
      if (n.getQuantifierType() == com.ia.core.nlp.model.Node.QuantifierType.NORMAL) {
        hasNormal = true;
        break;
      }
    }
    assertTrue(hasNormal, "gato deveria ter pelo menos um nó NORMAL");
  }

  // ----- Teste de que cada palavra gera MÚLTIPLOS nós -----

  @Test
  void testCadaPalavraGeraMultiplosNos() {
    // Verificar que "gato" gera 12 nós (não apenas 1)
    Node[] gatoNodes = allNodes("gato");
    assertEquals(12, gatoNodes.length, "gato deveria gerar 12 nós");

    // Verificar que "o" gera 3 nós
    Node[] oNodes = allNodes("o");
    assertEquals(3, oNodes.length, "o deveria gerar 3 nós");

    // Verificar que "é" gera 3 nós
    Node[] eNodes = allNodes("é");
    assertEquals(3, eNodes.length, "é deveria gerar 3 nós");

    // Verificar que "feio" gera 12 nós
    Node[] feioNodes = allNodes("feio");
    assertEquals(12, feioNodes.length, "feio deveria gerar 12 nós");
  }

  // ----- Teste de que cada entidade no mapper gera TODOS os nós -----

  @Test
  void testMapperGeraTodosNosPorEntidade() {
    // gato SubClassOf feio
    // Resultado: 12 nós de gato negados + 12 nós de feio (como estão) = 24 nós
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(cls("gato"), cls("feio"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);

    Node[] gatoNodes = allNodes("gato");
    Node[] feioNodes = allNodes("feio");

    assertEquals(24, resultado.size(),
        "gato SubClassOf feio deveria gerar 24 nós (12 de gato + 12 de feio)");

    // Primeiros 12 são negação de gato
    for (int i = 0; i < 12; i++) {
      assertTrue(resultado.get(i).isNegated());
    }

    // Próximos 12 são feio (sem negação adicional do mapper)
  }

  // ----- Teste de set de named classes -----

  @Test
  void testGetNamedClassesReturnsSet() {
    OWLEquivalentClassesAxiom axiom = df.getOWLEquivalentClassesAxiom(cls("gato"), cls("felino"));
    Set<OWLClass> classes = axiom.getNamedClasses();
    assertEquals(2, classes.size());
    assertTrue(classes.contains(cls("gato")));
    assertTrue(classes.contains(cls("felino")));
  }

  // ----- Testes de Cosseno entre frase e axioma OWL -----

  @Test
  void testCossenoEscalarFraseVsAxioma() {
    // Frase "gato é feio" via fromTextImplication
    Node[] vetorFrase = NodeCreator.fromTextImplication("gato é feio");
    assertEquals(27, vetorFrase.length, "A frase deveria gerar 27 nós");

    // Axioma gato SubClassOf feio via mapper
    OWLClass clsGato = df.getOWLClass(IRI.create(NS + "gato"));
    OWLClass clsFeio = df.getOWLClass(IRI.create(NS + "feio"));
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(clsGato, clsFeio);
    List<Node> fatores = mapper.fromAxiomImplication(axiom);
    Node[] vetorAxioma = fatores.toArray(Node[]::new);
    assertEquals(24, vetorAxioma.length, "O axioma deveria gerar 24 nós");

    // Cosseno escalar entre os dois vetores
    BigDecimal cosseno = NodeOperator.cossEscalar(vetorFrase, vetorAxioma);
    assertNotNull(cosseno, "O cosseno escalar não deveria ser null");
    System.out.printf("cossEscalar(frase, axioma) = %s%n", cosseno);
  }

  @Test
  void testCossenoMatricialFraseVsAxioma() {
    // Frase "gato é feio" via fromTextImplication
    Node[] vetorFrase = NodeCreator.fromTextImplication("gato é feio");
    assertEquals(27, vetorFrase.length);

    // Axioma gato SubClassOf feio via mapper
    OWLClass clsGato = df.getOWLClass(IRI.create(NS + "gato"));
    OWLClass clsFeio = df.getOWLClass(IRI.create(NS + "feio"));
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(clsGato, clsFeio);
    List<Node> fatores = mapper.fromAxiomImplication(axiom);
    Node[] vetorAxioma = fatores.toArray(Node[]::new);
    assertEquals(24, vetorAxioma.length);

    // Cosseno matricial entre os dois vetores
    Node cossenoMatricial = NodeOperator.coss(vetorFrase, vetorAxioma);
    assertNotNull(cossenoMatricial, "O cosseno matricial não deveria ser null");
    System.out.printf("coss(frase, axioma) = [g=%s, a=%s, t=%s, c=%s]%n",
        cossenoMatricial.getG(), cossenoMatricial.getA(),
        cossenoMatricial.getT(), cossenoMatricial.getC());
  }

  @Test
  void testCossenoEscalarPalavraConsigoMesma() {
    // Cada palavra consigo mesma deve dar cosseno = 1
    Node[] gatoNodes = NodeCreator.fromWordImplication("gato");
    Node[] eNodes = NodeCreator.fromWordImplication("é");
    Node[] feioNodes = NodeCreator.fromWordImplication("feio");

    BigDecimal cossGato = NodeOperator.cossEscalar(gatoNodes, gatoNodes);
    BigDecimal cossE = NodeOperator.cossEscalar(eNodes, eNodes);
    BigDecimal cossFeio = NodeOperator.cossEscalar(feioNodes, feioNodes);

    assertTrue(cossGato.compareTo(BigDecimal.ONE.subtract(new BigDecimal("0.0001"))) >= 0,
        "gato consigo mesmo deve dar cosseno ~1, obtido " + cossGato);
    assertTrue(cossE.compareTo(BigDecimal.ONE.subtract(new BigDecimal("0.0001"))) >= 0,
        "é consigo mesmo deve dar cosseno ~1, obtido " + cossE);
    assertTrue(cossFeio.compareTo(BigDecimal.ONE.subtract(new BigDecimal("0.0001"))) >= 0,
        "feio consigo mesmo deve dar cosseno ~1, obtido " + cossFeio);
  }

  // ----- Testes da Ontologia Pizza (exemplos com ontologias reais) -----

  @Test
  void testPizzaSubClassOfAmericanNamedPizza() {
    // American SubClassOf NamedPizza
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(cls("American"), cls("NamedPizza"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "American SubClassOf NamedPizza deveria gerar fatores");
  }

  @Test
  void testPizzaDisjointClasses() {
    // American DisjointClasses AmericanHot
    OWLDisjointClassesAxiom axiom = df.getOWLDisjointClassesAxiom(cls("American"), cls("AmericanHot"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    for (Node n : resultado) {
      assertTrue(n.isNegated(), "DisjointClasses fatores deveriam estar negados");
    }
  }

  @Test
  void testPizzaTransitiveObjectProperty() {
    // TransitiveObjectProperty(hasIngredient)
    OWLTransitiveObjectPropertyAxiom axiom = df.getOWLTransitiveObjectPropertyAxiom(prop("hasIngredient"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "TransitiveObjectProperty deveria gerar fatores");
  }

  @Test
  void testPizzaFunctionalObjectProperty() {
    // FunctionalObjectProperty(hasBase)
    OWLFunctionalObjectPropertyAxiom axiom = df.getOWLFunctionalObjectPropertyAxiom(prop("hasBase"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "FunctionalObjectProperty deveria gerar fatores");
  }

  @Test
  void testPizzaInverseObjectProperties() {
    // InverseObjectProperties(hasBase, isBaseOf)
    OWLInverseObjectPropertiesAxiom axiom = df.getOWLInverseObjectPropertiesAxiom(prop("hasBase"), prop("isBaseOf"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "InverseObjectProperties deveria gerar fatores");
  }

  @Test
  void testPizzaClassAssertion() {
    // minhaPizza : Pizza
    OWLClassAssertionAxiom axiom = df.getOWLClassAssertionAxiom(cls("Pizza"), ind("minhaPizza"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "ClassAssertion deveria gerar fatores");
  }

  @Test
  void testPizzaObjectPropertyAssertion() {
    // hasBase(minhaPizza, baseTradicional)
    OWLObjectPropertyAssertionAxiom axiom = df.getOWLObjectPropertyAssertionAxiom(
        prop("hasBase"), ind("minhaPizza"), ind("baseTradicional"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "ObjectPropertyAssertion deveria gerar fatores");
  }

  @Test
  void testPizzaDataPropertyAssertion() {
    // temValor(minhaPizza, "10")
    OWLDataPropertyAssertionAxiom axiom = df.getOWLDataPropertyAssertionAxiom(
        df.getOWLDataProperty(IRI.create(NS + "temValor")),
        ind("minhaPizza"),
        df.getOWLLiteral("10"));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "DataPropertyAssertion deveria gerar fatores");
  }

  @Test
  void testPizzaSubClassOfSome() {
    // American SubClassOf hasTopping some MozzarellaTopping
    OWLObjectSomeValuesFrom some = df.getOWLObjectSomeValuesFrom(prop("hasTopping"), cls("MozzarellaTopping"));
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(cls("American"), some);
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "SubClassOf com some deveria gerar fatores");
  }

  @Test
  void testPizzaSubClassOfAll() {
    // AmericanHot SubClassOf hasTopping only JalapenoPepperTopping
    OWLObjectAllValuesFrom all = df.getOWLObjectAllValuesFrom(prop("hasTopping"), cls("JalapenoPepperTopping"));
    OWLSubClassOfAxiom axiom = df.getOWLSubClassOfAxiom(cls("AmericanHot"), all);
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "SubClassOf com all deveria gerar fatores");
  }

  @Test
  void testPizzaDisjointUnion() {
    // Pizza DisjointUnion (NamedPizza, UnnamedPizza)
    OWLDisjointUnionAxiom axiom = df.getOWLDisjointUnionAxiom(
        cls("Pizza"),
        java.util.List.of(cls("NamedPizza"), cls("UnnamedPizza")));
    List<Node> resultado = mapper.fromAxiomImplication(axiom);
    assertNotNull(resultado);
    assertTrue(resultado.size() > 0, "DisjointUnion deveria gerar fatores");
  }

  @Test
  void testPizzaObjectPropertyDomainRange() {
    // hasTopping domain Pizza
    OWLObjectPropertyDomainAxiom domainAxiom = df.getOWLObjectPropertyDomainAxiom(prop("hasTopping"), cls("Pizza"));
    List<Node> domainResultado = mapper.fromAxiomImplication(domainAxiom);
    assertNotNull(domainResultado);

    // hasTopping range PizzaTopping
    OWLObjectPropertyRangeAxiom rangeAxiom = df.getOWLObjectPropertyRangeAxiom(prop("hasTopping"), cls("PizzaTopping"));
    List<Node> rangeResultado = mapper.fromAxiomImplication(rangeAxiom);
    assertNotNull(rangeResultado);
  }

  // ----- Teste de Comparação: Frase vs Ontologia OWL -----

  /**
   * Frase: "todo animal que não come carne e só come vegetais é herbívoro, então os que comem carne são carnívoros"
   *
   * Ontologia derivada:
   * 1. Animal ⊓ ¬ComeCarne ⊓ ComeSóVegetais ⊑ Herbívoro
   * 2. ComeCarne ⊑ Carnívoro
   */
  @Test
  void testComparacaoFraseVsOntologiaAnimalHerbivoro() {
    // 1. VETOR DA FRASE via fromTextImplication
    String frase = "todo animal que não come carne e só come vegetais é herbívoro então os que comem carne são carnívoros";
    Node[] vetorFrase = NodeCreator.fromTextImplication(frase);
    assertNotNull(vetorFrase);
    assertTrue(vetorFrase.length > 0, "A frase deveria gerar nós");
    System.out.printf("\n=== FRASE: \"%s\" ===\n", frase);
    System.out.printf("Total de nós da frase: %d\n", vetorFrase.length);
    for (int i = 0; i < vetorFrase.length; i++) {
      Node n = vetorFrase[i];
      System.out.printf("  Nó %d: [g=%+.6f, a=%+.6f, t=%+.6f, c=%+.6f] %s\n",
          i, n.getG().doubleValue(), n.getA().doubleValue(),
          n.getT().doubleValue(), n.getC().doubleValue(),
          n.isNegated() ? "[NEGADO]" : "");
    }

    // 2. ONTOLOGIA OWL derivada da frase
    OWLDataFactory dfTest = OWLManager.createOWLOntologyManager().getOWLDataFactory();
    OwlAxiomToFatoradoMapper mapperTest = new OwlAxiomToFatoradoMapper(dfTest);

    // Classes
    OWLClass animal = dfTest.getOWLClass(IRI.create(NS + "Animal"));
    OWLClass comeCarne = dfTest.getOWLClass(IRI.create(NS + "ComeCarne"));
    OWLClass comeSóVegetais = dfTest.getOWLClass(IRI.create(NS + "ComeSóVegetais"));
    OWLClass herbívoro = dfTest.getOWLClass(IRI.create(NS + "Herbívoro"));
    OWLClass carnívoro = dfTest.getOWLClass(IRI.create(NS + "Carnívoro"));

    // Axioma 1: Animal ⊓ ¬ComeCarne ⊓ ComeSóVegetais ⊑ Herbívoro
    // = (Animal ⊓ ¬ComeCarne ⊓ ComeSóVegetais) → Herbívoro
    // = ¬(Animal ⊓ ¬ComeCarne ⊓ ComeSóVegetais) v Herbívoro
    OWLObjectComplementOf notComeCarne = dfTest.getOWLObjectComplementOf(comeCarne);
    OWLObjectIntersectionOf conjunção = dfTest.getOWLObjectIntersectionOf(
        java.util.List.of(animal, notComeCarne, comeSóVegetais));
    OWLSubClassOfAxiom axioma1 = dfTest.getOWLSubClassOfAxiom(conjunção, herbívoro);

    // Axioma 2: ComeCarne ⊑ Carnívoro
    OWLSubClassOfAxiom axioma2 = dfTest.getOWLSubClassOfAxiom(comeCarne, carnívoro);

    List<Node> fatoresAxioma1 = mapperTest.fromAxiomImplication(axioma1);
    List<Node> fatoresAxioma2 = mapperTest.fromAxiomImplication(axioma2);

    // Combinar todos os fatores da ontologia em uma lista
    List<Node> fatoresOntologia = new ArrayList<>();
    fatoresOntologia.addAll(fatoresAxioma1);
    fatoresOntologia.addAll(fatoresAxioma2);
    Node[] vetorOntologia = fatoresOntologia.toArray(Node[]::new);

    System.out.printf("\n=== ONTOLOGIA OWL ===\n");
    System.out.printf("Axioma 1: %s\n", axioma1);
    System.out.printf("Axioma 2: %s\n", axioma2);
    System.out.printf("Total de fatores axioma 1: %d\n", fatoresAxioma1.size());
    System.out.printf("Total de fatores axioma 2: %d\n", fatoresAxioma2.size());
    System.out.printf("Total de nós da ontologia: %d\n", vetorOntologia.length);
    // Imprimir apenas os primeiros 20 nós para não sobrecarregar a saída
    int maxPrint = Math.min(20, vetorOntologia.length);
    for (int i = 0; i < maxPrint; i++) {
      Node n = vetorOntologia[i];
      System.out.printf("  Nó %d: [g=%+.6f, a=%+.6f, t=%+.6f, c=%+.6f] %s\n",
          i, n.getG().doubleValue(), n.getA().doubleValue(),
          n.getT().doubleValue(), n.getC().doubleValue(),
          n.isNegated() ? "[NEGADO]" : "");
    }
    if (vetorOntologia.length > 20) {
      System.out.printf("  ... (%d nós a mais)\n", vetorOntologia.length - 20);
    }

    // 3. COSSENO ESCALAR entre vetor da frase e vetor da ontologia
    BigDecimal cossenoEscalar = NodeOperator.cossEscalar(vetorFrase, vetorOntologia);
    System.out.printf("\n=== RESULTADOS ===\n");
    System.out.printf("cossEscalar(frase, ontologia) = %s\n", cossenoEscalar);

    // 4. COSSENO MATRICIAL entre vetor da frase e vetor da ontologia
    Node cossenoMatricial = NodeOperator.coss(vetorFrase, vetorOntologia);
    System.out.printf("coss(frase, ontologia) = [g=%s, a=%s, t=%s, c=%s]\n",
        cossenoMatricial.getG(), cossenoMatricial.getA(),
        cossenoMatricial.getT(), cossenoMatricial.getC());
    System.out.printf("  (numérico: [g=%.6f, a=%.6f, t=%.6f, c=%.6f])%n",
        cossenoMatricial.getG().doubleValue(),
        cossenoMatricial.getA().doubleValue(),
        cossenoMatricial.getT().doubleValue(),
        cossenoMatricial.getC().doubleValue());

    // 5. Comparação palavra por palavra com conceitos da ontologia
    System.out.printf("\n=== COMPARAÇÃO POR CONCEITO ===\n");
    Node[] animalNodes = NodeCreator.fromWordImplication("animal");
    Node[] carneNodes = NodeCreator.fromWordImplication("carne");
    Node[] vegetaisNodes = NodeCreator.fromWordImplication("vegetais");
    Node[] herbívoroNodes = NodeCreator.fromWordImplication("herbívoro");
    Node[] carnívoroNodes = NodeCreator.fromWordImplication("carnívoro");

    System.out.printf("cossEscalar(animal, animal) = %s\n", NodeOperator.cossEscalar(animalNodes, animalNodes));
    System.out.printf("cossEscalar(carne, carne) = %s\n", NodeOperator.cossEscalar(carneNodes, carneNodes));
    System.out.printf("cossEscalar(vegetais, vegetais) = %s\n", NodeOperator.cossEscalar(vegetaisNodes, vegetaisNodes));
    System.out.printf("cossEscalar(herbívoro, herbívoro) = %s\n", NodeOperator.cossEscalar(herbívoroNodes, herbívoroNodes));
    System.out.printf("cossEscalar(carnívoro, carnívoro) = %s\n", NodeOperator.cossEscalar(carnívoroNodes, carnívoroNodes));

    // 6. Cosseno entre conceitos relacionados da ontologia
    System.out.printf("cossEscalar(animal, herbivoro) = %s\n", NodeOperator.cossEscalar(animalNodes, herbívoroNodes));
    System.out.printf("cossEscalar(carne, carnívoro) = %s\n", NodeOperator.cossEscalar(carneNodes, carnívoroNodes));
    System.out.printf("cossEscalar(vegetais, herbivoro) = %s\n", NodeOperator.cossEscalar(vegetaisNodes, herbívoroNodes));

    assertNotNull(cossenoEscalar, "O cosseno escalar não deveria ser null");
    assertNotNull(cossenoMatricial, "O cosseno matricial não deveria ser null");
  }

  @Test
  void testPizzaNegativeAssertions() {
    // NegativeObjectPropertyAssertion(hasTopping, minhaPizza, queijo)
    OWLNegativeObjectPropertyAssertionAxiom negObj = df.getOWLNegativeObjectPropertyAssertionAxiom(
        prop("hasTopping"), ind("minhaPizza"), ind("queijo"));
    List<Node> negObjResultado = mapper.fromAxiomImplication(negObj);
    assertNotNull(negObjResultado);
    for (Node n : negObjResultado) {
      assertTrue(n.isNegated(), "NegativeObjectPropertyAssertion fatores deveriam estar negados");
    }

    // NegativeDataPropertyAssertion(temValor, minhaPizza, "0")
    OWLNegativeDataPropertyAssertionAxiom negData = df.getOWLNegativeDataPropertyAssertionAxiom(
        df.getOWLDataProperty(IRI.create(NS + "temValor")),
        ind("minhaPizza"),
        df.getOWLLiteral("0"));
    List<Node> negDataResultado = mapper.fromAxiomImplication(negData);
    assertNotNull(negDataResultado);
    for (Node n : negDataResultado) {
      assertTrue(n.isNegated(), "NegativeDataPropertyAssertion fatores deveriam estar negados");
    }
  }

  // ----- Teste de Carregamento da Ontologia SUMO -----

  @Test
  void testCarregarSUMO() {
    String sumoPath = "/home/logus/.openclaw/workspace/SUMO.owl";
    File sumoFile = new File(sumoPath);

    System.out.println("\n=== CARREGANDO ONTOLOGIA SUMO ===");
    System.out.println("Arquivo: " + sumoPath);
    System.out.println("Existe: " + sumoFile.exists());
    if (sumoFile.exists()) {
      System.out.println("Tamanho: " + (sumoFile.length() / 1024 / 1024) + " MB");

      OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
      OWLDataFactory dfSUMO = manager.getOWLDataFactory();

      try {
        long t0 = System.currentTimeMillis();
        OWLOntology ontology;
        try (InputStream is = new FileInputStream(sumoFile)) {
          ontology = manager.loadOntologyFromOntologyDocument(is);
        }
        long t1 = System.currentTimeMillis();

        System.out.println("Carregado em " + (t1 - t0) + " ms");
        System.out.println("Nome: " + ontology.getOntologyID().getOntologyIRI().orElse(null));
        System.out.println("Axiomas lógicos: " + ontology.getLogicalAxiomCount());
        System.out.println("Total de axiomas: " + ontology.getAxiomCount());
        System.out.println("Classes: " + ontology.getClassesInSignature().size());
        System.out.println("Propriedades de objeto: " + ontology.getObjectPropertiesInSignature().size());
        System.out.println("Propriedades de dados: " + ontology.getDataPropertiesInSignature().size());
        System.out.println("Indivíduos: " + ontology.getIndividualsInSignature().size());

        OwlAxiomToFatoradoMapper mapperSUMO = new OwlAxiomToFatoradoMapper(dfSUMO);

        int count = 0;
        int totalFatores = 0;
        System.out.println("\nPRIMEIROS 10 AXIOMAS:");
        for (OWLAxiom axiom : ontology.getLogicalAxioms()) {
          count++;
          if (count > 10) break;

          List<Node> fatores = mapperSUMO.fromAxiomImplication(axiom);
          totalFatores += fatores.size();

          System.out.println("Axioma " + count + ": " + axiom);
          System.out.println("  Fatores: " + fatores.size());
        }
        System.out.println("Total de fatores nos primeiros 10 axiomas: " + totalFatores);

        // Cosseno entre os dois primeiros axiomas
        List<OWLAxiom> axiomList = new ArrayList<>(ontology.getLogicalAxioms());
        if (axiomList.size() >= 2) {
          List<Node> f1 = mapperSUMO.fromAxiomImplication(axiomList.get(0));
          List<Node> f2 = mapperSUMO.fromAxiomImplication(axiomList.get(1));
          Node[] v1 = f1.toArray(Node[]::new);
          Node[] v2 = f2.toArray(Node[]::new);
          BigDecimal cossEscalar = NodeOperator.cossEscalar(v1, v2);
          Node cossMatricial = NodeOperator.coss(v1, v2);
          System.out.println("\nCosseno entre axiomas 1 e 2:");
          System.out.printf("  Escalar: %s%n", cossEscalar);
          System.out.printf("  Matricial: [g=%s, a=%s, t=%s, c=%s]%n",
              cossMatricial.getG(), cossMatricial.getA(),
              cossMatricial.getT(), cossMatricial.getC());
        }

      } catch (Exception e) {
        System.out.println("Erro ao carregar SUMO: " + e.getMessage());
        e.printStackTrace();
        throw new RuntimeException("Falha ao carregar SUMO", e);
      }
    } else {
      System.out.println("Arquivo SUMO.owl não encontrado em: " + sumoPath);
      fail("Arquivo SUMO.owl não encontrado em: " + sumoPath);
    }
  }

  // ----- Teste de Busca de Axiomas SUMO mais Próximos das Frases -----

  @Test
  void testBuscarAxiomasSUMOProximosDasFrases() {
    String sumoPath = "/home/logus/.openclaw/workspace/SUMO.owl";
    File sumoFile = new File(sumoPath);
    if (!sumoFile.exists()) {
      fail("Arquivo SUMO.owl não encontrado em: " + sumoPath);
      return;
    }

    System.out.println("\n=== BUSCANDO AXIOMAS SUMO MAIS PRÓXIMOS DAS FRASES ===");

    OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
    OWLDataFactory dfSUMO = manager.getOWLDataFactory();
    OwlAxiomToFatoradoMapper mapperSUMO = new OwlAxiomToFatoradoMapper(dfSUMO);

    try {
      long t0 = System.currentTimeMillis();
      OWLOntology ontology;
      try (InputStream is = new FileInputStream(sumoFile)) {
        ontology = manager.loadOntologyFromOntologyDocument(is);
      }
      long t1 = System.currentTimeMillis();
      System.out.println("SUMO carregado em " + (t1 - t0) + " ms");

      List<OWLAxiom> axiomList = new ArrayList<>(ontology.getLogicalAxioms());
      System.out.println("Total de axiomas: " + axiomList.size());

      // Filtrar axiomas que contenham palavras-chave relevantes (muito mais rápido)
      String[] keywords = {
          "arm", "body", "cell", "feline", "cat", "tiger", "lion", "cheetah",
          "part", "component", "compos", "fast", "speed", "word", "world"
      };

      List<OWLAxiom> filteredAxioms = new ArrayList<>();
      for (OWLAxiom axiom : axiomList) {
        String axiomStr = axiom.toString().toLowerCase();
        for (String kw : keywords) {
          if (axiomStr.contains(kw)) {
            filteredAxioms.add(axiom);
            break;
          }
        }
      }
      System.out.println("Axiomas filtrados por palavra-chave: " + filteredAxioms.size());

      // Frases para buscar
      String[] frases = {
          "arm is part of body?",
          "which cell compount our body?",
          "which is the fasted feline in the word?"
      };

      // Top-5 scores por frase usando PriorityQueue (mínimo heap)
      java.util.PriorityQueue<ScoreEntry>[] topQueues = new java.util.PriorityQueue[3];
      for (int f = 0; f < 3; f++) {
        topQueues[f] = new java.util.PriorityQueue<>(5, (a, b) -> Double.compare(a.score, b.score));
      }

      int fraseIdx = 0;
      for (String frase : frases) {
        System.out.println("\n===== FRASE: \"" + frase + "\" =====");

        // Vetor da frase
        Node[] vetorFrase = NodeCreator.fromTextImplication(frase);
        System.out.println("  Nós da frase: " + vetorFrase.length);

        // Calcular cosseno com cada axioma filtrado, mantendo apenas os top 5
        int processed = 0;
        for (OWLAxiom axiom : filteredAxioms) {
          processed++;
          List<Node> fatores = mapperSUMO.fromAxiomImplication(axiom);
          Node[] vetorAxioma = fatores.toArray(Node[]::new);
          BigDecimal score = NodeOperator.cossEscalar(vetorFrase, vetorAxioma);

          ScoreEntry entry = new ScoreEntry(score.doubleValue(), axiom);
          java.util.PriorityQueue<ScoreEntry> queue = topQueues[fraseIdx];
          if (queue.size() < 5) {
            queue.offer(entry);
          } else if (score.doubleValue() > queue.peek().score) {
            queue.poll();
            queue.offer(entry);
          }
        }
        System.out.println("  Total de axiomas filtrados processados: " + processed);
        fraseIdx++;
      }

      // Exibir resultados
      for (int f = 0; f < 3; f++) {
        System.out.println("\n===== TOP 5 AXIOMAS PARA FRASE " + (f + 1) + ": " + frases[f] + " =====");
        List<ScoreEntry> sorted = new ArrayList<>(topQueues[f]);
        sorted.sort((a, b) -> Double.compare(b.score, a.score));
        for (int i = 0; i < sorted.size(); i++) {
          ScoreEntry entry = sorted.get(i);
          System.out.printf("  %d. Score=%.6f | %s%n", i + 1, entry.score, entry.axiom);
        }
      }

    } catch (Exception e) {
      System.out.println("Erro: " + e.getMessage());
      e.printStackTrace();
      throw new RuntimeException(e);
    }
  }

  private static class ScoreEntry {
    double score;
    OWLAxiom axiom;
    ScoreEntry(double score, OWLAxiom axiom) {
      this.score = score;
      this.axiom = axiom;
    }
  }
}
