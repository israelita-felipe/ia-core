package com.ia.core.model.specification;

import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Builder fluente para composição de specifications.
 * Permite construir queries complexas de forma legível.
 *
 * @param <T> Tipo da entidade
 * @author Israel Araújo
 * @since 1.0.0
 */
public class SpecificationBuilder<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Specification<T>> andSpecs = new ArrayList<>();
    private final List<Specification<T>> orSpecs = new ArrayList<>();
    private Specification<T> notSpec;

    private SpecificationBuilder() {}

    /**
     * Inicia um novo builder.
     *
     * @param <T> tipo da entidade
     * @return novo SpecificationBuilder
     */
    public static <T> SpecificationBuilder<T> builder() {
        return new SpecificationBuilder<>();
    }

    /**
     * Adiciona uma specification com AND.
     *
     * @param spec specification a adicionar
     * @return this builder
     */
    public SpecificationBuilder<T> and(Specification<T> spec) {
        if (spec != null) {
            andSpecs.add(spec);
        }
        return this;
    }

    /**
     * Adiciona uma specification com OR.
     *
     * @param spec specification a adicionar
     * @return this builder
     */
    public SpecificationBuilder<T> or(Specification<T> spec) {
        if (spec != null) {
            orSpecs.add(spec);
        }
        return this;
    }

    /**
     * Adiciona uma specification com NOT.
     *
     * @param spec specification a negar
     * @return this builder
     */
    public SpecificationBuilder<T> not(Specification<T> spec) {
        if (spec != null) {
            if (notSpec == null) {
                notSpec = spec;
            } else {
                // Combinar múltiplos NOTs com OR
                notSpec = Specification.where(notSpec).or(spec);
            }
        }
        return this;
    }

    /**
     * Constrói a specification final.
     *
     * @return specification composta
     */
    public Specification<T> build() {
        Specification<T> result = null;

        // Combinar ANDs
        for (Specification<T> spec : andSpecs) {
            result = (result == null) ? spec : Specification.where(result).and(spec);
        }

        // Combinar ORs
        for (Specification<T> spec : orSpecs) {
            result = (result == null) ? spec : Specification.where(result).or(spec);
        }

        // Aplicar NOT
        if (notSpec != null) {
            if (result == null) {
                result = notSpec;
            }
            result = Specification.where(result).and(SpecificationBuilder.negate(notSpec));
        }

        return result;
    }

    /**
     * Cria uma specification que sempre retorna true.
     *
     * @param <T> tipo da entidade
     * @return specification sempre verdadeira
     */
    public static <T> Specification<T> alwaysTrue() {
        return Specification.where((root, query, cb) -> cb.conjunction());
    }

    /**
     * Cria uma specification que sempre retorna false.
     *
     * @param <T> tipo da entidade
     * @return specification sempre falsa
     */
    public static <T> Specification<T> alwaysFalse() {
        return Specification.where((root, query, cb) -> cb.disjunction());
    }

    /**
     * Nega uma specification (NOT lógico).
     *
     * @param spec specification a negar
     * @param <T>  tipo da entidade
     * @return specification negada
     */
    public static <T> Specification<T> negate(Specification<T> spec) {
        return (root, query, cb) -> cb.not(spec.toPredicate(root, query, cb));
    }

    /**
     * Cria specification de igualdade para campo.
     *
     * @param fieldName nome do campo
     * @param value     valor a comparar
     * @param <T>       tipo da entidade
     * @return specification de igualdade
     */
    public static <T> Specification<T> eq(String fieldName, Object value) {
        return (root, query, cb) -> value == null
            ? cb.isNull(root.get(fieldName))
            : cb.equal(root.get(fieldName), value);
    }

    /**
     * Cria specification de diferença para campo.
     *
     * @param fieldName nome do campo
     * @param value     valor a comparar
     * @param <T>       tipo da entidade
     * @return specification de diferença
     */
    public static <T> Specification<T> ne(String fieldName, Object value) {
        return (root, query, cb) -> value == null
            ? cb.isNotNull(root.get(fieldName))
            : cb.notEqual(root.get(fieldName), value);
    }

    /**
     * Cria specification LIKE para campo string.
     *
     * @param fieldName nome do campo
     * @param pattern   padrão (pode conter %)
     * @param <T>       tipo da entidade
     * @return specification LIKE
     */
    public static <T> Specification<T> like(String fieldName, String pattern) {
        return (root, query, cb) -> pattern == null
            ? cb.isNull(root.get(fieldName))
            : cb.like(cb.lower(root.get(fieldName)), pattern.toLowerCase());
    }

    /**
     * Cria specification de intervalo (between).
     *
     * @param fieldName nome do campo
     * @param start     valor inicial (inclusivo)
     * @param end       valor final (inclusivo)
     * @param <T>       tipo da entidade
     * @return specification de intervalo
     */
    public static <T, V extends Comparable<V>> Specification<T> between(String fieldName, V start, V end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return cb.conjunction();
            if (start == null) return cb.lessThanOrEqualTo(root.get(fieldName), end);
            if (end == null) return cb.greaterThanOrEqualTo(root.get(fieldName), start);
            return cb.between(root.get(fieldName), start, end);
        };
    }

    /**
     * Cria specification IN para coleção de valores.
     *
     * @param fieldName nome do campo
     * @param values    coleção de valores
     * @param <T>       tipo da entidade
     * @return specification IN
     */
    public static <T> Specification<T> in(String fieldName, Collection<?> values) {
        return (root, query, cb) -> values == null || values.isEmpty()
            ? cb.disjunction()
            : root.get(fieldName).in(values);
    }

    /**
     * Cria specification IS NULL.
     *
     * @param fieldName nome do campo
     * @param <T>       tipo da entidade
     * @return specification IS NULL
     */
    public static <T> Specification<T> isNull(String fieldName) {
        return (root, query, cb) -> cb.isNull(root.get(fieldName));
    }

    /**
     * Cria specification IS NOT NULL.
     *
     * @param fieldName nome do campo
     * @param <T>       tipo da entidade
     * @return specification IS NOT NULL
     */
    public static <T> Specification<T> isNotNull(String fieldName) {
        return (root, query, cb) -> cb.isNotNull(root.get(fieldName));
    }
}