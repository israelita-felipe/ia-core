package com.ia.core.security.service.log.operation;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;

/**
 * Testes de {@link LogOperationService}: gravação de {@link LogOperationDTO}
 * e propagação de exceções.
 * <p>
 * O serviço agora expõe apenas {@link #log(LogOperationDTO)} e
 * {@link #logRead(LogOperationDTO)}; a construção do DTO a partir de
 * {@link com.ia.core.security.service.lgpd.AuditContext} é responsabilidade
 * dos handlers da cadeia de auditoria.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LogOperationService")
class LogOperationServiceTest {

    @Mock
    private LogOperationRepositoryPort repository;

    @Mock
    private LogOperationMapper mapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    private LogOperationService service;
    private LogOperation entity;
    private LogOperationDTO saved;

    @BeforeEach
    void setUp() {
        service = new LogOperationService(new LogOperationServiceConfig(
            repository, mapper, searchRequestMapper, translator, List.of()));
        entity = new LogOperation();
        entity.setId(10L);
        saved = LogOperationDTO.builder()
            .userName("Nome")
            .userCode("COD")
            .type("Tipo")
            .valueId(1L)
            .dateTimeOperation(LocalDateTime.now())
            .operation(OperationEnum.CREATE)
            .build();
    }

    private static LogOperationDTO dtoCompleto() {
        return LogOperationDTO.builder()
            .userName("Nome")
            .userCode("COD")
            .type("Tipo")
            .valueId(1L)
            .dateTimeOperation(LocalDateTime.now())
            .operation(OperationEnum.CREATE)
            .build();
    }

    private void stubSave() {
        when(mapper.toModel(any(LogOperationDTO.class))).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(saved);
    }

    @Test
    @DisplayName("Grava o log de um DTO válido")
    void logDto() {
        stubSave();
        LogOperationDTO dto = dtoCompleto();

        LogOperationDTO result = service.log(dto);

        assertThat(result).isSameAs(saved);
        verify(repository).save(entity);
    }

    @Test
    @DisplayName("Falha ao persistir o log propaga exceção")
    void logDtoComFalha() {
        when(mapper.toModel(any(LogOperationDTO.class))).thenReturn(entity);
        when(repository.save(entity)).thenThrow(new IllegalStateException("falha"));

        assertThatThrownBy(() -> service.log(dtoCompleto()))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("DTO nulo é rejeitado")
    void logDtoNulo() {
        assertThatThrownBy(() -> service.log((LogOperationDTO) null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Grava leitura em transação independente (logRead)")
    void logReadDto() {
        stubSave();
        LogOperationDTO dto = LogOperationDTO.builder()
            .userName("Nome")
            .userCode("COD")
            .type("Tipo")
            .valueId(5L)
            .dateTimeOperation(LocalDateTime.of(2026, 1, 1, 12, 0))
            .operation(OperationEnum.READ)
            .newValue("{\"id\":5}")
            .build();

        LogOperationDTO result = service.logRead(dto);

        assertThat(result).isSameAs(saved);
        verify(repository).save(entity);
    }

    @Test
    @DisplayName("Falha ao persistir leitura propaga exceção")
    void logReadDtoComFalha() {
        when(mapper.toModel(any(LogOperationDTO.class))).thenReturn(entity);
        when(repository.save(entity)).thenThrow(new IllegalStateException("falha"));

        assertThatThrownBy(() -> service.logRead(dtoCompleto()))
            .isInstanceOf(RuntimeException.class);
    }
}
