package com.ia.core.llm.service.tool.owl;

import com.ia.core.llm.model.tool.OwlToolType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitários para {@link OwlTool}.
 */
class OwlToolTest {

  private static final String ID = "id";

  @Test
  @DisplayName("subclassOf cria ferramenta com tipo correto")
  void subclassOf() {
    OwlTool t = OwlTool.subclassOf("A", "B");
    t.setId("id1");
    assertThat(t.getTipo()).isEqualTo(OwlToolType.SUBCLASS_OF);
    assertThat(t.getParametros()).containsEntry("subClass", "A");
    assertThat(t.getParametros()).containsEntry("superClass", "B");
    assertThat(t.execute()).isNotNull();
  }

  @Test
  @DisplayName("equivalentClasses cria ferramenta com tipo correto")
  void equivalentClasses() {
    OwlTool t = OwlTool.equivalentClasses("A", "B");
    t.setId("id2");
    assertThat(t.getTipo()).isEqualTo(OwlToolType.EQUIVALENT_CLASSES);
    assertThat(t.getParametros()).containsEntry("class1", "A");
    assertThat(t.getParametros()).containsEntry("class2", "B");
    assertThat(t.execute()).isNotNull();
  }

  @Test
  @DisplayName("objectPropertyDomain cria ferramenta")
  void objectPropertyDomain() {
    OwlTool t = OwlTool.objectPropertyDomain("p", "d");
    t.setId("id3");
    assertThat(t.getTipo()).isEqualTo(OwlToolType.OBJECT_PROPERTY_DOMAIN);
    assertThat(t.getParametros()).containsEntry("property", "p");
    assertThat(t.getParametros()).containsEntry("domain", "d");
    assertThat(t.execute()).isNotNull();
  }

  @Test
  @DisplayName("execute sem id lança exceção")
  void executeNoId() {
    OwlTool t = OwlTool.subclassOf("A", "B");
    assertThatThrownBy(t::execute).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("'id'");
  }

  @Test
  @DisplayName("execute com id em branco lança exceção")
  void executeBlankId() {
    OwlTool t = OwlTool.subclassOf("A", "B");
    t.setId("   ");
    assertThatThrownBy(t::execute).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("'id'");
  }

  @Test
  @DisplayName("execute sem tipo lança exceção")
  void executeNoTipo() {
    OwlTool t = new OwlTool(ID, null, Map.of("k", "v"), null);
    assertThatThrownBy(t::execute).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("'tipo'");
  }

  @Test
  @DisplayName("execute sem parâmetros lança exceção")
  void executeNoParametros() {
    OwlTool t = new OwlTool(ID, OwlToolType.SUBCLASS_OF, null, null);
    assertThatThrownBy(t::execute).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("'parametros'");
  }

  @Test
  @DisplayName("execute com parâmetros vazios lança exceção")
  void executeEmptyParametros() {
    OwlTool t = new OwlTool(ID, OwlToolType.SUBCLASS_OF, Map.of(), null);
    assertThatThrownBy(t::execute).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("'parametros'");
  }

  @Test
  @DisplayName("execute seta resultado")
  void executeSetsResult() {
    OwlTool t = OwlTool.subclassOf("A", "B");
    t.setId("id4");
    t.execute();
    assertThat(t.getResultado()).isNotNull();
  }

  @Test
  @DisplayName("execute usa a OWL API disponível no classpath")
  void executeUsesOwlApi() {
    OwlTool t = OwlTool.subclassOf("http://example.com/A", "http://example.com/B");
    t.setId(ID);
    Map<String, Object> resultado = t.execute();
    assertThat(resultado).containsEntry("status", "EXECUTADO_COM_OWL_API")
        .containsEntry("tipo", "SUBCLASS_OF");
    assertThat(resultado.get("axioma").toString()).startsWith("SubClassOf(");
    assertThat(resultado.get("timestamp")).isNotNull();
  }

  @Test
  @DisplayName("execute cai no resultado simulado quando a montagem falha")
  void executeFallsBackToSimulatedResult() {
    OwlTool t = new OwlTool(ID, OwlToolType.SUBCLASS_OF, Map.of("subClass", "A"), null);
    Map<String, Object> resultado = t.execute();
    assertThat(resultado).containsEntry("status", "SIMULADO")
        .containsEntry("owlApiDisponivel", false)
        .containsEntry("tipo", "SUBCLASS_OF");
    assertThat(resultado.get("motivo")).isNotNull();
    assertThat(t.getResultado()).isSameAs(resultado);
  }

  static Stream<Arguments> ferramentas() {
    return Stream.of(
        Arguments.of(OwlTool.subclassOf("A", "B"), OwlToolType.SUBCLASS_OF, "SubClassOf"),
        Arguments.of(OwlTool.equivalentClasses("A", "B"), OwlToolType.EQUIVALENT_CLASSES, "EquivalentClasses"),
        Arguments.of(OwlTool.objectPropertyDomain("P", "C"), OwlToolType.OBJECT_PROPERTY_DOMAIN, "ObjectPropertyDomain"),
        Arguments.of(OwlTool.objectPropertyRange("P", "C"), OwlToolType.OBJECT_PROPERTY_RANGE, "ObjectPropertyRange"),
        Arguments.of(OwlTool.subObjectProperty("P", "Q"), OwlToolType.SUB_OBJECT_PROPERTY, "SubObjectPropertyOf"),
        Arguments.of(OwlTool.equivalentProperties("P", "Q"), OwlToolType.EQUIVALENT_PROPERTIES, "EquivalentObjectProperties"),
        Arguments.of(OwlTool.inverseProperties("P", "Q"), OwlToolType.INVERSE_PROPERTIES, "InverseObjectProperties"),
        Arguments.of(OwlTool.transitiveProperty("P"), OwlToolType.TRANSITIVE_PROPERTY, "TransitiveObjectProperty"),
        Arguments.of(OwlTool.symmetricProperty("P"), OwlToolType.SYMMETRIC_PROPERTY, "SymmetricObjectProperty"),
        Arguments.of(OwlTool.asymmetricProperty("P"), OwlToolType.ASYMMETRIC_PROPERTY, "AsymmetricObjectProperty"),
        Arguments.of(OwlTool.reflexiveProperty("P"), OwlToolType.REFLEXIVE_PROPERTY, "ReflexiveObjectProperty"),
        Arguments.of(OwlTool.irreflexiveProperty("P"), OwlToolType.IRREFLEXIVE_PROPERTY, "IrreflexiveObjectProperty"),
        Arguments.of(OwlTool.functionalProperty("P"), OwlToolType.FUNCTIONAL_PROPERTY, "FunctionalObjectProperty"),
        Arguments.of(OwlTool.inverseFunctionalProperty("P"), OwlToolType.INVERSE_FUNCTIONAL_PROPERTY,
            "InverseFunctionalObjectProperty"),
        Arguments.of(OwlTool.hasKey("C", List.of("P", "Q")), OwlToolType.HAS_KEY, "HasKey"),
        Arguments.of(OwlTool.sameIndividual("a", "b"), OwlToolType.SAME_INDIVIDUAL, "SameIndividual"),
        Arguments.of(OwlTool.differentIndividual("a", "b"), OwlToolType.DIFFERENT_INDIVIDUAL, "DifferentIndividuals"),
        Arguments.of(OwlTool.classAssertion("a", "C"), OwlToolType.CLASS_ASSERTION, "ClassAssertion"),
        Arguments.of(OwlTool.propertyAssertion("a", "P", "v"), OwlToolType.PROPERTY_ASSERTION,
            "ObjectPropertyAssertion"),
        Arguments.of(OwlTool.negativePropertyAssertion("a", "P", "v"), OwlToolType.NEGATIVE_PROPERTY_ASSERTION,
            "NegativeObjectPropertyAssertion")
    );
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("ferramentas")
  @DisplayName("cada tipo de ferramenta executa e monta o axioma esperado")
  void executaTodosOsTipos(OwlTool ferramenta, OwlToolType tipoEsperado, String axiomaEsperado) {
    ferramenta.setId(ID);
    assertThat(ferramenta.getTipo()).isEqualTo(tipoEsperado);

    Map<String, Object> resultado = ferramenta.execute();

    assertThat(resultado).containsEntry("status", "EXECUTADO_COM_OWL_API")
        .containsEntry("tipo", tipoEsperado.name());
    assertThat(resultado.get("axioma").toString()).startsWith(axiomaEsperado + "(");
  }

  @Test
  @DisplayName("hasKey com valor que não é lista usa lista vazia")
  void hasKeyComValorNaoLista() {
    OwlTool t = new OwlTool(ID, OwlToolType.HAS_KEY, Map.of("className", "C", "keys", "P"), null);
    Map<String, Object> resultado = t.execute();
    assertThat(resultado.get("axioma").toString()).startsWith("HasKey(");
  }

  @Test
  @DisplayName("construtor completo preenche todos os campos")
  void construtorCompleto() {
    OwlTool t = new OwlTool("x", OwlToolType.CLASS_ASSERTION,
        Map.of("individual", "a", "className", "C"), Map.of("status", "ok"));
    assertThat(t.getId()).isEqualTo("x");
    assertThat(t.getTipo()).isEqualTo(OwlToolType.CLASS_ASSERTION);
    assertThat(t.getParametros()).containsEntry("individual", "a");
    assertThat(t.getResultado()).containsEntry("status", "ok");
  }
}
