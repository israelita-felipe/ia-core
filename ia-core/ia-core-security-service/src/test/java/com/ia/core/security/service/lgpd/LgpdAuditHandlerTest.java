package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.log.operation.UserDetailsKeys;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link LgpdAuditHandler}.
 * <p>
 * Cobre a delegação para {@link LgpdAuditService#log(AuditContext)} e a
 * gravação efetiva do registro LGPD (serviço real, repositório/mapper
 * mockados), incluindo correlação com {@code logOperationId}.
 */
@ExtendWith(MockitoExtension.class)
class LgpdAuditHandlerTest {

    @Mock
    private LgpdAuditService lgpdAuditService;

    private LgpdAuditHandler handler;

    @BeforeEach
    void setUp() {
        // chain null: exercita handle() isoladamente, sem auto-registro
        handler = new LgpdAuditHandler(lgpdAuditService, null);
    }

    static class PessoaDTO implements DTO<Long> {
        private String nome = "Maria";

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class ComBaseLegalAnotadaDTO implements DTO<Long> {
        @LgpdPersonalData
        @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
        private String email = "maria@exemplo.com";

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    private AuditContext<PessoaDTO> contexto() {
        AuditContext<PessoaDTO> context = new AuditContext<>();
        context.setNewValue(new PessoaDTO());
        return context;
    }

    @Test
    void handle_registroPersistido_deveMarcarContextoEDelegar() {
        AuditContext<PessoaDTO> context = contexto();
        when(lgpdAuditService.log(context)).thenReturn(new LgpdAuditAccessDTO());

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.isPersonalDataProcessing()).isTrue();
        assertThat(context.isLgpdProcessed()).isTrue();
        verify(lgpdAuditService).log(context);
    }

    @Test
    void handle_semTratamentoDeDadoPessoal_naoDeveMarcarContexto() {
        AuditContext<PessoaDTO> context = contexto();
        when(lgpdAuditService.log(context)).thenReturn(null);

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.isPersonalDataProcessing()).isFalse();
        assertThat(context.isLgpdProcessed()).isFalse();
        verify(lgpdAuditService).log(context);
    }

    @Test
    void handleIfPersonalData_deveMontarContextoEDelegar() {
        PessoaDTO dto = new PessoaDTO();

        Long result = handler.handleIfPersonalData(dto, "Pessoa", 7L,
            OperationEnum.CREATE, "dados", "CONSENT", "ctx", "127.0.0.1");

        assertThat(result).isNull();
        ArgumentCaptor<AuditContext> captor = ArgumentCaptor.forClass(AuditContext.class);
        verify(lgpdAuditService).log(captor.capture());
        AuditContext<?> context = captor.getValue();
        assertThat(context.getNewValue()).isEqualTo(dto);
        assertThat(context.getEntityType()).isEqualTo("Pessoa");
        assertThat(context.getEntityId()).isEqualTo(7L);
        assertThat(context.getOperationType()).isEqualTo(OperationEnum.CREATE);
        assertThat(context.getLegalBasis()).isEqualTo("CONSENT");
        assertThat(context.getExecutionContext()).isEqualTo("ctx");
        assertThat(context.getSourceIp()).isEqualTo("127.0.0.1");
    }

    @Test
    void handleIfPersonalData_comValorNaoSerializavel_naoDeveDelegar() {
        Long result = handler.handleIfPersonalData(new Object(), "Pessoa", 7L,
            OperationEnum.CREATE, "dados", "CONSENT", "ctx", "127.0.0.1");

        assertThat(result).isNull();
        verify(lgpdAuditService, never()).log(any(AuditContext.class));
    }

    /**
     * Exercita o serviço real de LGPD sobre infraestrutura mockada,
     * verificando o DTO que chega ao mapper (ou seja, o registro que seria
     * persistido em LGPD_AUDIT_ACCESS).
     */
    @Nested
    class GravacaoDoRegistroLgpd {

        private com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort repository;
        private BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO> mapper;
        private LgpdAuditHandler realHandler;

        @SuppressWarnings("unchecked")
        @BeforeEach
        void setUp() {
            repository = mock(com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort.class);
            mapper = (BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO>) mock(BaseEntityMapper.class);
            Translator translator = mock(Translator.class);
            LgpdAuditServiceConfig config = mock(LgpdAuditServiceConfig.class);
            when(config.getRepository()).thenReturn(repository);
            when(config.getMapper()).thenReturn(mapper);
            when(config.getTranslator()).thenReturn(translator);
            lenient().when(config.getValidators()).thenReturn(List.of());
            realHandler = new LgpdAuditHandler(new LgpdAuditService(config), null);
        }

        private LgpdAuditAccessDTO captureSavedDto() {
            ArgumentCaptor<LgpdAuditAccessDTO> captor =
                ArgumentCaptor.forClass(LgpdAuditAccessDTO.class);
            verify(mapper).toModel(captor.capture());
            return captor.getValue();
        }

        private void givenPersistencia() {
            when(mapper.toModel(any(LgpdAuditAccessDTO.class))).thenReturn(new LgpdAuditAccess());
            when(repository.save(any(LgpdAuditAccess.class))).thenReturn(new LgpdAuditAccess());
            when(mapper.toDTO(any(LgpdAuditAccess.class))).thenReturn(new LgpdAuditAccessDTO());
        }

        @Test
        void dtoAnotado_deveGravarRegistroCorrelacionado() {
            givenPersistencia();
            LocalDateTime timestamp = LocalDateTime.of(2026, 12, 19, 9, 30);
            AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
            context.setNewValue(new ComBaseLegalAnotadaDTO());
            context.setUserId("user-123");
            context.setLogOperationId(42L);
            context.setOperationType(OperationEnum.CREATE);
            context.setTimestamp(timestamp);

            realHandler.handle(context);

            LgpdAuditAccessDTO saved = captureSavedDto();
            assertThat(saved.getUserId()).isEqualTo("user-123");
            assertThat(saved.getOperacao()).isEqualTo(LgpdAuditAccess.OperationType.CREATE);
            assertThat(saved.getLegalBasis()).isEqualTo("CONSENT");
            assertThat(saved.getLogOperationId()).isEqualTo(42L);
            assertThat(saved.getOperationTimestamp()).isEqualTo(timestamp);
            assertThat(saved.getDataAffected()).isEqualTo("ComBaseLegalAnotadaDTO");
            assertThat(saved.getExecutionContext()).isEqualTo("CrudSecuredBaseService");
            assertThat(context.isPersonalDataProcessing()).isTrue();
            assertThat(context.isLgpdProcessed()).isTrue();
        }

        @Test
        void dtoSemAnotacao_naoDeveGravar() {
            AuditContext<PessoaDTO> context = contexto();

            boolean result = realHandler.handle(context);

            assertThat(result).isTrue();
            assertThat(context.isLgpdProcessed()).isFalse();
            verifyNoInteractions(repository);
        }

        @Test
        void semUserId_deveUsarCodigoDoMapaDeDetalhes() {
            givenPersistencia();
            AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
            context.setNewValue(new ComBaseLegalAnotadaDTO());
            context.setOperationType(OperationEnum.CREATE);
            context.getUserDetails().put(UserDetailsKeys.USER_CODE_PARAMETER, "codigo-do-mapa");

            realHandler.handle(context);

            assertThat(captureSavedDto().getUserId()).isEqualTo("codigo-do-mapa");
        }

        @Test
        void falhaDoRepositorio_devePropagarExcecao() {
            when(mapper.toModel(any(LgpdAuditAccessDTO.class))).thenReturn(new LgpdAuditAccess());
            when(repository.save(any(LgpdAuditAccess.class)))
                .thenThrow(new RuntimeException("DB error"));
            AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
            context.setNewValue(new ComBaseLegalAnotadaDTO());
            context.setUserId("user-123");
            context.setOperationType(OperationEnum.CREATE);

            assertThatThrownBy(() -> realHandler.handle(context))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB error");
        }
    }
}
