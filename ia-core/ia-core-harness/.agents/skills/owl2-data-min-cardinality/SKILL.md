---
name: owl2-data-min-cardinality
description: This skill provides a template and guidance for building OWL 2 DL DataMinCardinality class expressions (minimum cardinality restriction on data properties). Use this skill when creating OWL 2 DL ontologies that require class expressions restricting the minimum number of data property values. The DataMinCardinality constructor creates a class of individuals that have AT LEAST the specified number of distinct values for the given data property (optionally within a specific data range).
---

# OWL 2 DL DataMinCardinality Axiom Builder

## Overview

This skill enables the creation of OWL 2 DL `DataMinCardinality` class expressions, which represent minimum cardinality restrictions on a data property. In Description Logic notation, this corresponds to `≥n R.D` (qualified) or `≥n R` (unqualified). The resulting class contains individuals that have AT LEAST n distinct values for data property R (that are within data range D if qualified).

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL ontologies with minimum data cardinality constraints
- Creating class expressions for "has at least n data values"
- Defining classes like "Person with at least 2 email addresses" or "Product with at least 3 tags"
- Implementing domain models with mandatory data multiplicity
- Translating UML lower data multiplicity bounds to OWL

## Syntaxes

### Manchester Syntax (Unqualified)
```
email min 2
```

### Manchester Syntax (Qualified)
```
email min 2 xsd:string[pattern ".*@.*"]
```

### Functional Syntax (Unqualified)
```
DataMinCardinality( 2 :email )
```

### Functional Syntax (Qualified)
```
DataMinCardinality( 2 :email xsd:string[pattern ".*@.*"] )
```

### OWL 2 DL XML (RDF/XML) - Unqualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":email"/>
  <owl:minCardinality rdf:datatype="&xsd;nonNegativeInteger">2</owl:minCardinality>
</owl:Restriction>
```

### OWL 2 DL XML (RDF/XML) - Qualified
```xml
<owl:Restriction>
  <owl:onProperty rdf:resource=":email"/>
  <owl:minQualifiedCardinality rdf:datatype="&xsd;nonNegativeInteger">2</owl:minQualifiedCardinality>
  <owl:onDataRange>
    <rdfs:Datatype>
      <owl:onDatatype rdf:resource="&xsd;string"/>
      <owl:withRestrictions rdf:parseType="Collection">
        <rdf:Description>
          <xsd:pattern rdf:datatype="&xsd;string">.*@.*</xsd:pattern>
        </rdf:Description>
      </owl:withRestrictions>
    </rdfs:Datatype>
  </owl:onDataRange>
</owl:Restriction>
```

## OWL API Examples

### Unqualified Minimum Cardinality
```java
OWLDataProperty email = factory.getOWLDataProperty(IRI.create(base + "email"));

OWLClassExpression unqualified = factory.getOWLDataMinCardinality(2, email);
```

### Qualified Minimum Cardinality
```java
OWLDataProperty email = factory.getOWLDataProperty(IRI.create(base + "email"));
OWLDatatype string = factory.getOWLDatatype(XSDVocabulary.STRING);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    string,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_PATTERN, factory.getOWLLiteral(".*@.*"))
    )
);

OWLClassExpression qualified = factory.getOWLDataMinCardinality(2, email, range);
```

### With Numeric Data Range
```java
OWLDataProperty phoneNumber = factory.getOWLDataProperty(IRI.create(base + "phoneNumber"));
OWLDatatype string = factory.getOWLDatatype(XSDVocabulary.STRING);

OWLDataRange range = factory.getOWLDatatypeRestriction(
    string,
    Arrays.asList(
        factory.getOWLFacetRestriction(OWL2Datatype.XSD_PATTERN, factory.getOWLLiteral("\\+?[0-9]{10,15}"))
    )
);

OWLClassExpression restriction = factory.getOWLDataMinCardinality(3, phoneNumber, range);
```

## Common Patterns

| Pattern | Manchester Syntax | Description |
|---------|-------------------|-------------|
| At least 2 emails | `email min 2` | At least 2 emails |
| At least 3 phones | `phoneNumber min 3` | At least 3 phone numbers |
| At least n tags | `tag min 5` | At least 5 tags |

## OWL 2 DL Restrictions

- Property must be a data property (not object property)
- Cardinality n must be a non-negative integer
- Data range (if present) must be a valid OWL 2 DL data range
- In OWL 2 DL, data property must be SIMPLE (not having property chains)
- Must satisfy OWL 2 DL global restrictions on axioms

## References

- [W3C OWL 2 Structural Specification - Section 8.4.1](https://www.w3.org/TR/owl2-syntax/#Data_Minimum_Cardinality)
- [W3C OWL 2 Direct Semantics - Table 5](https://www.w3.org/TR/owl2-direct-semantics/#Table_5)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)