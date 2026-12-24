package com.ia.core.view.usecase;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rastreia um teste executável ao caso de uso AIUP (UC-XXX), ao cenário e às
 * regras de negócio que ele verifica.
 *
 * @author ia-core-apps
 * @since 2026-12-23
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface UseCase {

    /**
     * Identificador do caso de uso, por exemplo {@code UC-085}.
     *
     * @return identificador do caso de uso
     */
    String id();

    /**
     * Cenário do caso de uso: fluxo principal ou fluxo alternativo.
     *
     * @return nome do cenário
     */
    String scenario() default "Main Success Scenario";

    /**
     * Regras de negócio verificadas pelo teste.
     *
     * @return identificadores das regras de negócio
     */
    String[] businessRules() default {};

    /**
     * Requisitos não funcionais ou restrições verificados pelo teste.
     *
     * @return identificadores de NFR/restrição
     */
    String[] requirements() default {};
}
