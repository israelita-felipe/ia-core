package com.ia.core.llm.service.dialogo;

import com.ia.core.llm.service.session.LlmSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Mantém a ontologia de entendimento da conversa (F2).
 * <p>
 * A ontologia de entendimento representa os assuntos, ideias e fluxos
 * citados durante o diálogo. Ela é estado interno da sessão
 * ({@code LlmSession.contextoEntendimento}) usado para contextualizar os
 * próximos turnos e <b>nunca</b> é devolvida como produto ao usuário.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see DialogoService
 */
@Service
@RequiredArgsConstructor
public class EntendimentoOntologiaService {

  private static final String PREFIXO = "Prefix: : <http://ia-core.org/entendimento#>\n\n";

  private static final int TAMANHO_MINIMO_TOKEN = 4;

  private static final int MAXIMO_ASSUNTOS = 12;

  private static final Set<String> STOPWORDS = Set.of(
      "aqui", "ainda", "algum", "alguma", "antes", "bem", "cada", "como", "com", "contra",
      "depois", "dessas", "desse", "desta", "deste", "essa", "esse", "esta", "este", "foi",
      "forma", "isso", "isto", "mais", "mas", "menos", "muito", "nada", "não", "outra",
      "outro", "para", "pela", "pelo", "pode", "por", "porque", "qual", "quando", "que",
      "quer", "seja", "sem", "sempre", "ser", "seu", "sua", "suas", "seus", "sobre", "também",
      "tem", "ter", "toda", "todo", "tudo", "uma", "usar", "você", "vocês", "aos", "das",
      "dos", "nas", "nos", "num", "numa", "são", "está", "estão");

  private final LlmSessionService llmSessionService;

  /**
   * Atualiza a ontologia de entendimento com um turno do diálogo.
   *
   * @param sessionId       identificador da sessão
   * @param mensagemUsuario mensagem enviada pelo usuário
   * @param respostaAgente  resposta devolvida pelo agente
   */
  public void atualizar(String sessionId, String mensagemUsuario, String respostaAgente) {
    Set<String> assuntos = extrairAssuntos(
        (mensagemUsuario != null ? mensagemUsuario : "") + " "
            + (respostaAgente != null ? respostaAgente : ""));
    if (assuntos.isEmpty()) {
      return;
    }
    String atual = llmSessionService.getContextoEntendimento(sessionId);
    StringBuilder ontologia = new StringBuilder(
        atual != null && !atual.isBlank() ? atual : PREFIXO);
    if (!ontologia.toString().contains("Class: Assunto")) {
      ontologia.append("Class: Assunto\n")
          .append("Class: Fluxo\n\n");
    }
    int turno = contarOcorrencias(ontologia.toString(), "Types: Fluxo") + 1;
    String fluxo = "fluxo_" + turno;
    ontologia.append("Individual: ").append(fluxo).append('\n')
        .append("  Types: Fluxo\n")
        .append("  Facts: ocorreuEm \"").append(LocalDateTime.now()).append("\"\n\n");
    for (String assunto : assuntos) {
      String id = "assunto_" + slug(assunto);
      if (!ontologia.toString().contains("Individual: " + id + "\n")) {
        ontologia.append("Individual: ").append(id).append('\n')
            .append("  Types: Assunto\n\n");
      }
      ontologia.append("Individual: ").append(fluxo).append('\n')
          .append("  Facts: tratou ").append(id).append("\n\n");
    }
    llmSessionService.updateContextoEntendimento(sessionId, ontologia.toString());
  }

  /**
   * Lê a ontologia de entendimento atual da sessão.
   *
   * @param sessionId identificador da sessão
   * @return conteúdo atual, ou {@code null} quando ainda não há entendimento
   */
  public String getContextoAtual(String sessionId) {
    return llmSessionService.getContextoEntendimento(sessionId);
  }

  /**
   * Extrai os assuntos relevantes de um texto.
   *
   * @param texto texto do turno
   * @return assuntos normalizados, sem stopwords nem duplicatas
   */
  public Set<String> extrairAssuntos(String texto) {
    Set<String> assuntos = new LinkedHashSet<>();
    if (texto == null) {
      return assuntos;
    }
    for (String token : texto.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
      if (token.length() >= TAMANHO_MINIMO_TOKEN && !STOPWORDS.contains(token)) {
        assuntos.add(token);
        if (assuntos.size() == MAXIMO_ASSUNTOS) {
          break;
        }
      }
    }
    return assuntos;
  }

  private static String slug(String valor) {
    return valor.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", "_");
  }

  private static int contarOcorrencias(String texto, String trecho) {
    int total = 0;
    int indice = texto.indexOf(trecho);
    while (indice >= 0) {
      total++;
      indice = texto.indexOf(trecho, indice + trecho.length());
    }
    return total;
  }
}
