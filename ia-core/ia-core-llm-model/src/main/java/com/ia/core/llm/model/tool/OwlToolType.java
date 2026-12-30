package com.ia.core.llm.model.tool;

/**
 * Tipos de operações OWL 2 DL suportadas pela ferramenta genérica {@link com.ia.core.llm.service.tool.owl.OwlTool}.
 * <p>
 * Cada constante representa um tipo de axioma ou expressão da Web Ontology Language (OWL) 2 DL,
 * substituindo as antigas classes específicas {@code Owl*Tool} por uma única ferramenta genérica.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see com.ia.core.llm.service.tool.owl.OwlTool
 */
public enum OwlToolType {

  /**
   * Axioma de subclasse (SubClassOf): declara que uma classe é subclasse de outra.
   */
  SUBCLASS_OF,

  /**
   * Axioma de classes equivalentes (EquivalentClasses): declara que duas ou mais classes são equivalentes.
   */
  EQUIVALENT_CLASSES,

  /**
   * Axioma de domínio de propriedade de objeto (ObjectPropertyDomain): declara o domínio de uma propriedade de objeto.
   */
  OBJECT_PROPERTY_DOMAIN,

  /**
   * Axioma de intervalo (range) de propriedade de objeto (ObjectPropertyRange): declara o intervalo de uma propriedade de objeto.
   */
  OBJECT_PROPERTY_RANGE,

  /**
   * Axioma de subpropriedade de objeto (SubObjectPropertyOf): declara que uma propriedade de objeto é subpropriedade de outra.
   */
  SUB_OBJECT_PROPERTY,

  /**
   * Axioma de propriedades equivalentes (EquivalentObjectProperties): declara que duas propriedades de objeto são equivalentes.
   */
  EQUIVALENT_PROPERTIES,

  /**
   * Axioma de propriedades inversas (InverseObjectProperties): declara que duas propriedades de objeto são inversas uma da outra.
   */
  INVERSE_PROPERTIES,

  /**
   * Axioma de propriedade transitiva (TransitiveObjectProperty): declara que uma propriedade de objeto é transitiva.
   */
  TRANSITIVE_PROPERTY,

  /**
   * Axioma de propriedade simétrica (SymmetricObjectProperty): declara que uma propriedade de objeto é simétrica.
   */
  SYMMETRIC_PROPERTY,

  /**
   * Axioma de propriedade assimétrica (AsymmetricObjectProperty): declara que uma propriedade de objeto é assimétrica.
   */
  ASYMMETRIC_PROPERTY,

  /**
   * Axioma de propriedade reflexiva (ReflexiveObjectProperty): declara que uma propriedade de objeto é reflexiva.
   */
  REFLEXIVE_PROPERTY,

  /**
   * Axioma de propriedade irreflexiva (IrreflexiveObjectProperty): declara que uma propriedade de objeto é irreflexiva.
   */
  IRREFLEXIVE_PROPERTY,

  /**
   * Axioma de propriedade funcional (FunctionalObjectProperty): declara que uma propriedade de objeto é funcional.
   */
  FUNCTIONAL_PROPERTY,

  /**
   * Axioma de propriedade inversamente funcional (InverseFunctionalObjectProperty): declara que uma propriedade de objeto é inversamente funcional.
   */
  INVERSE_FUNCTIONAL_PROPERTY,

  /**
   * Axioma de chave (HasKey): declara um conjunto de propriedades que formam uma chave para uma classe.
   */
  HAS_KEY,

  /**
   * Axioma de mesmo indivíduo (SameIndividual): declara que dois indivíduos são o mesmo.
   */
  SAME_INDIVIDUAL,

  /**
   * Axioma de indivíduos diferentes (DifferentIndividuals): declara que dois indivíduos são diferentes.
   */
  DIFFERENT_INDIVIDUAL,

  /**
   * Axioma de asserção de classe (ClassAssertion): asserção de que um indivíduo é instância de uma classe.
   */
  CLASS_ASSERTION,

  /**
   * Axioma de asserção de propriedade (PropertyAssertion): asserção de um valor de propriedade para um indivíduo.
   */
  PROPERTY_ASSERTION,

  /**
   * Axioma de asserção negativa de propriedade (NegativePropertyAssertion): asserção de que um indivíduo não tem um determinado valor de propriedade.
   */
  NEGATIVE_PROPERTY_ASSERTION
}
