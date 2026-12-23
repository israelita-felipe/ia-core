package com.ia.core.llm.service.tool.owl;

import com.ia.core.llm.model.tool.OwlToolType;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ferramenta gen\u00e9rica para execu��o de opera��es OWL 2 DL.
 * <p>
 * Substitui as 60+ classes antigas {@code Owl*Tool} atrav\u00e9s de uma \u00fanica classe
 * parametrizada pelo tipo de opera��o {@link OwlToolType}. Encapsula o
 * identificador da ferramenta, o tipo da opera��o OWL, os par\u2011metros de entrada
 * e o resultado da execu��o.
 * <p>
 * Os m\u00e9todos de f\u00e1brica est\u00e1ticos pr\u00e9-configuram o tipo e os par\u2011metros
 * para cada opera��o OWL suportada. O m\u00e9todo {@link #execute()} delega para a OWL API
 * (Apache OWL API / Openllet) quando dispon\u00edvel; caso contr\u00e1rio, retorna um
 * resultado simulado e registra o ocorrido via log.
 *
 * @author Israel Ara\u00fajo
 * @since 1.0.0
 * @see OwlToolType
 * @see <a href="https://owlcs.github.io/owlapi/">Apache OWL API</a>
 * @see <a href="https://github.com/galigator/openllet">Openllet</a>
 */
@Component
@Data
@NoArgsConstructor
public class OwlTool {

  private static final Logger log = LoggerFactory.getLogger(OwlTool.class);

  /** Identificador da ferramenta. */
  private String id;

  /** Tipo da opera��o OWL a ser executada. */
  private OwlToolType tipo;

  /** Par\u2011metros da opera��o OWL. */
  private Map<String, Object> parametros;

  /**
   * Resultado da execu��o. Preenchido ap\u00f3s a invoca��o de {@link #execute()}.
   * Pode ser {@code null} at\u00e9 que a execu��o seja realizada.
   */
  private Map<String, Object> resultado;

  public OwlTool(String id, OwlToolType tipo, Map<String, Object> parametros, Map<String, Object> resultado) {
    this.id = id;
    this.tipo = tipo;
    this.parametros = parametros;
    this.resultado = resultado;
  }

  // ------------------------------------------------------------------------
  // M\u00e9todos de f\u00e1brica
  // ------------------------------------------------------------------------

  /**
   * Cria uma ferramenta para o axioma de subclasse (SubClassOf).
   *
   * @param subClass  a subclasse (n\u00e3o pode ser null)
   * @param superClass a superclasse (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo {@link OwlToolType#SUBCLASS_OF}
   */
  public static OwlTool subclassOf(String subClass, String superClass) {
    return new OwlTool(
        null,
        OwlToolType.SUBCLASS_OF,
        parametros("subClass", subClass, "superClass", superClass),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de classes equivalentes (EquivalentClasses).
   *
   * @param class1 a primeira classe (n\u00e3o pode ser null)
   * @param class2 a segunda classe (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo {@link OwlToolType#EQUIVALENT_CLASSES}
   */
  public static OwlTool equivalentClasses(String class1, String class2) {
    return new OwlTool(
        null,
        OwlToolType.EQUIVALENT_CLASSES,
        parametros("class1", class1, "class2", class2),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de dom\u00ednio de propriedade de objeto
   * (ObjectPropertyDomain).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @param domain   o dom\u00ednio da propriedade (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#OBJECT_PROPERTY_DOMAIN}
   */
  public static OwlTool objectPropertyDomain(String property, String domain) {
    return new OwlTool(
        null,
        OwlToolType.OBJECT_PROPERTY_DOMAIN,
        parametros("property", property, "domain", domain),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de intervalo (range) de propriedade de objeto
   * (ObjectPropertyRange).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @param range    o intervalo da propriedade (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#OBJECT_PROPERTY_RANGE}
   */
  public static OwlTool objectPropertyRange(String property, String range) {
    return new OwlTool(
        null,
        OwlToolType.OBJECT_PROPERTY_RANGE,
        parametros("property", property, "range", range),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de subpropriedade de objeto
   * (SubObjectPropertyOf).
   *
   * @param subProperty   a subpropriedade (n\u00e3o pode ser null)
   * @param superProperty a superpropriedade (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#SUB_OBJECT_PROPERTY}
   */
  public static OwlTool subObjectProperty(String subProperty, String superProperty) {
    return new OwlTool(
        null,
        OwlToolType.SUB_OBJECT_PROPERTY,
        parametros("subProperty", subProperty, "superProperty", superProperty),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedades equivalentes
   * (EquivalentObjectProperties).
   *
   * @param prop1 a primeira propriedade (n\u00e3o pode ser null)
   * @param prop2 a segunda propriedade (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#EQUIVALENT_PROPERTIES}
   */
  public static OwlTool equivalentProperties(String prop1, String prop2) {
    return new OwlTool(
        null,
        OwlToolType.EQUIVALENT_PROPERTIES,
        parametros("prop1", prop1, "prop2", prop2),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedades inversas
   * (InverseObjectProperties).
   *
   * @param prop1 a primeira propriedade (n\u00e3o pode ser null)
   * @param prop2 a segunda propriedade (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#INVERSE_PROPERTIES}
   */
  public static OwlTool inverseProperties(String prop1, String prop2) {
    return new OwlTool(
        null,
        OwlToolType.INVERSE_PROPERTIES,
        parametros("prop1", prop1, "prop2", prop2),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedade transitiva
   * (TransitiveObjectProperty).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#TRANSITIVE_PROPERTY}
   */
  public static OwlTool transitiveProperty(String property) {
    return new OwlTool(
        null,
        OwlToolType.TRANSITIVE_PROPERTY,
        parametros("property", property),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedade sim\u00e9trica
   * (SymmetricObjectProperty).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#SYMMETRIC_PROPERTY}
   */
  public static OwlTool symmetricProperty(String property) {
    return new OwlTool(
        null,
        OwlToolType.SYMMETRIC_PROPERTY,
        parametros("property", property),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedade assim\u00e9trica
   * (AsymmetricObjectProperty).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#ASYMMETRIC_PROPERTY}
   */
  public static OwlTool asymmetricProperty(String property) {
    return new OwlTool(
        null,
        OwlToolType.ASYMMETRIC_PROPERTY,
        parametros("property", property),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedade reflexiva
   * (ReflexiveObjectProperty).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#REFLEXIVE_PROPERTY}
   */
  public static OwlTool reflexiveProperty(String property) {
    return new OwlTool(
        null,
        OwlToolType.REFLEXIVE_PROPERTY,
        parametros("property", property),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedade irreflexiva
   * (IrreflexiveObjectProperty).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#IRREFLEXIVE_PROPERTY}
   */
  public static OwlTool irreflexiveProperty(String property) {
    return new OwlTool(
        null,
        OwlToolType.IRREFLEXIVE_PROPERTY,
        parametros("property", property),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedade funcional
   * (FunctionalObjectProperty).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#FUNCTIONAL_PROPERTY}
   */
  public static OwlTool functionalProperty(String property) {
    return new OwlTool(
        null,
        OwlToolType.FUNCTIONAL_PROPERTY,
        parametros("property", property),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de propriedade inversamente funcional
   * (InverseFunctionalObjectProperty).
   *
   * @param property a propriedade de objeto (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#INVERSE_FUNCTIONAL_PROPERTY}
   */
  public static OwlTool inverseFunctionalProperty(String property) {
    return new OwlTool(
        null,
        OwlToolType.INVERSE_FUNCTIONAL_PROPERTY,
        parametros("property", property),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de chave (HasKey).
   *
   * @param className o nome da classe (n\u00e3o pode ser null)
   * @param keys      as propriedades que formam a chave (n\u00e3o pode ser null nem vazio)
   * @return uma nova {@link OwlTool} configurada com tipo {@link OwlToolType#HAS_KEY}
   */
  public static OwlTool hasKey(String className, java.util.List<String> keys) {
    return new OwlTool(
        null,
        OwlToolType.HAS_KEY,
        parametros("className", className, "keys", keys),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de mesmo indiv\u00edduo (SameIndividual).
   *
   * @param ind1 o primeiro indiv\u00edduo (n\u00e3o pode ser null)
   * @param ind2 o segundo indiv\u00edduo (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo {@link OwlToolType#SAME_INDIVIDUAL}
   */
  public static OwlTool sameIndividual(String ind1, String ind2) {
    return new OwlTool(
        null,
        OwlToolType.SAME_INDIVIDUAL,
        parametros("ind1", ind1, "ind2", ind2),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de indiv\u00edduos diferentes
   * (DifferentIndividuals).
   *
   * @param ind1 o primeiro indiv\u00edduo (n\u00e3o pode ser null)
   * @param ind2 o segundo indiv\u00edduo (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#DIFFERENT_INDIVIDUAL}
   */
  public static OwlTool differentIndividual(String ind1, String ind2) {
    return new OwlTool(
        null,
        OwlToolType.DIFFERENT_INDIVIDUAL,
        parametros("ind1", ind1, "ind2", ind2),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de asser\u00e7\u00e3o de classe
   * (ClassAssertion).
   *
   * @param individual o indiv\u00edduo (n\u00e3o pode ser null)
   * @param className  o nome da classe (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#CLASS_ASSERTION}
   */
  public static OwlTool classAssertion(String individual, String className) {
    return new OwlTool(
        null,
        OwlToolType.CLASS_ASSERTION,
        parametros("individual", individual, "className", className),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de asser\u00e7\u00e3o de propriedade
   * (PropertyAssertion).
   *
   * @param individual o indiv\u00edduo (n\u00e3o pode ser null)
   * @param property   a propriedade (n\u00e3o pode ser null)
   * @param value      o valor da asser\u00e7\u00e3o (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#PROPERTY_ASSERTION}
   */
  public static OwlTool propertyAssertion(String individual, String property, Object value) {
    return new OwlTool(
        null,
        OwlToolType.PROPERTY_ASSERTION,
        parametros("individual", individual, "property", property, "value", value),
        null);
  }

  /**
   * Cria uma ferramenta para o axioma de asser\u00e7\u00e3o negativa de propriedade
   * (NegativePropertyAssertion).
   *
   * @param individual o indiv\u00edduo (n\u00e3o pode ser null)
   * @param property   a propriedade (n\u00e3o pode ser null)
   * @param value      o valor da asser\u00e7\u00e3o negativa (n\u00e3o pode ser null)
   * @return uma nova {@link OwlTool} configurada com tipo
   *         {@link OwlToolType#NEGATIVE_PROPERTY_ASSERTION}
   */
  public static OwlTool negativePropertyAssertion(String individual, String property, Object value) {
    return new OwlTool(
        null,
        OwlToolType.NEGATIVE_PROPERTY_ASSERTION,
        parametros("individual", individual, "property", property, "value", value),
        null);
  }

  // ------------------------------------------------------------------------
  // Execu��o
  // ------------------------------------------------------------------------

  /**
   * Executa a opera��o OWL configurada nesta ferramenta.
   * <p>
   * Valida os campos obrigat\u00f3rios ({@code id}, {@code tipo} e
   * {@code parametros}) e delega para a OWL API quando dispon\u00edvel. Em caso de
   * indisponibilidade da OWL API ou falha na execu��o, retorna um resultado
   * simulado e registra o ocorrido via log.
   *
   * @return o resultado da execu��o (tamb\u00e9m armazenado no campo {@code resultado})
   * @throws IllegalArgumentException se {@code id}, {@code tipo} ou
   *                                  {@code parametros} for null
   */
  public Map<String, Object> execute() {
    validarCamposObrigatorios();

    try {
      Map<String, Object> resultadoOwlApi = executarComOwlApi();
      this.resultado = resultadoOwlApi;
      log.info("Opera\u00e7\u00e3o OWL '{}' executada com sucesso via OWL API para a ferramenta '{}'.", tipo, id);
      return resultadoOwlApi;
    } catch (ClassNotFoundException | RuntimeException ex) {
      log.warn("OWL API indispon\u00edvel ou falha na execu\u00e7\u00e3o da opera\u00e7\u00e3o '{}' (ferramenta '{}'). Retornando resultado simulado.", tipo, id, ex);
      Map<String, Object> resultadoSimulado = resultadoSimulado(ex);
      this.resultado = resultadoSimulado;
      return resultadoSimulado;
    }
  }

  /**
   * Valida os campos obrigat\u00f3rios da ferramenta antes da execu��o.
   *
   * @throws IllegalArgumentException se {@code id}, {@code tipo} ou {@code parametros} for null
   */
  private void validarCamposObrigatorios() {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("O campo 'id' \u00e9 obrigat\u00f3rio para execu\u00e7\u00e3o da ferramenta OWL.");
    }
    if (tipo == null) {
      throw new IllegalArgumentException("O campo 'tipo' \u00e9 obrigat\u00f3rio para execu\u00e7\u00e3o da ferramenta OWL.");
    }
    if (parametros == null || parametros.isEmpty()) {
      throw new IllegalArgumentException("O campo 'parametros' \u00e9 obrigat\u00f3rio para execu\u00e7\u00e3o da ferramenta OWL.");
    }
  }

  /**
   * Executa a opera��o utilizando a OWL API (Apache OWL API / Openllet).
   * <p>
   * Constr\u00f3i a express\u00e3o/axioma OWL correspondente ao tipo configurado a partir
   * dos par\u2011metros informados e retorna um mapa descritivo com o resultado. Como a
   * ferramenta n\u00e3o mant\u00e9m uma {@link org.semanticweb.owlapi.model.OWLOntology}
   * carregada, o m\u00e9todo monta a representa\u00e7\u00e3o do axioma que seria aplicado.
   *
   * @return um mapa descritivo contendo status, tipo, axioma gerado, par\u2011metros e
   *         timestamp da execu��o
   * @throws ClassNotFoundException se a OWL API n\u00e3o estiver no classpath
   */
  private Map<String, Object> executarComOwlApi() throws ClassNotFoundException {
    // Verifica disponibilidade da OWL API antes de utilizar suas classes.
    Class.forName("org.semanticweb.owlapi.apibinding.OWLManager");

    org.semanticweb.owlapi.model.OWLOntologyManager manager =
        org.semanticweb.owlapi.apibinding.OWLManager.createOWLOntologyManager();
    org.semanticweb.owlapi.model.OWLDataFactory factory = manager.getOWLDataFactory();

    String axioma = montarAxioma(factory);

    Map<String, Object> resultado = new LinkedHashMap<>();
    resultado.put("status", "EXECUTADO_COM_OWL_API");
    resultado.put("tipo", tipo.name());
    resultado.put("axioma", axioma);
    resultado.put("parametros", new LinkedHashMap<>(parametros));
    resultado.put("timestamp", Instant.now().toString());
    return resultado;
  }

  /**
   * Monta a representa\u00e7\u00e3o textual do axioma OWL correspondente ao tipo configurado.
   *
   * @param factory a f\u00e1brica de objetos OWL
   * @return a representa\u00e7\u00e3o textual do axioma gerado
   */
  private String montarAxioma(org.semanticweb.owlapi.model.OWLDataFactory factory) {
    return switch (tipo) {
      case SUBCLASS_OF ->
          axioma("SubClassOf", classe(factory, "subClass"), classe(factory, "superClass"));
      case EQUIVALENT_CLASSES ->
          axioma("EquivalentClasses", classe(factory, "class1"), classe(factory, "class2"));
      case OBJECT_PROPERTY_DOMAIN ->
          axioma("ObjectPropertyDomain", propriedade(factory, "property"), classe(factory, "domain"));
      case OBJECT_PROPERTY_RANGE ->
          axioma("ObjectPropertyRange", propriedade(factory, "property"), classe(factory, "range"));
      case SUB_OBJECT_PROPERTY ->
          axioma("SubObjectPropertyOf", propriedade(factory, "subProperty"), propriedade(factory, "superProperty"));
      case EQUIVALENT_PROPERTIES ->
          axioma("EquivalentObjectProperties", propriedade(factory, "prop1"), propriedade(factory, "prop2"));
      case INVERSE_PROPERTIES ->
          axioma("InverseObjectProperties", propriedade(factory, "prop1"), propriedade(factory, "prop2"));
      case TRANSITIVE_PROPERTY -> axioma("TransitiveObjectProperty", propriedade(factory, "property"));
      case SYMMETRIC_PROPERTY -> axioma("SymmetricObjectProperty", propriedade(factory, "property"));
      case ASYMMETRIC_PROPERTY -> axioma("AsymmetricObjectProperty", propriedade(factory, "property"));
      case REFLEXIVE_PROPERTY -> axioma("ReflexiveObjectProperty", propriedade(factory, "property"));
      case IRREFLEXIVE_PROPERTY -> axioma("IrreflexiveObjectProperty", propriedade(factory, "property"));
      case FUNCTIONAL_PROPERTY -> axioma("FunctionalObjectProperty", propriedade(factory, "property"));
      case INVERSE_FUNCTIONAL_PROPERTY ->
          axioma("InverseFunctionalObjectProperty", propriedade(factory, "property"));
      case HAS_KEY -> "HasKey(" + classe(factory, "className") + " " + obterLista("keys") + ")";
      case SAME_INDIVIDUAL ->
          axioma("SameIndividual", individuo(factory, "ind1"), individuo(factory, "ind2"));
      case DIFFERENT_INDIVIDUAL ->
          axioma("DifferentIndividuals", individuo(factory, "ind1"), individuo(factory, "ind2"));
      case CLASS_ASSERTION ->
          axioma("ClassAssertion", classe(factory, "className"), individuo(factory, "individual"));
      case PROPERTY_ASSERTION ->
          axioma("ObjectPropertyAssertion", propriedade(factory, "property"),
              individuo(factory, "individual"), obterValor("value"));
      case NEGATIVE_PROPERTY_ASSERTION ->
          axioma("NegativeObjectPropertyAssertion", propriedade(factory, "property"),
              individuo(factory, "individual"), obterValor("value"));
      default -> "Axioma OWL n\u00e3o mapeado para o tipo " + tipo;
    };
  }

  /**
   * Monta o texto de um axioma no formato {@code Nome(parte1 parte2 ...)}.
   *
   * @param nome   nome do axioma
   * @param partes partes do axioma
   * @return texto do axioma
   */
  private static String axioma(String nome, Object... partes) {
    StringBuilder sb = new StringBuilder(nome).append('(');
    for (int i = 0; i < partes.length; i++) {
      if (i > 0) {
        sb.append(' ');
      }
      sb.append(partes[i]);
    }
    return sb.append(')').toString();
  }

  /**
   * @param factory f\u00e1brica OWL
   * @param chave   chave do par\u00e2metro com o nome da classe
   * @return IRI da classe
   */
  private org.semanticweb.owlapi.model.IRI classe(
      org.semanticweb.owlapi.model.OWLDataFactory factory, String chave) {
    return factory.getOWLClass(org.semanticweb.owlapi.model.IRI.create(obterString(chave))).getIRI();
  }

  /**
   * @param factory f\u00e1brica OWL
   * @param chave   chave do par\u00e2metro com o nome da propriedade
   * @return IRI da propriedade de objeto
   */
  private org.semanticweb.owlapi.model.IRI propriedade(
      org.semanticweb.owlapi.model.OWLDataFactory factory, String chave) {
    return factory.getOWLObjectProperty(
        org.semanticweb.owlapi.model.IRI.create(obterString(chave))).getIRI();
  }

  /**
   * @param factory f\u00e1brica OWL
   * @param chave   chave do par\u00e2metro com o nome do indiv\u00edduo
   * @return IRI do indiv\u00edduo
   */
  private org.semanticweb.owlapi.model.IRI individuo(
      org.semanticweb.owlapi.model.OWLDataFactory factory, String chave) {
    return factory.getOWLNamedIndividual(
        org.semanticweb.owlapi.model.IRI.create(obterString(chave))).getIRI();
  }

  /**
   * Retorna o valor de um par\u2011metro como {@link String}, ou {@code null} se ausente.
   *
   * @param chave a chave do par\u2011metro
   * @return o valor associado, ou null
   */
  private String obterString(String chave) {
    Object valor = parametros.get(chave);
    return valor == null ? null : String.valueOf(valor);
  }

  /**
   * Retorna o valor de um par\u2011metro como lista de strings, ou lista vazia se ausente.
   *
   * @param chave a chave do par\u2011metro
   * @return a lista de valores, nunca null
   */
  private java.util.List<String> obterLista(String chave) {
    Object valor = parametros.get(chave);
    if (valor instanceof java.util.List<?> lista) {
      java.util.List<String> resultado = new java.util.ArrayList<>();
      for (Object item : lista) {
        resultado.add(String.valueOf(item));
      }
      return resultado;
    }
    return java.util.List.of();
  }

  /**
   * Retorna o valor bruto de um par\u2011metro, ou {@code null} se ausente.
   *
   * @param chave a chave do par\u2011metro
   * @return o valor associado, ou null
   */
  private Object obterValor(String chave) {
    return parametros.get(chave);
  }

  /**
   * Gera um resultado simulado quando a OWL API n\u00e3o est\u00e1 dispon\u00edvel ou houve
   * falha na execu��o.
   *
   * @param ex a exce\u00e7\u00e3o capturada (pode ser null)
   * @return um mapa descritivo com status simulado
   */
  private Map<String, Object> resultadoSimulado(Throwable ex) {
    Map<String, Object> resultado = new LinkedHashMap<>();
    resultado.put("status", "SIMULADO");
    resultado.put("tipo", tipo == null ? null : tipo.name());
    resultado.put("parametros", new LinkedHashMap<>(parametros == null ? Map.of() : parametros));
    resultado.put("timestamp", Instant.now().toString());
    resultado.put("owlApiDisponivel", false);
    resultado.put("motivo", ex == null ? "OWL API n\u00e3o dispon\u00edvel" : ex.getMessage());
    return resultado;
  }

  /**
   * Constr\u00f3i um mapa de par\u2011metros a partir de pares chave-valor.
   *
   * @param pares chave e valor alternados
   * @return um mapa imut\u00e1vel contendo os pares informados
   */
  @SafeVarargs
  private static final Map<String, Object> parametros(Object... pares) {
    Map<String, Object> mapa = new LinkedHashMap<>();
    for (int i = 0; i + 1 < pares.length; i += 2) {
      mapa.put(String.valueOf(pares[i]), pares[i + 1]);
    }
    return Map.copyOf(mapa);
  }
}
