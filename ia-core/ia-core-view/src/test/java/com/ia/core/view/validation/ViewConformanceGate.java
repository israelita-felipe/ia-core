package com.ia.core.view.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Gate de conformidade da camada view, executado pelo profile Maven
 * {@code view-conformance}.
 *
 * <p>Roda os validadores estaticos de {@code com.ia.core.view.validation}
 * sobre {@code src/main/java} de {@code ia-core-view} e falha o build quando
 * ha violacao. Os validadores estaticos nao modelam severidade: toda
 * violacao por eles reportada e tratada como ERROR.
 * {@link ViewAccessibilityValidator} valida instancias de componentes em
 * runtime e nao varre fontes; por isso o profile executa tambem
 * {@code ViewAccessibilityValidatorTest}, que cobre os casos positivos e
 * negativos de cada regra (incluindo as violacoes de severidade ERROR).
 *
 * <p>O baseline {@code view-conformance-baseline.txt} e um ratchet:
 * <ul>
 *   <li>violacao NOVA (fora do baseline) falha o gate;</li>
 *   <li>a reducao do baseline e permitida e registrada no log do build;</li>
 *   <li>o crescimento do baseline exige a linha
 *       {@code # JUSTIFICATION(<TIPO>): <motivo>} no cabecalho do arquivo,
 *       comparada ao piso do ratchet ({@code # ratchet-floor:}).</li>
 * </ul>
 * As entradas sao casadas por arquivo e detalhe da violacao; o numero da
 * linha e informativo e pode mudar sem invalidar o baseline.
 *
 * <p>Uso (documentacao completa em {@code view-conformance.md}):
 * <pre>
 *   ./mvnw -o -pl ia-core-view -Pview-conformance verify
 *   ./mvnw -o -pl ia-core-view -Pview-conformance verify -Dview.conformance.updateBaseline=true
 * </pre>
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
class ViewConformanceGate {

  static final String SOURCES_PROPERTY = "view.conformance.sources";
  static final String BASELINE_PROPERTY = "view.conformance.baseline";
  static final String UPDATE_PROPERTY = "view.conformance.updateBaseline";

  private static final Path DEFAULT_SOURCES = Path.of("src/main/java");
  private static final Path DEFAULT_BASELINE = Path.of("view-conformance-baseline.txt");

  private static final Pattern ENTRY =
      Pattern.compile("^(I18N|COMPONENT|RESPONSIVENESS)\\s+(\\S+?):(\\d+)(?:\\s+(.*))?$");
  private static final Pattern FLOOR = Pattern.compile("^#\\s*ratchet-floor:\\s*(.+)$");
  private static final Pattern JUSTIFICATION =
      Pattern.compile("^#\\s*JUSTIFICATION\\((I18N|COMPONENT|RESPONSIVENESS)\\):\\s*(.+)$");

  private static final String HEADER = """
      # View conformance baseline - ratchet do profile `view-conformance` (ia-core-view)
      #
      # Lista as violacoes aceitas pelos validadores estaticos da camada view.
      # O gate ViewConformanceGate falha somente em violacoes NOVAS.
      #
      # REDUCAO (permitida e registrada): corrija a violacao e rode
      #   ./mvnw -o -pl ia-core-view -Pview-conformance verify -Dview.conformance.updateBaseline=true
      # O piso do ratchet desce junto e trava a reducao.
      #
      # CRESCIMENTO (somente com justificativa documentada):
      #   1) adicione ao cabecalho: # JUSTIFICATION(<I18N|COMPONENT|RESPONSIVENESS>): <motivo>
      #   2) rode o comando de atualizacao acima.
      #
      # NUNCA edite entradas a mao para "passar": o gate roda no CI.
      # Como executar e atualizar: view-conformance.md
      """;

  @Test
  @DisplayName("Gate view-conformance: nenhuma violacao nova fora do baseline")
  void gate() throws IOException {
    Path moduleRoot = moduleRoot();
    Path sources = resolve(moduleRoot, SOURCES_PROPERTY, DEFAULT_SOURCES);
    Path baselineFile = resolve(moduleRoot, BASELINE_PROPERTY, DEFAULT_BASELINE);
    assertTrue(Files.isDirectory(sources), "Diretorio de fontes inexistente: " + sources);

    Map<Kind, List<Violation>> current = collect(moduleRoot, sources);
    if (Boolean.getBoolean(UPDATE_PROPERTY)) {
      updateBaseline(baselineFile, current);
      return;
    }

    if (!Files.isRegularFile(baselineFile)) {
      fail("Baseline ausente: " + baselineFile
          + "\nCrie o baseline inicial com:\n"
          + "  ./mvnw -o -pl ia-core-view -Pview-conformance verify "
          + "-Dview.conformance.updateBaseline=true");
    }
    Baseline baseline = Baseline.read(baselineFile);
    checkRatchet(baseline, baselineFile);
    assertNoNewViolations(baseline, current, baselineFile);
  }

  private static Path moduleRoot() {
    return Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
  }

  private static Path resolve(Path moduleRoot, String property, Path defaultValue) {
    return moduleRoot.resolve(System.getProperty(property, defaultValue.toString())).normalize();
  }

  private static Map<Kind, List<Violation>> collect(Path moduleRoot, Path sources) throws IOException {
    Map<Kind, List<Violation>> byKind = new EnumMap<>(Kind.class);
    for (Kind kind : Kind.values()) {
      byKind.put(kind, new ArrayList<>());
    }

    ViewI18nValidator i18n = new ViewI18nValidator(sources).validate();
    for (ViewI18nValidator.HardcodedString string : i18n.getHardcodedStrings()) {
      add(byKind, moduleRoot, Kind.I18N, string.file, string.line, string.value);
    }

    ViewComponentValidator components = new ViewComponentValidator(sources).validate();
    for (ViewComponentValidator.ComponentIssue issue : components.getIssues()) {
      add(byKind, moduleRoot, Kind.COMPONENT, issue.file, issue.line, issue.description);
    }

    ViewResponsivenessValidator responsiveness = new ViewResponsivenessValidator(sources).validate();
    for (ViewResponsivenessValidator.ResponsivenessIssue issue : responsiveness.getIssues()) {
      add(byKind, moduleRoot, Kind.RESPONSIVENESS, issue.file, issue.line, issue.description);
    }
    return byKind;
  }

  private static void add(Map<Kind, List<Violation>> byKind, Path moduleRoot, Kind kind,
                          String file, int line, String detail) {
    byKind.get(kind).add(new Violation(kind, relativize(moduleRoot, file), line,
        detail == null ? "" : detail.strip()));
  }

  private static String relativize(Path moduleRoot, String file) {
    try {
      Path path = Path.of(file).toAbsolutePath().normalize();
      if (path.startsWith(moduleRoot)) {
        return moduleRoot.relativize(path).toString().replace('\\', '/');
      }
    } catch (RuntimeException ignored) {
      // caminho invalido: mantem o valor original
    }
    return file.replace('\\', '/');
  }

  private static void updateBaseline(Path baselineFile, Map<Kind, List<Violation>> current)
      throws IOException {
    boolean exists = Files.isRegularFile(baselineFile);
    Baseline old = exists ? Baseline.read(baselineFile) : Baseline.empty();

    for (Kind kind : Kind.values()) {
      int count = current.get(kind).size();
      int floor = exists ? old.floorOf(kind) : count;
      if (count > floor && !old.justifications().containsKey(kind)) {
        fail("O baseline de " + kind + " cresceria de " + floor + " para " + count
            + " sem justificativa documentada.\n"
            + "Adicione ao cabecalho de " + baselineFile + ":\n"
            + "  # JUSTIFICATION(" + kind + "): <motivo>");
      }
    }

    Map<Kind, Integer> floor = new EnumMap<>(Kind.class);
    for (Kind kind : Kind.values()) {
      int count = current.get(kind).size();
      floor.put(kind, exists ? Math.min(old.floorOf(kind), count) : count);
    }
    List<Violation> entries = flatten(current);
    entries.sort(Comparator.comparing(Violation::kind)
        .thenComparing(Violation::file)
        .thenComparing(Violation::detail));

    new Baseline(floor, old.justifications(), entries).write(baselineFile);
    log("baseline atualizado: " + baselineFile);
    for (Kind kind : Kind.values()) {
      log("  " + kind + ": " + (exists ? old.counts().getOrDefault(kind, 0) : 0)
          + " -> " + current.get(kind).size() + " (piso " + floor.get(kind) + ")");
    }
  }

  private static void checkRatchet(Baseline baseline, Path baselineFile) {
    for (Kind kind : Kind.values()) {
      int count = baseline.counts().getOrDefault(kind, 0);
      int floor = baseline.floorOf(kind);
      if (count > floor && !baseline.justifications().containsKey(kind)) {
        fail("Baseline de " + kind + " cresceu de " + floor + " para " + count
            + " sem '# JUSTIFICATION(" + kind + "): <motivo>' em " + baselineFile);
      }
      if (count < floor) {
        log("reducao em " + kind + ": baseline com " + count + " entradas, abaixo do piso "
            + floor + " - atualize o baseline para travar a reducao.");
      }
    }
  }

  private static void assertNoNewViolations(Baseline baseline,
                                            Map<Kind, List<Violation>> current,
                                            Path baselineFile) {
    List<Violation> violations = flatten(current);
    Map<String, Integer> baselineCounts = keyCounts(baseline.entries());
    Map<String, Integer> currentCounts = keyCounts(violations);

    Map<String, Integer> excess = new TreeMap<>();
    currentCounts.forEach((key, count) -> {
      int over = count - baselineCounts.getOrDefault(key, 0);
      if (over > 0) {
        excess.put(key, over);
      }
    });

    List<Violation> newViolations = new ArrayList<>();
    for (Violation violation : violations) {
      Integer left = excess.get(violation.key());
      if (left != null && left > 0) {
        newViolations.add(violation);
        excess.put(violation.key(), left - 1);
      }
    }

    int reduced = 0;
    for (Map.Entry<String, Integer> entry : baselineCounts.entrySet()) {
      reduced += Math.max(0, entry.getValue() - currentCounts.getOrDefault(entry.getKey(), 0));
    }
    for (Kind kind : Kind.values()) {
      log(kind + ": atual " + current.get(kind).size()
          + ", baseline " + baseline.counts().getOrDefault(kind, 0)
          + ", piso " + baseline.floorOf(kind));
    }
    if (reduced > 0) {
      log("reducao registrada: " + reduced + " entrada(s) do baseline nao existem mais no codigo.");
    }

    if (!newViolations.isEmpty()) {
      StringBuilder message = new StringBuilder(
          "Gate de conformidade da view falhou: " + newViolations.size()
              + " violacao(oes) nova(s) fora do baseline.\n");
      for (Violation violation : newViolations) {
        message.append("  - ").append(violation.entryLine()).append('\n');
      }
      message.append("\nCorrija a violacao. Se for divida aceita, documente com justificativa:\n")
          .append("  1) adicione em ").append(baselineFile).append(" a linha\n")
          .append("     # JUSTIFICATION(<I18N|COMPONENT|RESPONSIVENESS>): <motivo>\n")
          .append("  2) rode ./mvnw -o -pl ia-core-view -Pview-conformance verify ")
          .append("-Dview.conformance.updateBaseline=true\n")
          .append("Detalhes: view-conformance.md");
      fail(message.toString());
    }
  }

  private static List<Violation> flatten(Map<Kind, List<Violation>> byKind) {
    List<Violation> all = new ArrayList<>();
    byKind.values().forEach(all::addAll);
    return all;
  }

  private static Map<String, Integer> keyCounts(List<Violation> violations) {
    Map<String, Integer> counts = new TreeMap<>();
    for (Violation violation : violations) {
      counts.merge(violation.key(), 1, Integer::sum);
    }
    return counts;
  }

  private static void log(String message) {
    System.out.println("[view-conformance] " + message);
  }

  /** Tipo de validador que produziu a violacao. */
  enum Kind {
    I18N, COMPONENT, RESPONSIVENESS
  }

  /**
   * Violacao aceita ou encontrada no codigo.
   *
   * <p>{@link #key()} nao inclui a linha: mover codigo nao invalida o baseline.
   */
  record Violation(Kind kind, String file, int line, String detail) {

    String key() {
      return kind + "|" + file + "|" + detail;
    }

    String entryLine() {
      return kind + " " + file + ":" + line + (detail.isEmpty() ? "" : " " + detail);
    }
  }

  /**
   * Baseline do ratchet: piso por tipo, justificativas documentadas e
   * entradas aceitas.
   */
  record Baseline(Map<Kind, Integer> floor, Map<Kind, String> justifications,
                  List<Violation> entries) {

    static Baseline empty() {
      return new Baseline(new EnumMap<>(Kind.class), new EnumMap<>(Kind.class), List.of());
    }

    static Baseline read(Path file) throws IOException {
      Map<Kind, Integer> floor = new EnumMap<>(Kind.class);
      Map<Kind, String> justifications = new EnumMap<>(Kind.class);
      List<Violation> entries = new ArrayList<>();
      for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
        String line = raw.strip();
        if (line.isEmpty() || line.startsWith("#") && !isRatchetLine(line)) {
          continue;
        }
        Matcher floorMatcher = FLOOR.matcher(line);
        if (floorMatcher.matches()) {
          for (String token : floorMatcher.group(1).trim().split("\\s+")) {
            int equals = token.indexOf('=');
            if (equals > 0) {
              try {
                floor.put(Kind.valueOf(token.substring(0, equals)),
                    Integer.parseInt(token.substring(equals + 1)));
              } catch (IllegalArgumentException ignored) {
                // token desconhecido: o baseline segue valido sem ele
              }
            }
          }
          continue;
        }
        Matcher justificationMatcher = JUSTIFICATION.matcher(line);
        if (justificationMatcher.matches()) {
          justifications.put(Kind.valueOf(justificationMatcher.group(1)),
              justificationMatcher.group(2).strip());
          continue;
        }
        Matcher entryMatcher = ENTRY.matcher(line);
        if (entryMatcher.matches()) {
          String detail = entryMatcher.group(4) == null ? "" : entryMatcher.group(4).strip();
          entries.add(new Violation(Kind.valueOf(entryMatcher.group(1)), entryMatcher.group(2),
              Integer.parseInt(entryMatcher.group(3)), detail));
        }
      }
      return new Baseline(floor, justifications, entries);
    }

    private static boolean isRatchetLine(String line) {
      return FLOOR.matcher(line).matches() || JUSTIFICATION.matcher(line).matches();
    }

    Map<Kind, Integer> counts() {
      Map<Kind, Integer> counts = new EnumMap<>(Kind.class);
      for (Violation entry : entries) {
        counts.merge(entry.kind(), 1, Integer::sum);
      }
      return counts;
    }

    int floorOf(Kind kind) {
      Integer value = floor.get(kind);
      return value != null ? value : counts().getOrDefault(kind, 0);
    }

    void write(Path file) throws IOException {
      StringBuilder content = new StringBuilder(HEADER);
      content.append("# ratchet-floor:");
      for (Kind kind : Kind.values()) {
        content.append(' ').append(kind).append('=').append(floorOf(kind));
      }
      content.append('\n');
      for (Kind kind : Kind.values()) {
        String justification = justifications.get(kind);
        if (justification != null) {
          content.append("# JUSTIFICATION(").append(kind).append("): ")
              .append(justification).append('\n');
        }
      }
      for (Violation entry : entries) {
        content.append(entry.entryLine()).append('\n');
      }
      Files.writeString(file, content.toString(), StandardCharsets.UTF_8);
    }
  }
}
