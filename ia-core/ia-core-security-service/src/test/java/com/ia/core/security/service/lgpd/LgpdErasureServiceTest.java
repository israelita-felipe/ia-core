package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.LgpdForgettablePayload;
import com.ia.core.security.model.lgpd.LgpdForgettablePayload.ErasureStrategy;
import com.ia.core.security.model.lgpd.LgpdForgettablePayload.ProcessingStatus;
import com.ia.core.security.service.lgpd.port.LgpdForgettablePayloadRepositoryPort;
import com.ia.core.security.service.lgpd.spi.ErasureHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link LgpdErasureService}: coordenação dos handlers de
 * eliminação e atualização do status do payload.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdErasureService")
class LgpdErasureServiceTest {

    @Mock
    private ErasureHandler primeiroHandler;

    @Mock
    private ErasureHandler segundoHandler;

    @Mock
    private LgpdForgettablePayloadRepositoryPort payloadRepository;

    private LgpdErasureService service;

    @BeforeEach
    void setUp() {
        service = new LgpdErasureService(List.of(primeiroHandler, segundoHandler), payloadRepository);
        org.mockito.Mockito.lenient().when(payloadRepository.save(any(LgpdForgettablePayload.class)))
            .thenAnswer(invocation -> {
                LgpdForgettablePayload payload = invocation.getArgument(0);
                if (payload.getId() == null) {
                    payload.setId(10L);
                }
                return payload;
            });
    }

    @Test
    @DisplayName("Primeiro handler que elimina conclui o payload")
    void primeiroHandlerComSucesso() throws Exception {
        doReturn(true).when(primeiroHandler).erase("titular");

        LgpdErasureService.ErasureResult result = service.erase("titular", ErasureStrategy.DELETE, "motivo");

        assertThat(result.success()).isTrue();
        assertThat(result.payloadId()).isEqualTo(10L);
        assertThat(result.strategy()).isEqualTo(ErasureStrategy.DELETE);
        verify(segundoHandler, never()).erase(anyString());
    }

    @Test
    @DisplayName("Handlers que não eliminam deixam o payload como falha")
    void nenhumHandlerComSucesso() throws Exception {
        doReturn(false).when(primeiroHandler).erase("titular");
        doReturn(false).when(segundoHandler).erase("titular");

        LgpdErasureService.ErasureResult result = service.erase("titular", ErasureStrategy.ANONYMIZE, "motivo");

        assertThat(result.success()).isFalse();
        verify(segundoHandler).erase("titular");
    }

    @Test
    @DisplayName("Exceção de um handler não impede a tentativa dos demais")
    void handlerComExcecao() throws Exception {
        doThrow(new ErasureHandler.ErasureHandlerException("falha")).when(primeiroHandler).erase("titular");
        doReturn(true).when(segundoHandler).erase("titular");

        LgpdErasureService.ErasureResult result = service.erase("titular", ErasureStrategy.BLOCK, "motivo");

        assertThat(result.success()).isTrue();
        verify(segundoHandler).erase("titular");
    }

    @Test
    @DisplayName("A execução agendada de políticas de retenção não falha")
    void executeRetentionPolicies() {
        service.executeRetentionPolicies();

        verify(payloadRepository, never()).findByProcessingStatus(any());
    }

    @Test
    @DisplayName("O payload é persistido em andamento e depois concluído")
    void payloadPersistidoConcluido() throws Exception {
        doReturn(true).when(primeiroHandler).erase("titular");
        java.util.List<ProcessingStatus> statusPorPersistencia = new java.util.ArrayList<>();
        when(payloadRepository.save(any(LgpdForgettablePayload.class))).thenAnswer(invocation -> {
            LgpdForgettablePayload payload = invocation.getArgument(0);
            statusPorPersistencia.add(payload.getProcessingStatus());
            if (payload.getId() == null) {
                payload.setId(10L);
            }
            return payload;
        });

        service.erase("titular", ErasureStrategy.CRYPTO_SHRED, "motivo");

        assertThat(statusPorPersistencia).containsExactly(ProcessingStatus.IN_PROGRESS, ProcessingStatus.COMPLETED);
    }
}
