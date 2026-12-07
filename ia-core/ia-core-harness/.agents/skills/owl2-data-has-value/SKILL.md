---
name: owl2-data-has-value
description: This skill provides a template and guidance for building OWL 2 DL DataHasValue class expressions (data value restriction). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting a data property to have a specific literal value. The DataHasValue constructor creates a class of individuals that have the specified literal as a value of the given data property.
---

# OWL 2 DL DataHasValue Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `DataHasValue` class expressions, which represent a specific value restriction on a data property. In Description Logic notation, this corresponds to `∃R.{v}`. The resulting class contains individuals that have the SPECIFIC literal value as a value of the given data property.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with specific data value restrictions
- Creating class expressions for "has data value X"
- Defining classes like "Person with countryCode 'US'" or "Product with currency 'USD'"
- Implementing domain models with fixed data values
- Translating UML fixed value constraints to OWL

## Syntaxes

### Manchester Syntax
```
countryCode value "US"
```

### Functional Syntax
```
DataHasValue( :countryCode "US"^^xsd:string )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":countryCode"/>
  <owl:hasValue rdf:datatype="&xsd;string">US</owl:hasValue>
</owl:Restriction>
```

## OWL API Examples

### Basic Data Value Restriction
```java
OWLDataProperty countryCode = factory.getOWLDataProperty(IRI.create(base + "countryCode"));
OWLLiteral value = factory.getOWLLiteral("US");

OWLClassExpression restriction = factory.getOWLDataHasValue(countryCode, value);
```

### With Numeric Literal
```java
OWLDataProperty version = factory.getOWLDataProperty(IRI.create(base + "version"));
OWLLiteral value = factory.getOWLLiteral(1, factory.getOWLDatatype(XSDVocabulary.INTEGER));

OWLClassExpression restriction = factory.getOWLDataHasValue(version, value);
```

### With Boolean Literal
```java
OWLDataProperty isActive = factory.getOWLDataProperty(IRI.create(base + "isActive"));
OWLLiteral value = factory.getOWLLiteral(true);

OWLClassExpression restriction = factory.getOWLDataHasValue(isActive, value);
```

### Combined with Other Expressions
```java
OWLClass product = factory.getOWLClass(IRI.create(base + "Product"));
OWLDataProperty currency = factory.getOWLDataProperty(IRI.create(base + "currency"));
OWLLiteral usd = factory.getOWLLiteral("USD");

OWLClassExpression hasValueRestriction = factory.getOWLDataHasValue(currency, usd);
OWLClassExpression intersection = factory.getOWLObjectIntersectionOf(product, hasValueRestriction);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Country code | `countryCode value "US"` | Country code is US |
| Currency | `currency value "USD"` | Currency is USD |
| Boolean flag | `isActive value true` | Is active |
| Version number | `version value 1` | Version 1 |

## OWL 2 DL Restrictions

- Property must be a data property (not object property)
- Value must be a literal (typed or untyped)
- Must satisfy OWL 2 DL global restrictions on axioms
- In OWL 2 DL, data property must be simple if used in cardinality restrictions

## References

- [W3C OWL 2 Structural Specification - Section 8.3.3](https://www.w3.org/TR/owl2-syntax/#Data_Value_Restriction)
- [W3C OWL 2 Direct Semantics - Table 5](https://www.w3.org/TR/owl2-direct-semantics/#Table_5)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)