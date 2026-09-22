package com.ia.core.flyway.service.configuracao;

import org.flywaydb.core.api.CoreMigrationType;
import org.flywaydb.core.api.MigrationVersion;
import org.flywaydb.core.api.configuration.Configuration;
import org.flywaydb.core.api.resolver.MigrationResolver;
import org.flywaydb.core.api.resolver.ResolvedMigration;
import org.flywaydb.core.extensibility.MigrationType;
import org.flywaydb.core.internal.parser.ParsingContext;
import org.flywaydb.core.internal.resolver.sql.SqlMigrationResolver;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Custom MigrationResolver that creates unique versions by encoding the module prefix
 * as ASCII codes and concatenating with the original version.
 *
 * <p>This prevents version conflicts when multiple modules use the same date-based version
 * but different prefixes (e.g., VBBL20250112040000 and VSEC20250112040000 both have
 * version 20250112040000). Each character of the prefix is converted to its ASCII value
 * and concatenated, producing a numeric version prefix that ensures uniqueness across
 * all modules in the shared schema history table.</p>
 *
 * <p>Example: prefix "VBBL" with file version "20250112000000" produces
 * version "8666767620250112000000" where:</p>
 * <ul>
 *   <li>V = 86, B = 66, B = 66, L = 76 → "86667676"</li>
 *   <li>Original version: "20250112000000"</li>
 *   <li>Final: "86667676" + "20250112000000" = "8666767620250112000000"</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class PrefixedMigrationResolver implements MigrationResolver {

    private final MigrationResolver delegate;
    private final String prefix;

    /**
     * Creates a PrefixedMigrationResolver.
     * If delegate is null, a default SqlMigrationResolver will be created from the context
     * without requiring a database connection (suitable for SQL files that do not use
     * Flyway placeholders like {@code ${user}} or {@code ${defaultSchema}}).
     *
     * @param delegate the underlying resolver to delegate migration resolution to, or null
     * @param prefix   the module prefix (e.g., VBBL, VSEC)
     */
    public PrefixedMigrationResolver(MigrationResolver delegate, String prefix) {
        this.delegate = delegate;
        this.prefix = prefix;
    }

    @Override
    public Collection<ResolvedMigration> resolveMigrations(Context context) {
        MigrationResolver effectiveDelegate = delegate;
        if (effectiveDelegate == null) {
            effectiveDelegate = createDefaultSqlResolver(context);
        }
        return effectiveDelegate.resolveMigrations(context).stream()
            .map(this::createPrefixedMigration)
            .collect(Collectors.toList());
    }

    /**
     * Creates a default SqlMigrationResolver from the MigrationResolver.Context.
     *
     * <p>A {@link ParsingContext} is created without an active database connection.
     * This is safe for SQL migration files that do not rely on Flyway placeholder
     * substitution for {@code ${user}}, {@code ${defaultSchema}}, or related
     * database-specific tokens. The SQL files in this project use explicit schema
     * qualifiers (e.g., {@code biblia.table_name}), so no database context is needed.</p>
     *
     * @param context the migration resolver context
     * @return a SqlMigrationResolver configured from the context
     */
    private MigrationResolver createDefaultSqlResolver(Context context) {
        var parsingContext = new ParsingContext();
        return new SqlMigrationResolver(
                context.resourceProvider,
                context.sqlScriptExecutorFactory,
                context.sqlScriptFactory,
                context.configuration,
                parsingContext
        );
    }

    private ResolvedMigration createPrefixedMigration(ResolvedMigration original) {
        return new PrefixedResolvedMigration(original, prefix);
    }

    @Override
    public String getPrefix(Configuration configuration) {
        // Return null since we use skipDefaultResolvers(true) and filter files
        // via the underlying SqlMigrationResolver using configuration.getSqlMigrationPrefix()
        return null;
    }

    @Override
    public MigrationType getDefaultMigrationType() {
        if (delegate != null) {
            return delegate.getDefaultMigrationType();
        }
        return CoreMigrationType.SQL;
    }

    /**
     * Encodes the module prefix by converting each character to its ASCII numeric value
     * and concatenating the results. This produces a unique numeric identifier per module.
     *
     * @param prefix the module prefix (e.g., "VBBL")
     * @return concatenated ASCII codes (e.g., "86667676" for "VBBL")
     */
    private static String encodePrefixToAscii(String prefix) {
        StringBuilder sb = new StringBuilder();
        for (char c : prefix.toCharArray()) {
            sb.append((int) c);
        }
        return sb.toString();
    }

    /**
     * Wrapper that creates a unique version by encoding the module prefix as ASCII
     * codes and concatenating with the original migration version.
     *
     * <p>This ensures uniqueness across modules even when they have the same date-based
     * version number, while keeping all migrations in a single shared table.</p>
     */
    private static class PrefixedResolvedMigration implements ResolvedMigration {
        private final ResolvedMigration delegate;
        private final String prefix;

        public PrefixedResolvedMigration(ResolvedMigration delegate, String prefix) {
            this.delegate = delegate;
            this.prefix = prefix;
        }

        @Override
        public MigrationVersion getVersion() {
            String originalVersion = delegate.getVersion().getVersion();
            if (originalVersion == null) {
                return delegate.getVersion();
            }
            String asciiPrefix = encodePrefixToAscii(prefix);
            return MigrationVersion.fromVersion(asciiPrefix + originalVersion);
        }

        @Override
        public boolean isVersioned() {
            return delegate.isVersioned();
        }

        @Override
        public String getDescription() {
            return delegate.getDescription();
        }

        @Override
        public String getScript() {
            return delegate.getScript();
        }

        @Override
        public Integer getChecksum() {
            return delegate.getChecksum();
        }

        @Override
        public MigrationType getType() {
            return delegate.getType();
        }

        @Override
        public String getPhysicalLocation() {
            return delegate.getPhysicalLocation();
        }

        @Override
        public org.flywaydb.core.api.executor.MigrationExecutor getExecutor() {
            return delegate.getExecutor();
        }

        @Override
        public org.flywaydb.core.api.MigrationState getState(org.flywaydb.core.internal.info.MigrationInfoContext context) {
            return delegate.getState(context);
        }

        @Override
        public boolean canCompareWith(ResolvedMigration other) {
            return delegate.canCompareWith(other);
        }

        @Override
        public boolean checksumMatches(Integer checksum) {
            return delegate.checksumMatches(checksum);
        }

        @Override
        public boolean checksumMatchesWithoutBeingIdentical(Integer checksum) {
            return delegate.checksumMatchesWithoutBeingIdentical(checksum);
        }
    }
}
