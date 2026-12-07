# TC-NLP-001 — DNF dos operadores de implicação

- [A,B,C] → [A×¬B,C].
- [A,B,C,I] → [¬A×¬C,B×¬C].
- [[A,B],[C,D]] → [A×¬C×¬D,B×¬C×¬D].
- [[A],[B],[C]] equivale ao overload Node[].
- Padding completo até três posições; identidades não terminais preservadas.
- Todo resultado tem norma euclidiana unitária, com normalização intermediária; magnitude zero lança IllegalStateException.
- Entradas inválidas rejeitadas e arrays preservados.
- fromWordImplication concatena resultados por caractere em ordem.
- APIs legadas preservadas.
