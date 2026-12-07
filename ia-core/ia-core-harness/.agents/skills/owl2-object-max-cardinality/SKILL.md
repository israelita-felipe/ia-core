---
name: owl2-object-max-cardinality
description: This skill provides a template and guidance for building OWL 2 DL ObjectMaxCardinality class expressions (maximum cardinality restriction). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting the maximum number of property values. The ObjectMaxCardinality constructor creates a class of individuals that have AT MOST the specified number of distinct values for the given property (optionally of a specific class).
---

# OWL 2 DL ObjectMaxCardinality Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectMaxCardinality` class expressions, which represent maximum cardinality restrictions on an object property. In Description Logic notation, this corresponds to `≤n R.C` (qualified) or `≤n R` (unqualified). The resulting class contains individuals that have AT MOST n distinct values for property R (that are instances of class C if qualified).

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with maximum cardinality constraints
- Creating class expressions for "has at most n X"
- Defining classes like "Person with at most 1 spouse" or "Course with at most 30 students"
- Implementing domain models with upper multiplicity bounds
- Translating UML upper multiplicity bounds to OWL

## Syntaxes

### Manchester Syntax (Unqualified)
```
hasSpouse max 1
```

### Manchester Syntax (Qualified)
```
hasSpouse max 1 Person
```

### Functional Syntax (Unqualified)
```
ObjectMaxCardinality( 1 :hasSpouse )
```

### Functional Syntax (Qualified)
```
ObjectMaxCardinality( 1 :hasSpouse :Person )
```

### OWL 2 DL XML (RDF/XML) - Unqualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasSpouse"/>
  <owl:maxCardinality rdf:datatype="&xsd;nonNegativeInteger">1</owl:maxCardinality>
</owl:Restriction>
```

### OWL 2 DL XML (RDF/XML) - Qualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasSpouse"/>
  <owl:maxQualifiedCardinality rdf:datatype="&xsd;nonNegativeInteger">1</owl:maxQualifiedCardinality>
  <owl:onClass rdf:resource=":Person"/>
</owl:Restriction>
```

## OWL API Examples

### Unqualified Maximum Cardinality
```java
OWLObjectProperty hasSpouse = factory.getOWLObjectProperty(IRI.create(base + "hasSpouse"));

OWLClassExpression unqualified = factory.getOWLObjectMaxCardinality(1, hasSpouse);
```

### Qualified Maximum Cardinality
```java
OWLObjectProperty hasSpouse = factory.getOWLObjectProperty(IRI.create(base + "hasSpouse"));
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));

OWLClassExpression qualified = factory.getOWLObjectMaxCardinality(1, hasSpouse, person);
```

### With Complex Class Expression
```java
OWLObjectProperty hasStudent = factory.getOWLObjectProperty(IRI.create(base + "hasStudent"));
OWLClass student = factory.getOWLClass(IRI.create(base + "Student"));
OWLClass fullTime = factory.getOWLClass(IRI.create(base + "FullTime"));

OWLClassExpression filler = factory.getOWLObjectIntersectionOf(student, fullTime);
OWLClassExpression restriction = factory.getOWLObjectMaxCardinality(30, hasStudent, filler);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| At most 1 spouse | `hasSpouse max 1` | At most 1 spouse |
| At most n students | `hasStudent max 30 Student` | At most 30 students |
| At most n authors | `authorOf max 5 Paper` | At most 5 paper authors |

## OWL 2 DL Restrictions

- Property must be an object property (not data property)
- Cardinality n must be a non-negative integer
- In OWL 2 DL, property must be SIMPLE (not transitive, not having transitive subproperties, not having property chains)
- Class expression (if present) must be valid OWL 2 DL
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.5.2](https://www.w3.org/TR/owl2-syntax/#Maximum_Cardinality)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)