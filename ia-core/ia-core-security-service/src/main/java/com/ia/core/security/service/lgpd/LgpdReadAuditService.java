package com.ia.core.security.service.lgpd;

import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * Serviço de escrita da auditoria de acesso de leitura LGPD.
 * <p>
 * As consultas seguras ({@code find}/{@code findAll}) executam em transação
 * somente leitura; gravar o registro de acesso na mesma transação seria
 * inválido ou ignorado. Este serviço abre uma transação própria
 * ({@code REQUIRES_NEW}, leitura/escrita) para persistir o
 * {@link com.ia.core.security.model.lgpd.LgpdAuditAccess} com operação
 * {@code READ}, delegando a montagem do registro ao
 * {@link LgpdAuditService#log(AuditContext)} (mesma regra de detecção e
 * preenchimento usada nas escritas).
 * <p>
 * A política de falha ({@code LOG}/{@code FAIL}) é aplicada pelo chamador
 * ({@link LgpdReadAuditSupport}), fora desta transação: uma exceção capturada
 * dentro do método transacional deixaria a transação marcada como
 * rollback-only e o commit seguinte falharia com
 * {@code UnexpectedRollbackException}. Assim, {@code LOG} mantém a leitura
 * quando a exceção é registrada em log/métrica pelo chamador, e {@code FAIL}
 * propaga a exceção e interrompe a leitura.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditService
 * @see LgpdReadAuditSupport
 */
@Service
public class LgpdReadAuditService {

    /**
     * Nome do timer de duração da auditoria de leitura.
     */
    static final String DURATION_METRIC = "ia.core.lgpd.audit.read.duration";

    /**
     * Nome do contador de falhas da auditoria de leitura.
     */
    static final String FAILURE_METRIC = "ia.core.lgpd.audit.read.failures";

    private final LgpdAuditService lgpdAuditService;

    private final MeterRegistry meterRegistry;

    /**
     * Construtor sem métricas (testes e contextos sem registro de métricas).
     *
     * @param lgpdAuditService serviço que monta e persiste o registro LGPD
     */
    public LgpdReadAuditService(LgpdAuditService lgpdAuditService) {
        this(lgpdAuditService, (MeterRegistry) null);
    }

    /**
     * Construtor com registro de métricas explícito (testes).
     *
     * @param lgpdAuditService serviço que monta e persiste o registro LGPD
     * @param meterRegistry    registro de métricas (pode ser nulo)
     */
    LgpdReadAuditService(LgpdAuditService lgpdAuditService, MeterRegistry meterRegistry) {
        this.lgpdAuditService = lgpdAuditService;
        this.meterRegistry = meterRegistry;
    }

    /**
     * Construtor com métricas opcionais.
     *
     * @param lgpdAuditService      serviço que monta e persiste o registro LGPD
     * @param meterRegistryProvider registro de métricas (pode não existir no contexto)
     */
    @Autowired
    public LgpdReadAuditService(LgpdAuditService lgpdAuditService,
                                ObjectProvider<MeterRegistry> meterRegistryProvider) {
        this.lgpdAuditService = lgpdAuditService;
        this.meterRegistry = meterRegistryProvider != null
            ? meterRegistryProvider.getIfAvailable()
            : null;
    }

    /**
     * Grava o registro de acesso LGPD de uma leitura em transação própria.
     * <p>
     * Suspende a transação somente leitura da consulta
     * ({@code REQUIRES_NEW}, {@code readOnly = false}) e delega a montagem e a
     * persistência ao {@link LgpdAuditService#log(AuditContext)}. Erros são
     * propagados para que o chamador aplique o modo de falha fora da
     * transação.
     *
     * @param context contexto de leitura (operação READ, tipo, ids, usuário, execução)
     * @return registro LGPD persistido, ou {@code null} quando o tipo auditado não
     * possui anotações LGPD
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false)
    public LgpdAuditAccessDTO logRead(AuditContext<?> context) {
        long start = System.nanoTime();
        try {
            return lgpdAuditService.log(context);
        } catch (RuntimeException e) {
            registerFailure();
            throw e;
        } finally {
            registerDuration(System.nanoTime() - start);
        }
    }

    private void registerDuration(long nanos) {
        if (meterRegistry == null) {
            return;
        }
        Timer.builder(DURATION_METRIC)
            .description("Duração da gravação da auditoria de leitura LGPD")
            .register(meterRegistry)
            .record(nanos, TimeUnit.NANOSECONDS);
    }

    private void registerFailure() {
        if (meterRegistry == null) {
            return;
        }
        Counter.builder(FAILURE_METRIC)
            .description("Falhas na gravação da auditoria de leitura LGPD")
            .register(meterRegistry)
            .increment();
    }
}
