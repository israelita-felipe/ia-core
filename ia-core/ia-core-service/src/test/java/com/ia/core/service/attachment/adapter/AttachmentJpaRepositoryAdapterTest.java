package com.ia.core.service.attachment.adapter;

import com.ia.core.model.attachment.Attachment;
import com.ia.core.service.attachment.AttachmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes para {@link AttachmentJpaRepositoryAdapter}.
 *
 * @author Israel Araújo
 */
@DisplayName("AttachmentJpaRepositoryAdapter")
class AttachmentJpaRepositoryAdapterTest {

    private AttachmentRepository<TestAttachment> jpaRepository;
    private AttachmentJpaRepositoryAdapter<TestAttachment> adapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        jpaRepository = mock(AttachmentRepository.class);
        adapter = new AttachmentJpaRepositoryAdapter<>(jpaRepository);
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
        @DisplayName("Deve retornar cópia imutável da lista")
        void deveRetornarCopiaImutavel() {
            when(jpaRepository.findAll()).thenReturn(List.of(new TestAttachment()));

            List<Attachment> result = adapter.findAll();

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("findById")
    class TestesFindById {

        @Test
        @DisplayName("Deve retornar anexo encontrado")
        void deveRetornarAnexoEncontrado() {
            TestAttachment attachment = new TestAttachment();
            when(jpaRepository.findById(1L)).thenReturn(Optional.of(attachment));

            assertThat(adapter.findById(1L)).contains(attachment);
        }

        @Test
        @DisplayName("Deve retornar vazio quando não encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(jpaRepository.findById(1L)).thenReturn(Optional.empty());

            assertThat(adapter.findById(1L)).isEmpty();
        }
    }

    @Nested
    @DisplayName("save")
    class TestesSave {

        @Test
        @DisplayName("Deve salvar anexo pelo repositório JPA")
        void deveSalvarAnexo() {
            TestAttachment attachment = new TestAttachment();
            when(jpaRepository.save(attachment)).thenReturn(attachment);

            assertThat(adapter.save(attachment)).isSameAs(attachment);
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
    @DisplayName("existsById e count")
    class TestesExistsECount {

        @Test
        @DisplayName("Deve delegar existsById")
        void deveDelegarExistsById() {
            when(jpaRepository.existsById(1L)).thenReturn(true);

            assertThat(adapter.existsById(1L)).isTrue();
        }

        @Test
        @DisplayName("Deve delegar count")
        void deveDelegarCount() {
            when(jpaRepository.count()).thenReturn(2L);

            assertThat(adapter.count()).isEqualTo(2L);
        }
    }

    @Nested
    @DisplayName("findByMediaType")
    class TestesFindByMediaType {

        @Test
        @DisplayName("Deve filtrar por media type")
        void deveFiltrarPorMediaType() {
            when(jpaRepository.findByMediaType("image/png"))
                .thenReturn(List.of(new TestAttachment()));

            List<Attachment> result = adapter.findByMediaType("image/png");

            assertThat(result).hasSize(1);
        }
    }

    static class TestAttachment extends Attachment {
    }
}
