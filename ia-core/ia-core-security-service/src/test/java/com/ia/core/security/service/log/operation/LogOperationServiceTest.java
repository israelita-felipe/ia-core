package com.ia.core.security.service.log.operation;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.lgpd.AuditContext;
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
 * Testes de {@link LogOperationService}: serialização, gravação a partir de um
 * {@link AuditContext} e mapeamento do tipo de operação.
 *
 * @author Israel Araújo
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
    @DisplayName("toJson serializa o DTO")
    void toJson() throws java.io.IOException {
        String json = service.toJson(dtoCompleto());

        assertThat(json).contains("\"userCode\":\"COD\"").contains("\"type\":\"Tipo\"");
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
    @DisplayName("Contexto nulo é rejeitado")
    void logContextoNulo() {
        assertThatThrownBy(() -> service.log((AuditContext<?>) null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Grava old/newValue, usuário e timestamp do contexto")
    void logContexto() {
        stubSave();
        AuditContext<String> context = new AuditContext<>();
        context.setOldValue("antes");
        context.setNewValue("depois");
        context.setOperationType(() -> OperationType.UPDATE);
        context.setEntityType("Entidade");
        context.setEntityId(5L);
        context.setUserCode("COD");
        context.setUserName("Nome");
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 1, 12, 0);
        context.setTimestamp(timestamp);

        LogOperationDTO result = service.log(context);

        assertThat(result).isSameAs(saved);
        ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
        verify(mapper).toModel(captor.capture());
        assertThat(captor.getValue().getOperation()).isEqualTo(OperationEnum.UPDATE);
        assertThat(captor.getValue().getType()).isEqualTo("Entidade");
        assertThat(captor.getValue().getValueId()).isEqualTo(5L);
        assertThat(captor.getValue().getOldValue()).contains("antes");
        assertThat(captor.getValue().getNewValue()).contains("depois");
        assertThat(captor.getValue().getDateTimeOperation()).isEqualTo(timestamp);
    }

    @Test
    @DisplayName("Contexto sem timestamp usa o instante atual")
    void logContextoSemTimestamp() {
        stubSave();
        AuditContext<String> context = new AuditContext<>();
        context.setNewValue("depois");
        context.setEntityType("Entidade");
        context.setEntityId(5L);
        context.setUserCode("COD");
        context.setUserName("Nome");

        service.log(context);

        ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
        verify(mapper).toModel(captor.capture());
        assertThat(captor.getValue().getDateTimeOperation()).isNotNull();
        assertThat(captor.getValue().getOperation()).isEqualTo(OperationEnum.UPDATE);
    }

    @Test
    @DisplayName("Operação nula mapeia para UPDATE")
    void logContextoOperacaoNula() {
        stubSave();
        AuditContext<String> context = new AuditContext<>();
        context.setNewValue("depois");
        context.setEntityType("Entidade");
        context.setEntityId(5L);
        context.setOperationType(null);
        context.setUserCode("COD");
        context.setUserName("Nome");

        service.log(context);

        ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
        verify(mapper).toModel(captor.capture());
        assertThat(captor.getValue().getOperation()).isEqualTo(OperationEnum.UPDATE);
    }

    @Test
    @DisplayName("Operações padronizadas são mapeadas para o enum técnico")
    void mapeamentoDeOperacoes() {
        stubSave();
        List<OperationType> operacoes = List.of(
            () -> OperationType.INSERT,
            () -> "CREATE",
            () -> "CREATED",
            () -> OperationType.UPDATE,
            () -> "UPDATED",
            () -> OperationType.DELETE,
            () -> "DELETED",
            () -> OperationType.READ,
            () -> "DESCONHECIDA");
        for (OperationType operacao : operacoes) {
            AuditContext<String> context = new AuditContext<>();
            context.setNewValue("valor");
            context.setEntityType("Entidade");
            context.setEntityId(5L);
            context.setOperationType(operacao);
            context.setUserCode("COD");
            context.setUserName("Nome");
            service.log(context);
        }

        ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
        verify(mapper, org.mockito.Mockito.times(operacoes.size())).toModel(captor.capture());
        assertThat(captor.getAllValues()).extracting(LogOperationDTO::getOperation).containsExactly(
            OperationEnum.CREATE, OperationEnum.CREATE, OperationEnum.CREATE,
            OperationEnum.UPDATE, OperationEnum.UPDATE,
            OperationEnum.DELETE, OperationEnum.DELETE,
            OperationEnum.READ, OperationEnum.UPDATE);
    }
}
