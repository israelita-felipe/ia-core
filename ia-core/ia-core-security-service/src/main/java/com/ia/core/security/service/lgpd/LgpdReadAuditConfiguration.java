package com.ia.core.security.service.lgpd;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da auditoria de acesso de leitura LGPD.
 * <p>
 * Registra {@link LgpdReadAuditProperties} no contexto Spring. O
 * {@link LgpdReadAuditSupport} é um componente descoberto por varredura de
 * pacotes.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(LgpdReadAuditProperties.class)
public class LgpdReadAuditConfiguration {
}
