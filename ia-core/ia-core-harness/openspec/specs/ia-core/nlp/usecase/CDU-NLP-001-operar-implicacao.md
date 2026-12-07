# CDU-NLP-001 — Operar implicação entre nós

O consumidor passa Node[] a NodeOperator.operateImplication para a implicação simples ou Node[][] quando cada termo é uma disjunção OR. O operador completa a sequência externa com identidade até três posições, expande para DNF e retorna um Node por cláusula, preservando a ordem matricial. Para palavras, NodeCreator.fromWordImplication codifica cada caractere, aplica o overload simples e concatena os resultados em ordem.
