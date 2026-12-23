package com.ia.core.security.service.context;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link AbstractContextProvider}: resolução de definição por
 * filtro e busca paginada dos valores de contexto.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AbstractContextProvider")
class AbstractContextProviderTest {

    @Mock
    private BaseEntityRepository<TestEntity> repository;

    @Mock
    private Mapper<TestEntity, TestDTO> mapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    static class TestEntity extends BaseEntity {
    }

    static class TestDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;
        private String nome;

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        @Override
        public TestDTO cloneObject() {
            return this;
        }
    }

    static class TestContextProvider extends AbstractContextProvider<TestEntity, TestDTO> {
        private final List<ContextDefinition<TestDTO>> definitions;

        TestContextProvider(BaseEntityRepository<TestEntity> repository,
                             Mapper<TestEntity, TestDTO> mapper,
                             SearchRequestMapper searchRequestMapper,
                             List<ContextDefinition<TestDTO>> definitions) {
            super(repository, mapper, searchRequestMapper);
            this.definitions = definitions;
        }

        @Override
        public String getContextName() {
            return "TESTE";
        }

        @Override
        public List<ContextDefinition<TestDTO>> getContextFilters() {
            return definitions;
        }
    }

    private static final FilterRequestDTO FILTER = FilterRequestDTO.builder().key("nome").build();

    private ContextDefinition<TestDTO> definition;
    private TestContextProvider provider;
    private TestEntity entity;
    private TestDTO dto;

    @BeforeEach
    void setUp() {
        definition = ContextDefinition.<TestDTO>builder()
            .filter(FILTER)
            .extractor(TestDTO::getNome)
            .build();
        provider = new TestContextProvider(repository, mapper, searchRequestMapper, List.of(definition));
        entity = new TestEntity();
        entity.setId(1L);
        dto = new TestDTO();
        dto.setNome("extraido");
    }

    @Test
    @DisplayName("fromFilter retorna a definição que corresponde ao filtro")
    void fromFilter() {
        assertThat(provider.fromFilter(FILTER)).isSameAs(definition);
    }

    @Test
    @DisplayName("fromFilter retorna null quando nenhuma definição corresponde")
    void fromFilterSemCorrespondencia() {
        assertThat(provider.fromFilter(FilterRequestDTO.builder().key("outro").build())).isNull();
    }

    @Test
    @DisplayName("getContextValues busca, mapeia e extrai os valores do contexto")
    void getContextValues() {
        SearchRequestDTO request = SearchRequestDTO.builder()
            .context(List.of(FILTER))
            .page(0)
            .size(10)
            .build();
        when(searchRequestMapper.toModel(any(SearchRequestDTO.class)))
            .thenReturn(SearchRequest.builder().page(0).size(10).build());
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);

        Page<?> result = provider.getContextValues(request);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst()).isEqualTo("extraido");
    }

    @Test
    @DisplayName("getContextValues sem filtro de contexto lança ServiceException")
    void getContextValuesSemContexto() {
        SearchRequestDTO request = SearchRequestDTO.builder().build();

        assertThatThrownBy(() -> provider.getContextValues(request))
            .isInstanceOf(ServiceException.class);
    }
}
