package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.log.operation.LogOperationRepository;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.security.service.log.operation.LogOperationServiceConfig;
import com.ia.core.security.service.log.operation.UserDetailsKeys;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.util.JsonUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para os handlers concretos de {@link LogOperation}.
 * <p>
 * Cobre a delegação para {@link LogOperationService#log(LogOperationDTO)} e
 * {@link LogOperationService#logRead(LogOperationDTO)} e a gravação efetiva do
 * {@link LogOperation} (serviço real, repositório/mapper mockados) para INSERT,
 * UPDATE e DELETE.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class LogOperationHandlersTest {

    @Mock
    private LogOperationService logOperationService;

    private AuditHandlerChain chain;

    @BeforeEach
    void setUp() {
        chain = newChain(logOperationService);
    }

    private static AuditHandlerChain newChain(LogOperationService service) {
        AuditHandlerChain result = new AuditHandlerChain();
        new LogOperationSaveHandler(service, result);
        new LogOperationDeleteHandler(service, result);
        new LogOperationReadHandler(service, result);
        new LogOperationListHandler(service, result);
        return result;
    }

    static class PessoaDTO implements DTO<Long> {
        private String nome = "Maria";

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    private AuditContext<PessoaDTO> contexto() {
        AuditContext<PessoaDTO> context = new AuditContext<>();
        context.setEntityType("Pessoa");
        context.setEntityId(7L);
        context.setOperationType(OperationEnum.CREATE);
        context.setNewValue(new PessoaDTO());
        return context;
    }

    @Test
    void handle_comValorParaLogar_deveDelegarEDefinirLogOperationId() {
        AuditContext<PessoaDTO> context = contexto();
        LogOperationDTO saved = LogOperationDTO.builder().id(42L).build();
        when(logOperationService.log(any(LogOperationDTO.class))).thenReturn(saved);

        boolean result = chain.execute(context);

        assertThat(result).isTrue();
        assertThat(context.getLogOperationId()).isEqualTo(42L);
        verify(logOperationService).log(any(LogOperationDTO.class));
    }

    @Test
    void handle_semValorParaLogar_naoDeveDelegar() {
        AuditContext<PessoaDTO> context = new AuditContext<>();

        boolean result = chain.execute(context);

        assertThat(result).isTrue();
        verify(logOperationService, never()).log(any(LogOperationDTO.class));
    }

    @Test
    void handle_logNulo_naoDeveDefinirLogOperationId() {
        AuditContext<PessoaDTO> context = contexto();
        when(logOperationService.log(any(LogOperationDTO.class))).thenReturn(null);

        chain.execute(context);

        assertThat(context.getLogOperationId()).isNull();
    }

    /**
     * Exercita o serviço real de LogOperation sobre infraestrutura mockada,
     * verificando o DTO que chega ao mapper (ou seja, o log que seria persistido).
     */
    @Nested
    class GravacaoDoLog {

        private LogOperationRepository repository;
        private BaseEntityMapper<LogOperation, LogOperationDTO> mapper;
        private AuditHandlerChain realChain;

        @SuppressWarnings("unchecked")
        @BeforeEach
        void setUp() {
            repository = mock(LogOperationRepository.class);
            mapper = (BaseEntityMapper<LogOperation, LogOperationDTO>) mock(BaseEntityMapper.class);
            Translator translator = mock(Translator.class);
            LogOperationServiceConfig config = mock(LogOperationServiceConfig.class);
            when(config.getRepository()).thenReturn(repository);
            when(config.getMapper()).thenReturn(mapper);
            when(config.getTranslator()).thenReturn(translator);
            lenient().when(config.getSearchRequestMapper()).thenReturn(mock(SearchRequestMapper.class));
            lenient().when(config.getValidators()).thenReturn(List.of());
            realChain = newChain(new LogOperationService(config));
        }

        private LogOperationDTO captureSavedDto() {
            ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
            verify(mapper).toModel(captor.capture());
            return captor.getValue();
        }

        private void givenPersistencia() {
            when(mapper.toModel(any(LogOperationDTO.class))).thenReturn(new LogOperation());
            when(repository.save(any(LogOperation.class))).thenReturn(new LogOperation());
            when(mapper.toDTO(any(LogOperation.class))).thenReturn(LogOperationDTO.builder().id(99L).build());
        }

        @Test
        void insert_deveGravarLogComNewValueJson() throws Exception {
            givenPersistencia();
            AuditContext<PessoaDTO> context = contexto();
            context.setOperationType(OperationEnum.CREATE);
            context.setUserCode("COD-USER");
            context.setUserName("Nome USER");
            LocalDateTime timestamp = LocalDateTime.of(2026, 12, 18, 10, 0);
            context.setTimestamp(timestamp);

            realChain.execute(context);

            LogOperationDTO saved = captureSavedDto();
            assertThat(saved.getOperation()).isEqualTo(OperationEnum.CREATE);
            assertThat(saved.getType()).isEqualTo("Pessoa");
            assertThat(saved.getValueId()).isEqualTo(7L);
            assertThat(saved.getNewValue()).isEqualTo(JsonUtil.toJson(context.getNewValue()));
            assertThat(saved.getOldValue()).isNull();
            assertThat(saved.getUserCode()).isNotNull().isEqualTo("COD-USER");
            assertThat(saved.getUserName()).isNotNull().isEqualTo("Nome USER");
            assertThat(saved.getDateTimeOperation()).isEqualTo(timestamp);
            assertThat(context.getLogOperationId()).isEqualTo(99L);
        }

        @Test
        void insertPadronizado_deveMapearParaCreate() {
            givenPersistencia();
            AuditContext<PessoaDTO> context = contexto();
            context.setOperationType(() -> com.ia.core.model.operation.OperationType.INSERT);
            context.setUserCode("COD-USER");
            context.setUserName("Nome USER");

            realChain.execute(context);

            assertThat(captureSavedDto().getOperation()).isEqualTo(OperationEnum.CREATE);
        }

        @Test
        void userDetailsConsumer_devePreencherUsuarioECodigoDoLogGravado() {
            givenPersistencia();
            DefaultContextBuilder contextBuilder = new DefaultContextBuilder();
            contextBuilder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
                map.put(userCodeLabel, "COD-CONSUMER");
                map.put(userNameLabel, "Nome CONSUMER");
            });

            AuditContext<PessoaDTO> context = contextBuilder
                .oldValue(null)
                .newValue(new PessoaDTO())
                .entityType("Pessoa")
                .entityId(7L)
                .operation(OperationEnum.CREATE)
                .build();

            // O consumer popula o mapa de detalhes do contexto...
            assertThat(context.getUserDetails())
                .containsEntry(UserDetailsKeys.USER_CODE_PARAMETER, "COD-CONSUMER")
                .containsEntry(UserDetailsKeys.USER_NAME_PARAMETER, "Nome CONSUMER");
            // ...e o handler captura esses valores ao gravar o log
            realChain.execute(context);

            LogOperationDTO saved = captureSavedDto();
            assertThat(saved.getUserCode()).isEqualTo("COD-CONSUMER");
            assertThat(saved.getUserName()).isEqualTo("Nome CONSUMER");
        }

        @Test
        void update_deveGravarLogComOldENewValueJson() throws Exception {
            givenPersistencia();
            AuditContext<PessoaDTO> context = new AuditContext<>();
            PessoaDTO antigo = new PessoaDTO();
            PessoaDTO novo = new PessoaDTO();
            context.setOldValue(antigo);
            context.setNewValue(novo);
            context.setOperationType(OperationEnum.UPDATE);
            context.setEntityType("Pessoa");
            context.setEntityId(7L);
            context.setUserCode("COD-USER");
            context.setUserName("Nome USER");

            realChain.execute(context);

            LogOperationDTO saved = captureSavedDto();
            assertThat(saved.getOperation()).isEqualTo(OperationEnum.UPDATE);
            assertThat(saved.getOldValue()).isEqualTo(JsonUtil.toJson(antigo));
            assertThat(saved.getNewValue()).isEqualTo(JsonUtil.toJson(novo));
            assertThat(saved.getUserName()).isNotNull();
            assertThat(saved.getUserCode()).isNotNull();
        }

        @Test
        void delete_deveGravarLogComOldValueJson() throws Exception {
            givenPersistencia();
            AuditContext<PessoaDTO> context = new AuditContext<>();
            PessoaDTO excluido = new PessoaDTO();
            context.setOldValue(excluido);
            context.setOperationType(OperationEnum.DELETE);
            context.setEntityType("Pessoa");
            context.setEntityId(7L);
            context.setUserCode("COD-USER");
            context.setUserName("Nome USER");

            realChain.execute(context);

            LogOperationDTO saved = captureSavedDto();
            assertThat(saved.getOperation()).isEqualTo(OperationEnum.DELETE);
            assertThat(saved.getOldValue()).isEqualTo(JsonUtil.toJson(excluido));
            assertThat(saved.getNewValue()).isNull();
            assertThat(saved.getUserName()).isNotNull();
            assertThat(saved.getUserCode()).isNotNull();
        }

        @Test
        void semValorAuditado_naoDeveGravar() {
            boolean result = realChain.execute(new AuditContext<>());

            assertThat(result).isTrue();
            verify(repository, never()).save(any());
        }

        @Test
        void semUserName_naoDeveGravar() {
            AuditContext<PessoaDTO> context = contexto();
            context.setOperationType(OperationEnum.CREATE);
            context.setUserCode("COD-USER");

            assertThatThrownBy(() -> realChain.execute(context))
                .isInstanceOf(ServiceException.class);
            verify(repository, never()).save(any());
        }

        @Test
        void semUserCode_naoDeveGravar() {
            AuditContext<PessoaDTO> context = contexto();
            context.setOperationType(OperationEnum.CREATE);
            context.setUserName("Nome USER");

            assertThatThrownBy(() -> realChain.execute(context))
                .isInstanceOf(ServiceException.class);
            verify(repository, never()).save(any());
        }
    }
}
