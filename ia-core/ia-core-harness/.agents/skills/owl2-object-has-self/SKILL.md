---
name: owl2-object-has-self
description: This skill provides a template and guidance for building OWL 2 DL ObjectHasSelf class expressions (self-restriction/local reflexivity). Use this skill when creating OWL 2 DL ontologies that require class expressions for individuals related to themselves via a property. The ObjectHasSelf constructor creates a class of individuals that are related to themselves by the given property.
---

# OWL 2 DL ObjectHasSelf Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectHasSelf` class expressions, which represent local reflexivity (self-restriction) on an object property. In Description Logic notation, this corresponds to `∃R.Self`. The resulting class contains individuals that are related to THEMSELVES by the given property.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with self-referential properties
- Creating class expressions for "is related to itself"
- Defining classes like "Person who knows themselves" or "Node that connects to itself"
- Implementing domain models with reflexive relationships
- Translating UML reflexive associations to OWL

## Syntaxes

### Manchester Syntax
```
knows Self
```

### Functional Syntax
```
ObjectHasSelf( :knows )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":knows"/>
  <owl:hasSelf rdf:datatype="&xsd;boolean">true</owl:hasSelf>
</owl:Restriction>
```

## OWL API Examples

### Basic Self Restriction
```java
OWLObjectProperty knows = factory.getOWLObjectProperty(IRI.create(base + "knows"));

OWLClassExpression restriction = factory.getOWLObjectHasSelf(knows);
```

### With Property Chain
```java
OWLObjectProperty hasParent = factory.getOWLObjectProperty(IRI.create(base + "hasParent"));
OWLObjectProperty hasChild = factory.getOWLObjectProperty(IRI.create(base + "hasChild"));
OWLObjectPropertyExpression chain = factory.getOWLObjectPropertyChain(hasParent, hasChild);

OWLClassExpression restriction = factory.getOWLObjectHasSelf(chain);
```

### Combined with Other Expressions
```java
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));
OWLObjectProperty knows = factory.getOWLObjectProperty(IRI.create(base + "knows"));

OWLClassExpression selfRestriction = factory.getOWLObjectHasSelf(knows);
OWLClassExpression intersection = factory.getOWLObjectIntersectionOf(person, selfRestriction);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Self-knowledge | `knows Self` | Knows themselves |
| Self-reference | `references Self` | References themselves |
| Reflexive relation | `relatedTo Self` | Related to themselves |

## OWL 2 DL Restrictions

- Property must be an object property (not data property)
- In OWL 2 DL, property must be simple if used in cardinality restrictions
- Cannot be used in OWL 2 EL profile
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.2.4](https://www.w3.org/TR/owl2-syntax/#Self_Restriction)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)