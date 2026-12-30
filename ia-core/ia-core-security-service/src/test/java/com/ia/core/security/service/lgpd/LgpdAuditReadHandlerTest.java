package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.functionality.OperationEnum;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.service.dto.DTO;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link LgpdAuditReadHandler}: guarda anti-duplicação
 * de leitura e delegação da persistência a
 * {@link LgpdReadAuditService#logRead(LgpdAuditAccessDTO)}.
 */
@ExtendWith(MockitoExtension.class)
class LgpdAuditReadHandlerTest {

    @Mock
    private LgpdAuditService lgpdAuditService;

    @Mock
    private LgpdReadAuditService lgpdReadAuditService;

    private LgpdAuditReadHandler handler;

    static class ComBaseLegalAnotadaDTO implements DTO<Long> {
        @LgpdPersonalData
        @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
        private String email = "maria@exemplo.com";

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    @BeforeEach
    void setUp() {
        handler = new LgpdAuditReadHandler(lgpdAuditService, lgpdReadAuditService, null);
    }

    private AuditContext<ComBaseLegalAnotadaDTO> contextoRead() {
        AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
        context.setOperationType(OperationEnum.READ);
        context.setLogOperationId(99L);
        return context;
    }

    @Test
    void readComEntityTypeAnotado_deveDelegarALgpdReadAuditService() {
        AuditContext<ComBaseLegalAnotadaDTO> context = contextoRead();
        context.setEntityType(ComBaseLegalAnotadaDTO.class.getCanonicalName());
        LgpdAuditAccessDTO saved = LgpdAuditAccessDTO.builder().userId("user-123").build();
        when(lgpdReadAuditService.logRead(any(LgpdAuditAccessDTO.class))).thenReturn(saved);

        assertThat(handler.handle(context)).isTrue();
        assertThat(context.isPersonalDataProcessing()).isTrue();
        assertThat(context.isLgpdProcessed()).isTrue();
        verify(lgpdReadAuditService).logRead(any(LgpdAuditAccessDTO.class));
    }

    @Test
    void readComNewValueNaoNulo_deveIgnorarParaEvitarDuplicacao() {
        AuditContext<ComBaseLegalAnotadaDTO> context = contextoRead();
        context.setNewValue(new ComBaseLegalAnotadaDTO());

        assertThat(handler.handle(context)).isTrue();
        assertThat(context.isLgpdProcessed()).isFalse();
        verifyNoInteractions(lgpdReadAuditService, lgpdAuditService);
    }

    @Test
    void escrita_naoDeveSerProcessada() {
        AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
        context.setNewValue(new ComBaseLegalAnotadaDTO());
        context.setOperationType(OperationEnum.CREATE);

        assertThat(handler.handle(context)).isTrue();
        verifyNoInteractions(lgpdReadAuditService, lgpdAuditService);
    }
}
