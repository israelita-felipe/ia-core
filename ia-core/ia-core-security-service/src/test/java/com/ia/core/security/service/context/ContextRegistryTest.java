package com.ia.core.security.service.context;

import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link ContextRegistry}: índice de providers por nome e resolução
 * de valores/filtros com provider ausente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ContextRegistry")
class ContextRegistryTest {

    @Mock
    private ContextProvider<Object> provider;

    private ContextRegistry registry;

    @BeforeEach
    void setUp() {
        when(provider.getContextName()).thenReturn("TESTE");
        registry = new ContextRegistry(List.of(provider));
    }

    @Test
    @DisplayName("getContextValues delega ao provider registrado")
    void getContextValues() {
        SearchRequestDTO request = SearchRequestDTO.builder().build();
        Page<Object> page = new PageImpl<>(List.of("valor"));
        org.mockito.Mockito.doReturn(page).when(provider).getContextValues(request);

        assertThat(registry.getContextValues("TESTE", request)).isSameAs(page);
    }

    @Test
    @DisplayName("getContextValues de provider ausente retorna página vazia")
    void getContextValuesSemProvider() {
        assertThat(registry.getContextValues("OUTRO", SearchRequestDTO.builder().build()).getContent())
            .isEmpty();
    }

    @Test
    @DisplayName("getContextFilters mapeia as definições para seus filtros")
    void getContextFilters() {
        FilterRequestDTO filter = FilterRequestDTO.builder().key("id").build();
        when(provider.getContextFilters())
            .thenReturn(List.of(ContextDefinition.builder().filter(filter).build()));

        assertThat(registry.getContextFilters("TESTE")).containsExactly(filter);
    }

    @Test
    @DisplayName("getContextFilters de provider ausente retorna vazio")
    void getContextFiltersSemProvider() {
        assertThat(registry.getContextFilters("OUTRO")).isEmpty();
    }

    @Test
    @DisplayName("getContextProvider retorna o provider pelo nome")
    void getContextProvider() {
        assertThat(registry.getContextProvider("TESTE")).isSameAs(provider);
        assertThat(registry.getContextProvider("OUTRO")).isNull();
        verify(provider).getContextName();
    }
}
