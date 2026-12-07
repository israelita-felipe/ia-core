package com.ia.core.llm.model.tool;

/**
 * Tipos de opera��es OWL 2 DL suportadas pela ferramenta gen\u00e9rica {@link com.ia.core.llm.service.tool.owl.OwlTool}.
 * <p>
 * Cada constante representa um tipo de axioma ou express\u00e3o da Web Ontology Language (OWL) 2 DL,
 * substituindo as antigas classes espec\u00edficas {@code Owl*Tool} por uma \u00fanica ferramenta gen\u00e9rica.
 *
 * @author Israel Ara\u00fajo
 * @since 1.0.0
 * @see com.ia.core.llm.service.tool.owl.OwlTool
 */
public enum OwlToolType {

  /**
   * Axioma de subclasse (SubClassOf): declara que uma classe \u00e9 subclasse de outra.
   */
  SUBCLASS_OF,

  /**
   * Axioma de classes equivalentes (EquivalentClasses): declara que duas ou mais classes s\u00e3o equivalentes.
   */
  EQUIVALENT_CLASSES,

  /**
   * Axioma de dom\u00ednio de propriedade de objeto (ObjectPropertyDomain): declara o dom\u00ednio de uma propriedade de objeto.
   */
  OBJECT_PROPERTY_DOMAIN,

  /**
   * Axioma de intervalo (range) de propriedade de objeto (ObjectPropertyRange): declara o intervalo de uma propriedade de objeto.
   */
  OBJECT_PROPERTY_RANGE,

  /**
   * Axioma de subpropriedade de objeto (SubObjectPropertyOf): declara que uma propriedade de objeto \u00e9 subpropriedade de outra.
   */
  SUB_OBJECT_PROPERTY,

  /**
   * Axioma de propriedades equivalentes (EquivalentObjectProperties): declara que duas propriedades de objeto s\u00e3o equivalentes.
   */
  EQUIVALENT_PROPERTIES,

  /**
   * Axioma de propriedades inversas (InverseObjectProperties): declara que duas propriedades de objeto s\u00e3o inversas uma da outra.
   */
  INVERSE_PROPERTIES,

  /**
   * Axioma de propriedade transitiva (TransitiveObjectProperty): declara que uma propriedade de objeto \u00e9 transitiva.
   */
  TRANSITIVE_PROPERTY,

  /**
   * Axioma de propriedade sim\u00e9trica (SymmetricObjectProperty): declara que uma propriedade de objeto \u00e9 sim\u00e9trica.
   */
  SYMMETRIC_PROPERTY,

  /**
   * Axioma de propriedade assim\u00e9trica (AsymmetricObjectProperty): declara que uma propriedade de objeto \u00e9 assim\u00e9trica.
   */
  ASYMMETRIC_PROPERTY,

  /**
   * Axioma de propriedade reflexiva (ReflexiveObjectProperty): declara que uma propriedade de objeto \u00e9 reflexiva.
   */
  REFLEXIVE_PROPERTY,

  /**
   * Axioma de propriedade irreflexiva (IrreflexiveObjectProperty): declara que uma propriedade de objeto \u00e9 irreflexiva.
   */
  IRREFLEXIVE_PROPERTY,

  /**
   * Axioma de propriedade funcional (FunctionalObjectProperty): declara que uma propriedade de objeto \u00e9 funcional.
   */
  FUNCTIONAL_PROPERTY,

  /**
   * Axioma de propriedade inversamente funcional (InverseFunctionalObjectProperty): declara que uma propriedade de objeto \u00e9 inversamente funcional.
   */
  INVERSE_FUNCTIONAL_PROPERTY,

  /**
   * Axioma de chave (HasKey): declara um conjunto de propriedades que formam uma chave para uma classe.
   */
  HAS_KEY,

  /**
   * Axioma de mesmo indiv\u00edduo (SameIndividual): declara que dois indiv\u00edduos s\u00e3o o mesmo.
   */
  SAME_INDIVIDUAL,

  /**
   * Axioma de indiv\u00edduos diferentes (DifferentIndividuals): declara que dois indiv\u00edduos s\u00e3o diferentes.
   */
  DIFFERENT_INDIVIDUAL,

  /**
   * Axioma de asser\u00e7\u00e3o de classe (ClassAssertion): asser\u00e7\u00e3o de que um indiv\u00edduo \u00e9 inst\u00e2ncia de uma classe.
   */
  CLASS_ASSERTION,

  /**
   * Axioma de asser\u00e7\u00e3o de propriedade (PropertyAssertion): asser\u00e7\u00e3o de um valor de propriedade para um indiv\u00edduo.
   */
  PROPERTY_ASSERTION,

  /**
   * Axioma de asser\u00e7\u00e3o negativa de propriedade (NegativePropertyAssertion): asser\u00e7\u00e3o de que um indiv\u00edduo n\u00e3o tem um determinado valor de propriedade.
   */
  NEGATIVE_PROPERTY_ASSERTION
}
