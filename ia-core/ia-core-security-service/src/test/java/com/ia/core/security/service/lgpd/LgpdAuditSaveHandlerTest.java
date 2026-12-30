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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link LgpdAuditSaveHandler}: construção do
 * {@link LgpdAuditAccessDTO} a partir do {@link AuditContext} e delegação da
 * persistência a {@link LgpdAuditService#log(LgpdAuditAccessDTO)}.
 */
@ExtendWith(MockitoExtension.class)
class LgpdAuditSaveHandlerTest {

    @Mock
    private LgpdAuditService lgpdAuditService;

    private LgpdAuditSaveHandler handler;

    @BeforeEach
    void setUp() {
        // chain null: exercita handle() isoladamente, sem auto-registro
        handler = new LgpdAuditSaveHandler(lgpdAuditService, null);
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
        AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
        context.setNewValue(new ComBaseLegalAnotadaDTO());
        LgpdAuditAccessDTO saved = LgpdAuditAccessDTO.builder().userId("user-123").build();
        when(lgpdAuditService.log(any(LgpdAuditAccessDTO.class))).thenReturn(saved);

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.isPersonalDataProcessing()).isTrue();
        assertThat(context.isLgpdProcessed()).isTrue();
        verify(lgpdAuditService).log(any(LgpdAuditAccessDTO.class));
    }

    @Test
    void handle_semTratamentoDeDadoPessoal_naoDeveMarcarContexto() {
        AuditContext<PessoaDTO> context = contexto();

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.isPersonalDataProcessing()).isFalse();
        assertThat(context.isLgpdProcessed()).isFalse();
        verifyNoInteractions(lgpdAuditService);
    }

    @Test
    void handle_operacaoRead_naoDeveSerProcessado() {
        AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
        context.setNewValue(new ComBaseLegalAnotadaDTO());
        context.setOperationType(OperationEnum.READ);

        assertThat(handler.handle(context)).isTrue();
        verifyNoInteractions(lgpdAuditService);
    }

    /**
     * Exercita o serviço real de LGPD sobre infraestrutura mockada, verificando
     * o DTO que chega ao mapper.
     */
    @Nested
    class GravacaoDoRegistroLgpd {

        private com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort repository;
        private BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO> mapper;
        private LgpdAuditSaveHandler realHandler;

        @SuppressWarnings("unchecked")
        @BeforeEach
        void setUp() {
            repository = mock(com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort.class);
            mapper = (BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO>) mock(BaseEntityMapper.class);
            Translator translator = mock(Translator.class);
            lenient().when(translator.getTranslation(org.mockito.ArgumentMatchers.anyString(), any(Object[].class))).thenReturn("mensagem");
            LgpdAuditServiceConfig config = mock(LgpdAuditServiceConfig.class);
            when(config.getRepository()).thenReturn(repository);
            when(config.getMapper()).thenReturn(mapper);
            when(config.getTranslator()).thenReturn(translator);
            lenient().when(config.getValidators()).thenReturn(List.of());
            realHandler = new LgpdAuditSaveHandler(new LgpdAuditService(config), null);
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
            context.setUserCode("user-123");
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
            context.setUserCode("user-123");
            context.setOperationType(OperationEnum.CREATE);

            assertThatThrownBy(() -> realHandler.handle(context))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB error");
        }
    }
}
