---
name: owl2-object-exact-cardinality
description: This skill provides a template and guidance for building OWL 2 DL ObjectExactCardinality class expressions (exact cardinality restriction). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting the exact number of property values. The ObjectExactCardinality constructor creates a class of individuals that have EXACTLY the specified number of distinct values for the given property (optionally of a specific class).
---

# OWL 2 DL ObjectExactCardinality Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectExactCardinality` class expressions, which represent exact cardinality restrictions on an object property. In Description Logic notation, this corresponds to `=n R.C` (qualified) or `=n R` (unqualified). The resulting class contains individuals that have EXACTLY n distinct values for property R (that are instances of class C if qualified).

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with exact cardinality constraints
- Creating class expressions for "has exactly n X"
- Defining classes like "Person with exactly 2 parents" or "Car with exactly 4 wheels"
- Implementing domain models with fixed multiplicity
- Translating UML exact multiplicity to OWL

## Syntaxes

### Manchester Syntax (Unqualified)
```
hasParent exactly 2
```

### Manchester Syntax (Qualified)
```
hasParent exactly 2 Person
```

### Functional Syntax (Unqualified)
```
ObjectExactCardinality( 2 :hasParent )
```

### Functional Syntax (Qualified)
```
ObjectExactCardinality( 2 :hasParent :Person )
```

### OWL 2 DL XML (RDF/XML) - Unqualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasParent"/>
  <owl:cardinality rdf:datatype="&xsd;nonNegativeInteger">2</owl:cardinality>
</owl:Restriction>
```

### OWL 2 DL XML (RDF/XML) - Qualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":hasParent"/>
  <owl:qualifiedCardinality rdf:datatype="&xsd;nonNegativeInteger">2</owl:qualifiedCardinality>
  <owl:onClass rdf:resource=":Person"/>
</owl:Restriction>
```

## OWL API Examples

### Unqualified Exact Cardinality
```java
OWLObjectProperty hasParent = factory.getOWLObjectProperty(IRI.create(base + "hasParent"));

OWLClassExpression unqualified = factory.getOWLObjectExactCardinality(2, hasParent);
```

### Qualified Exact Cardinality
```java
OWLObjectProperty hasParent = factory.getOWLObjectProperty(IRI.create(base + "hasParent"));
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));

OWLClassExpression qualified = factory.getOWLObjectExactCardinality(2, hasParent, person);
```

### With Complex Class Expression
```java
OWLObjectProperty hasWheel = factory.getOWLObjectProperty(IRI.create(base + "hasWheel"));
OWLClass wheel = factory.getOWLClass(IRI.create(base + "Wheel"));
OWLClass standard = factory.getOWLClass(IRI.create(base + "Standard"));

OWLClassExpression filler = factory.getOWLObjectIntersectionOf(wheel, standard);
OWLClassExpression restriction = factory.getOWLObjectExactCardinality(4, hasWheel, filler);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Exactly 2 parents | `hasParent exactly 2` | Exactly 2 parents |
| Exactly 4 wheels | `hasWheel exactly 4 Wheel` | Exactly 4 wheels |
| Exactly 1 manager | `hasManager exactly 1 Manager` | Exactly 1 manager |

## OWL 2 DL Restrictions

- Property must be an object property (not data property)
- Cardinality n must be a non-negative integer
- In OWL 2 DL, property must be SIMPLE (not transitive, not having transitive subproperties, not having property chains)
- Class expression (if present) must be valid OWL 2 DL
- Must satisfy OWL 2 DL global restrictions on axioms
- Note: ObjectExactCardinality(n R C) is equivalent to ObjectIntersectionOf(ObjectMinCardinality(n R C) ObjectMaxCardinality(n R C))

## References

- [W3C OWL 2 Structural Specification - Section 8.5.3](https://www.w3.org/TR/owl2-syntax/#Exact_Cardinality)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)