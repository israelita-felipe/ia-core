---
name: owl2-data-exact-cardinality
description: This skill provides a template and guidance for building OWL 2 DL DataExactCardinality class expressions (exact cardinality restriction on data properties). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting the exact number of data property values. The DataExactCardinality constructor creates a class of individuals that have EXACTLY the specified number of distinct values for the given data property (optionally within a specific data range).
---

# OWL 2 DL DataExactCardinality Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `DataExactCardinality` class expressions, which represent exact cardinality restrictions on a data property. In Description Logic notation, this corresponds to `=n R.D` (qualified) or `=n R` (unqualified). The resulting class contains individuals that have EXACTLY n distinct values for data property R (that are within data range D if qualified).

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with exact data cardinality constraints
- Creating class expressions for "has exactly n data values"
- Defining classes like "Person with exactly 1 birthDate" or "Product with exactly 1 SKU"
- Implementing domain models with fixed data multiplicity
- Translating UML exact data multiplicity to OWL

## Syntaxes

### Manchester Syntax (Unqualified)
```
birthDate exactly 1
```

### Manchester Syntax (Qualified)
```
birthDate exactly 1 xsd:dateTime
```

### Functional Syntax (Unqualified)
```
DataExactCardinality( 1 :birthDate )
```

### Functional Syntax (Qualified)
```
DataExactCardinality( 1 :birthDate xsd:dateTime )
```

### OWL 2 DL XML (RDF/XML) - Unqualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":birthDate"/>
  <owl:cardinality rdf:datatype="&xsd;nonNegativeInteger">1</owl:cardinality>
</owl:Restriction>
```

### OWL 2 DL XML (RDF/XML) - Qualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":birthDate"/>
  <owl:qualifiedCardinality rdf:datatype="&xsd;nonNegativeInteger">1</owl:qualifiedCardinality>
  <owl:onDataRange rdf:resource="&xsd;dateTime"/>
</owl:Restriction>
```

## OWL API Examples

### Unqualified Exact Cardinality
```java
OWLDataProperty birthDate = factory.getOWLDataProperty(IRI.create(base + "birthDate"));

OWLClassExpression unqualified = factory.getOWLDataExactCardinality(1, birthDate);
```

### Qualified Exact Cardinality
```java
OWLDataProperty birthDate = factory.getOWLDataProperty(IRI.create(base + "birthDate"));
OWLDatatype dateTime = factory.getOWLDatatype(XSDVocabulary.DATE_TIME);

OWLClassExpression qualified = factory.getOWLDataExactCardinality(1, birthDate, dateTime);
```

### With String Data Range
```java
OWLDataProperty sku = factory.getOWLDataProperty(IRI.create(base + "sku"));
OWLDatatype string = factory.getOWLDatatype(XSDVocabulary.STRING);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    string,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_PATTERN, factory.getOWLLiteral("[A-Z]{3}-\\d{6}"))
    )
);

OWLClassExpression restriction = factory.getOWLDataExactCardinality(1, sku, range);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Exactly 1 birthDate | `birthDate exactly 1` | Exactly 1 birth date |
| Exactly 1 SKU | `sku exactly 1` | Exactly 1 SKU |
| Exactly 1 SSN | `ssn exactly 1 xsd:string[pattern "\d{3}-\d{2}-\d{4}"]` | Exactly 1 SSN with pattern |

## OWL 2 DL Restrictions

- Property must be a data property (not object property)
- Cardinality n must be a non-negative integer
- Data range (if present) must be a valid OWL 2 DL data range
- In OWL 2 DL, data property must be SIMPLE (not having property chains)
- Must satisfy OWL 2 DL global restrictions on axioms
- Note: DataExactCardinality(n R D) is equivalent to DataIntersectionOf(DataMinCardinality(n R D) DataMaxCardinality(n R D))

## References

- [W3C OWL 2 Structural Specification - Section 8.4.3](https://www.w3.org/TR/owl2-syntax/#Data_Exact_Cardinality)
- [W3C OWL 2 Direct Semantics - Table 5](https://www.w3.org/TR/owl2-direct-semantics/#Table_5)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)