package com.ia.core.nlp.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Factory para criação de nós NLP a partir de texto e caracteres.
 *
 * <p>Esta classe utilitária fornece métodos estáticos para converter
 * texto, palavras e caracteres em arrays de {@link Node} para processamento
 * NLP usando o algoritmo EIIP (Electron-Ion Interaction Pseudopotential).
 *
 * <p><b>Operações suportadas:</b></p>
 * <ul>
 *   <li>Conversão de caractere para nós binários ({@link #fromChar(Character)})</li>
 *   <li>Conversão de texto para nós ({@link #fromText(String)})</li>
 *   <li>Conversão de palavra para nós ({@link #fromWord(String)})</li>
 *   <li>Conversão de palavra por implicação ({@link #fromWordImplication(String)})</li>
 * </ul>
 *
 * <p><b>Por quê usar NodeCreator?</b></p>
 * <ul>
 *   <li>Centraliza a lógica de conversão de texto para representação numérica</li>
 *   <li>Implementa algoritmo EIIP para mapeamento de sequências</li>
 *   <li>Integra com {@link NodeOperator} para processamento de resultados</li>
 * </ul>
 *
 * @author Israel Araújo
 * @see Node
 * @see NodeOperator
 * @see EIIPEnum
 * @since 1.0.0
 */
public final class NodeCreator {

  /**
   * Construtor privado para prevenir instanciação.
   */
  private NodeCreator() {
    throw new UnsupportedOperationException("Classe utilitária - não instanciar");
  }

  /**
   * Converte um caractere em um array de 4 nós baseado na representação binária.
   *
   * <p>Cada caractere é convertido para sua representação binária de 8 bits,
   * e cada par de bits é mapeado para um valor EIIPEnum (G, A, T, C).
   *
   * @param value caractere a ser convertido
   * @return array de 4 {@link Node} representando o caractere
   */
  public static Node[] fromChar(Character value) {
    String binaryString = String
        .format("%8s", Integer.toBinaryString(value)).replaceAll(" ", "0");
    Node[] values = new Node[4];
    for (int i = 0; i < 4; i++) {
      int inicio = i * 2;
      int fim = Math.min(inicio + 2, binaryString.length());
      EIIPEnum eiip = toEIIP(binaryString.substring(inicio, fim));
      switch (eiip) {
        case G: {
          values[i] = Node.valueOf(eiip.getValue(), BigDecimal.ONE,
                                   BigDecimal.ONE, BigDecimal.ONE);
          break;
        }
        case A: {
          values[i] = Node.valueOf(BigDecimal.ONE, eiip.getValue(),
                                   BigDecimal.ONE, BigDecimal.ONE);
          break;
        }
        case T: {
          values[i] = Node.valueOf(BigDecimal.ONE, BigDecimal.ONE,
                                   eiip.getValue(), BigDecimal.ONE);
          break;
        }
        case C: {
          values[i] = Node.valueOf(BigDecimal.ONE, BigDecimal.ONE,
                                   BigDecimal.ONE, eiip.getValue());
          break;
        }
        default:
          values[i] = null;
          break;
      }
    }
    return values;
  }

  /**
   * Converte um texto em array de nós, separando por espaços.
   *
   * @param text texto a ser convertido
   * @return array de {@link Node} processados
   */
  public static Node[] fromText(String text) {
    String[] splitted = text.split("\\s+");
    Node[] nodes = new Node[splitted.length];
    for (int i = 0; i < splitted.length; i++) {
      Node[] fromWord = fromWord(splitted[i]);
      nodes[i] = NodeOperator.operate(fromWord);
    }
    return nodes;
  }

  /**
   * Converte um array de strings em array de nós.
   *
   * @param text array de strings a serem convertidas
   * @return array de {@link Node} processados
   */
  public static Node[] fromText(String[] text) {
    Node[] nodes = new Node[text.length];
    for (int i = 0; i < text.length; i++) {
      Node[] fromWord = fromWord(text[i]);
      nodes[i] = NodeOperator.operate(fromWord);
    }
    return nodes;
  }

    /**
     * Converte um texto em nós usando {@link #fromWordImplication(String)} para
     * cada palavra, concatenando os resultados em ordem.
     *
     * @param text texto separado por espaços em branco
     * @return nós de implicação concatenados; texto vazio ou só com espaços retorna vazio
     * @throws IllegalArgumentException se o texto for nulo
     */
    public static Node[] fromTextImplication(String text) {
        if (text == null) {
            throw new IllegalArgumentException("O texto não pode ser nulo");
        }
        return fromTextImplication(text.split("\\s+"));
    }

    /**
     * Converte cada palavra em nós por implicação e concatena os resultados na
     * ordem recebida.
     *
     * @param text palavras a serem convertidas
     * @return nós de implicação concatenados
     * @throws IllegalArgumentException se o array for nulo
     */
    public static Node[] fromTextImplication(String[] text) {
        if (text == null) {
            throw new IllegalArgumentException("O array de palavras não pode ser nulo");
        }
        List<Node> nodes = new ArrayList<>();
        for (String word : text) {
            Node[] fromWord = fromWordImplication(word);
            Collections.addAll(nodes, fromWord);
        }
        return nodes.toArray(Node[]::new);
    }

    /**
     * Cria nós a partir do texto de implicação na dimensão informada.
     *
     * @param text      tokens de origem
     * @param dimension dimensão dos nós
     * @return nós criados
     */
    public static Node[] fromTextImplication(String[] text, long dimension) {
        return reduce(fromTextImplication(text), dimension, dimension);
    }

    /**
     * Reduz a quantidade de nós ao limite informado.
     *
     * @param nodes     nós de origem
     * @param limit     limite de nós
     * @param dimension dimensão dos nós
     * @return nós reduzidos
     */
    public static Node[] reduce(Node[] nodes, long limit, long dimension) {
        if (limit == 0) {
            return nodes;
        }
        if (nodes.length > dimension) {
            return reduce(NodeOperator.operateImplication(nodes), limit--, dimension);
        }
        return nodes;
    }

  /**
   * Converte uma palavra em array de nós.
   *
   * @param value palavra a ser convertida (não pode conter espaços)
   * @return array de {@link Node} representando a palavra
   * @throws IllegalArgumentException se a palavra contiver espaços
   */
  public static Node[] fromWord(String value) {
    if (value.matches("(.*)?\\s+(.*)?")) {
      throw new IllegalArgumentException("A palavra não pode conter espaços");
    }
    Node[] vetor = new Node[value.length()];
    int index = 0;
    for (char caractere : value.toCharArray()) {
      vetor[index] = NodeOperator.operate(fromChar(caractere));
      index++;
    }
      return vetor;
  }

    /**
     * Converte uma palavra em nós usando a expansão de implicação para cada
     * caractere. Os nós produzidos por caractere são concatenados na ordem
     * original da palavra.
     *
     * @param value palavra a ser convertida (não pode conter espaços)
     * @return nós DNF de cada caractere, concatenados em ordem
     * @throws IllegalArgumentException se a palavra contiver espaços ou for nula
     */
    public static Node[] fromWordImplication(String value) {
        if (value == null || value.matches("(.*)? +(.*)?")) {
            throw new IllegalArgumentException("A palavra não pode ser nula ou conter espaços");
        }
        List<Node> nodes = new ArrayList<>();
        for (char caractere : value.toCharArray()) {
            Node[] implication = NodeOperator.operateImplication(fromChar(caractere));
            Collections.addAll(nodes, implication);
        }
        return nodes.toArray(Node[]::new);
    }

  /**
   * Método principal para teste de conversão de texto.
   *
   * @param args argumentos de linha de comando (não usados)
   */
  public static void main(String[] args) {
      String[] sentences = {
          "dog SubClassOf animal",
          "pig SubClassOf animal",
          "animal DisjointOf plant",
          "animal eats some plant or meal",
          "plant DisjointOf meal"
      };
      List<Node[]> legacyVectors = new ArrayList<>();
      List<Node[]> implicationVectors = new ArrayList<>();

      System.out.println("=== Vetores por frase ===");
      for (int i = 0; i < sentences.length; i++) {
          Node[] legacyNodes = fromText(sentences[i]);
          legacyVectors.add(legacyNodes);
          Node[] implicationNodes = fromTextImplication(sentences[i]);
          // As duas APIs retornam arrays de comprimentos diferentes; resumimos
          // ambos com o mesmo centróide normalizado para comparar as frases.
          implicationVectors.add(implicationNodes);

          System.out.printf(Locale.ROOT, "%n%s%n", sentences[i]);
          System.out.printf(Locale.ROOT, "  fromText (%d nós): %s%n",
              legacyNodes.length, formatNodes(legacyNodes));
          System.out.printf(Locale.ROOT, "  fromTextImplication (%d nós): %s%n",
              implicationNodes.length, formatNodes(implicationNodes));
          System.out.printf(Locale.ROOT, "  Resumo fromText: %s%n",
              formatNodes(legacyVectors.get(i)));
          System.out.printf(Locale.ROOT, "  Resumo fromTextImplication: %s%n",
              formatNodes(implicationVectors.get(i)));
      }

      System.out.println("\n=== Cosseno entre pares (1 = próximo; -1 = oposto) ===");
      for (int i = 0; i < sentences.length; i++) {
          for (int j = i + 1; j < sentences.length; j++) {
              System.out.printf(Locale.ROOT, "%n%s <> %s%n", sentences[i], sentences[j]);
              System.out.printf(Locale.ROOT, "  fromText (cosseno escalar): %.8f%n",
                  NodeOperator.cossEscalar(legacyVectors.get(i), legacyVectors.get(j)));
              System.out.printf(Locale.ROOT, "  fromTextImplication (cosseno escalar): %.8f%n",
                  NodeOperator.cossEscalar(implicationVectors.get(i), implicationVectors.get(j)));
              System.out.printf(Locale.ROOT, "  fromTextImplication (cosseno matricial): %s%n",
                  NodeOperator.coss(implicationVectors.get(i), implicationVectors.get(j)));
          }
      }
  }

    private static String formatVector(Node node) {
        return String.format(Locale.ROOT, "[G=%.6f, A=%.6f, T=%.6f, C=%.6f]",
            node.getG().doubleValue(), node.getA().doubleValue(),
            node.getT().doubleValue(), node.getC().doubleValue());
    }

    private static String formatNodes(Node[] nodes) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < nodes.length; i++) {
            if (i > 0) {
                result.append(", ");
            }
            result.append(formatVector(nodes[i]));
        }
        return result.append("]").toString();
  }

  /**
   * Converte uma string binária de dois dígitos em um valor EIIPEnum.
   *
   * @param value representação binária ("00", "01", "10", "11")
   * @return {@link EIIPEnum} correspondente ou null se inválido
   */
  private static EIIPEnum toEIIP(String value) {
    return switch (value) {
      case "00" -> EIIPEnum.G;
      case "01" -> EIIPEnum.A;
      case "10" -> EIIPEnum.T;
      case "11" -> EIIPEnum.C;
      default -> null;
    };
  }
}
