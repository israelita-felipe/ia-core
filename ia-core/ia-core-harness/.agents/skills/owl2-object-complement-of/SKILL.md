---
name: owl2-object-complement-of
description: This skill provides a template and guidance for building OWL 2 DL ObjectComplementOf class expressions (negation/complement of a class expression). Use this skill when creating OWL 2 DL ontologies that require class expressions representing the complement of another class. The ObjectComplementOf constructor creates a class that contains all individuals that are NOT instances of the operand class expression.
---

# OWL 2 DL ObjectComplementOf Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectComplementOf` class expressions, which represent the logical negation (complement) of a class expression. In Description Logic notation, this corresponds to `¬C`. The resulting class contains exactly those individuals that are NOT instances of the operand class.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies requiring negation
- Creating class expressions for "not X" patterns
- Defining classes like "NonEmployee" or "NonStudent"
- Implementing domain models with exclusion constraints
- Translating UML constraints with negation to OWL

## Syntaxes

### Manchester Syntax
```
not Employee
```

### Functional Syntax
```
ObjectComplementOf( :Employee )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Class>
  <owl:complementOf rdf:resource=":Employee"/>
</owl:Class>
```

## OWL API Examples

### Basic Complement
```java
OWLClass employee = factory.getOWLClass(IRI.create(base + "Employee"));
OWLClassExpression complement = factory.getOWLObjectComplementOf(employee);
```

### Complement of Complex Expression
```java
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));
OWLClass employee = factory.getOWLClass(IRI.create(base + "Employee"));

OWLClassExpression intersection = factory.getOWLObjectIntersectionOf(person, employee);
OWLClassExpression complement = factory.getOWLObjectComplementOf(intersection);
```

### Complement with Restrictions
```java
OWLObjectProperty hasChild = factory.getOWLObjectProperty(IRI.create(base + "hasChild"));
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));

OWLClassExpression restriction = factory.getOWLObjectSomeValuesFrom(hasChild, person);
OWLClassExpression complement = factory.getOWLObjectComplementOf(restriction);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Simple negation | `not Employee` | Not an Employee |
| Negated intersection | `not (Person and Employee)` | Not both Person and Employee |
| Negated restriction | `not (hasChild some Person)` | Has no Person children |

## OWL 2 DL Restrictions

- Operand must be a valid OWL 2 DL class expression
- Cannot be applied to datatypes (use DataComplementOf for data ranges)
- Must satisfy OWL 2 DL global restrictions on axioms
- In OWL 2 DL, complements are only allowed in certain contexts (not in all class expression positions in OWL 2 EL/QL profiles)

## References

- [W3C OWL 2 Structural Specification - Section 8.1.3](https://www.w3.org/TR/owl2-syntax/#Complement_of_Class_Expressions)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)