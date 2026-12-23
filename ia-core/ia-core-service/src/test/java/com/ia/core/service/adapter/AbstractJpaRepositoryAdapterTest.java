package com.ia.core.service.adapter;

import com.ia.core.model.BaseEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes para {@link AbstractJpaRepositoryAdapter}.
 *
 * @author Israel Araújo
 */
@DisplayName("AbstractJpaRepositoryAdapter")
class AbstractJpaRepositoryAdapterTest {

    interface TestRepository
        extends JpaRepository<TestEntity, Long>, JpaSpecificationExecutor<TestEntity> {
    }


    private TestRepository jpaRepository;
    private TestAdapter adapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        jpaRepository = mock(TestRepository.class);
        adapter = new TestAdapter(jpaRepository);
    }

    @Test
    @DisplayName("Deve expor o repositório JPA subjacente")
    void deveExporRepositorioJpa() {
        assertThat(adapter.getJpaRepository()).isSameAs(jpaRepository);
    }

    @Nested
    @DisplayName("findAll")
    class TestesFindAll {

        @Test
        @DisplayName("Deve delegar para o repositório JPA")
        void deveDelegarParaRepositorio() {
            List<TestEntity> entities = List.of(new TestEntity());
            when(jpaRepository.findAll()).thenReturn(entities);

            assertThat(adapter.findAll()).isSameAs(entities);
        }
    }

    @Nested
    @DisplayName("findById")
    class TestesFindById {

        @Test
        @DisplayName("Deve delegar para o repositório JPA")
        void deveDelegarParaRepositorio() {
            TestEntity entity = new TestEntity();
            when(jpaRepository.findById(1L)).thenReturn(Optional.of(entity));

            assertThat(adapter.findById(1L)).contains(entity);
        }
    }

    @Nested
    @DisplayName("save")
    class TestesSave {

        @Test
        @DisplayName("Deve delegar para o repositório JPA")
        void deveDelegarParaRepositorio() {
            TestEntity entity = new TestEntity();
            when(jpaRepository.save(entity)).thenReturn(entity);

            assertThat(adapter.save(entity)).isSameAs(entity);
        }
    }

    @Nested
    @DisplayName("deleteById")
    class TestesDeleteById {

        @Test
        @DisplayName("Deve delegar para o repositório JPA")
        void deveDelegarParaRepositorio() {
            adapter.deleteById(1L);

            verify(jpaRepository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("existsById")
    class TestesExistsById {

        @Test
        @DisplayName("Deve delegar para o repositório JPA")
        void deveDelegarParaRepositorio() {
            when(jpaRepository.existsById(1L)).thenReturn(true);

            assertThat(adapter.existsById(1L)).isTrue();
        }
    }

    @Nested
    @DisplayName("count")
    class TestesCount {

        @Test
        @DisplayName("Deve delegar para o repositório JPA")
        void deveDelegarParaRepositorio() {
            when(jpaRepository.count()).thenReturn(3L);

            assertThat(adapter.count()).isEqualTo(3L);
        }
    }

    static class TestAdapter extends AbstractJpaRepositoryAdapter<TestEntity, TestRepository> {

        TestAdapter(TestRepository jpaRepository) {
            super(jpaRepository);
        }
    }

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }
}
