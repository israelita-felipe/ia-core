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
 * Ferramenta genérica para execução de operações OWL 2 DL.
 * <p>
 * Substitui as 60+ classes antigas {@code Owl*Tool} através de uma única classe
 * parametrizada pelo tipo de operação {@link OwlToolType}. Encapsula o
 * identificador da ferramenta, o tipo da operação OWL, os par-metros de entrada
 * e o resultado da execução.
 * <p>
 * Os métodos de fábrica estáticos pré-configuram o tipo e os par-metros
 * para cada operação OWL suportada. O método {@link #execute()} delega para a OWL API
 * (Apache OWL API / Openllet) quando disponível; caso contrário, retorna um
 * resultado simulado e registra o ocorrido via log.
 *
 * @author Israel Araújo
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

  /** Tipo da operação OWL a ser executada. */
  private OwlToolType tipo;

  /** Par-metros da operação OWL. */
  private Map<String, Object> parametros;

  /**
   * Resultado da execução. Preenchido após a invocação de {@link #execute()}.
   * Pode ser {@code null} até que a execução seja realizada.
   */
  private Map<String, Object> resultado;

  public OwlTool(String id, OwlToolType tipo, Map<String, Object> parametros, Map<String, Object> resultado) {
    this.id = id;
    this.tipo = tipo;
    this.parametros = parametros;
    this.resultado = resultado;
  }

  // ------------------------------------------------------------------------
  // Métodos de fábrica
  // ------------------------------------------------------------------------

  /**
   * Cria uma ferramenta para o axioma de subclasse (SubClassOf).
   *
   * @param subClass  a subclasse (não pode ser null)
   * @param superClass a superclasse (não pode ser null)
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
   * @param class1 a primeira classe (não pode ser null)
   * @param class2 a segunda classe (não pode ser null)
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
   * Cria uma ferramenta para o axioma de domínio de propriedade de objeto
   * (ObjectPropertyDomain).
   *
   * @param property a propriedade de objeto (não pode ser null)
   * @param domain   o domínio da propriedade (não pode ser null)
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
   * @param property a propriedade de objeto (não pode ser null)
   * @param range    o intervalo da propriedade (não pode ser null)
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
   * @param subProperty   a subpropriedade (não pode ser null)
   * @param superProperty a superpropriedade (não pode ser null)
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
   * @param prop1 a primeira propriedade (não pode ser null)
   * @param prop2 a segunda propriedade (não pode ser null)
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
   * @param prop1 a primeira propriedade (não pode ser null)
   * @param prop2 a segunda propriedade (não pode ser null)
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
   * @param property a propriedade de objeto (não pode ser null)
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
   * Cria uma ferramenta para o axioma de propriedade simétrica
   * (SymmetricObjectProperty).
   *
   * @param property a propriedade de objeto (não pode ser null)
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
   * Cria uma ferramenta para o axioma de propriedade assimétrica
   * (AsymmetricObjectProperty).
   *
   * @param property a propriedade de objeto (não pode ser null)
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
   * @param property a propriedade de objeto (não pode ser null)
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
   * @param property a propriedade de objeto (não pode ser null)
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
   * @param property a propriedade de objeto (não pode ser null)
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
   * @param property a propriedade de objeto (não pode ser null)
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
   * @param className o nome da classe (não pode ser null)
   * @param keys      as propriedades que formam a chave (não pode ser null nem vazio)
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
   * Cria uma ferramenta para o axioma de mesmo indivíduo (SameIndividual).
   *
   * @param ind1 o primeiro indivíduo (não pode ser null)
   * @param ind2 o segundo indivíduo (não pode ser null)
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
   * Cria uma ferramenta para o axioma de indivíduos diferentes
   * (DifferentIndividuals).
   *
   * @param ind1 o primeiro indivíduo (não pode ser null)
   * @param ind2 o segundo indivíduo (não pode ser null)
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
   * Cria uma ferramenta para o axioma de asserção de classe
   * (ClassAssertion).
   *
   * @param individual o indivíduo (não pode ser null)
   * @param className  o nome da classe (não pode ser null)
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
   * Cria uma ferramenta para o axioma de asserção de propriedade
   * (PropertyAssertion).
   *
   * @param individual o indivíduo (não pode ser null)
   * @param property   a propriedade (não pode ser null)
   * @param value      o valor da asserção (não pode ser null)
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
   * Cria uma ferramenta para o axioma de asserção negativa de propriedade
   * (NegativePropertyAssertion).
   *
   * @param individual o indivíduo (não pode ser null)
   * @param property   a propriedade (não pode ser null)
   * @param value      o valor da asserção negativa (não pode ser null)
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
  // Execução
  // ------------------------------------------------------------------------

  /**
   * Executa a operação OWL configurada nesta ferramenta.
   * <p>
   * Valida os campos obrigatórios ({@code id}, {@code tipo} e
   * {@code parametros}) e delega para a OWL API quando disponível. Em caso de
   * indisponibilidade da OWL API ou falha na execução, retorna um resultado
   * simulado e registra o ocorrido via log.
   *
   * @return o resultado da execução (também armazenado no campo {@code resultado})
   * @throws IllegalArgumentException se {@code id}, {@code tipo} ou
   *                                  {@code parametros} for null
   */
  public Map<String, Object> execute() {
    validarCamposObrigatorios();

    try {
      Map<String, Object> resultadoOwlApi = executarComOwlApi();
      this.resultado = resultadoOwlApi;
      log.info("Operação OWL '{}' executada com sucesso via OWL API para a ferramenta '{}'.", tipo, id);
      return resultadoOwlApi;
    } catch (ClassNotFoundException | RuntimeException ex) {
      log.warn("OWL API indisponível ou falha na execução da operação '{}' (ferramenta '{}'). Retornando resultado simulado.", tipo, id, ex);
      Map<String, Object> resultadoSimulado = resultadoSimulado(ex);
      this.resultado = resultadoSimulado;
      return resultadoSimulado;
    }
  }

  /**
   * Valida os campos obrigatórios da ferramenta antes da execução.
   *
   * @throws IllegalArgumentException se {@code id}, {@code tipo} ou {@code parametros} for null
   */
  private void validarCamposObrigatorios() {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("O campo 'id' é obrigatório para execução da ferramenta OWL.");
    }
    if (tipo == null) {
      throw new IllegalArgumentException("O campo 'tipo' é obrigatório para execução da ferramenta OWL.");
    }
    if (parametros == null || parametros.isEmpty()) {
      throw new IllegalArgumentException("O campo 'parametros' é obrigatório para execução da ferramenta OWL.");
    }
  }

  /**
   * Executa a operação utilizando a OWL API (Apache OWL API / Openllet).
   * <p>
   * Constrói a expressão/axioma OWL correspondente ao tipo configurado a partir
   * dos par-metros informados e retorna um mapa descritivo com o resultado. Como a
   * ferramenta não mantém uma {@link org.semanticweb.owlapi.model.OWLOntology}
   * carregada, o método monta a representação do axioma que seria aplicado.
   *
   * @return um mapa descritivo contendo status, tipo, axioma gerado, par-metros e
   *         timestamp da execução
   * @throws ClassNotFoundException se a OWL API não estiver no classpath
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
   * Monta a representação textual do axioma OWL correspondente ao tipo configurado.
   *
   * @param factory a fábrica de objetos OWL
   * @return a representação textual do axioma gerado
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
      default -> "Axioma OWL não mapeado para o tipo " + tipo;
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
   * @param factory fábrica OWL
   * @param chave   chave do parâmetro com o nome da classe
   * @return IRI da classe
   */
  private org.semanticweb.owlapi.model.IRI classe(
      org.semanticweb.owlapi.model.OWLDataFactory factory, String chave) {
    return factory.getOWLClass(org.semanticweb.owlapi.model.IRI.create(obterString(chave))).getIRI();
  }

  /**
   * @param factory fábrica OWL
   * @param chave   chave do parâmetro com o nome da propriedade
   * @return IRI da propriedade de objeto
   */
  private org.semanticweb.owlapi.model.IRI propriedade(
      org.semanticweb.owlapi.model.OWLDataFactory factory, String chave) {
    return factory.getOWLObjectProperty(
        org.semanticweb.owlapi.model.IRI.create(obterString(chave))).getIRI();
  }

  /**
   * @param factory fábrica OWL
   * @param chave   chave do parâmetro com o nome do indivíduo
   * @return IRI do indivíduo
   */
  private org.semanticweb.owlapi.model.IRI individuo(
      org.semanticweb.owlapi.model.OWLDataFactory factory, String chave) {
    return factory.getOWLNamedIndividual(
        org.semanticweb.owlapi.model.IRI.create(obterString(chave))).getIRI();
  }

  /**
   * Retorna o valor de um par-metro como {@link String}, ou {@code null} se ausente.
   *
   * @param chave a chave do par-metro
   * @return o valor associado, ou null
   */
  private String obterString(String chave) {
    Object valor = parametros.get(chave);
    return valor == null ? null : String.valueOf(valor);
  }

  /**
   * Retorna o valor de um par-metro como lista de strings, ou lista vazia se ausente.
   *
   * @param chave a chave do par-metro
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
   * Retorna o valor bruto de um par-metro, ou {@code null} se ausente.
   *
   * @param chave a chave do par-metro
   * @return o valor associado, ou null
   */
  private Object obterValor(String chave) {
    return parametros.get(chave);
  }

  /**
   * Gera um resultado simulado quando a OWL API não está disponível ou houve
   * falha na execução.
   *
   * @param ex a exceção capturada (pode ser null)
   * @return um mapa descritivo com status simulado
   */
  private Map<String, Object> resultadoSimulado(Throwable ex) {
    Map<String, Object> resultado = new LinkedHashMap<>();
    resultado.put("status", "SIMULADO");
    resultado.put("tipo", tipo == null ? null : tipo.name());
    resultado.put("parametros", new LinkedHashMap<>(parametros == null ? Map.of() : parametros));
    resultado.put("timestamp", Instant.now().toString());
    resultado.put("owlApiDisponivel", false);
    resultado.put("motivo", ex == null ? "OWL API não disponível" : ex.getMessage());
    return resultado;
  }

  /**
   * Constrói um mapa de par-metros a partir de pares chave-valor.
   *
   * @param pares chave e valor alternados
   * @return um mapa imutável contendo os pares informados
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
