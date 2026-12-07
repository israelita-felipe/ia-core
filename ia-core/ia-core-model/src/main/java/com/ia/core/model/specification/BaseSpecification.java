package com.ia.core.model.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;

/**
 * Interface base para specifications compostas.
 * Fornece métodos fluentes para combinação de specifications via AND, OR, NOT.
 *
 * @param <T> Tipo da entidade
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface BaseSpecification<T> extends Specification<T>, Serializable {

    /**
     * Combina esta specification com outra usando AND lógico.
     *
     * @param other specification a combinar
     * @return nova specification representando (this AND other)
     */
    default Specification<T> and(Specification<T> other) {
        return Specification.where(this).and(other);
    }

    /**
     * Combina esta specification com outra usando OR lógico.
     *
     * @param other specification a combinar
     * @return nova specification representando (this OR other)
     */
    default Specification<T> or(Specification<T> other) {
        return Specification.where(this).or(other);
    }

    /**
     * Nega esta specification (NOT lógico).
     *
     * @return nova specification representando NOT this
     */
    default Specification<T> not() {
        return (root, query, cb) -> cb.not(this.toPredicate(root, query, cb));
    }

    /**
     * Factory method para criar specification a partir de outra specification.
     *
     * @param spec specification base
     * @param <T>  tipo da entidade
     * @return nova Specification
     */
    static <T> Specification<T> where(Specification<T> spec) {
        return Specification.where(spec);
    }

    /**
     * Cria uma specification que sempre retorna true (tautologia).
     *
     * @param <T> tipo da entidade
     * @return specification sempre verdadeira
     */
    static <T> Specification<T> alwaysTrue() {
        return (root, query, cb) -> cb.conjunction();
    }

    /**
     * Cria uma specification que sempre retorna false (contradição).
     *
     * @param <T> tipo da entidade
     * @return specification sempre falsa
     */
    static <T> Specification<T> alwaysFalse() {
        return (root, query, cb) -> cb.disjunction();
    }
}