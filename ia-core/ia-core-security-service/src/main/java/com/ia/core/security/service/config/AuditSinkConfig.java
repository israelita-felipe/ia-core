package com.ia.core.security.service.config;

import com.ia.core.security.service.log.operation.AuditSink;
import com.ia.core.security.service.log.operation.JdbcLogOperationAuditSink;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator;
import com.ia.core.security.service.lgpd.LgpdAuditAccessRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuração de beans de auditoria.
 * <p>
 * Registra {@link AuditSink} genérico (sink puro) ou decorado (com LGPD)
 * dependendo da propriedade {@code ia-core.security.lgpd.enabled}.
 *
 * <p>Caminhos de escrita:</p>
 * <ul>
 *   <li>CRUD seguro ({@link com.ia.core.security.service.CrudSecuredBaseService}):
 *       a trilha é gravada pela cadeia de handlers de auditoria
 *       ({@code AuditHandlerChain}: {@code LogOperationHandler} →
 *       {@code LgpdAuditHandler}) na mesma transação/sessão da entidade.
 *       Os métodos legados baseados em listeners/{@code ThreadLocal} do
 *       {@link com.ia.core.security.service.log.operation.LogOperationService}
 *       foram removidos; esse serviço permanece apenas como CRUD/consulta
 *       da trilha e contrato de resolução do usuário.</li>
 *   <li>Escritas avulsas de auditoria via {@link AuditSink} — usada pelo
 *       {@link com.ia.core.security.service.lgpd.LgpdAuditService}:
 *       {@link JdbcLogOperationAuditSink} persiste apenas a trilha genérica
 *       via {@link LogOperationRepositoryPort}; quando LGPD está habilitado,
 *       {@link LgpdAuditSinkDecorator} acrescenta o registro de conformidade.
 *       Esses registros avulsos não têm {@code logOperationId} de correlação
 *       (só o fluxo de cadeia gera um).</li>
 * </ul>
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JdbcLogOperationAuditSink
 * @see com.ia.core.security.service.lgpd.LgpdAuditSinkDecorator
 * @see com.ia.core.security.service.log.operation.LogOperationService
 */
@Configuration
public class AuditSinkConfig {

    /**
     * Bean primário de {@link AuditSink} — sink genérico puro.
     * Usado quando LGPD desabilitado ou como delegate do decorator.
     *
     * @param port porta de repositório de log de operação genérica
     */
    @Bean
    @ConditionalOnProperty(name = "ia-core.security.lgpd.enabled", havingValue = "false", matchIfMissing = true)
    @Primary
    public AuditSink auditSink(LogOperationRepositoryPort port) {
        return new JdbcLogOperationAuditSink(port);
    }

    /**
     * Bean decorado — sink genérico + LGPD.
     * Ativo quando {@code ia-core.security.lgpd.enabled=true}.
     *
     * @param delegate sink genérico {@link JdbcLogOperationAuditSink}
     * @param lgpdAuditAccessRepository repositório de auditoria LGPD
     */
    @Bean
    @ConditionalOnProperty(name = "ia-core.security.lgpd.enabled", havingValue = "true")
    public AuditSink lgpdAuditSink(JdbcLogOperationAuditSink delegate,
                                   LgpdAuditAccessRepository lgpdAuditAccessRepository) {
        return new LgpdAuditSinkDecorator(delegate, lgpdAuditAccessRepository);
    }
}
