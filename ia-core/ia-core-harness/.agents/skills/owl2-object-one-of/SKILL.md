---
name: owl2-object-one-of
description: This skill provides a template and guidance for building OWL 2 DL ObjectOneOf class expressions (enumeration of individuals). Use this skill when creating OWL 2 DL ontologies that require class expressions defined by explicitly listing their instances. The ObjectOneOf constructor creates a class that contains EXACTLY the specified individuals.
---

# OWL 2 DL ObjectOneOf Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `ObjectOneOf` class expressions, which represent an enumeration of individuals. In Description Logic notation, this corresponds to `{a₁, a₂, ..., aₙ}`. The resulting class contains EXACTLY the specified individuals and no others.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with closed-class enumerations
- Creating classes with a fixed, known set of instances
- Defining classes like "DaysOfWeek", "Planets", "Colors"
- Implementing controlled vocabularies and code lists
- Translating UML enumerations to OWL

## Syntaxes

### Manchester Syntax
```
{ Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday }
```

### Functional Syntax
```
ObjectOneOf( :Monday :Tuesday :Wednesday :Thursday :Friday :Saturday :Sunday )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Class>
  <owl:oneOf rdf:parseType="Collection">
    <owl:NamedIndividual rdf:about=":Monday"/>
    <owl:NamedIndividual rdf:about=":Tuesday"/>
    <owl:NamedIndividual rdf:about=":Wednesday"/>
    <owl:NamedIndividual rdf:about=":Thursday"/>
    <owl:NamedIndividual rdf:about=":Friday"/>
    <owl:NamedIndividual rdf:about=":Saturday"/>
    <owl:NamedIndividual rdf:about=":Sunday"/>
  </owl:oneOf>
</owl:Class>
```

## OWL API Examples

### Basic Enumeration
```java
OWLNamedIndividual monday = factory.getOWLNamedIndividual(IRI.create(base + "Monday"));
OWLNamedIndividual tuesday = factory.getOWLNamedIndividual(IRI.create(base + "Tuesday"));
// ... other days

OWLClassExpression enumeration = factory.getOWLObjectOneOf(monday, tuesday, wednesday, thursday, friday, saturday, sunday);
```

### With Named Class
```java
OWLClass primaryColor = factory.getOWLClass(IRI.create(base + "PrimaryColor"));
OWLNamedIndividual red = factory.getOWLNamedIndividual(IRI.create(base + "Red"));
OWLNamedIndividual green = factory.getOWLNamedIndividual(IRI.create(base + "Green"));
OWLNamedIndividual blue = factory.getOWLNamedIndividual(IRI.create(base + "Blue"));

OWLClassExpression enumeration = factory.getOWLObjectOneOf(red, green, blue);
OWLAxiom axiom = factory.getOWLEquivalentClassesAxiom(primaryColor, enumeration);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Controlled vocabulary | `{ Low, Medium, High }` | Fixed priority levels |
| Fixed set | `{ Jan, Feb, Mar, Apr, May, Jun, Jul, Aug, Sep, Oct, Nov, Dec }` | Months |
| Boolean-like | `{ True, False }` | Boolean values |

## OWL 2 DL Restrictions

- All operands must be named individuals (IRIs)
- Minimum 1 operand required
- The enumeration is CLOSED - no other instances allowed
- Must satisfy OWL 2 DL global restrictions on axioms
- Cannot be used in OWL 2 EL profile

## References

- [W3C OWL 2 Structural Specification - Section 8.1.4](https://www.w3.org/TR/owl2-syntax/#Enumeration_of_Individuals)
- [W3C OWL 2 Direct Semantics - Table 4](https://www.w3.org/TR/owl2-direct-semantics/#Table_4)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)