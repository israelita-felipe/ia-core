package com.ia.core.nlp.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Operador para manipulação de nós NLP.
 *
 * <p>Esta classe utilitária fornece operações estáticas para manipulação
 * de {@link Node}, incluindo cálculo de cosseno de similaridade e
 * operações recursivas em arrays de nós.
 *
 * <p><b>Operações suportadas:</b></p>
 * <ul>
 *   <li>Cálculo de cosseno de similaridade entre nós ({@link #coss(Node, Node)})</li>
 *   <li>Cálculo de cosseno matricial entre vetores de nós ({@link #coss(Node[], Node[])})</li>
 *   <li>Cálculo de cosseno escalar entre vetores de nós ({@link #cossEscalar(Node[], Node[])})</li>
 *   <li>Operação recursiva em arrays de nós ({@link #operate(Node[])})</li>
 *   <li>Operação de implicação encadeada ({@link #operateImplication(Node[])})</li>
 *   <li>Operação de implicação entre grupos disjuntivos ({@link #operateImplication(Node[][])})</li>
 *   <li>Operação de implicação fatorada com múltiplos nós por palavra ({@link #operateImplicationFatorada(Node[])})</li>
 * </ul>
 *
 * @author Israel Araújo
 * @see Node
 * @see CompactNode
 * @since 1.0.0
 */
public final class NodeOperator {

  /** Identidade para operações de multiplicação matricial. */
  public static final Node IDENTITY = Node
      .valueNotCompactOf(BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO,
                         BigDecimal.ONE);

  /**
   * Construtor privado para prevenir instanciação.
   */
  private NodeOperator() {
    throw new UnsupportedOperationException("Classe utilitária - não instanciar");
  }

  /**
   * Calcula o cosseno de similaridade entre dois nós.
   *
   * <p>O cosseno é calculado usando o produto escalar dos vetores normalizados:
   * <pre>
   * cos(θ) = a₁·a₂ + c₁·c₂ + t₁·t₂ + g₁·g₂
   * </pre>
   *
   * @param nodeOne primeiro nó (não pode ser null)
   * @param nodeTwo segundo nó (não pode ser null)
   * @return valor do cosseno de similaridade entre os nós
   */
  public static BigDecimal coss(Node nodeOne, Node nodeTwo) {
    // sempre pegar vetores unitários
    Node nodeOneNF = nodeOne.normalize();
    Node nodeTwoNF = nodeTwo.normalize();
    BigDecimal a = nodeOneNF.getA().multiply(nodeTwoNF.getA());
    BigDecimal c = nodeOneNF.getC().multiply(nodeTwoNF.getC());
    BigDecimal t = nodeOneNF.getT().multiply(nodeTwoNF.getT());
    BigDecimal g = nodeOneNF.getG().multiply(nodeTwoNF.getG());
    return a.add(c).add(t).add(g);
  }

  /**
   * Calcula o cosseno matricial entre dois vetores de nós, alinhando seus
   * elementos por índice. O vetor menor é completado com {@link #IDENTITY};
   * os arrays recebidos não são modificados.
   *
   * <p>O cálculo segue a fórmula matricial:
   * <pre>
   * G = C * D^-1
   * </pre>
   *
   * onde:
   * <ul>
   *   <li>C = A*B + ... é o produto interno matricial (soma dos produtos
   *       matriciais elemento a elemento)</li>
   *   <li>N₁ = √(A*A + B*B + ...) é a norma matricial do primeiro vetor</li>
   *   <li>N₂ = √(D*D + E*E + ...) é a norma matricial do segundo vetor</li>
   *   <li>D = N₁ + N₂ é a soma das normas matrizes</li>
   *   <li>√ aplica raiz quadrada componente a componente</li>
   *   <li>D^-1 é a inversa da matriz D</li>
   *   <li>* é a multiplicação matricial 2x2</li>
   * </ul>
   *
   * @param vectorOne primeiro vetor (não nulo, não vazio e sem nós nulos)
   * @param vectorTwo segundo vetor (não nulo, não vazio e sem nós nulos)
   * @return cosseno matricial (matriz 2x2) entre os vetores
   * @throws IllegalArgumentException se algum vetor for nulo/vazio ou contiver
   *                                  um nó nulo
   * @throws IllegalStateException    se o determinante da soma das normas for zero
   */
  public static Node coss(Node[] vectorOne, Node[] vectorTwo) {
    validateVector(vectorOne, "primeiro");
    validateVector(vectorTwo, "segundo");

    int dimension = Math.max(vectorOne.length, vectorTwo.length);

    Node productSum = null;
    Node normOne = null;
    Node normTwo = null;

    for (int i = 0; i < dimension; i++) {
      Node nodeOne = i < vectorOne.length ? vectorOne[i] : IDENTITY;
      Node nodeTwo = i < vectorTwo.length ? vectorTwo[i] : IDENTITY;

      if (productSum == null) {
        productSum = nodeOne.multiply(nodeTwo);
      } else {
        productSum = productSum.add(nodeOne.multiply(nodeTwo));
      }

      if (normOne == null) {
        normOne = nodeOne.multiply(nodeOne);
      } else {
        normOne = normOne.add(nodeOne.multiply(nodeOne));
      }

      if (normTwo == null) {
        normTwo = nodeTwo.multiply(nodeTwo);
      } else {
        normTwo = normTwo.add(nodeTwo.multiply(nodeTwo));
      }
    }

    Node matrixNormOne = normOne.sqrt();
    Node matrixNormTwo = normTwo.sqrt();
    Node denominator = matrixNormOne.add(matrixNormTwo);

    Node result = productSum.multiply(denominator.inverse());
    return result.normalize();
  }

  /**
   * Calcula o cosseno escalar entre dois vetores de nós, interpretando cada
   * nó como quatro componentes [a,c,t,g] e concatenando-os em um único
   * vetor escalar.
   *
   * <p>Seja o primeiro vetor de nós [N₁₁,N₁₂,...] e o segundo
   * [N₂₁,N₂₂,...]. Cada nó Nᵢⱼ contribui com quatro componentes
   * [aᵢⱼ,cᵢⱼ,tᵢⱼ,gᵢⱼ]. O vetor escalar resultante é:
   * [a₁₁,c₁₁,t₁₁,g₁₁,a₁₂,c₁₂,t₁₂,g₁₂,...] e similar para o segundo vetor.
   *
   * <p>O cosseno escalar é calculado normalmente:
   * <pre>
   * cos(θ) = (v₁·v₂) / (||v₁|| * ||v₂||)
   * </pre>
   *
   * <p>O vetor menor é completado com {@link #IDENTITY} para igualar o
   * comprimento antes da concatenação. Os arrays recebidos não são
   * modificados.
   *
   * @param vectorOne primeiro vetor de nós (não nulo, não vazio e sem nós
   *                  nulos)
   * @param vectorTwo segundo vetor de nós (não nulo, não vazio e sem nós
   *                  nulos)
   * @return cosseno escalar entre os vetores concatenados
   * @throws IllegalArgumentException se algum vetor for nulo/vazio ou
   *                                  contiver um nó nulo
   */
  public static BigDecimal cossEscalar(Node[] vectorOne, Node[] vectorTwo) {
    validateVector(vectorOne, "primeiro");
    validateVector(vectorTwo, "segundo");

    int dimension = Math.max(vectorOne.length, vectorTwo.length);

    BigDecimal dotProduct = BigDecimal.ZERO;
    BigDecimal normOneSquared = BigDecimal.ZERO;
    BigDecimal normTwoSquared = BigDecimal.ZERO;

    for (int i = 0; i < dimension; i++) {
      Node nodeOne = i < vectorOne.length ? vectorOne[i] : IDENTITY;
      Node nodeTwo = i < vectorTwo.length ? vectorTwo[i] : IDENTITY;

      // Cada nó contribui com 4 componentes: [a,c,t,g]
      BigDecimal[] v1 = {
        nodeOne.getA(), nodeOne.getC(), nodeOne.getT(), nodeOne.getG()
      };
      BigDecimal[] v2 = {
        nodeTwo.getA(), nodeTwo.getC(), nodeTwo.getT(), nodeTwo.getG()
      };

      for (int j = 0; j < 4; j++) {
        BigDecimal c1 = v1[j];
        BigDecimal c2 = v2[j];
        dotProduct = dotProduct.add(c1.multiply(c2));
        normOneSquared = normOneSquared.add(c1.multiply(c1));
        normTwoSquared = normTwoSquared.add(c2.multiply(c2));
      }
    }

    BigDecimal normProduct = normOneSquared.sqrt(MathContext.DECIMAL128)
        .multiply(normTwoSquared.sqrt(MathContext.DECIMAL128));

    if (normProduct.compareTo(BigDecimal.ZERO) == 0) {
      throw new IllegalStateException(
          "Não é possível calcular cosseno de vetor com norma zero");
    }

    return dotProduct.divide(normProduct, MathContext.DECIMAL128);
  }

  private static void validateVector(Node[] vector, String label) {
    if (vector == null || vector.length == 0) {
      throw new IllegalArgumentException("O vetor " + label + " deve conter ao menos um nó");
    }
    for (int i = 0; i < vector.length; i++) {
      if (vector[i] == null) {
        throw new IllegalArgumentException(
            "O vetor " + label + " contém nó nulo no índice " + i);
      }
    }
  }

  /**
   * Aplica negação alternada nos elementos de um array de nós.
   *
   * <p>Elementos em índices pares (0, 2, 4...) são negados.
   *
   * @param newArray array de nós a ser modificado
   * @return o mesmo array com elementos negados alternadamente
   */
  private static Node[] oddNegation(Node[] newArray) {
    for (int i = 0; i < newArray.length; i++) {
      if (i % 2 == 0) {
        newArray[i] = newArray[i].negate();
      }
    }
    return newArray;
  }

  /**
   * Opera dois nós negados com um nó de multiplicação.
   *
   * @param negatedNode nó negado
   * @param positiveNode nó positivo
   * @param multiplyNode nó de multiplicação
   * @return resultado da operação
   */
  private static Node operate(Node negatedNode, Node positiveNode,
                              Node multiplyNode) {
    Node resultNegated = negatedNode.multiply(multiplyNode);
    Node resultPositive = positiveNode.multiply(multiplyNode);
    return resultNegated.add(resultPositive);
  }

  /**
   * Realiza operação recursiva em um array de nós.
   *
   * <p>Este método implementa um algoritmo recursivo que:
     * <ol>
     *   <li>Verifica condição de parada (array com 1 ou 2 elementos)</li>
     *   <li>Aplica negação alternada se necessário</li>
     *   <li>Opera nos dois primeiros nós com o terceiro</li>
     *   <li>Recursivamente processa o array reduzido</li>
     * </ol>
     *
     * @param nodes array de nós para operar (não pode ser null ou vazio)
     * @return nó resultante da operação, normalizado
     * @throws IllegalArgumentException se o array for null ou vazio
     */
    public static Node operate(Node[] nodes) {
      // condição de parada
      if (nodes.length == 2 && nodes[1].equals(IDENTITY)
          || nodes.length == 1) {
        return nodes[0].normalize();
      }
      // primeira interação
      if (!nodes[nodes.length - 1].equals(IDENTITY)) {
        nodes = oddNegation(nodes);
        Node[] newArray = Arrays.copyOf(nodes, nodes.length + 1);
        newArray[newArray.length - 1] = IDENTITY;
        return operate(newArray);
      }
      // realiza a operação nos dois primeiros nós
      Node negatedNode = nodes[0];
      Node positiveNode = nodes[1];
      Node multiplyNode = nodes[2];
      Node[] newArray = Arrays.copyOfRange(nodes, 2, nodes.length);
      newArray[0] = operate(negatedNode, positiveNode, multiplyNode);
      return operate(newArray);
    }

    /**
     * Converte uma sequência ordenada de nós em cláusulas da forma normal
     * disjuntiva da implicação encadeada. Cada novo nó {@code B} estende a
     * expressão anterior {@code F} como {@code F -> B = ~F v B}.
     *
     * <p>A saída contém um nó por cláusula. Os fatores dentro de cada cláusula
     * são multiplicados na ordem em que surgem na expansão; a multiplicação
     * matricial não é comutada. Entradas com menos de três nós são completadas
     * com {@link #IDENTITY}. O padding terminal positivo é estrutural e sua
     * cláusula unitária é omitida. O array de entrada não é modificado e o
     * método legado {@link #operate(Node[])} não é afetado.
     *
     * @param nodes nós/termos da expressão em ordem
     * @return um nó por cláusula DNF, sem normalização dos produtos
     * @throws IllegalArgumentException se o array for nulo, vazio ou contiver
     *                                  algum nó nulo
     */
    public static Node[] operateImplication(Node[] nodes) {
      if (nodes == null || nodes.length == 0) {
        throw new IllegalArgumentException("A expressão deve conter ao menos um nó");
      }

      List<Literal> terms = new ArrayList<>();
      for (Node node : nodes) {
        if (node == null) {
          throw new IllegalArgumentException("A expressão não pode conter nós nulos");
        }
        terms.add(new Literal(node, false, false));
      }

      // Uma identidade terminal explícita também é padding, conforme o contrato
      // desta operação; identidades em outras posições continuam sendo termos.
      for (int i = terms.size() - 1; i >= 0
          && isIdentity(terms.get(i).node()); i--) {
        Literal term = terms.get(i);
        terms.set(i, new Literal(term.node(), false, true));
      }
      while (terms.size() < 3) {
        terms.add(new Literal(IDENTITY, false, true));
      }

      List<List<Literal>> expression = new ArrayList<>();
      expression.add(new ArrayList<>(List.of(terms.get(0))));
      for (int i = 1; i < terms.size(); i++) {
        // F -> B = ~F v B
        List<List<Literal>> negated = negateDnf(expression);
        List<List<Literal>> nextTerm = new ArrayList<>();
        nextTerm.add(new ArrayList<>(List.of(terms.get(i))));
        expression = unionDnf(negated, nextTerm);
      }

      return materializeDnf(expression);
    }

    /**
     * Opera implicações entre grupos disjuntivos de nós. Cada linha interna
     * representa um grupo OR (por exemplo, {@code {A, B}} representa
     * {@code A v B}); as linhas externas são encadeadas como implicações
     * associadas à esquerda. A DNF resultante contém um nó por cláusula.
     *
     * <p>A sequência de grupos é completada com o grupo {@code {IDENTITY}} até
     * ter ao menos três posições. A distributividade mantém a ordem dos fatores
     * de cada cláusula, pois a multiplicação matricial não é comutativa.
     * Identidades terminais usadas como padding são omitidas da saída; grupos
     * não terminais são preservados. O array de entrada não é modificado.
     *
     * @param groups grupos OR de nós, em ordem
     * @return um nó por cláusula DNF
     * @throws IllegalArgumentException se a entrada ou algum grupo for nulo/vazio,
     *                                  ou se algum nó for nulo
     */
    public static Node[] operateImplication(Node[][] groups) {
      if (groups == null || groups.length == 0) {
        throw new IllegalArgumentException("A expressão deve conter ao menos um grupo");
      }

      List<List<Literal>> terms = new ArrayList<>();
      for (Node[] group : groups) {
        if (group == null || group.length == 0) {
          throw new IllegalArgumentException("Cada grupo deve conter ao menos um nó");
        }
        List<Literal> literals = new ArrayList<>();
        for (Node node : group) {
          if (node == null) {
            throw new IllegalArgumentException("Os grupos não podem conter nós nulos");
          }
          literals.add(new Literal(node, false, false));
        }
        terms.add(literals);
      }

      for (int i = terms.size() - 1; i >= 0; i--) {
        List<Literal> group = terms.get(i);
        if (group.size() != 1 || !isIdentity(group.get(0).node())) {
          break;
        }
        group.set(0, new Literal(group.get(0).node(), false, true));
      }
      while (terms.size() < 3) {
        terms.add(new ArrayList<>(List.of(new Literal(IDENTITY, false, true))));
      }

      List<List<Literal>> expression = groupDnf(terms.get(0));
      for (int i = 1; i < terms.size(); i++) {
        expression = unionDnf(negateDnf(expression), groupDnf(terms.get(i)));
      }
      return materializeDnf(expression);
    }

    private static List<List<Literal>> groupDnf(List<Literal> group) {
      List<List<Literal>> expression = new ArrayList<>();
      for (Literal literal : group) {
        expression.add(new ArrayList<>(List.of(literal)));
      }
      return expression;
    }

    private static Node[] materializeDnf(List<List<Literal>> expression) {
      List<Node> result = new ArrayList<>();
      for (List<Literal> clause : expression) {
        if (clause.size() == 1 && clause.get(0).padding()
            && !clause.get(0).negated()) {
          continue;
        }
        Node product = clause.get(0).asNode();
        for (int i = 1; i < clause.size(); i++) {
          product = product.multiply(clause.get(i).asNode()).normalize();
        }
        result.add(product);
      }
      return result.toArray(Node[]::new);
    }

    private static boolean isIdentity(Node node) {
      return node.getG().compareTo(BigDecimal.ONE) == 0
          && node.getA().compareTo(BigDecimal.ZERO) == 0
          && node.getT().compareTo(BigDecimal.ZERO) == 0
          && node.getC().compareTo(BigDecimal.ONE) == 0;
    }

    /**
     * Negates a DNF using De Morgan's laws while preserving factor order.
     */
    private static List<List<Literal>> negateDnf(List<List<Literal>> expression) {
      List<List<Literal>> result = new ArrayList<>();
      result.add(new ArrayList<>()); // DNF true, neutral element for conjunction
      for (List<Literal> clause : expression) {
        List<List<Literal>> negatedClause = new ArrayList<>();
        for (Literal literal : clause) {
          negatedClause.add(new ArrayList<>(List.of(literal.negate())));
        }
        result = intersectDnf(result, negatedClause);
      }
      return result;
    }

    /**
     * Cartesian conjunction; left factors remain before right factors.
     */
    private static List<List<Literal>> intersectDnf(
        List<List<Literal>> left, List<List<Literal>> right) {
      List<List<Literal>> result = new ArrayList<>();
      for (List<Literal> leftClause : left) {
        for (List<Literal> rightClause : right) {
          List<Literal> clause = new ArrayList<>(leftClause);
          clause.addAll(rightClause);
          result.add(clause);
        }
      }
      return result;
    }

    /**
     * Disjunction concatenates clauses without reordering them.
     */
    private static List<List<Literal>> unionDnf(
        List<List<Literal>> left, List<List<Literal>> right) {
      List<List<Literal>> result = new ArrayList<>(left);
      result.addAll(right);
      return result;
    }

    /**
     * One signed atom in a DNF clause.
     */
    private record Literal(Node node, boolean negated, boolean padding) {
      private Literal negate() {
        return new Literal(node, !negated, padding);
      }

      private Node asNode() {
        return (negated ? node.negate() : node).normalize();
      }
    }
  }