package com.ia.core.model.specification;

import com.ia.core.model.filter.FilterRequest;
import com.ia.core.model.filter.Operator;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.model.filter.SortRequest;
import com.ia.core.model.filter.SortDirection;
import com.ia.test.CoreBaseUnitTest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Order;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("SearchSpecification Advanced Tests")
class SearchSpecificationAdvancedTest extends CoreBaseUnitTest {

    @Mock
    private Root<String> root;

    @Mock
    private CriteriaQuery<?> query;

    @Mock
    private CriteriaBuilder cb;

    @Mock
    private Predicate predicate;

    @Mock
    private jakarta.persistence.criteria.Path path;

    @Mock
    private Expression literal;

    private SearchRequest createRequest() {
        return SearchRequest.builder()
            .filters(new ArrayList<>())
            .sorts(new ArrayList<>())
            .context(new ArrayList<>())
            .page(0)
            .size(20)
            .disjunction(true)
            .build();
    }

    @Nested
    @DisplayName("toPredicate")
    class ToPredicateTests {

        @Test
        @DisplayName("Deve retornar predicado TRUE quando disjunction=true sem filtros")
        void deveRetornarTrueQuandoDisjunctionTrueSemFiltros() {
            when(root.get(anyString())).thenReturn(path);
            when(cb.literal(eq(Boolean.TRUE))).thenReturn(literal);
            when(cb.equal(eq(literal), eq(true))).thenReturn(predicate);

            SearchRequest request = createRequest();
            SearchSpecification<String> spec = new SearchSpecification<>(request);
            Predicate result = spec.toPredicate(root, query, cb);

            assertThat(result).isEqualTo(predicate);
        }

        @Test
        @DisplayName("Deve retornar predicado FALSE quando disjunction=false sem filtros")
        void deveRetornarFalseQuandoDisjunctionFalseSemFiltros() {
            when(root.get(anyString())).thenReturn(path);
            when(cb.literal(eq(Boolean.TRUE))).thenReturn(literal);
            when(cb.equal(eq(literal), eq(false))).thenReturn(predicate);

            SearchRequest request = createRequest();
            request.setDisjunction(false);
            SearchSpecification<String> spec = new SearchSpecification<>(request);
            Predicate result = spec.toPredicate(root, query, cb);

            assertThat(result).isEqualTo(predicate);
        }

        @Test
        @DisplayName("Deve aplicar filtros corretamente")
        void deveAplicarFiltrosCorretamente() {
            FilterRequest filter = FilterRequest.builder()
                .key("nome")
                .operator(Operator.EQUAL)
                .fieldType(com.ia.core.model.filter.FieldType.STRING)
                .value("Joao")
                .build();

            SearchRequest request = createRequest();
            request.setFilters(List.of(filter));
            request.setDisjunction(true);

            when(root.get(anyString())).thenReturn(path);
            when(cb.literal(eq(Boolean.TRUE))).thenReturn(literal);
            when(cb.equal(eq(literal), eq(true))).thenReturn(predicate);
            when(cb.equal(path, "Joao")).thenReturn(predicate);
            when(cb.and(predicate, predicate)).thenReturn(predicate);

            SearchSpecification<String> spec = new SearchSpecification<>(request);
            Predicate result = spec.toPredicate(root, query, cb);

            assertThat(result).isEqualTo(predicate);
        }

        @Test
        @DisplayName("Deve aplicar ordenação quando sorts estão presentes")
        void deveAplicarOrdenacaoQuandoSortsEstaoPresentes() {
            SearchRequest request = createRequest();
            SortRequest sort = SortRequest.builder()
                .key("nome")
                .direction(SortDirection.ASC)
                .build();
            request.setSorts(List.of(sort));

            Order order = mock(Order.class);
            when(sort.getDirection().build(root, cb, sort)).thenReturn(order);

            SearchSpecification<String> spec = new SearchSpecification<>(request);
            spec.toPredicate(root, query, cb);

            verify(query).orderBy(any(List.class));
        }

        @Test
        @DisplayName("Deve lidar com filtros nulos")
        void deveLidarComFiltrosNulos() {
            SearchRequest request = createRequest();
            request.setFilters(null);

            when(root.get(anyString())).thenReturn(path);
            when(cb.literal(eq(Boolean.TRUE))).thenReturn(literal);
            when(cb.equal(eq(literal), eq(true))).thenReturn(predicate);

            SearchSpecification<String> spec = new SearchSpecification<>(request);
            Predicate result = spec.toPredicate(root, query, cb);

            assertThat(result).isEqualTo(predicate);
        }

        @Test
        @DisplayName("Deve lidar com sorts nulos")
        void deveLidarComSortsNulos() {
            SearchRequest request = createRequest();
            request.setSorts(null);

            when(root.get(anyString())).thenReturn(path);
            when(cb.literal(eq(Boolean.TRUE))).thenReturn(literal);
            when(cb.equal(eq(literal), eq(true))).thenReturn(predicate);

            SearchSpecification<String> spec = new SearchSpecification<>(request);
            Predicate result = spec.toPredicate(root, query, cb);

            assertThat(result).isNotNull();
        }
    }

    @Nested
    @DisplayName("getPageable")
    class GetPageableTests {

        @Test
        @DisplayName("Deve usar valores padrão quando page e size são nulos")
        void deveUsarValoresPadraoQuandoPageESizeSaoNulos() {
            var pageable = SearchSpecification.getPageable(null, null);
            assertThat(pageable.getPageNumber()).isEqualTo(0);
            assertThat(pageable.getPageSize()).isEqualTo(100);
        }

        @Test
        @DisplayName("Deve usar valores fornecidos quando page e size são válidos")
        void deveUsarValoresFornecidosQuandoPageESizeSaoValidos() {
            var pageable = SearchSpecification.getPageable(2, 50);
            assertThat(pageable.getPageNumber()).isEqualTo(2);
            assertThat(pageable.getPageSize()).isEqualTo(50);
        }

        @Test
        @DisplayName("Deve usar page padrão quando size é fornecido")
        void deveUsarPagePadraoQuandoSizeEhFornecido() {
            var pageable = SearchSpecification.getPageable(null, 25);
            assertThat(pageable.getPageNumber()).isEqualTo(0);
            assertThat(pageable.getPageSize()).isEqualTo(25);
        }

        @Test
        @DisplayName("Deve usar size padrão quando page é fornecido")
        void deveUsarSizePadraoQuandoPageEhFornecido() {
            var pageable = SearchSpecification.getPageable(3, null);
            assertThat(pageable.getPageNumber()).isEqualTo(3);
            assertThat(pageable.getPageSize()).isEqualTo(100);
        }
    }
}
