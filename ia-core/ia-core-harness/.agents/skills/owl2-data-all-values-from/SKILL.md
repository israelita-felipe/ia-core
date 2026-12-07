---
name: owl2-data-all-values-from
description: This skill provides a template and guidance for building OWL 2 DL DataAllValuesFrom class expressions (universal quantification over data properties). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting data property values to a specific data range. The DataAllValuesFrom constructor creates a class of individuals where ALL values of the given data property are within the specified data range.
---

# OWL 2 DL DataAllValuesFrom Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `DataAllValuesFrom` class expressions, which represent universal quantification over a data property. In Description Logic notation, this corresponds to `∀R.D` where D is a data range. The resulting class contains individuals where ALL values of data property R are within the specified data range.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with universal data property restrictions
- Creating class expressions for "only has data values in range X"
- Defining classes like "Person whose age is between 0 and 150"
- Implementing domain models with data value constraints
- Translating UML data type constraints to OWL

## Syntaxes

### Manchester Syntax
```
age only xsd:integer[>= 0, <= 150]
```

### Functional Syntax
```
DataAllValuesFrom( :age xsd:integer[>= 0, <= 150] )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":age"/>
  <owl:allValuesFrom>
    <rdfs:Datatype>
      <owl:onDatatype rdf:resource="&xsd;integer"/>
      <owl:withRestrictions rdf:parseType="Collection">
        <rdf:Description>
          <xsd:minInclusive rdf:datatype="&xsd;integer">0</xsd:minInclusive>
        </rdf:Description>
        <rdf:Description>
          <xsd:maxInclusive rdf:datatype="&xsd;integer">150</xsd:maxInclusive>
        </rdf:Description>
      </owl:withRestrictions>
    </rdfs:Datatype>
  </owl:allValuesFrom>
</owl:Restriction>
```

## OWL API Examples

### Basic Universal Data Restriction
```java
OWLDataProperty age = factory.getOWLDataProperty(IRI.create(base + "age"));
OWLDatatype integer = factory.getOWLDatatype(XSDVocabulary.INTEGER);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    integer,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_MIN_INCLUSIVE, factory.getOWLLiteral(0)),
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_MAX_INCLUSIVE, factory.getOWLLiteral(150))
    )
);

OWLClassExpression restriction = factory.getOWLDataAllValuesFrom(age, range);
```

### With Enumerated Data Range
```java
OWLDataProperty hasStatus = factory.getOWLDataProperty(IRI.create(base + "hasStatus"));

OWLDataRange range = factory.getOWLDataOneOf(
    factory.getOWLLiteral("active"),
    factory.getOWLLiteral("inactive"),
    factory.getOWLLiteral("pending")
);

OWLClassExpression restriction = factory.getOWLDataAllValuesFrom(hasStatus, range);
```

### With Non-Negative Decimal
```java
OWLDataProperty salary = factory.getOWLDataProperty(IRI.create(base + "salary"));
OWLDatatype decimal = factory.getOWLDatatype(XSDVocabulary.DECIMAL);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    decimal,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_MIN_INCLUSIVE, factory.getOWLLiteral(0))
    )
);

OWLClassExpression restriction = factory.getOWLDataAllValuesFrom(salary, range);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Age range | `age only xsd:integer[>= 0, <= 150]` | Age between 0 and 150 |
| Status enum | `hasStatus only { "active", "inactive", "pending" }` | Status in enum |
| Positive values | `salary only xsd:decimal[>= 0]` | Non-negative salary |

## OWL 2 DL Restrictions

- Property must be a data property (not object property)
- Data range must be a valid OWL 2 DL data range
- Must satisfy OWL 2 DL global restrictions on axioms
- In OWL 2 DL, data property must be simple if used in cardinality restrictions

## References

- [W3C OWL 2 Structural Specification - Section 8.3.2](https://www.w3.org/TR/owl2-syntax/#Data_Universal_Quantification)
- [W3C OWL 2 Direct Semantics - Table 5](https://www.w3.org/TR/owl2-direct-semantics/#Table_5)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)