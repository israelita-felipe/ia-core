# arXiv:2507.18360 — Conformidade com os Requisitos Legais de Privacidade de Dados: Um Estudo sobre Técnicas de Anonimização

## Metadados
- **Título**: Conformidade com os Requisitos Legais de Privacidade de Dados: Um Estudo sobre Técnicas de Anonimização
- **Autores**: André Menolli, Luiz Fernando Nunes, Thiago A. Coleti
- **Ano**: 2025
- **arXiv ID**: 2507.18360
- **DOI**: 10.48550/arXiv.2507.18360
- **Área**: cs.CR (Cryptography and Security)
- **Link PDF**: https://arxiv.org/abs/2507.18360

## Resumo
O artigo analisa técnicas de anonimização de dados (agregação, generalização, perturbação, k-anonimato) aplicadas a datasets contendo dados pessoais e sensíveis, avaliando sua eficácia para conformidade com LGPD e GDPR. A análise revela variações significativas na eficácia de cada método, destacando a necessidade de equilibrar privacidade e utilidade dos dados. Conclusão: a mera remoção de dados pessoais não garante anonimização; técnicas formais são essenciais para conformidade com LGPD, especialmente quando dados são compartilhados com terceiros.

## Relevância para lgpd-spec
- **Alta**: A change propõe estratégias de eliminação (DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED) no UC-LGPD-003. O artigo fornece base técnica para selecionar a estratégia correta por tipo de dado.
- **Impacto na spec**: A estratégia CRYPTO_SHRED e ANONYMIZE devem ser fundamentadas em técnicas formais (k-anonimato, generalização, perturbação) e não apenas remoção simplista de campos.
