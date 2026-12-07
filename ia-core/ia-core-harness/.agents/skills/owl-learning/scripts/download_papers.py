#!/usr/bin/env python3
"""
Download script for owl-learning skill papers.
Downloads PDFs from arXiv for offline reference.
"""

import os
import sys
import urllib.request
import time
from pathlib import Path

# Paper metadata: (arxiv_id, filename, title)
PAPERS = [
    # Ontology Engineering with LLMs
    ("2307.16699", "2307.16699_Mateiu_Groza_Ontology_Engineering_LLMs.pdf", "Ontology Engineering with Large Language Models"),
    ("2503.05388", "2503.05388_Lippolis_etal_Ontology_Generation_LLMs.pdf", "Ontology Generation using Large Language Models"),
    ("2411.09601", "2411.09601_Accelerating_KGOE_LLMs.pdf", "Accelerating Knowledge Graph and Ontology Engineering with LLMs"),
    ("2510.20345", "2510.20345_LLM_KG_Construction_Survey.pdf", "LLM-empowered Knowledge Graph Construction: A Survey"),
    
    # Ontologies in LLM Architecture (RAG, Neuro-symbolic)
    ("2412.15235", "2412.15235_Sharma_etal_OG_RAG.pdf", "OG-RAG: Ontology-Grounded Retrieval-Augmented Generation"),
    ("2405.20527", "2405.20527_Ronzano_Nanavati_Ontology_Enhanced_LLM.pdf", "Towards Ontology-Enhanced Representation Learning for LLMs"),
    ("2502.08356", "2502.08356_Bhushan_etal_Knowledge_Injection_LLMs.pdf", "Systematic Knowledge Injection into LLMs via Diverse Augmentation"),
    ("2608.17741", "2608.17741_Mashkova_etal_Baobab_NeuroSymbolic.pdf", "Neuro-symbolic Learning over OWL 2 DL via Consequence-Based Compilation"),
    ("2607.15776", "2607.15776_Yang_etal_NeurOWL.pdf", "NeurOWL: LLM-Based Neural-symbolic Framework for Incomplete OWL Reasoning"),
    ("2504.07640", "2504.07640_Enhancing_LLMs_NeuroSymbolic_Ontological.pdf", "Enhancing LLMs through Neuro-Symbolic Integration and Ontological Reasoning"),
    
    # Symbolic Neural Networks (DL composing Neural Architecture)
    ("2006.13155", "2006.13155_Riegel_etal_Logical_Neural_Networks.pdf", "Logical Neural Networks"),
    ("1907.00878", "1907.00878_Reimann_Schwung_Neural_Logic_Rule_Layers.pdf", "Neural Logic Rule Layers"),
    ("2508.11647", "2508.11647_Categorical_Logically_Verifiable_Neural_Architectures.pdf", "Categorical Construction of Logically Verifiable Neural Architectures"),
    
    # Geometric Embeddings (BoxEL family)
    ("2201.09919", "2201.09919_Xiong_etal_BoxEL.pdf", "Faithful Embeddings for EL++ Knowledge Bases (BoxEL)"),
    ("2301.11118", "2301.11118_Jackermeier_etal_Box2EL.pdf", "Dual Box Embeddings for EL++ (Box²EL)"),
    ("2202.14018", "2202.14018_Peng_etal_ELBE.pdf", "EL Description Logic Embeddings with Intersectional Closure (ELBE)"),
    ("2406.10964", "2406.10964_Ontology_Embedding_Survey.pdf", "Ontology Embedding: A Survey"),
    
    # Neuro-symbolic DL Reasoning
    ("2302.07200", "2302.07200_Neurosymbolic_KG_Reasoning_Survey.pdf", "Neurosymbolic AI for Reasoning over Knowledge Graphs: A Survey"),
    ("2308.04814", "2308.04814_NeuroSymbolic_RDF_DL_Reasoners.pdf", "Neuro-Symbolic RDF and Description Logic Reasoners"),
    
    # Foundational
    ("1201.4089", "1201.4089_Krotzsch_Description_Logic_Primer.pdf", "A Description Logic Primer"),
]

def download_paper(arxiv_id, filename, title):
    """Download a paper from arXiv."""
    url = f"https://arxiv.org/pdf/{arxiv_id}.pdf"
    output_dir = Path(__file__).parent.parent / "references" / "papers"
    output_dir.mkdir(parents=True, exist_ok=True)
    output_path = output_dir / filename
    
    if output_path.exists():
        print(f"  ✓ Already exists: {filename}")
        return True
    
    try:
        print(f"  Downloading: {title} ({arxiv_id})")
        urllib.request.urlretrieve(url, output_path)
        print(f"  ✓ Saved: {filename}")
        time.sleep(1)  # Be nice to arXiv
        return True
    except Exception as e:
        print(f"  ✗ Failed: {title} - {e}")
        return False

def main():
    print("=" * 60)
    print("Downloading papers for owl-learning skill")
    print("=" * 60)
    
    success = 0
    failed = 0
    
    for arxiv_id, filename, title in PAPERS:
        if download_paper(arxiv_id, filename, title):
            success += 1
        else:
            failed += 1
    
    print("\n" + "=" * 60)
    print(f"Complete: {success} succeeded, {failed} failed")
    print(f"Papers saved to: {Path(__file__).parent.parent / 'references' / 'papers'}")
    print("=" * 60)

if __name__ == "__main__":
    main()
