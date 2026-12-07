---
name: owl2-object-some-values-from
description: This skill provides a template and guidance for building OWL 2 DL ObjectSomeValuesFrom class expressions (existential quantification restriction). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting property values to have at least one instance of a specific class. The ObjectSomeValuesFrom constructor creates a class of individuals that have AT LEAST ONE value of the given property that is an instance of the specified class.
---

# OWL 2 DL ObjectSomeValuesFrom Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectSomeValuesFrom` class expressions, which represent existential quantification over an object property. In Description Logic notation, this corresponds to `∃R.C`. The resulting class contains individuals that have AT LEAST ONE value of property R that is an instance of class C.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with existential property restrictions
- Creating class expressions for "has at least one X"
- Defining classes like "Person who has a Child" or "Company that has an Employee"
- Implementing domain models with existence constraints
- Translating UML mandatory associations to OWL

## Syntaxes

### Manchester Syntax
```
hasChild some Person
```

### Functional Syntax
```
ObjectSomeValuesFrom( :hasChild :Person )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasChild"/>
  <owl:someValuesFrom rdf:resource=":Person"/>
</owl:Restriction>
```

## OWL API Examples

### Basic Existential Restriction
```java
OWLObjectProperty hasChild = factory.getOWLObjectProperty(IRI.create(base + "hasChild"));
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));

OWLClassExpression restriction = factory.getOWLObjectSomeValuesFrom(hasChild, person);
```

### With Complex Class Expression
```java
OWLObjectProperty worksFor = factory.getOWLObjectProperty(IRI.create(base + "worksFor"));
OWLClass company = factory.getOWLClass(IRI.create(base + "Company"));
OWLClass nonProfit = factory.getOWLClass(IRI.create(base + "NonProfit"));

OWLClassExpression filler = factory.getOWLObjectIntersectionOf(company, nonProfit);
OWLClassExpression restriction = factory.getOWLObjectSomeValuesFrom(worksFor, filler);
```

### With Property Chain
```java
OWLObjectProperty hasParent = factory.getOWLObjectProperty(IRI.create(base + "hasParent"));
OWLObjectProperty hasSibling = factory.getOWLObjectProperty(IRI.create(base + "hasSibling"));
OWLObjectPropertyExpression chain = factory.getOWLObjectPropertyChain(hasParent, hasSibling);
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));

OWLClassExpression restriction = factory.getOWLObjectSomeValuesFrom(chain, person);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Has relationship | `hasChild some Person` | Has at least one Person child |
| Works for | `worksFor some Company` | Works for some Company |
| Located in | `locatedIn some City` | Located in some City |

## OWL 2 DL Restrictions

- Property must be an object property (not data property)
- Class expression must be valid OWL 2 DL
- In OWL 2 DL, property must be simple if used in cardinality restrictions
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.2.1](https://www.w3.org/TR/owl2-syntax/#Existential_Quantification)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)