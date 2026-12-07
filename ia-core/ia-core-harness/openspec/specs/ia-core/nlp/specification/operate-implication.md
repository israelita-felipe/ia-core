# Operador de implicação em Node

NodeOperator.operateImplication(Node[]) retorna um Node por cláusula DNF da implicação encadeada. O overload operateImplication(Node[][]) interpreta cada linha interna como disjunção OR e encadeia as linhas externas como implicações à esquerda. Ambos completam com identidade até três termos, preservam a ordem dos fatores matriciais, omitem somente o padding terminal, normalizam os átomos e cada produto intermediário, e retornam somente vetores unitários. Node.normalize() usa sqrt(g²+a²+t²+c²); magnitude zero lança IllegalStateException.

NodeCreator.fromWordImplication(String) aplica a operação simples aos quatro nós EIIP de cada caractere e concatena cláusulas unitárias em ordem, sem alterar fromWord(String).

NodeCreator.fromTextImplication(String) separa texto por espaços em branco e concatena os resultados de fromWordImplication por palavra, mantendo a ordem. O overload String[] processa as palavras na ordem do array. Entradas vazias ou somente com espaços retornam array vazio; referências nulas são rejeitadas com IllegalArgumentException.
