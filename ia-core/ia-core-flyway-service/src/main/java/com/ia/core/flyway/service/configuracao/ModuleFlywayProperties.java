package com.ia.core.flyway.service.configuracao;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Propriedades de configuração de um módulo Flyway.
 *
 * <p>Cada módulo pode ter seu próprio prefixo de migração, locations e schemas,
 * permitindo suporte a múltiplos prefixos em uma única aplicação.</p>
 *
 * <p>Exemplo de configuração YAML:</p>
 * <pre>
 * spring.flyway:
 *   modules:
 *     biblia:
 *       prefix: VBBL
 *       schemas: BIBLIA
 *       locations: classpath:db/migrations/hsqldb
 *     security:
 *       prefix: VSEC
 *       schemas: SECURITY
 * </pre>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "spring.flyway.modules")
public class ModuleFlywayProperties {

    /**
     * Nome do módulo para identificação em logs.
     */
    private String moduleName;

    /**
     * Prefixo de migrações versionadas deste módulo.
     * Exemplos: VBBL, VSEC, VQTZ, VLLM, VCOM, VCORE
     */
    private String prefix;

    /**
     * Locais de scripts de migração para este módulo.
     * Se vazio, usa o valor global de locations.
     */
    private List<String> locations = new ArrayList<>();

    /**
     * Schemas gerenciados por este módulo.
     * Se vazio, usa o valor global de schemas.
     */
    private List<String> schemas = new ArrayList<>();

    /**
     * Valida se as propriedades obrigatórias estão preenchidas.
     *
     * @return true se moduleName e prefix estão definidos
     */
    public boolean isValid() {
        return moduleName != null && !moduleName.isBlank()
                && prefix != null && !prefix.isBlank();
    }

    /**
     * Obtém o primeiro location configurado, ou null se não houver.
     *
     * @return primeiro location ou null
     */
    public String getFirstLocation() {
        return locations.isEmpty() ? null : locations.get(0);
    }

    /**
     * Obtém o primeiro schema configurado, ou null se não houver.
     *
     * @return primeiro schema ou null
     */
    public String getFirstSchema() {
        return schemas.isEmpty() ? null : schemas.get(0);
    }
}
