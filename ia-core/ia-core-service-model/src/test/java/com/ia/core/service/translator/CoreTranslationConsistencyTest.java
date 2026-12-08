package com.ia.core.service.translator;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste de consistência das traduções do ia-core.
 * Valida:
 * 1. Nenhuma chave duplicada no mesmo bundle
 * 2. Todas as chaves usadas pelos Translators têm tradução no locale padrão
 * 3. Reporta chaves órfãs (no bundle mas não usadas pelos Translators)
 */
class CoreTranslationConsistencyTest {

    private static final String BUNDLE_PATH = "i18n/translations_service_model_pt_BR.properties";

    @Test
    void naoDeveTerChavesDuplicadasNoBundle() throws IOException {
        Map<String, List<Integer>> keyLines = new HashMap<>();
        
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(BUNDLE_PATH)) {
            assertNotNull(is, "Bundle não encontrado: " + BUNDLE_PATH);
            Scanner scanner = new Scanner(is, "UTF-8");
            int lineNum = 0;
            while (scanner.hasNextLine()) {
                lineNum++;
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eqIdx = line.indexOf('=');
                if (eqIdx > 0) {
                    String key = line.substring(0, eqIdx).trim();
                    keyLines.computeIfAbsent(key, k -> new ArrayList<>()).add(lineNum);
                }
            }
        }
        
        Map<String, List<Integer>> duplicates = keyLines.entrySet().stream()
            .filter(e -> e.getValue().size() > 1)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        
        assertTrue(duplicates.isEmpty(), 
            "Encontradas chaves duplicadas no bundle: " + duplicates.entrySet().stream()
                .map(e -> e.getKey() + " nas linhas " + e.getValue())
                .collect(Collectors.joining("; ")));
    }

    @Test
    void translatorsDevemTerTraducaoNoLocalePadrao() throws IOException {
        // Carregar chaves do bundle
        Set<String> bundleKeys = new HashSet<>();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(BUNDLE_PATH)) {
            assertNotNull(is, "Bundle não encontrado: " + BUNDLE_PATH);
            Scanner scanner = new Scanner(is, "UTF-8");
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eqIdx = line.indexOf('=');
                if (eqIdx > 0) {
                    String key = line.substring(0, eqIdx).trim();
                    bundleKeys.add(key);
                }
            }
        }
        
        // Extrair chaves dos Translators conhecidos do ia-core-service-model
        Set<String> translatorKeys = Set.of(
            // CoreApplicationTranslator
            "application.name", "detalhar", "pesquisar", "inicio", "cancelar", "hoje",
            "filter", "reports", "error.code", "error.correlation.id",
            "action.save", "action.delete", "action.cancel", "action.ok", "action.yes", "action.no", "action.default",
            "help.page.new", "help.page.edit", "help.page.copy", "help.page.view", "help.page.delete", "help.page.print", "help.page.filter",
            "view.page.listing", "view.form.editing",
            "help.online.button.aria.label", "help.online.default.title",
            "error.integridade.objeto.dependencias", "error.authentication", "error.authentication.message",
            "error.access.denied", "error.access.denied.message", "error.entity.not.found", "error.entity.not.found.message",
            "error.validation", "error.validation.message", "error.data.integrity", "error.data.integrity.message",
            "error.service", "error.service.message", "error.internal", "error.internal.message",
            "dialog.message.success.delete", "dialog.message.confirm.delete", "dialog.message.success.save",
            "title.error",
            // SearchRequestTranslator
            "search.request", "search.request.help",
            // SortRequestTranslator
            "sort.request", "sort.request.help", "sort.request.direction", "sort.request.property",
            // FieldType
            "field.type", "field.type.text", "field.type.double", "field.type.integer", "field.type.long",
            "field.type.boolean", "field.type.character", "field.type.date", "field.type.time",
            "field.type.date.time", "field.type.enum", "field.type.object",
            // SortDirection
            "sort.direction", "sort.direction.asc", "sort.direction.desc",
            // Operator
            "operator.in",
            // Attachment
            "attachment", "attachment.filename", "attachment.description", "attachment.size", "attachment.media.type",
            "attachment.add.many", "attachment.add.one", "attachment.drop.many", "attachment.drop.one",
            "attachment.file.too.big", "attachment.incorrect.file.type", "attachment.too.many.files",
            "attachment.file.remove", "attachment.file.restart", "attachment.file.retry",
            "attachment.status.connecting", "attachment.status.held", "attachment.status.processing", "attachment.status.stalled",
            "attachment.remaining.time.prefix", "attachment.remaining.time.unknown",
            "attachment.forbidden", "attachment.server.unavailable", "attachment.unexpected.server.error",
            "attachment.help", "attachment.help.filename", "attachment.help.description", "attachment.help.size",
            "attachment.help.media.type", "attachment.help.add.many", "attachment.help.add.one", "attachment.help.drop.many",
            "attachment.help.drop.one", "attachment.help.file.too.big", "attachment.help.incorrect.file.type",
            "attachment.help.too.many.files", "attachment.help.file.remove", "attachment.help.file.restart",
            "attachment.help.file.retry", "attachment.help.status.connecting", "attachment.help.status.held",
            "attachment.help.status.processing", "attachment.help.status.stalled", "attachment.help.remaining.time.prefix",
            "attachment.help.remaining.time.unknown", "attachment.help.forbidden", "attachment.help.server.unavailable",
            "attachment.help.unexpected.server.error",
            "attachment.validation.filename.not.null", "attachment.validation.size.not.null",
            "attachment.validation.mediatype.not.null", "attachment.validation.content.not.null",
            // FilterRequest
            "filter.request", "filter.request.value", "filter.request.key", "filter.request.negate",
            "filter.request.operator", "filter.request.fieldType",
            "filter.request.text.filter", "filter.request.double.filter", "filter.request.integer.filter",
            "filter.request.long.filter", "filter.request.boolean.filter", "filter.request.character.filter",
            "filter.request.date.filter", "filter.request.time.filter", "filter.request.date.time.filter",
            "filter.request.enum.filter", "filter.request.object.filter",
            "filter.request.help", "filter.request.help.value", "filter.request.help.key",
            "filter.request.help.operator", "filter.request.help.fieldType",
            // Menus
            "action",
            // Help Online
            "help.view.title", "help.tab.fields", "help.tab.info", "help.example",
            // User Manual
            "user.manual.title", "user.manual.generation", "user.manual.success", "user.manual.error",
            // Help Content
            "help.content.description", "help.content.chapter", "help.content.order",
            // Configuração Sistema
            "configuracao.sistema", "configuracao.sistema.chave", "configuracao.sistema.valor",
            "configuracao.sistema.modulo", "configuracao.sistema.categoria", "configuracao.sistema.descricao",
            "configuracao.sistema.tipo", "configuracao.sistema.help", "configuracao.sistema.help.chave",
            "configuracao.sistema.help.valor", "configuracao.sistema.help.modulo", "configuracao.sistema.help.categoria",
            "configuracao.sistema.help.descricao", "configuracao.sistema.help.tipo",
            "configuracao.validation.chave.not.null", "configuracao.validation.chave.not.blank",
            "configuracao.validation.valor.not.null", "configuracao.validation.valor.not.blank",
            "configuracao.validation.modulo.not.null", "configuracao.validation.categoria.not.null",
            "configuracao.validation.tipo.not.null",
            "configuracao.message.save.success", "configuracao.message.delete.success"
        );
        
        // Verificar chaves faltantes
        Set<String> missing = new HashSet<>(translatorKeys);
        missing.removeAll(bundleKeys);
        
        assertTrue(missing.isEmpty(),
            "Chaves dos Translators sem tradução no bundle pt_BR: " + 
            missing.stream().sorted().collect(Collectors.joining(", ")));
    }

    @Test
    void deveReportarChavesOrfasNoBundle() throws IOException {
        // Carregar chaves do bundle
        Set<String> bundleKeys = new HashSet<>();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(BUNDLE_PATH)) {
            assertNotNull(is, "Bundle não encontrado: " + BUNDLE_PATH);
            Scanner scanner = new Scanner(is, "UTF-8");
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eqIdx = line.indexOf('=');
                if (eqIdx > 0) {
                    String key = line.substring(0, eqIdx).trim();
                    bundleKeys.add(key);
                }
            }
        }
        
        // Chaves conhecidas dos translators
        Set<String> translatorKeys = Set.of(
            "application.name", "detalhar", "pesquisar", "inicio", "cancelar", "hoje",
            "filter", "reports", "error.code", "error.correlation.id",
            "action.save", "action.delete", "action.cancel", "action.ok", "action.yes", "action.no", "action.default",
            "help.page.new", "help.page.edit", "help.page.copy", "help.page.view", "help.page.delete", "help.page.print", "help.page.filter",
            "view.page.listing", "view.form.editing",
            "help.online.button.aria.label", "help.online.default.title",
            "error.integridade.objeto.dependencias", "error.authentication", "error.authentication.message",
            "error.access.denied", "error.access.denied.message", "error.entity.not.found", "error.entity.not.found.message",
            "error.validation", "error.validation.message", "error.data.integrity", "error.data.integrity.message",
            "error.service", "error.service.message", "error.internal", "error.internal.message",
            "dialog.message.success.delete", "dialog.message.confirm.delete", "dialog.message.success.save",
            "title.error",
            "search.request", "search.request.help",
            "sort.request", "sort.request.help", "sort.request.direction", "sort.request.property",
            "field.type", "field.type.text", "field.type.double", "field.type.integer", "field.type.long",
            "field.type.boolean", "field.type.character", "field.type.date", "field.type.time",
            "field.type.date.time", "field.type.enum", "field.type.object",
            "sort.direction", "sort.direction.asc", "sort.direction.desc",
            "operator.in",
            "attachment", "attachment.filename", "attachment.description", "attachment.size", "attachment.media.type",
            "attachment.add.many", "attachment.add.one", "attachment.drop.many", "attachment.drop.one",
            "attachment.file.too.big", "attachment.incorrect.file.type", "attachment.too.many.files",
            "attachment.file.remove", "attachment.file.restart", "attachment.file.retry",
            "attachment.status.connecting", "attachment.status.held", "attachment.status.processing", "attachment.status.stalled",
            "attachment.remaining.time.prefix", "attachment.remaining.time.unknown",
            "attachment.forbidden", "attachment.server.unavailable", "attachment.unexpected.server.error",
            "attachment.help", "attachment.help.filename", "attachment.help.description", "attachment.help.size",
            "attachment.help.media.type", "attachment.help.add.many", "attachment.help.add.one", "attachment.help.drop.many",
            "attachment.help.drop.one", "attachment.help.file.too.big", "attachment.help.incorrect.file.type",
            "attachment.help.too.many.files", "attachment.help.file.remove", "attachment.help.file.restart",
            "attachment.help.file.retry", "attachment.help.status.connecting", "attachment.help.status.held",
            "attachment.help.status.processing", "attachment.help.status.stalled", "attachment.help.remaining.time.prefix",
            "attachment.help.remaining.time.unknown", "attachment.help.forbidden", "attachment.help.server.unavailable",
            "attachment.help.unexpected.server.error",
            "attachment.validation.filename.not.null", "attachment.validation.size.not.null",
            "attachment.validation.mediatype.not.null", "attachment.validation.content.not.null",
            "filter.request", "filter.request.value", "filter.request.key", "filter.request.negate",
            "filter.request.operator", "filter.request.fieldType",
            "filter.request.text.filter", "filter.request.double.filter", "filter.request.integer.filter",
            "filter.request.long.filter", "filter.request.boolean.filter", "filter.request.character.filter",
            "filter.request.date.filter", "filter.request.time.filter", "filter.request.date.time.filter",
            "filter.request.enum.filter", "filter.request.object.filter",
            "filter.request.help", "filter.request.help.value", "filter.request.help.key",
            "filter.request.help.operator", "filter.request.help.fieldType",
            "action",
            "help.view.title", "help.tab.fields", "help.tab.info", "help.example",
            "user.manual.title", "user.manual.generation", "user.manual.success", "user.manual.error",
            "help.content.description", "help.content.chapter", "help.content.order",
            "configuracao.sistema", "configuracao.sistema.chave", "configuracao.sistema.valor",
            "configuracao.sistema.modulo", "configuracao.sistema.categoria", "configuracao.sistema.descricao",
            "configuracao.sistema.tipo", "configuracao.sistema.help", "configuracao.sistema.help.chave",
            "configuracao.sistema.help.valor", "configuracao.sistema.help.modulo", "configuracao.sistema.help.categoria",
            "configuracao.sistema.help.descricao", "configuracao.sistema.help.tipo",
            "configuracao.validation.chave.not.null", "configuracao.validation.chave.not.blank",
            "configuracao.validation.valor.not.null", "configuracao.validation.valor.not.blank",
            "configuracao.validation.modulo.not.null", "configuracao.validation.categoria.not.null",
            "configuracao.validation.tipo.not.null",
            "configuracao.message.save.success", "configuracao.message.delete.success"
        );
        
        // Chaves órfãs = no bundle mas não nos Translators
        Set<String> orphanKeys = new HashSet<>(bundleKeys);
        orphanKeys.removeAll(translatorKeys);
        
        // Exceções conhecidas (valores booleanos, enums, etc.)
        Set<String> knownOrphanPatterns = Set.of(
            "true", "false", "TRUE", "FALSE",
            "UPDATE", "CREATE", "READ", "DELETE", "LIKE", "EQUAL", "NOT_EQUAL",
            "LESS_THAN", "LESS_THAN_OR_EQUAL_TO", "GREATER_THAN", "GREATER_THAN_OR_EQUAL_TO"
        );
        
        Set<String> filteredOrphans = orphanKeys.stream()
            .filter(k -> knownOrphanPatterns.stream().noneMatch(p -> k.startsWith(p) || k.equals(p)))
            .collect(Collectors.toSet());
        
        // Apenas reportar, não falhar
        if (!filteredOrphans.isEmpty()) {
            System.out.println("CHAVES ÓRFÃS ENCONTRADAS EM ia-core-service-model (revisar se necessário):");
            filteredOrphans.stream().sorted().forEach(k -> System.out.println("  " + k));
        }
        
        assertTrue(true, "Verificação de chaves órfãs concluída. Veja output para detalhes.");
    }
}
