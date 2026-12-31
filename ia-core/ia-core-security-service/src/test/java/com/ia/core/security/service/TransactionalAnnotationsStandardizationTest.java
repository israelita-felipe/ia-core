package com.ia.core.security.service;

import com.ia.core.security.service.jwt.JwtTokenRegistryService;
import com.ia.core.security.service.jwt.JwtTokenRevocationService;
import com.ia.core.security.service.jwt.JwtTokenRotationService;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.lgpd.LgpdAccessService;
import com.ia.core.security.service.lgpd.LgpdAuditService;
import com.ia.core.security.service.lgpd.LgpdConsentService;
import com.ia.core.security.service.lgpd.LgpdErasureService;
import com.ia.core.security.service.lgpd.LgpdReadAuditService;
import com.ia.core.security.service.lgpd.LgpdRetentionScheduler;
import com.ia.core.security.service.lgpd.LgpdTransferService;
import com.ia.core.security.service.lgpd.RevocationPropagationService;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import com.ia.core.service.annotations.TransactionalWriteIndependent;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica o mapeamento das anotações transacionais nos serviços LGPD e JWT
 * (RN-TX-001 / TC-TX-001).
 */
class TransactionalAnnotationsStandardizationTest {

    private record Expectation(Class<?> type, String method, Class<? extends Annotation> annotation) {
    }

    private static final List<Expectation> EXPECTATIONS = List.of(
        // LGPD — 8 arquivos, 20 anotações
        new Expectation(LgpdAccessService.class, "requestAccess", TransactionalReadOnly.class),
        new Expectation(LgpdAccessService.class, "requestPortability", TransactionalReadOnly.class),
        new Expectation(LgpdAuditService.class, "getAuditByUser", TransactionalReadOnly.class),
        new Expectation(LgpdAuditService.class, "getAuditByOperation", TransactionalReadOnly.class),
        new Expectation(LgpdAuditService.class, "getAuditByPeriod", TransactionalReadOnly.class),
        new Expectation(LgpdAuditService.class, "generateRopaReport", TransactionalReadOnly.class),
        new Expectation(LgpdAuditService.class, "log", TransactionalWrite.class),
        new Expectation(LgpdConsentService.class, "registerConsent", TransactionalWrite.class),
        new Expectation(LgpdConsentService.class, "getActiveConsent", TransactionalReadOnly.class),
        new Expectation(LgpdConsentService.class, "revokeConsent", TransactionalWrite.class),
        new Expectation(LgpdConsentService.class, "listConsents", TransactionalReadOnly.class),
        new Expectation(LgpdConsentService.class, "generateConsentReceipt", TransactionalReadOnly.class),
        new Expectation(LgpdErasureService.class, "erase", TransactionalWrite.class),
        new Expectation(LgpdErasureService.class, "executeRetentionPolicies", TransactionalWrite.class),
        new Expectation(LgpdReadAuditService.class, "logRead", TransactionalWriteIndependent.class),
        new Expectation(LgpdRetentionScheduler.class, "checkRetentionPolicies", TransactionalWrite.class),
        new Expectation(LgpdTransferService.class, "validateTransfer", TransactionalReadOnly.class),
        new Expectation(LgpdTransferService.class, "recordTransfer", TransactionalWrite.class),
        new Expectation(RevocationPropagationService.class, "propagateRevocation", TransactionalWrite.class),
        new Expectation(RevocationPropagationService.class, "retryFailedNotifications", TransactionalWrite.class),
        // JWT — 4 arquivos, 15 anotações
        new Expectation(JwtTokenRegistryService.class, "register", TransactionalWrite.class),
        new Expectation(JwtTokenRegistryService.class, "findByJti", TransactionalReadOnly.class),
        new Expectation(JwtTokenRegistryService.class, "findBySub", TransactionalReadOnly.class),
        new Expectation(JwtTokenRegistryService.class, "revokeByJti", TransactionalWrite.class),
        new Expectation(JwtTokenRegistryService.class, "revokeBySub", TransactionalWrite.class),
        new Expectation(JwtTokenRegistryService.class, "revokeByClientId", TransactionalWrite.class),
        new Expectation(JwtTokenRegistryService.class, "revokeByScope", TransactionalWrite.class),
        new Expectation(JwtTokenRegistryService.class, "updateStatus", TransactionalWrite.class),
        new Expectation(JwtTokenRegistryService.class, "expireTokensBefore", TransactionalWrite.class),
        new Expectation(JwtTokenRegistryService.class, "updateExpiration", TransactionalWrite.class),
        new Expectation(JwtTokenRevocationService.class, "revokeByJti", TransactionalWrite.class),
        new Expectation(JwtTokenRevocationService.class, "revokeBySub", TransactionalWrite.class),
        new Expectation(JwtTokenRotationService.class, "rotateSameJti", TransactionalWrite.class),
        new Expectation(JwtTokenRotationService.class, "rotateNewJti", TransactionalWrite.class),
        new Expectation(JwtTokenValidationService.class, "isValid", TransactionalReadOnly.class)
    );

    @Test
    void metodosRefatoradosUsamAnotacoesPersonalizadasEquivalentes() {
        assertThat(EXPECTATIONS).hasSize(35);

        for (Expectation expectation : EXPECTATIONS) {
            Method method = methodNamed(expectation.type(), expectation.method());
            String description = expectation.type().getSimpleName() + "." + expectation.method();

            assertThat(method.getAnnotation(expectation.annotation()))
                .as("anotação personalizada em %s", description)
                .isNotNull();
            assertThat(method.getAnnotation(Transactional.class))
                .as("@Transactional direto em %s", description)
                .isNull();
        }
    }

    @Test
    void contagemDeAnotacoesPorClasseConfereComBaseline() {
        List<Class<?>> classes = EXPECTATIONS.stream()
            .map(Expectation::type)
            .distinct()
            .toList();

        for (Class<?> type : classes) {
            List<Expectation> expected = EXPECTATIONS.stream()
                .filter(expectation -> expectation.type().equals(type))
                .toList();
            List<Method> declared = Arrays.stream(type.getDeclaredMethods())
                .filter(method -> method.getAnnotation(TransactionalReadOnly.class) != null
                    || method.getAnnotation(TransactionalWrite.class) != null
                    || method.getAnnotation(TransactionalWriteIndependent.class) != null)
                .toList();

            assertThat(declared)
                .as("métodos anotados em %s", type.getSimpleName())
                .hasSize(expected.size());
            assertThat(Arrays.stream(type.getDeclaredMethods())
                .filter(method -> method.getAnnotation(Transactional.class) != null)
                .count())
                .as("@Transactional direto em %s", type.getSimpleName())
                .isZero();
        }
    }

    @Test
    void anotacoesPersonalizadasMantemAtributosEquivalentes() {
        assertMeta(TransactionalReadOnly.class, true, Propagation.REQUIRED, -1);
        assertMeta(TransactionalWrite.class, false, Propagation.REQUIRED, 30);
        assertMeta(TransactionalWriteIndependent.class, false, Propagation.REQUIRES_NEW, 30);
    }

    private static Method methodNamed(Class<?> type, String name) {
        List<Method> methods = Arrays.stream(type.getDeclaredMethods())
            .filter(method -> method.getName().equals(name))
            .toList();

        assertThat(methods).as("método %s.%s", type.getSimpleName(), name).hasSize(1);
        return methods.getFirst();
    }

    private static void assertMeta(Class<?> annotationType, boolean readOnly,
                                   Propagation propagation, int timeout) {
        Transactional transactional = annotationType.getAnnotation(Transactional.class);

        assertThat(transactional).as("meta-anotação @Transactional em %s", annotationType.getSimpleName()).isNotNull();
        assertThat(transactional.readOnly()).isEqualTo(readOnly);
        assertThat(transactional.propagation()).isEqualTo(propagation);
        assertThat(transactional.isolation()).isEqualTo(Isolation.DEFAULT);
        assertThat(transactional.timeout()).isEqualTo(timeout);
    }
}
