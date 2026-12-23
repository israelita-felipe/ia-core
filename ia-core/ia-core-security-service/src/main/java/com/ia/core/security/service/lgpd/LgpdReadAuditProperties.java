package com.ia.core.security.service.lgpd;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * Propriedades da auditoria de acesso de leitura LGPD.
 * <p>
 * Prefixo {@code ia-core.lgpd.audit.read}:
 * <pre>
 * ia-core:
 *   lgpd:
 *     audit:
 *       read:
 *         enabled: true
 *         failure-mode: LOG
 *         max-ids: 50
 *         excluded-types:
 *           - com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO
 * </pre>
 * {@code enabled=false} restaura o comportamento anterior (nenhuma leitura
 * gera registro). {@code failure-mode=LOG} (padrão) não interrompe a leitura
 * quando a gravação falha; {@code FAIL} propaga a exceção (modo estrito).
 * {@code max-ids} limita os ids agregados em {@code dataAffected} e
 * {@code excluded-types} evita o loop audit-of-audit excluindo tipos da própria
 * infraestrutura de auditoria (a correspondência considera a hierarquia, logo
 * derivados também são excluídos).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = LgpdReadAuditProperties.PREFIX)
public class LgpdReadAuditProperties {

    /**
     * Prefixo das propriedades.
     */
    public static final String PREFIX = "ia-core.lgpd.audit.read";

    /**
     * Tipos da infraestrutura de auditoria excluídos por padrão: listá-los não
     * pode gerar novos registros de acesso (loop audit-of-audit). A exclusão
     * vale para o tipo e seus derivados.
     */
    public static final List<String> DEFAULT_EXCLUDED_TYPES = List.of(
        "com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO",
        "com.ia.core.security.service.model.lgpd.ConsentRequestDTO",
        "com.ia.core.security.service.model.lgpd.ConsentResponseDTO",
        "com.ia.core.security.service.model.log.operation.LogOperationDTO"
    );

    /**
     * Modo de falha quando a gravação da auditoria de leitura falha.
     */
    public enum FailureMode {
        /**
         * Registra o erro (log/métrica) e mantém a leitura.
         */
        LOG,
        /**
         * Propaga a exceção e interrompe a leitura (modo estrito).
         */
        FAIL
    }

    /**
     * Liga/desliga a auditoria de leitura (padrão {@code true}).
     */
    private boolean enabled = true;

    /**
     * Modo de falha (padrão {@link FailureMode#LOG}).
     */
    private FailureMode failureMode = FailureMode.LOG;

    /**
     * Máximo de ids agregados em {@code dataAffected} (padrão 50).
     */
    @Min(value = 1, message = "ia-core.lgpd.audit.read.max-ids deve ser maior que zero")
    private int maxIds = 50;

    /**
     * Tipos excluídos da auditoria de leitura (padrão: infraestrutura de
     * auditoria). Substitui a lista padrão quando configurada.
     */
    private List<String> excludedTypes = new ArrayList<>(DEFAULT_EXCLUDED_TYPES);
}
