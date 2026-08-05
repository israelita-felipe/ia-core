package com.ia.core.model.filter;

import com.ia.test.CoreBaseUnitTest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Operator Negation Tests")
class OperatorNegationTest extends CoreBaseUnitTest {

    @Mock
    private Root<String> root;

    @Mock
    private CriteriaBuilder cb;

    @Mock
    private Predicate predicate;

    @Mock
    private jakarta.persistence.criteria.Path path;

    @Mock
    private Expression literal;

    private FilterRequest createRequest(Operator operator, boolean negate, Object value) {
        return FilterRequest.builder()
            .key("nome")
            .operator(operator)
            .fieldType(FieldType.STRING)
            .value(value)
            .negate(negate)
            .build();
    }

    @Nested
    @DisplayName("EQUAL")
    class EqualTests {

        @Test
        @DisplayName("Deve negar quando negate=true e disjunction=true")
        void deveNegarQuandoNegateTrueEDisjunctionTrue() {
            Predicate equal = mock(Predicate.class);
            Predicate notEqual = mock(Predicate.class);
            
            when(root.get(anyString())).thenReturn(path);
            when(cb.equal(path, "Joao")).thenReturn(equal);
            when(equal.not()).thenReturn(notEqual);
            when(cb.and(notEqual, predicate)).thenReturn(predicate);

            FilterRequest request = createRequest(Operator.EQUAL, true, "Joao");
            Predicate result = Operator.EQUAL.build(root, cb, request, predicate, true);

            verify(cb).and(notEqual, predicate);
            assertThat(result).isEqualTo(predicate);
        }

        @Test
        @DisplayName("Deve negar quando negate=true e disjunction=false")
        void deveNegarQuandoNegateTrueEDisjunctionFalse() {
            Predicate equal = mock(Predicate.class);
            Predicate notEqual = mock(Predicate.class);
            
            when(root.get(anyString())).thenReturn(path);
            when(cb.equal(path, "Joao")).thenReturn(equal);
            when(equal.not()).thenReturn(notEqual);
            when(cb.or(notEqual, predicate)).thenReturn(predicate);

            FilterRequest request = createRequest(Operator.EQUAL, true, "Joao");
            Predicate result = Operator.EQUAL.build(root, cb, request, predicate, false);

            verify(cb).or(notEqual, predicate);
            assertThat(result).isEqualTo(predicate);
        }
    }

    @Nested
    @DisplayName("NOT_EQUAL")
    class NotEqualTests {

        @Test
        @DisplayName("Deve negar quando negate=true e disjunction=false")
        void deveNegarQuandoNegateTrueEDisjunctionFalse() {
            Predicate notEqual = mock(Predicate.class);
            Predicate equal = mock(Predicate.class);
            
            when(root.get(anyString())).thenReturn(path);
            when(cb.notEqual(path, "Joao")).thenReturn(notEqual);
            when(notEqual.not()).thenReturn(equal);
            when(cb.or(equal, predicate)).thenReturn(predicate);

            FilterRequest request = createRequest(Operator.NOT_EQUAL, true, "Joao");
            Predicate result = Operator.NOT_EQUAL.build(root, cb, request, predicate, false);

            verify(cb).or(equal, predicate);
            assertThat(result).isEqualTo(predicate);
        }
    }

    @Nested
    @DisplayName("LIKE")
    class LikeTests {

        @Test
        @DisplayName("Deve negar quando negate=true e disjunction=false")
        void deveNegarQuandoNegateTrueEDisjunctionFalse() {
            Predicate like = mock(Predicate.class);
            Predicate notLike = mock(Predicate.class);
            Expression<String> upper = mock(Expression.class);
            Expression<String> key = mock(Expression.class);
            
            when(root.get(anyString())).thenReturn(path);
            when(path.as(String.class)).thenReturn(key);
            when(cb.upper(key)).thenReturn(upper);
            when(cb.like(upper, "%JOAO%")).thenReturn(like);
            when(like.not()).thenReturn(notLike);
            when(cb.or(notLike, predicate)).thenReturn(predicate);

            FilterRequest request = createRequest(Operator.LIKE, true, "Joao");
            Predicate result = Operator.LIKE.build(root, cb, request, predicate, false);

            verify(cb).or(notLike, predicate);
            assertThat(result).isEqualTo(predicate);
        }
    }

    @Nested
    @DisplayName("IN")
    class InTests {

        @Test
        @DisplayName("Deve negar quando negate=true e disjunction=false")
        void deveNegarQuandoNegateTrueEDisjunctionFalse() {
            CriteriaBuilder.In inClause = mock(CriteriaBuilder.In.class);
            Predicate notIn = mock(Predicate.class);
            
            when(root.get(anyString())).thenReturn(path);
            when(cb.in(path)).thenReturn(inClause);
            when(inClause.value("A,B")).thenReturn(inClause);
            when(inClause.not()).thenReturn(notIn);
            when(cb.or(notIn, predicate)).thenReturn(predicate);

            FilterRequest request = createRequest(Operator.IN, true, "A,B");
            Predicate result = Operator.IN.build(root, cb, request, predicate, false);

            verify(cb).or(notIn, predicate);
            assertThat(result).isEqualTo(predicate);
        }
    }

    @Nested
    @DisplayName("GREATER_THAN")
    class GreaterThanTests {

        @Test
        @DisplayName("Deve negar quando negate=true e disjunction=false")
        void deveNegarQuandoNegateTrueEDisjunctionFalse() {
            Predicate greaterThan = mock(Predicate.class);
            Predicate notGreaterThan = mock(Predicate.class);
            
            when(root.get(anyString())).thenReturn(path);
            when(cb.greaterThan(any(), any(Comparable.class))).thenReturn(greaterThan);
            when(greaterThan.not()).thenReturn(notGreaterThan);
            when(cb.or(notGreaterThan, predicate)).thenReturn(predicate);

            FilterRequest request = createRequest(Operator.GREATER_THAN, true, 10);
            request.setFieldType(FieldType.INTEGER);
            Predicate result = Operator.GREATER_THAN.build(root, cb, request, predicate, false);

            verify(cb).or(notGreaterThan, predicate);
            assertThat(result).isEqualTo(predicate);
        }
    }

    @Nested
    @DisplayName("GREATER_THAN_OR_EQUAL_TO")
    class GreaterThanOrEqualTests {

        @Test
        @DisplayName("Deve negar quando negate=true e disjunction=false")
        void deveNegarQuandoNegateTrueEDisjunctionFalse() {
            Predicate greaterThanOrEqual = mock(Predicate.class);
            Predicate notGreaterThanOrEqual = mock(Predicate.class);
            
            when(root.get(anyString())).thenReturn(path);
            when(cb.greaterThanOrEqualTo(any(), any(Comparable.class))).thenReturn(greaterThanOrEqual);
            when(greaterThanOrEqual.not()).thenReturn(notGreaterThanOrEqual);
            when(cb.or(notGreaterThanOrEqual, predicate)).thenReturn(predicate);

            FilterRequest request = createRequest(Operator.GREATER_THAN_OR_EQUAL_TO, true, 10);
            request.setFieldType(FieldType.INTEGER);
            Predicate result = Operator.GREATER_THAN_OR_EQUAL_TO.build(root, cb, request, predicate, false);

            verify(cb).or(notGreaterThanOrEqual, predicate);
            assertThat(result).isEqualTo(predicate);
        }
    }
}
