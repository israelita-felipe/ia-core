---
name: owl2-object-union-of
description: This skill provides a template and guidance for building OWL 2 DL ObjectUnionOf class expressions (union/disjunction of class expressions). Use this skill when creating OWL 2 DL ontologies that require class expressions combining multiple classes with logical OR semantics. The ObjectUnionOf constructor creates a class that contains all individuals that are instances of AT LEAST ONE of the operand class expressions.
---

# OWL 2 DL ObjectUnionOf Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectUnionOf` class expressions, which represent the logical union (disjunction) of two or more class expressions. In Description Logic notation, this corresponds to `C₁ ⊔ C₂ ⊔ ... ⊔ Cₙ`. The resulting class contains exactly those individuals that are instances of AT LEAST ONE of the operand classes.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies requiring alternative class definitions
- Creating class expressions that represent multiple possible types
- Defining classes like "Student OR Teacher OR Staff"
- Implementing domain models with alternative classification paths
- Translating UML generalization sets to OWL

## Syntaxes

### Manchester Syntax
```
Student or Teacher or Staff
```

### Functional Syntax
```
ObjectUnionOf( :Student :Teacher :Staff )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Class>
  <owl:unionOf rdf:parseType="Collection">
    <owl:Class rdf:about=":Student"/>
    <owl:Class rdf:about=":Teacher"/>
    <owl:Class rdf:about=":Staff"/>
  </owl:unionOf>
</owl:Class>
```

## OWL API Examples

### Basic Union
```java
OWLClass student = factory.getOWLClass(IRI.create(base + "Student"));
OWLClass teacher = factory.getOWLClass(IRI.create(base + "Teacher"));
OWLClass staff = factory.getOWLClass(IRI.create(base + "Staff"));

OWLClassExpression union = factory.getOWLObjectUnionOf(student, teacher, staff);
```

### With Restrictions
```java
OWLObjectProperty teaches = factory.getOWLObjectProperty(IRI.create(base + "teaches"));
OWLObjectProperty takes = factory.getOWLObjectProperty(IRI.create(base + "takes"));
OWLClass course = factory.getOWLClass(IRI.create(base + "Course"));

OWLClassExpression teachesCourse = factory.getOWLObjectSomeValuesFrom(teaches, course);
OWLClassExpression takesCourse = factory.getOWLObjectSomeValuesFrom(takes, course);

OWLClassExpression union = factory.getOWLObjectUnionOf(teachesCourse, takesCourse);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Role alternatives | `Student or Teacher or Staff` | Alternative roles |
| Type OR Restriction | `Person or (hasPet some Animal)` | Person or has a pet |
| Disjoint alternatives | `Male or Female` (with DisjointClasses) | Disjoint alternatives |

## OWL 2 DL Restrictions

- All operands must be valid OWL 2 DL class expressions
- Minimum 2 operands required
- No cyclic definitions allowed (global restriction)
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.1.2](https://www.w3.org/TR/owl2-syntax/#Union_of_Class_Expressions)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)