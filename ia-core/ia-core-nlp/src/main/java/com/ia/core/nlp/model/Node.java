package com.ia.core.nlp.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * Representa um nó numérico para processamento de linguagem natural (NLP).
 *
 * <p>Esta classe implementa uma estrutura matricial 2x2 representada pelos
 * valores G, A, T, C, que são usados para operações matemáticas no contexto
 * de processamento de sequências biológicas e análise de texto.
 *
 * <p><b>Operações suportadas:</b></p>
 * <ul>
 *   <li>Adição de nós ({@link #add(Node)})</li>
 *   <li>Multiplicação escalar e matricial ({@link #multiply(BigDecimal)}, {@link #multiply(Node)})</li>
 *   <li>Negação ({@link #negate()})</li>
 *   <li>Normalização ({@link #normalize()})</li>
 *   <li>Compactação ({@link #compact()})</li>
 *   <li>Subtração ({@link #subtract(Node)})</li>
 *   <li>Raiz quadrada componente a componente ({@link #sqrt()})</li>
 *   <li>Inversa matricial ({@link #inverse()})</li>
 * </ul>
 *
 * @author Israel Araújo
 * @see NodeOperator
 * @see CompactNode
 * @see EIIPEnum
 * @since 1.0.0
 */
@Getter
public class Node {

  /** Valor G (Guanina) do nó. */
  private final BigDecimal g;

  /** Valor A (Adenina) do nó. */
  private final BigDecimal a;

  /** Valor T (Timina) do nó. */
  private final BigDecimal t;

  /** Valor C (Citosina) do nó. */
  private final BigDecimal c;

  /** Indica se o nó está negado. */
  @Getter
  @Setter
  private boolean negated = false;

  /** Tipo de quantificador para nós especiais (existencial, universal, etc.). */
  @Getter
  private final QuantifierType quantifierType;

  /**
   * Enum de tipos de quantificador para nós matriciais fatorados.
   * <ul>
   *   <li>{@code NORMAL}: nó comum (classe, indivíduo, papel)</li>
   *   <li>{@code EXISTENTIAL}: nó M_∃ - indivíduo não especificado (existe algum)</li>
   *   <li>{@code UNIVERSAL}: nó M_∀ - indivíduo qualquer (para todo)</li>
   * </ul>
   */
  public enum QuantifierType {
    NORMAL, EXISTENTIAL, UNIVERSAL
  }

  /**
   * Construtor privado para controle de criação via factory method.
   *
   * @param g valor G
   * @param a valor A
   * @param t valor T
   * @param c valor C
   * @param quantifierType tipo de quantificador (padrão: NORMAL)
   */
  private Node(BigDecimal g, BigDecimal a, BigDecimal t, BigDecimal c, QuantifierType quantifierType) {
    this.g = g;
    this.a = a;
    this.t = t;
    this.c = c;
    this.quantifierType = quantifierType;
  }

  /**
   * Cria um novo nó com os valores especificados.
   *
   * @param g valor G
   * @param a valor A
   * @param t valor T
   * @param c valor C
   * @return novo {@link Node} com os valores informados
   */
  public static Node valueOf(BigDecimal g, BigDecimal a, BigDecimal t, BigDecimal c) {
    return new Node(g, a, t, c, QuantifierType.NORMAL);
  }

  /**
   * Cria um nó não compacto com os valores especificados.
   *
   * @param g valor G
   * @param a valor A
   * @param t valor T
   * @param c valor C
   * @return novo {@link Node} não compacto
   */
  public static Node valueNotCompactOf(BigDecimal g, BigDecimal a, BigDecimal t, BigDecimal c) {
    return new Node(g, a, t, c, QuantifierType.NORMAL);
  }

  /**
   * Cria um nó quantificador existencial (M_∃).
   * Representa "existe algum indivíduo não especificado".
   * Usa a matriz identidade I = [1, 0, 0, 1] para não anular
   * a multiplicação com outros nós, preservando apenas o tipo
   * EXISTENTIAL na árvore fatorada.
   *
   * @return novo {@link Node} com tipo EXISTENTIAL e valor identidade
   */
  public static Node existentialVariable() {
    return new Node(BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO,
        BigDecimal.ONE, QuantifierType.EXISTENTIAL);
  }

  /**
   * Cria um nó quantificador universal (M_∀).
   * Representa "para todo indivíduo".
   * Usa a matriz identidade I = [1, 0, 0, 1] para não anular
   * a multiplicação com outros nós, preservando apenas o tipo
   * UNIVERSAL na árvore fatorada.
   *
   * @return novo {@link Node} com tipo UNIVERSAL e valor identidade
   */
  public static Node universalVariable() {
    return new Node(BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO,
        BigDecimal.ONE, QuantifierType.UNIVERSAL);
  }

  /**
   * Adiciona este nó com outro nó, retornando um novo nó com os valores somados.
   *
   * @param node nó a ser adicionado
   * @return novo {@link Node} com os valores somados
   */
  public Node add(Node node) {
    Node valueNotCompactOf = Node
        .valueNotCompactOf(this.g.add(node.g), this.a.add(node.a),
                           this.t.add(node.t), this.c.add(node.c));
    valueNotCompactOf.setNegated(this.negated);
    return valueNotCompactOf;
  }

  /**
   * Compacta este nó em uma representação mais simples usando {@link CompactNode}.
   *
   * <p>A compactação transforma a matriz 2x2 em uma representação 2D usando
   * operações lógicas: (a and not b) or c = (a->b)->c
   *
   * @return nó compactado
   */
  public Node compact() {
    // G A T C
    // 1-2
    CompactNode cnodeOne = CompactNode.valueOf(g, a);
    // 2-3
    CompactNode cnodeTwo = CompactNode.valueOf(a, t);
    // 3-4
    CompactNode cnodeThree = CompactNode.valueOf(t, c);
    // (a and not b) or c = (a->b)->c
    CompactNode cnodeResult = cnodeOne.multiply(cnodeTwo.negate());
    // matriz 4x4 resultante
    Node valueNotCompactOf = Node
        .valueNotCompactOf(cnodeResult.getX(), cnodeResult.getY(),
                           cnodeThree.getX(), cnodeThree.getY());
    valueNotCompactOf.setNegated(this.negated);
    return valueNotCompactOf;
  }

  /**
   * Multiplica todos os valores deste nó por um escalar.
   *
   * @param value valor escalar para multiplicação
   * @return novo {@link Node} com os valores multiplicados
   */
  public Node multiply(BigDecimal value) {
    Node valueNotCompactOf = Node
        .valueNotCompactOf(this.g.multiply(value), this.a.multiply(value),
                           this.t.multiply(value), this.c.multiply(value));
    valueNotCompactOf.setNegated(this.negated);
    return valueNotCompactOf;
  }

  /**
   * Multiplica este nó com outro nó usando multiplicação matricial 2x2.
   *
   * <p>A multiplicação segue a fórmula:
   * <pre>
   * |g a|   |g' a'|   |g*g' + a*t'   g*a' + a*c'|
   * |t c| x |t' c'| = |t*g' + c*t'   t*a' + c*c'|
   * </pre>
   *
   * @param node nó a ser multiplicado
   * @return novo {@link Node} resultante da multiplicação matricial
   */
  public Node multiply(Node node) {
    // multiplicação de matrizes
    Node valueNotCompactOf = Node
        .valueNotCompactOf(g.multiply(node.g).add(a.multiply(node.t)),
                           g.multiply(node.a).add(a.multiply(node.c)),
                           t.multiply(node.g).add(c.multiply(node.t)),
                           t.multiply(node.a).add(c.multiply(node.c)));
    valueNotCompactOf.setNegated(this.negated);
    return valueNotCompactOf;
  }

  /**
   * Nega este nó, multiplicando todos os valores por -1.
   *
   * @return novo {@link Node} com valores negados
   */
  public Node negate() {
    Node multiply = multiply(BigDecimal.ONE.negate());
    multiply.setNegated(true);
    return multiply;
  }

  /**
   * Subtrai este nó de outro nó, elemento a elemento.
   *
   * <p>A subtração segue a fórmula:
   * <pre>
   * |g1 a1|   |g2 a2|   |g1-g2  a1-a2|
   * |t1 c1| - |t2 c2| = |t1-t2  c1-c2|
   * </pre>
   *
   * @param node nó a ser subtraído
   * @return novo {@link Node} com a subtração elemento a elemento
   */
  public Node subtract(Node node) {
    Node valueNotCompactOf = Node
        .valueNotCompactOf(this.g.subtract(node.g), this.a.subtract(node.a),
                           this.t.subtract(node.t), this.c.subtract(node.c));
    valueNotCompactOf.setNegated(this.negated);
    return valueNotCompactOf;
  }

  /**
   * Calcula a raiz quadrada componente a componente deste nó.
   *
   * <p>Cada componente da matriz 2x2 recebe a raiz quadrada individualmente.
   *
   * @return novo {@link Node} com a raiz quadrada de cada componente
   * @throws IllegalArgumentException se algum componente for negativo
   */
  public Node sqrt() {
    if (this.g.compareTo(BigDecimal.ZERO) < 0
        || this.a.compareTo(BigDecimal.ZERO) < 0
        || this.t.compareTo(BigDecimal.ZERO) < 0
        || this.c.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException(
          "Não é possível calcular raiz quadrada de componente negativa");
    }
    Node valueNotCompactOf = Node
        .valueNotCompactOf(this.g.sqrt(MathContext.DECIMAL128),
                           this.a.sqrt(MathContext.DECIMAL128),
                           this.t.sqrt(MathContext.DECIMAL128),
                           this.c.sqrt(MathContext.DECIMAL128));
    valueNotCompactOf.setNegated(this.negated);
    return valueNotCompactOf;
  }

  /**
   * Calcula a inversa da matriz 2x2 deste nó.
   *
   * <p>A inversa segue a fórmula:
   * <pre>
   * |g a|^-1 = 1/det * |c  -a|
   * |t c|              |-t  g|
   * </pre>
   *
   * @return novo {@link Node} com a inversa da matriz
   * @throws IllegalStateException se o determinante for zero (matriz não invertível)
   */
  public Node inverse() {
    BigDecimal det = g.multiply(c).subtract(a.multiply(t));
    if (det.compareTo(BigDecimal.ZERO) == 0) {
      throw new IllegalStateException(
          "Não é possível calcular inversa de matriz com determinante zero");
    }
    BigDecimal invDet = BigDecimal.ONE.divide(det, MathContext.DECIMAL128);
    Node valueNotCompactOf = Node
        .valueNotCompactOf(c.multiply(invDet), a.multiply(invDet).negate(),
                           t.multiply(invDet).negate(), g.multiply(invDet));
    valueNotCompactOf.setNegated(this.negated);
    return valueNotCompactOf;
  }

  /**
   * Normaliza este nó dividindo todos os valores pela norma euclidiana.
   *
   * <p>A norma é calculada como: sqrt(g² + a² + t² + c²)
   *
   * @return novo {@link Node} normalizado
   */
  public Node normalize() {
    BigDecimal soma = this.g.pow(2).add(this.a.pow(2)).add(this.t.pow(2))
        .add(this.c.pow(2)).sqrt(MathContext.DECIMAL128);
    if (soma.compareTo(BigDecimal.ZERO) == 0) {
      throw new IllegalStateException("Não é possível normalizar nó com magnitude zero (g=a=t=c=0).");
    }
    Node valueOf = Node
        .valueNotCompactOf(this.g.divide(soma, MathContext.DECIMAL128),
                           this.a.divide(soma, MathContext.DECIMAL128),
                           this.t.divide(soma, MathContext.DECIMAL128),
                           this.c.divide(soma, MathContext.DECIMAL128));
    valueOf.setNegated(this.negated);
    return valueOf;
  }

  @Override
  public String toString() {
    return String.format("%s, %s, %s, %s", g, a, t, c);
  }

}
