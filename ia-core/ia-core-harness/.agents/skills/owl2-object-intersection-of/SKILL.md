---
name: owl2-object-intersection-of
description: This skill provides a template and guidance for building OWL 2 DL ObjectIntersectionOf class expressions (intersection/conjunction of class expressions). Use this skill when creating OWL 2 DL ontologies that require class expressions combining multiple classes with logical AND semantics. The ObjectIntersectionOf constructor creates a class that contains all individuals that are instances of ALL the operand class expressions.
---

# OWL 2 DL ObjectIntersectionOf Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectIntersectionOf` class expressions, which represent the logical intersection (conjunction) of two or more class expressions. In Description Logic notation, this corresponds to `C₁ ⊓ C₂ ⊓ ... ⊓ Cₙ`. The resulting class contains exactly those individuals that are instances of ALL the operand classes.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies requiring complex class definitions
- Creating class expressions that combine multiple necessary conditions
- Defining classes like "Person AND Employee AND Manager"
- Implementing domain models where entities must satisfy multiple type constraints
- Translating UML class diagrams with multiple inheritance to OWL

## Syntaxes

### Manchester Syntax
```
Person and Employee and Manager
```

### Functional Syntax
```
ObjectIntersectionOf( :Person :Employee :Manager )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Class>
  <owl:intersectionOf rdf:parseType="Collection">
    <owl:Class rdf:about=":Person"/>
    <owl:Class rdf:about=":Employee"/>
    <owl:Class rdf:about=":Manager"/>
  </owl:intersectionOf>
</owl:Class>
```

## OWL API Examples

### Basic Intersection
```java
OWLClass person = factory.getOWLClass(IRI.create(base + "Person"));
OWLClass employee = factory.getOWLClass(IRI.create(base + "Employee"));
OWLClass manager = factory.getOWLClass(IRI.create(base + "Manager"));

OWLClassExpression intersection = factory.getOWLObjectIntersectionOf(person, employee, manager);
```

### Nested with Restrictions
```java
OWLObjectProperty worksFor = factory.getOWLObjectProperty(IRI.create(base + "worksFor"));
OWLClass company = factory.getOWLClass(IRI.create(base + "Company"));

OWLObjectProperty manages = factory.getOWLObjectProperty(IRI.create(base + "manages"));
OWLClass department = factory.getOWLClass(IRI.create(base + "Department"));

OWLClassExpression restriction1 = factory.getOWLObjectSomeValuesFrom(worksFor, company);
OWLClassExpression restriction2 = factory.getOWLObjectAllValuesFrom(manages, department);

OWLClassExpression complexIntersection = factory.getOWLObjectIntersectionOf(
    person, restriction1, restriction2
);
```

### Using toBuilder for Fluent Construction
```java
OWLClassExpression intersection = factory.getOWLObjectIntersectionOf(
    factory.getOWLClass(IRI.create(base + "Person")),
    factory.getOWLObjectSomeValuesFrom(
        factory.getOWLObjectProperty(IRI.create(base + "hasChild")),
        factory.getOWLClass(IRI.create(base + "Person"))
    )
);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Role + Type | `Person and Employee` | Person who is also an Employee |
| Type + Restriction | `Person and (worksFor some Company)` | Person who works for a Company |
| Multiple Restrictions | `Person and (hasChild some Person) and (manages only Department)` | Person with children and manages only Departments |

## OWL 2 DL Restrictions

- All operands must be valid OWL 2 DL class expressions
- Minimum 2 operands required
- No cyclic definitions allowed (global restriction)
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [OWL 2 Structural Specification - Section 8.1.1](https://www.w3.org/TR/owl2-syntax/#Intersection_of_Class_Expressions)
- [OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)