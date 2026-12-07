---
name: owl2-data-max-cardinality
description: This skill provides a template and guidance for building OWL 2 DL DataMaxCardinality class expressions (maximum cardinality restriction on data properties). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting the maximum number of data property values. The DataMaxCardinality constructor creates a class of individuals that have AT MOST the specified number of distinct values for the given data property (optionally within a specific data range).
---

# OWL 2 DL DataMaxCardinality Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `DataMaxCardinality` class expressions, which represent maximum cardinality restrictions on a data property. In Description Logic notation, this corresponds to `≤n R.D` (qualified) or `≤n R` (unqualified). The resulting class contains individuals that have AT MOST n distinct values for data property R (that are within data range D if qualified).

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with maximum data cardinality constraints
- Creating class expressions for "has at most n data values"
- Defining classes like "Person with at most 1 SSN" or "Product with at most 5 categories"
- Implementing domain models with upper data multiplicity bounds
- Translating UML upper data multiplicity bounds to OWL

## Syntaxes

### Manchester Syntax (Unqualified)
```
ssn max 1
```

### Manchester Syntax (Qualified)
```
ssn max 1 xsd:string[pattern "\\d{3}-\\d{2}-\\d{4}"]
```

### Functional Syntax (Unqualified)
```
DataMaxCardinality( 1 :ssn )
```

### Functional Syntax (Qualified)
```
DataMaxCardinality( 1 :ssn xsd:string[pattern "\\d{3}-\\d{2}-\\d{4}"] )
```

### OWL 2 DL XML (RDF/XML) - Unqualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":ssn"/>
  <owl:maxCardinality rdf:datatype="&xsd;nonNegativeInteger">1</owl:maxCardinality>
</owl:Restriction>
```

### OWL 2 DL XML (RDF/XML) - Qualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":ssn"/>
  <owl:maxQualifiedCardinality rdf:datatype="&xsd;nonNegativeInteger">1</owl:maxQualifiedCardinality>
  <owl:onDataRange>
    <rdfs:Datatype>
      <owl:onDatatype rdf:resource="&xsd;string"/>
      <owl:withRestrictions rdf:parseType="Collection">
        <rdf:Description>
          <xsd:pattern rdf:datatype="&xsd;string">\d{3}-\d{2}-\d{4}</xsd:pattern>
        </rdf:Description>
      </owl:withRestrictions>
    </rdfs:Datatype>
  </owl:onDataRange>
</owl:Restriction>
```

## OWL API Examples

### Unqualified Maximum Cardinality
```java
OWLDataProperty ssn = factory.getOWLDataProperty(IRI.create(base + "ssn"));

OWLClassExpression unqualified = factory.getOWLDataMaxCardinality(1, ssn);
```

### Qualified Maximum Cardinality
```java
OWLDataProperty ssn = factory.getOWLDataProperty(IRI.create(base + "ssn"));
OWLDatatype string = factory.getOWLDatatype(XSDVocabulary.STRING);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    string,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_PATTERN, factory.getOWLLiteral("\\d{3}-\\d{2}-\\d{4}"))
    )
);

OWLClassExpression qualified = factory.getOWLDataMaxCardinality(1, ssn, range);
```

### With Enumerated Data Range
```java
OWLDataProperty category = factory.getOWLDataProperty(IRI.create(base + "category"));

OWLDataRange range = factory.getOWLDataOneOf(
    factory.getOWLLiteral("electronics"),
    factory.getOWLLiteral("clothing"),
    factory.getOWLLiteral("books"),
    factory.getOWLLiteral("home"),
    factory.getOWLLiteral("sports")
);

OWLClassExpression restriction = factory.getOWLDataMaxCardinality(5, category, range);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| At most 1 SSN | `ssn max 1` | At most 1 SSN |
| At most 5 categories | `category max 5` | At most 5 categories |
| At most n values | `value max 3` | At most 3 values |

## OWL 2 DL Restrictions

- Property must be a data property (not object property)
- Cardinality n must be a non-negative integer
- Data range (if present) must be a valid OWL 2 DL data range
- In OWL 2 DL, data property must be SIMPLE (not having property chains)
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.4.2](https://www.w3.org/TR/owl2-syntax/#Data_Maximum_Cardinality)
- [W3C OWL 2 Direct Semantics - Table 5](https://www.w3.org/TR/owl2-direct-semantics/#Table_5)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)