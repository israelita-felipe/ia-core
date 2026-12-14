package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.LgpdAuditAccess.OperationType;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.event.CrudOperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link LgpdAuditHandler} (TC-LGPD-002 / UC-077).
 * <p>
 * Cenários:
 * <ol>
 *   <li>DTO LGPD → grava somente {@link LgpdAuditAccess} correlacionado ao
 *       {@code logOperationId} já presente no contexto (sem novo log genérico)</li>
 *   <li>DTO não-LGPD → nenhuma escrita LGPD</li>
 *   <li>Falha no repositório → exceção propagada (rollback conjunto da transação de escrita)</li>
 * </ol>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class LgpdAuditHandlerTest {

    @Mock
    private LgpdAuditAccessRepository lgpdAuditAccessRepository;

    private LgpdAuditHandler handler;

    @BeforeEach
    void setUp() {
        // chain null: exercita handle() isoladamente, sem auto-registro
        handler = new LgpdAuditHandler(lgpdAuditAccessRepository, null);
    }

    static class PessoaDTO implements DTO<Long> {
        @LgpdPersonalData
        private String cpf;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class SemDadoPessoalDTO implements DTO<Long> {
        private String codigo;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class ComBaseLegalAnotadaDTO implements DTO<Long> {
        @LgpdPersonalData
        @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
        private String email;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    private AuditContext<PessoaDTO> contextoLgpd() {
        AuditContext<PessoaDTO> context = new AuditContext<>();
        context.setDto(new PessoaDTO());
        context.setUserName("admin");
        context.setUserCode("admin");
        context.setUserId("user-123");
        context.setEntityType("Pessoa");
        context.setEntityId(7L);
        context.setOperationType(CrudOperationType.CREATED);
        context.setLogOperationId(42L);
        return context;
    }

    @Test
    void handle_dtoLgpd_deveSalvarApenasLgpdCorrelacionadoAoLogOperationExistente() {
        AuditContext<PessoaDTO> context = contextoLgpd();

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.isPersonalDataProcessing()).isTrue();
        assertThat(context.getLogOperationId()).isEqualTo(42L);
        ArgumentCaptor<LgpdAuditAccess> captor = ArgumentCaptor.forClass(LgpdAuditAccess.class);
        verify(lgpdAuditAccessRepository).save(captor.capture());
        LgpdAuditAccess saved = captor.getValue();
        assertThat(saved.getLogOperationId()).isEqualTo(42L);
        assertThat(saved.getOperacao()).isEqualTo(OperationType.CREATE);
        assertThat(saved.getUserId()).isEqualTo("user-123");
    }

    @Test
    void handle_dtoSemAnotacaoLgpd_naoDeveEscreverLgpd() {
        AuditContext<SemDadoPessoalDTO> context = new AuditContext<>();
        context.setDto(new SemDadoPessoalDTO());
        context.setOperationType(CrudOperationType.UPDATED);
        context.setLogOperationId(42L);

        boolean result = handler.handle(context);

        assertThat(result).isTrue();
        assertThat(context.isPersonalDataProcessing()).isFalse();
        verify(lgpdAuditAccessRepository, never()).save(any());
    }

    @Test
    void handle_falhaNoRepositorio_devePropagarExcecaoParaRollbackConjunto() {
        when(lgpdAuditAccessRepository.save(any(LgpdAuditAccess.class)))
            .thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> handler.handle(contextoLgpd()))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("DB error");
    }

    @Test
    void handle_dtoComLgpdLegalBasis_deveUsarBaseLegalAnotada() {
        AuditContext<ComBaseLegalAnotadaDTO> context = new AuditContext<>();
        ComBaseLegalAnotadaDTO dto = new ComBaseLegalAnotadaDTO();
        context.setDto(dto);
        context.setUserId("user-123");
        context.setOperationType(CrudOperationType.CREATED);
        context.setLogOperationId(7L);

        handler.handle(context);

        ArgumentCaptor<LgpdAuditAccess> captor = ArgumentCaptor.forClass(LgpdAuditAccess.class);
        verify(lgpdAuditAccessRepository).save(captor.capture());
        assertThat(captor.getValue().getLegalBasis()).isEqualTo("CONSENT");
    }

    @Test
    void handle_semUserId_deveDerivarDoMapaDeDetalhesDoUsuario() {
        AuditContext<PessoaDTO> context = contextoLgpd();
        context.setUserId(null);
        context.getUserDetails().put(LogOperationService.USER_CODE_PARAMETER, "codigo-do-mapa");

        handler.handle(context);

        ArgumentCaptor<LgpdAuditAccess> captor = ArgumentCaptor.forClass(LgpdAuditAccess.class);
        verify(lgpdAuditAccessRepository).save(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo("codigo-do-mapa");
    }
}
