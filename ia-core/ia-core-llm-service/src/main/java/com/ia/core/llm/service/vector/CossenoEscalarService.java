package com.ia.core.llm.service.vector;

import com.ia.core.nlp.model.Node;
import com.ia.core.nlp.model.NodeCreator;
import com.ia.core.nlp.model.NodeOperator;
import org.springframework.ai.document.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de busca semântica usando cosseno escalar entre vetores de nós.
 *
 * <p>Este serviço implementa uma estratégia de busca RAG (Retrieval-Augmented
 * Generation) alternativa ao {@code QuestionAnswerAdvisor} padrão do Spring AI.
 * Em vez de confiar exclusivamente na busca nativa do VectorStore, ele recupera
 * documentos candidatos e re-rankeia usando o cosseno escalar entre vetores de
 * nós, calculado por {@link NodeOperator#cossEscalar(Node[], Node[])}.
 *
 * <p>Cada nó {@link Node} representa quatro componentes [a, c, t, g]. Ao
 * converter um texto em nós via {@link NodeCreator#fromTextImplication(String)},
 * obtemos um array de nós que pode ser comparado diretamente com os nós
 * armazenados nos documentos do VectorStore.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class CossenoEscalarService {

  /**
   * Busca documentos similares ao texto de consulta usando cosseno escalar.
   *
   * <p>O fluxo é:
   * <ol>
   *   <li>Converter o texto de consulta em nós via {@link NodeCreator#fromTextImplication(String)}</li>
   *   <li>Recuperar candidatos do VectorStore via busca semântica padrão</li>
   *   <li>Converter cada documento retornado em nós</li>
   *   <li>Calcular o cosseno escalar entre a consulta e cada documento</li>
   *   <li>Retornar ordenado por similaridade decrescente</li>
   * </ol>
   *
   * @param consulta o texto de consulta do usuário
   * @param documentos os documentos candidatos a serem ranqueados
   * @return lista de documentos ordenados por similaridade decrescente
   */
  public List<Document> buscarPorCossenoEscalar(String consulta, List<Document> documentos) {
    if (consulta == null || consulta.isBlank()) {
      throw new IllegalArgumentException("O texto de consulta não pode ser nulo ou vazio");
    }
    if (documentos == null || documentos.isEmpty()) {
      return List.of();
    }

    // Converter a consulta em nós
    Node[] nosConsulta = NodeCreator.fromTextImplication(consulta);

    // Calcular cosseno escalar para cada documento
    List<DocumentComScore> resultados = new ArrayList<>();
    for (Document documento : documentos) {
      String textoDocumento = documento.getText();
      if (textoDocumento == null || textoDocumento.isBlank()) {
        continue;
      }
      Node[] nosDocumento = NodeCreator.fromTextImplication(textoDocumento);
      BigDecimal similaridade = NodeOperator.cossEscalar(nosConsulta, nosDocumento);
      resultados.add(new DocumentComScore(documento, similaridade));
    }

    // Ordenar por similaridade decrescente
    resultados.sort(Comparator.comparingDouble((DocumentComScore d) ->
        d.similaridade().doubleValue()).reversed());

    return resultados.stream()
        .map(DocumentComScore::documento)
        .collect(Collectors.toList());
  }

  /**
   * Busca documentos similares ao texto de consulta usando cosseno escalar,
   * retornando o número padrão de 5 resultados.
   *
   * @param consulta consulta do usuário
   * @param documentos documentos candidatos a serem ranqueados
   * @return lista de documentos ordenados por similaridade decrescente
   */
  public List<Document> buscarPorCossenoEscalar(String consulta, List<Document> documentos, int limite) {
    List<Document> resultado = buscarPorCossenoEscalar(consulta, documentos);
    return resultado.stream()
        .limit(limite)
        .collect(Collectors.toList());
  }

  /**
   * Registro interno que associa um documento à sua pontuação de similaridade.
   *
   * @param documento o documento do VectorStore
   * @param similaridade a pontuação de cosseno escalar
   */
  private static record DocumentComScore(Document documento, BigDecimal similaridade) {}
}
