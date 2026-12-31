package com.ia.core.service.attachment;

import com.ia.core.model.attachment.Attachment;
import com.ia.core.service.attachment.dto.AttachmentDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes das operações de escrita, compactação e exclusão de {@link AttachmentService}.
 *
 * @author Israel Araújo
 */
@DisplayName("AttachmentService - operações")
class AttachmentServiceOperationsTest {

    private BaseEntityRepository<TestAttachment> repository;
    private BaseEntityMapper<TestAttachment, TestAttachmentDTO> mapper;
    private AttachmentServiceConfig<TestAttachment, TestAttachmentDTO> config;
    private AttachmentService<TestAttachment, TestAttachmentDTO> service;

    @TempDir
    Path tempDir;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        repository = mock(BaseEntityRepository.class);
        mapper = mock(BaseEntityMapper.class);
        config = new AttachmentServiceConfig<>(
            repository,
            mapper,
            mock(SearchRequestMapper.class),
            mock(Translator.class),
            java.util.List.of());
        service = new AttachmentService<TestAttachment, TestAttachmentDTO>(config) {
            @Override
            protected String getAttachmentDirectory() {
                return tempDir.toString();
            }
        };
    }

    private TestAttachmentDTO dto(Long id, String filename, String content) {
        TestAttachmentDTO dto = new TestAttachmentDTO();
        dto.setId(id);
        dto.setFilename(filename);
        dto.setSize(10L);
        dto.setMediaType("text/plain");
        dto.setContent(content);
        return dto;
    }

    private TestAttachment entity(Long id) {
        TestAttachment entity = new TestAttachment();
        entity.setId(id);
        entity.setFilename("arquivo.txt");
        return entity;
    }

    @Nested
    @DisplayName("save")
    class TestesSave {

        @Test
        @DisplayName("Deve rejeitar DTO null")
        void deveRejeitarDtoNull() {
            assertThatThrownBy(() -> service.save(null))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Deve rejeitar filename null")
        void deveRejeitarFilenameNull() {
            assertThatThrownBy(() -> service.save(dto(null, null, null)))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Deve rejeitar filename em branco")
        void deveRejeitarFilenameEmBranco() {
            assertThatThrownBy(() -> service.save(dto(null, "  ", null)))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("branco");
        }

        @Test
        @DisplayName("Deve rejeitar conteúdo em branco quando marcado como presente")
        void deveRejeitarConteudoEmBranco() {
            assertThatThrownBy(() -> service.save(dto(null, "arquivo.txt", "  ")))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("Conteúdo");
        }

        @Test
        @DisplayName("Deve salvar anexo sem conteúdo sem escrever arquivo")
        void deveSalvarSemConteudo() throws ServiceException {
            TestAttachmentDTO toSave = dto(null, "arquivo.txt", null);
            TestAttachment model = entity(null);
            TestAttachment saved = entity(1L);
            TestAttachmentDTO savedDto = dto(1L, "arquivo.txt", null);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);

            TestAttachmentDTO result = service.save(toSave);

            assertThat(result).isSameAs(savedDto);
            assertThat(service.getFile(1L)).doesNotExist();
        }

        @Test
        @DisplayName("Deve salvar anexo com conteúdo escrevendo arquivo em disco")
        void deveSalvarComConteudo() throws ServiceException, IOException {
            TestAttachmentDTO toSave = dto(null, "arquivo.txt", "conteúdo");
            TestAttachment model = entity(null);
            TestAttachment saved = entity(2L);
            TestAttachmentDTO savedDto = dto(2L, "arquivo.txt", "conteúdo");
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);

            service.save(toSave);

            assertThat(Files.readString(service.getFile(2L).toPath())).isEqualTo("conteúdo");
        }

        @Test
        @DisplayName("Deve lançar exceção quando DTO salvo for null")
        void deveLancarQuandoDtoSalvoNull() {
            TestAttachmentDTO toSave = dto(null, "arquivo.txt", null);
            TestAttachment model = entity(null);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(entity(1L));
            when(mapper.toDTO(entity(1L))).thenReturn(null);

            assertThatThrownBy(() -> service.save(toSave))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("ID");
        }

        @Test
        @DisplayName("Deve converter exceção não verificada do repositório em ServiceException")
        void deveConverterExcecaoNaoVerificadaDoRepositorio() {
            TestAttachmentDTO toSave = dto(null, "arquivo.txt", null);
            TestAttachment model = entity(null);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenThrow(new IllegalStateException("falha no repositório"));

            assertThatThrownBy(() -> service.save(toSave))
                .isInstanceOf(ServiceException.class)
                .hasCauseInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("Deve lançar exceção quando ID do DTO salvo for null")
        void deveLancarQuandoIdSalvoNull() {
            TestAttachmentDTO toSave = dto(null, "arquivo.txt", null);
            TestAttachment model = entity(null);
            TestAttachment saved = entity(null);
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(dto(null, "arquivo.txt", null));

            assertThatThrownBy(() -> service.save(toSave))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("ID");
        }

        @Test
        @DisplayName("Deve lançar ServiceException quando não for possível escrever o arquivo")
        void deveLancarQuandoNaoConseguirEscrever() throws IOException {
            TestAttachmentDTO toSave = dto(null, "arquivo.txt", "conteúdo");
            TestAttachment model = entity(null);
            TestAttachment saved = entity(3L);
            TestAttachmentDTO savedDto = dto(3L, "arquivo.txt", "conteúdo");
            when(mapper.toModel(toSave)).thenReturn(model);
            when(repository.save(model)).thenReturn(saved);
            when(mapper.toDTO(saved)).thenReturn(savedDto);
            // Cria um diretório no caminho do arquivo para forçar IOException na escrita
            Files.createDirectory(service.getFile(3L).toPath());

            assertThatThrownBy(() -> service.save(toSave))
                .isInstanceOf(ServiceException.class)
                .hasCauseInstanceOf(IOException.class);
        }
    }

    @Nested
    @DisplayName("delete")
    class TestesDelete {

        @Test
        @DisplayName("Deve acumular erro de segurança ao deletar arquivo")
        void deveAcumularErroDeSeguranca() throws ServiceException {
            AttachmentService<TestAttachment, TestAttachmentDTO> comFalha =
                new AttachmentService<TestAttachment, TestAttachmentDTO>(config) {
                    @Override
                    protected File getFile(Long id) {
                        throw new SecurityException("sem permissão");
                    }
                };
            TestAttachment model = entity(1L);
            when(repository.findById(1L)).thenReturn(java.util.Optional.of(model));
            when(mapper.toDTO(model)).thenReturn(dto(1L, "arquivo.txt", null));

            assertThatThrownBy(() -> comFalha.delete(1L))
                .isInstanceOf(ServiceException.class);
            verify(repository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("zip e unZip")
    class TestesZip {

        @Test
        @DisplayName("Deve compactar e descompactar conteúdo base64")
        void deveCompactarEDescompactar() throws ServiceException {
            String base64 = Base64.getEncoder().encodeToString("texto".getBytes());
            TestAttachmentDTO dto = dto(1L, "arquivo.txt", base64);

            String compactado = service.zip(dto);
            dto.setContent(compactado);
            String descompactado = service.unZip(dto);

            assertThat(descompactado).isEqualTo(base64);
        }

        @Test
        @DisplayName("Deve lançar ServiceException quando conteúdo não for gzip válido")
        void deveLancarQuandoConteudoInvalido() {
            TestAttachmentDTO dto = dto(1L, "arquivo.txt",
                Base64.getEncoder().encodeToString("não é gzip".getBytes()));

            assertThatThrownBy(() -> service.unZip(dto))
                .isInstanceOf(ServiceException.class);
        }

        @Test
        @DisplayName("Deve rejeitar DTO null ao compactar e descompactar")
        void deveRejeitarDtoNull() {
            assertThatThrownBy(() -> service.zip(null))
                .isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> service.unZip(null))
                .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("getFile")
    class TestesGetFile {

        @Test
        @DisplayName("Deve criar arquivo dentro do diretório configurado")
        void deveCriarArquivoNoDiretorio() {
            File file = service.getFile(10L);

            assertThat(file.getParentFile()).hasToString(tempDir.toString());
            assertThat(file.getName()).isEqualTo("10.att");
        }
    }

    static class TestAttachment extends Attachment {
        private static final long serialVersionUID = 1L;
    }

    static class TestAttachmentDTO extends AttachmentDTO<TestAttachment> {
        private static final long serialVersionUID = 1L;

        @Override
        public TestAttachmentDTO cloneObject() {
            return new TestAttachmentDTO();
        }
    }
}
