---
name: owl-learning
description: This skill provides a comprehensive literature review and reference collection for building OWL 2 DL ontologies with LLMs, neuro-symbolic reasoning, and symbolic neural networks. Use this skill when designing knowledge bases, composing neural architectures from description logic axioms, or implementing neuro-symbolic systems that integrate OWL 2 DL with machine learning. Includes categorized papers (2012-2026), downloadable PDFs, architectural patterns, and implementation guidance.
---

# OWL Learning: Neuro-Symbolic Systems with OWL 2 DL

## Overview

This skill provides a complete knowledge base for designing systems that integrate OWL 2 DL (description logic SROIQ) with large language models and neural architectures. It covers three complementary areas: **ontology engineering with LLMs**, **ontologies in LLM architecture (RAG/neuro-symbolic)**, and **symbolic neural networks where DL axioms define neural architecture**.

## When to Use This Skill

Use this skill when:
- Building OWL 2 DL knowledge bases augmented by LLM-generated axioms
- Designing neuro-symbolic systems with formal verification guarantees
- Implementing retrieval-augmented generation (RAG) grounded in domain ontologies
- Creating neural architectures where DL constructors define layer structure
- Embedding DL concepts (EL++, SROIQ) into geometric/vector spaces
- Verifying LLM outputs against logical consistency constraints

---

## Literature Review

### Foundational Works

#### A Description Logic Primer (2012)
- **Authors**: Markus Krötzsch, Felix Matzei, and Ian Horrocks
- **arXiv**: [1201.4089](https://arxiv.org/abs/1201.4089)
- **PDF**: `references/papers/1201.4089_Krotzsch_Description_Logic_Primer.pdf`
- **Summary**: Comprehensive introduction to description logics. Defines SROIQ as the logic underlying OWL 2 DL. Explains class constructors (⊓, ⊔, ¬, ∃, ∀, ≥n, ≤n, ∃Self, {a}), RBox axioms, and the EL/EL++/SHOIN hierarchy.
- **Key Citations**: 500+ (foundational)

#### The Even More Irresistible SROIQ (2006)
- **Authors**: Ian Horrocks, Oliver Kutz, and Ulrike Sattler
- **Source**: KR 2006
- **Summary**: Extends SHOIN (OWL 1 DL) to SROIQ (OWL 2 DL) with: complex role inclusion axioms (R∘S⊑R), reflexive/antisymmetric/irreflexive roles, disjoint roles, universal role, ∃R.Self, and qualified number restrictions.
- **Relevance**: Defines the complete logical basis for OWL 2 DL used in all papers below.

---

### 1. Ontology Engineering with LLMs

#### 1.1 Ontology Engineering with Large Language Models (2023)
- **Year**: 2023
- **Authors**: Patricia Mateiu, Adrian Groza
- **arXiv**: [2307.16699](https://arxiv.org/abs/2307.16699)
- **PDF**: `references/papers/2307.16699_Mateiu_Groza_Ontology_Engineering_LLMs.pdf`
- **Summary**: Fine-tunes GPT-3 davinci to translate natural language → OWL Functional Syntax. Covers class subsumption, instances, property domain/range, disjoint classes, complements, and cardinality restrictions. Delivered as a Protégé plugin. Human-supervised output validation.
- **Key Quote**: "LLMs have the potential to largely increase the efficiency of ontology engineering."

#### 1.2 Ontology Generation using Large Language Models (2025)
- **Year**: 2025
- **Authors**: Anna Sofia Lippolis, Mohammad Javad Saeedizade, Robin Keskisärkkä, Sara Zuppiroli, Miguel Ceriani, Aldo Gangemi, Eva Blomqvist, Andrea Giovanni Nuzzolese
- **arXiv**: [2503.05388](https://arxiv.org/abs/2503.05388)
- **PDF**: `references/papers/2503.05388_Lippolis_etal_Ontology_Generation_LLMs.pdf`
- **Summary**: Two prompting techniques: **Memoryless CQbyCQ** (processes one competency question at a time) and **Ontogenia** (metacognitive prompting). Benchmark of 10 ontologies, 100 CQs, 29 user stories. OpenAI o1-preview + Ontogenia outperforms novice engineers significantly.
- **Method**: LLM → Turtle/DL class expressions → Pellet reasoner for verification → hybrid neurosymbolic loop.

#### 1.3 Accelerating Knowledge Graph and Ontology Engineering with LLMs (2024)
- **Year**: 2024
- **arXiv**: [2411.09601](https://arxiv.org/abs/2411.09601)
- **PDF**: `references/docs/2411.09601_Accelerating_KGOE_LLMs.pdf`
- **Summary**: Positions LLM-based KGOE as an emerging research area. Argues modularity is key. Covers ontology modeling, extension, modification, population, alignment, and entity disambiguation tasks.

#### 1.4 LLM-empowered Knowledge Graph Construction: A Survey (2025)
- **Year**: 2025
- **arXiv**: [2510.20345](https://arxiv.org/abs/2510.20345)
- **PDF**: `references/papers/2510.20345_LLM_KG_Construction_Survey.pdf`
- **Summary**: Comprehensive survey on how LLMs reshape the three-layered pipeline: ontology engineering → knowledge extraction → knowledge fusion.

#### 1.5 Ontology Learning with LLMs: A Benchmark Study (2025)
- **Reference**: Cited in 2503.05388
- **Summary**: Benchmark study for axiom identification using LLMs.

---

### 2. Ontologies in LLM Architecture (RAG, Neuro-symbolic, Embeddings)

#### 2.1 OG-RAG: Ontology-Grounded Retrieval-Augmented Generation (2024)
- **Year**: 2024
- **Authors**: Kartik Sharma, Peeyush Kumar, Yunqing Li
- **arXiv**: [2412.15235](https://arxiv.org/abs/2412.15235)
- **PDF**: `references/papers/2412.15235_Sharma_etal_OG_RAG.pdf`
- **Summary**: Constructs hypergraph representation of documents grounded in domain ontologies. Hypergraph edges encapsulate clusters of factual knowledge. Optimization algorithm retrieves minimal hyperedges for context. **55% recall improvement, 40% response correctness improvement** across 4 LLMs. 30% faster context attribution.
- **Architecture**: Document → Ontology-Grounded Hypergraph → Hyperedge Retrieval → LLM Context → Response

#### 2.2 Ontology-Enhanced Representation Learning for LLMs (2024)
- **Year**: 2024
- **Authors**: Francesco Ronzano, Jay Nanavati
- **arXiv**: [2405.20527](https://arxiv.org/abs/2405.20527)
- **PDF**: `references/papers/2405.20527_Ronzano_Nanavati_Ontology_Enhanced_LLM.pdf`
- **Summary**: Infuses MONDO disease ontology (concept synonyms, descriptions, is-a hierarchy) into embedding-LLMs via contrastive learning. Improves in-domain similarity evaluation without compromising out-of-domain performance.

#### 2.3 Systematic Knowledge Injection via Diverse Augmentation (2025)
- **Year**: 2025
- **Authors**: Kushagra Bhushan, Yatin Nandwani, Dinesh Khandelwal, Sonam Gupta, Gaurav Pandey, Dinesh Raghu, Sachindra Joshi
- **arXiv**: [2502.08356](https://arxiv.org/abs/2502.08356)
- **PDF**: `references/papers/2502.08356_Bhushan_etal_Knowledge_Injection_LLMs.pdf`
- **Summary**: Two-stage fine-tuning: (1) **Context augmentation** - varies relevance of retrieved info to teach when to ignore vs. rely; (2) **Knowledge paraphrasing** - multiple answers per question. Uses domain identifier + replay buffer to mitigate catastrophic forgetting. **10% relative gain in token-level recall**.

#### 2.4 Neuro-symbolic Learning over OWL 2 DL via Circuit Compilation (2026)
- **Year**: 2026
- **Authors**: Olga Mashkova, Asaad Mohammedsaleh, Fernando Zhapa-Camacho, Robert Hoehn-ford
- **arXiv**: [2608.17741](https://arxiv.org/abs/2608.17741)
- **PDF**: `references/papers/2608.17741_Mashkova_etal_Baobab_NeuroSymbolic.pdf`
- **Summary**: **Baobab system**: Compiles SROIQ ontology + finite ABox into Sentential Decision Diagram (SDD). Saturates propositional core under consequence-based calculus. Instantiates SROIQ features (nominals, number restrictions, role axioms) over active domain. Weights in SDD trained as perception network to recognize MNIST digits. **First to characterize and mitigate reasoning shortcuts** in non-Horn DL. Soundness verified in Lean 4.
- **Architecture**: SROIQ Ontology → SDD Compilation → Weighted Model Count → Perception Network Training

#### 2.5 NeurOWL: LLM-Based Neural-symbolic Framework for Incomplete OWL Reasoning (2026)
- **Year**: 2026
- **Authors**: Hui Yang, Jiaoyan Chen, Yiping Song, Renate Schmidt, Wen Zhang
- **arXiv**: [2607.15776](https://arxiv.org/abs/2607.15776)
- **PDF**: `references/papers/2607.15776_Yang_etal_NeurOWL.pdf`
- **Summary**: Addresses incomplete OWL ontologies. Given a candidate non-entailed subsumption, determines if semantically plausible and provides explanation with potential missing axioms. Uses LLMs to predict missing axioms.

#### 2.6 Enhancing LLMs through Neuro-Symbolic Integration and Ontological Reasoning (2025)
- **Year**: 2025
- **arXiv**: [2504.07640](https://arxiv.org/abs/2504.07640)
- **PDF**: Not available (404 - arXiv ID format issue)
- **Summary**: Workflow: LLM generates answer → mapping to logical form → HermiT/SROIQ reasoner checks consistency → iterative refinement. Focuses on hallucination mitigation.

---

### 3. Symbolic Neural Networks: DL Composing Neural Architecture

#### 3.1 Logical Neural Networks (2020)
- **Year**: 2020
- **Authors**: Ryan Riegel, Alexander Gray, Francois Luus, Naweed Khan, Ndivhuwo Makondo, Ismail Yunus Akhalwaya, Haifeng Qian, Ronald Fagin, Francisco Barahona, Udit Sharma, Shajith Ikbal, Hima Karanam, Sumit Neelam, Ankita Likhyani, Santosh Srivastava
- **arXiv**: [2006.13155](https://arxiv.org/abs/2006.13155)
- **PDF**: `references/papers/2006.13155_Riegel_etal_Logical_Neural_Networks.pdf`
- **Summary**: Every neuron = component of a formula in weighted real-valued logic. **End-to-end differentiable**. Loss function captures logical contradiction. Provides resilience to inconsistent/incomplete knowledge. Open-world assumption via truth value bounds.
- **Key Architecture**: Neuron activation = logical formula truth value; network depth ≠ logical depth.

#### 3.2 Neural Logic Rule Layers (2019)
- **Year**: 2019
- **Authors**: Jan Niclas Reimann, Andreas Schwung
- **arXiv**: [1907.00878](https://arxiv.org/abs/1907.00878)
- **PDF**: `references/papers/1907.00878_Reimann_Schwung_Neural_Logic_Rule_Layers.pdf`
- **Summary**: **NLRL layers** represent logic rules in CNF/DNF. Stackable layers for arbitrary complex rules. End-to-end trainable. Can learn logic rules directly from datasets.
- **Architecture**: Layer = disjunction/conjunction of literals → trainable weights for rule strength.

#### 3.3 Categorical Construction of Logically Verifiable Neural Architectures (2025)
- **Year**: 2025
- **arXiv**: [2508.11647](https://arxiv.org/abs/2508.11647)
- **PDF**: `references/papers/2508.11647_Categorical_Logically_Verifiable_Neural_Architectures.pdf`
- **Summary**: **Bijective correspondence** between logical theories (Σ, Φ) and neural architectures. **Layers implement logical connectives from Σ**; parameter constraints enforced from axioms Φ. Uses categorical algebra (Para category) for composition.
- **Key Result**: "Every logically constrained network arises uniquely from our construction."
- **Architecture**: 
  ```
  Theory T = (Σ, Φ) → Neural Network N
  Connectives σ ∈ Σ → Layers computing f_σ
  Axioms φ ∈ Φ → Algebraic constraint C_φ on weights
  ```

#### 3.4 Categorical Logic Neural Architecture Mapping

| Logical Connective | Neural Layer Type | Category Theory |
|-------------------|-------------------|-----------------|
| AND (⊓) | Layer with intersection constraint | Product in Para |
| OR (⊔) | Layer with union constraint | Coproduct in Para |
| NOT (¬) | Layer with complement constraint | Dual object |
| EXISTS (∃R) | Layer with aggregation | Left adjoint |
| FORALL (∀R) | Layer with universal constraint | Right adjoint |
| ⊤ (top) | Bias/max layer | Terminal object |
| ⊥ (bottom) | Zero/min layer | Initial object |

---

### 4. Geometric DL Embeddings (DL → Vector Space Geometry)

#### 4.1 BoxEL: Faithful Embeddings for EL++ Knowledge Bases (2022)
- **Year**: 2022
- **Authors**: Bo Xiong, Nico Potyka, Trung-Kien Tran, Mojtaba Nayyeri, Steffen Staab
- **arXiv**: [2201.09919](https://arxiv.org/abs/2201.09919)
- **PDF**: `references/papers/2201.09919_Xiong_etal_BoxEL.pdf`
- **Summary**: **Concepts = axis-parallel boxes**; **individuals = points inside boxes**; **roles = affine transformations**. Subsumption = box containment. **Soundness guarantee**: loss=0 embeddings are logical models.

#### 4.2 Box²EL: Dual Box Embeddings for EL++ (2024)
- **Year**: 2024
- **Authors**: Mathias Jackermeier, Jiaoyan Chen, Ian Horrocks
- **arXiv**: [2301.11118](https://arxiv.org/abs/2301.11118)
- **PDF**: `references/papers/2301.11118_Jackermeier_etal_Box2EL.pdf`
- **Summary**: **Dual box representation** using two boxes per concept. Handles disjointness axioms correctly (BoxEL cannot). Superior on NF1, NF2, NF3 subsumption tasks.

#### 4.3 ELBE: EL++ Embeddings with Intersectional Closure (2022)
- **Year**: 2022
- **Authors**: Xi Peng, Zhenwei Tang, Maxat Kulmanov, Kexin Niu, Robert Hoehn-ford
- **arXiv**: [2202.14018](https://arxiv.org/abs/2202.14018)
- **PDF**: `references/papers/2202.14018_Peng_etal_ELBE.pdf`
- **Summary**: **Concepts as n-dimensional axis-aligned boxes**. Intersection = box intersection (closure preserved). Box-based constraints from EL++ axioms.

#### 4.4 Ontology Embedding: A Survey (2025)
- **Year**: 2025
- **arXiv**: [2406.10964](https://arxiv.org/abs/2406.10964)
- **PDF**: `references/papers/2406.10964_Ontology_Embedding_Survey.pdf`
- **Summary**: Comprehensive survey of embedding methods: TransE, DistMult, ConvE, RDF2Vec; geometric methods (ELEm, ELBE, BoxEL, Box²EL); neural architecture-based.

#### 4.5 Geometric Embedding Architecture Patterns

| DL Constructor | Geometric Representation | Neural Operation |
|----------------|-------------------------|------------------|
| ⊓ (intersection) | Box intersection | Min/max coordinates |
| ⊔ (union) | Convex hull / disjunction | Softmax of boxes |
| ¬ (complement) | Set difference | Coordinate inversion |
| ∃R.C (existential) | Box + relation transformation | Affine transform + point-in-box |
| ∀R.C (universal) | Box containment check | All points satisfy constraint |
| ≥n.R.C (min card) | Count constraint | Box membership count |

---

### 5. Neuro-Symbolic DL Reasoning Surveys & Frameworks

#### 5.1 Neurosymbolic AI for Reasoning over Knowledge Graphs: A Survey (2024)
- **Year**: 2024
- **arXiv**: [2302.07200](https://arxiv.org/abs/2302.07200)
- **PDF**: `references/papers/2302.07200_Neurosymbolic_KG_Reasoning_Survey.pdf`
- **Summary**: Kautz taxonomy of neuro-symbolic integration:
  - **Symbolic[Neuro]**: neural component inside symbolic pipeline
  - **Neuro;Symbolic**: complementary components
  - **Neuro:Symbolic→Neuro**: symbolic knowledge compiled into training
  - **Neuro[Symbolic]**: logical constraints as tensor embeddings

#### 5.2 Neuro-Symbolic RDF and Description Logic Reasoners (2023)
- **Year**: 2023
- **arXiv**: [2308.04814](https://arxiv.org/abs/2308.04814)
- **PDF**: `references/papers/2308.04814_NeuroSymbolic_RDF_DL_Reasoners.pdf`
- **Summary**: Reviews challenges for SROIQ/OWL 2 DL neuro-symbolic reasoning. Notes existing approaches either embed in continuous space (losing classical entailment) or restrict to EL++ (single canonical model).

---

## Architectural Patterns Summary

### Pattern 1: LLM → Axiom Generation → Verification
```
NL Input → LLM (GPT/o1) → DL Axioms → Reasoner (HermiT/Pellet) → Consistency Check → Refinement Loop
```
**Papers**: 2307.16699, 2503.05388, 2504.07640

### Pattern 2: Ontology → Hypergraph → Retrieval → LLM
```
Documents → Ontology → Hypergraph (edges=factual clusters) → Optimization (minimal hyperedges) → LLM Context
```
**Papers**: 2412.15235 (OG-RAG)

### Pattern 3: DL Constructors → Neural Layers (Logical Architecture)
```
Description Logic (SROIQ/EL++) → Categorical Correspondence → Neural Architecture (Layers=Logic Connectives)
```
**Papers**: 2006.13155 (LNN), 1907.00878 (NLRL), 2508.11647 (Categorical)

### Pattern 4: DL → Geometric Embedding → Neural Processing
```
OWL 2 DL Ontology → Geometric Embedding (Boxes/Vectors) → Neural Network → Inference
```
**Papers**: 2201.09919 (BoxEL), 2301.11118 (Box²EL), 2202.14018 (ELBE)

### Pattern 5: DL → Circuit Compilation → Neural Training
```
SROIQ Ontology + ABox → SDD Compilation → Weighted Model Count → Perception Network
```
**Papers**: 2608.17741 (Baobab)

---

## Complete Paper Catalog

### By Year

| Year | Count | Papers |
|------|-------|--------|
| 2012 | 1 | 1201.4089 |
| 2019 | 1 | 1907.00878 |
| 2020 | 1 | 2006.13155 |
| 2022 | 2 | 2201.09919, 2202.14018 |
| 2023 | 3 | 2307.16699, 2302.07200, 2308.04814 |
| 2024 | 4 | 2412.15235, 2405.20527, 2411.09601, 2301.11118 |
| 2025 | 5+ | 2502.08356, 2503.05388, 2406.10964, 2510.20345, 2508.11647, 2504.07640 |
| 2026 | 2 | 2608.17741, 2607.15776 |

### By Category

| Category | Papers |
|----------|--------|
| **Foundational** | 1201.4089 |
| **Ontology Engineering with LLMs** | 2307.16699, 2503.05388, 2411.09601, 2510.20345 |
| **Ontologies in LLM Architecture** | 2412.15235, 2405.20527, 2502.08356, 2608.17741, 2607.15776, 2504.07640 |
| **Symbolic Neural Networks** | 2006.13155, 1907.00878, 2508.11647 |
| **Geometric DL Embeddings** | 2201.09919, 2301.11118, 2202.14018, 2406.10964 |
| **Surveys** | 2302.07200, 2308.04814, 2406.10964 |

---

## References

### W3C Standards
- [W3C OWL 2 Structural Specification](https://www.w3.org/TR/owl2-syntax/)
- [W3C OWL 2 Direct Semantics](https://www.w3.org/TR/owl2-direct-semantics/)
- [W3C OWL 2 Quick Reference Guide](https://www.w3.org/TR/owl2-quick-reference/)
- [W3C OWL 2 Profiles](https://www.w3.org/TR/owl2-profiles/)

### OWL API
- [OWL API Documentation](https://owlcs.github.io/owlapi/apidocs_5/)
- GitHub: https://github.com/owlcs/owlapi

---

## Resources

### scripts/
- `download_papers.py` - Downloads all referenced papers from arXiv to `references/papers/`

### references/
- `papers/` - Downloaded PDF files (19 papers as of last update)
- `literature_review.md` - This file (complete literature review)

### papers.bib
- BibTeX entries for all papers (create with `generate_bibtex.py`)

## Usage

To use this skill effectively:

1. **Download all papers**: Run `python3 scripts/download_papers.py`
2. **Search papers**: Use `grep` in `references/literature_review.md` for specific topics
3. **Implement patterns**: Follow the architectural patterns summary for system design
4. **Verify results**: Use papers 2302.07200 and 2308.04814 for neuro-symbolic DL reasoning foundations