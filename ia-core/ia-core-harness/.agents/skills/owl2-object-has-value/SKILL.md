---
name: owl2-object-has-value
description: This skill provides a template and guidance for building OWL 2 DL ObjectHasValue class expressions (individual value restriction). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting a property to have a specific individual as a value. The ObjectHasValue constructor creates a class of individuals that have the specified individual as a value of the given property.
---

# OWL 2 DL ObjectHasValue Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectHasValue` class expressions, which represent a value restriction on an object property. In Description Logic notation, this corresponds to `∃R.{a}`. The resulting class contains individuals that have the SPECIFIC individual as a value of the given property.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with specific value restrictions
- Creating class expressions for "has value X"
- Defining classes like "Person who hasMother Mary" or "Employee who worksFor ACME"
- Implementing domain models with fixed reference values
- Translating UML fixed reference associations to OWL

## Syntaxes

### Manchester Syntax
```
hasMother value Mary
```

### Functional Syntax
```
ObjectHasValue( :hasMother :Mary )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasMother"/>
  <owl:hasValue rdf:resource=":Mary"/>
</owl:Restriction>
```

## OWL API Examples

### Basic Value Restriction
```java
OWLObjectProperty hasMother = factory.getOWLObjectProperty(IRI.create(base + "hasMother"));
OWLNamedIndividual mary = factory.getOWLNamedIndividual(IRI.create(base + "Mary"));

OWLClassExpression restriction = factory.getOWLObjectHasValue(hasMother, mary);
```

### With Inverse Property
```java
OWLObjectProperty manages = factory.getOWLObjectProperty(IRI.create(base + "manages"));
OWLObjectPropertyExpression inverseManages = factory.getOWLObjectInverseOf(manages);
OWLNamedIndividual johnDoe = factory.getOWLNamedIndividual(IRI.create(base + "JohnDoe"));

OWLClassExpression restriction = factory.getOWLObjectHasValue(inverseManages, johnDoe);
```

### Combined with Other Expressions
```java
OWLClass employee = factory.getOWLClass(IRI.create(base + "Employee"));
OWLObjectProperty worksFor = factory.getOWLObjectProperty(IRI.create(base + "worksFor"));
OWLNamedIndividual acmeCorp = factory.getOWLNamedIndividual(IRI.create(base + "ACMECorp"));

OWLClassExpression hasValueRestriction = factory.getOWLObjectHasValue(worksFor, acmeCorp);
OWLClassExpression intersection = factory.getOWLObjectIntersectionOf(employee, hasValueRestriction);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Specific parent | `hasMother value Mary` | Has Mary as mother |
| Specific employer | `worksFor value ACMECorp` | Works for ACMECorp |
| Specific location | `locatedIn value NewYork` | Located in New York |

## OWL 2 DL Restrictions

- Property must be an object property (not data property)
- Value must be a named individual (IRI)
- In OWL 2 DL, property must be simple if used in cardinality restrictions
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.2.3](https://www.w3.org/TR/owl2-syntax/#Individual_Value_Restriction)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)