---
name: owl2-object-min-cardinality
description: This skill provides a template and guidance for building OWL 2 DL ObjectMinCardinality class expressions (minimum cardinality restriction). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting the minimum number of property values. The ObjectMinCardinality constructor creates a class of individuals that have AT LEAST the specified number of distinct values for the given property (optionally of a specific class).
---

# OWL 2 DL ObjectMinCardinality Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectMinCardinality` class expressions, which represent minimum cardinality restrictions on an object property. In Description Logic notation, this corresponds to `≥n R.C` (qualified) or `≥n R` (unqualified). The resulting class contains individuals that have AT LEAST n distinct values for property R (that are instances of class C if qualified).

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with minimum cardinality constraints
- Creating class expressions for "has at least n X"
- Defining classes like "Person with at least 2 children" or "Course with at least 5 students"
- Implementing domain models with mandatory multiplicity
- Translating UML lower multiplicity bounds to OWL

## Syntaxes

### Manchester Syntax (Unqualified)
```
hasChild min 2
```

### Manchester Syntax (Qualified)
```
hasChild min 2 Person
```

### Functional Syntax (Unqualified)
```
ObjectMinCardinality( 2 :hasChild )
```

### Functional Syntax (Qualified)
```
ObjectMinCardinality( 2 :hasChild :Person )
```

### OWL 2 DL XML (RDF/XML) - Unqualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasChild"/>
  <owl:minCardinality rdf:datatype="&xsd;nonNegativeInteger">2</owl:minCardinality>
</owl:Restriction>
```

### OWL 2 DL XML (RDF/XML) - Qualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasChild"/>
  <owl:minQualifiedCardinality rdf:datatype="&xsd;nonNegativeInteger">2</owl:minQualifiedCardinality>
  <owl:onClass rdf:resource=":Person"/>
</owl:Restriction>
```

## OWL API Examples

### Unqualified Minimum Cardinality
```java
OWLObjectProperty hasChild = factory.getOWLObjectProperty(IRI.create(base + "hasChild"));

OWLClassExpression unqualified = factory.getOWLObjectMinCardinality(2, hasChild);
```

### Qualified Minimum Cardinality
```java
OWLObjectProperty hasChild = factory.getOWLObjectProperty(IRI.create(base + "hasChild"));
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));

OWLClassExpression qualified = factory.getOWLObjectMinCardinality(2, hasChild, person);
```

### With Complex Class Expression
```java
OWLObjectProperty teaches = factory.getOWLObjectProperty(IRI.create(base + "teaches"));
OWLClass course = factory.getOWLClass(IRI.create(base + "Course"));
OWLClass graduateLevel = factory.getOWLClass(IRI.create(base + "GraduateLevel"));

OWLClassExpression filler = factory.getOWLObjectIntersectionOf(course, graduateLevel);
OWLClassExpression restriction = factory.getOWLObjectMinCardinality(3, teaches, filler);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| At least n children | `hasChild min 2` | At least 2 children |
| At least n employees | `employs min 5 Employee` | At least 5 Employee employees |
| At least n publications | `authorOf min 3 Paper` | Author of at least 3 Papers |

## OWL 2 DL Restrictions

- Property must be an object property (not data property)
- Cardinality n must be a non-negative integer
- In OWL 2 DL, property must be SIMPLE (not transitive, not having transitive subproperties, not having property chains)
- Class expression (if present) must be valid OWL 2 DL
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.5.1](https://www.w3.org/TR/owl2-syntax/#Minimum_Cardinality)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)