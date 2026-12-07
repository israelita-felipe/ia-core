---
name: owl2-object-all-values-from
description: This skill provides a template and guidance for building OWL 2 DL ObjectAllValuesFrom class expressions (universal quantification restriction). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting property values to a specific class. The ObjectAllValuesFrom constructor creates a class of individuals where ALL values of the given property are instances of the specified class.
---

# OWL 2 DL ObjectAllValuesFrom Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectAllValuesFrom` class expressions, which represent universal quantification over an object property. In Description Logic notation, this corresponds to `∀R.C`. The resulting class contains individuals where ALL values of property R are instances of class C.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with universal property restrictions
- Creating class expressions for "only has values of type X"
- Defining classes like "Person who only manages Departments"
- Implementing domain models with value constraints
- Translating UML multiplicity constraints to OWL

## Syntaxes

### Manchester Syntax
```
manages only Department
```

### Functional Syntax
```
ObjectAllValuesFrom( :manages :Department )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":manages"/>
  <owl:allValuesFrom rdf:resource=":Department"/>
</owl:Restriction>
```

## OWL API Examples

### Basic Universal Restriction
```java
OWLObjectProperty manages = factory.getOWLObjectProperty(IRI.create(base + "manages"));
OWLClass department = factory.getOWLClass(IRI.create(base + "Department"));

OWLClassExpression restriction = factory.getOWLObjectAllValuesFrom(manages, department);
```

### With Complex Class Expression
```java
OWLObjectProperty hasChild = factory.getOWLObjectProperty(IRI.create(base + "hasChild"));
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));
OWLClass male = factory.getOWLClass(IRI.create(base + "Male"));

OWLClassExpression filler = factory.getOWLObjectIntersectionOf(person, male);
OWLClassExpression restriction = factory.getOWLObjectAllValuesFrom(hasChild, filler);
```

### With Inverse Property
```java
OWLObjectProperty hasParent = factory.getOWLObjectProperty(IRI.create(base + "hasParent"));
OWLObjectPropertyExpression inverseHasParent = factory.getOWLObjectInverseOf(hasParent);
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));

OWLClassExpression restriction = factory.getOWLObjectAllValuesFrom(inverseHasParent, person);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Role constraint | `manages only Department` | Manages only Departments |
| Type constraint | `hasChild only Adult` | All children are Adults |
| Inverse constraint | `inverse(hasParent) only Person` | All parents are Persons |

## OWL 2 DL Restrictions

- Property must be an object property (not data property)
- Class expression must be valid OWL 2 DL
- In OWL 2 DL, property must be simple if used in cardinality restrictions
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.2.2](https://www.w3.org/TR/owl2-syntax/#Universal_Quantification)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)