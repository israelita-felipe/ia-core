---
name: owl2-data-some-values-from
description: This skill provides a template and guidance for building OWL 2 DL DataSomeValuesFrom class expressions (existential quantification over data properties). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting data property values to have at least one value within a specific data range. The DataSomeValuesFrom constructor creates a class of individuals that have AT LEAST ONE value of the given data property within the specified data range.
---

# OWL 2 DL DataSomeValuesFrom Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `DataSomeValuesFrom` class expressions, which represent existential quantification over a data property. In Description Logic notation, this corresponds to `∃R.D` where D is a data range. The resulting class contains individuals that have AT LEAST ONE value of data property R within the specified data range.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with existential data property restrictions
- Creating class expressions for "has at least one data value in range X"
- Defining classes like "Person who has an email ending in @company.com"
- Implementing domain models with data existence constraints
- Translating UML mandatory data attributes to OWL

## Syntaxes

### Manchester Syntax
```
email some xsd:string[pattern "[^@]+@company\\.com"]
```

### Functional Syntax
```
DataSomeValuesFrom( :email xsd:string[pattern "[^@]+@company\\.com"] )
```

### OWL 2 DL XML (RDF/XML)
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":email"/>
  <owl:someValuesFrom>
    <rdfs:Datatype>
      <owl:onDatatype rdf:resource="&xsd;string"/>
      <owl:withRestrictions rdf:parseType="Collection">
        <rdf:Description>
          <xsd:pattern rdf:datatype="&xsd;string">[^@]+@company\.com</xsd:pattern>
        </rdf:Description>
      </owl:withRestrictions>
    </rdfs:Datatype>
  </owl:someValuesFrom>
</owl:Restriction>
```

## OWL API Examples

### Basic Existential Data Restriction
```java
OWLDataProperty age = factory.getOWLDataProperty(IRI.create(base + "age"));
OWLDatatype integer = factory.getOWLDatatype(XSDVocabulary.INTEGER);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    integer,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_MIN_INCLUSIVE, factory.getOWLLiteral(18))
    )
);

OWLClassExpression restriction = factory.getOWLDataSomeValuesFrom(age, range);
```

### With String Pattern
```java
OWLDataProperty email = factory.getOWLDataProperty(IRI.create(base + "email"));
OWLDatatype string = factory.getOWLDatatype(XSDVocabulary.STRING);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    string,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_PATTERN, factory.getOWLLiteral("[^@]+@company\\.com"))
    )
);

OWLClassExpression restriction = factory.getOWLDataSomeValuesFrom(email, range);
```

### With Enumerated Values
```java
OWLDataProperty hasPriority = factory.getOWLDataProperty(IRI.create(base + "hasPriority"));

OWLDataRange range = factory.getOWLDataOneOf(
    factory.getOWLLiteral("high"),
    factory.getOWLLiteral("critical")
);

OWLClassExpression restriction = factory.getOWLDataSomeValuesFrom(hasPriority, range);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| Adult age | `age some xsd:integer[>= 18]` | Has age >= 18 |
| Email domain | `email some xsd:string[pattern ".*@company\.com"]` | Email at company.com |
| Has priority | `hasPriority some { "high", "critical" }` | High or critical priority |

## OWL 2 DL Restrictions

- Property must be a data property (not object property)
- Data range must be a valid OWL 2 DL data range
- Must satisfy OWL 2 DL global restrictions on axioms
- In OWL 2 DL, data property must be simple if used in cardinality restrictions

## References

- [W3C OWL 2 Structural Specification - Section 8.3.1](https://www.w3.org/TR/owl2-syntax/#Data_Existential_Quantification)
- [W3C OWL 2 Direct Semantics - Table 5](https://www.w3.org/TR/owl2-direct-semantics/#Table_5)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)