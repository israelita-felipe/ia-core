package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.BaseEntityMapper;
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
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link LgpdAuditService#log(AuditContext)} sem instância do DTO no
 * contexto (T-012): a classe auditável é resolvida por {@code entityType} e a
 * operação {@code READ} é mapeada para {@link LgpdAuditAccess.OperationType#READ}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdAuditService.log (entityType/READ)")
class LgpdAuditServiceReadTest {

    @Mock
    private LgpdAuditAccessRepositoryPort repository;

    @Mock
    private BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO> mapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    private LgpdAuditService service;
    private LgpdAuditReadHandler handler;

    @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
    static class DadosPessoaisDTO implements DTO<Long> {
        @LgpdPersonalData(description = "Nome")
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class SemAnotacoesDTO implements DTO<Long> {
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    @BeforeEach
    void setUp() {
        LgpdAuditServiceConfig config =
            new LgpdAuditServiceConfig(repository, mapper, searchRequestMapper, translator, List.of());
        service = new LgpdAuditService(config);
        handler = new LgpdAuditReadHandler(service, new LgpdReadAuditService(service), null);
        lenient().when(translator.getTranslation(anyString(), any(Object[].class))).thenReturn("mensagem");
    }

    private void stubPersistencia(AtomicReference<LgpdAuditAccessDTO> capturado) {
        LgpdAuditAccess entity = new LgpdAuditAccess();
        entity.setId(1L);
        when(mapper.toModel(any(LgpdAuditAccessDTO.class))).thenAnswer(invocation -> {
            capturado.set(invocation.getArgument(0));
            return entity;
        });
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(LgpdAuditAccessDTO.builder().userId("salvo").build());
    }

    @Test
    @DisplayName("Grava READ a partir de entityType, sem instância do DTO")
    void gravaReadPorEntityType() {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubPersistencia(capturado);
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType(DadosPessoaisDTO.class.getCanonicalName());
        context.setOperationType(() -> OperationType.READ);
        context.setUserCode("usuario");
        context.setExecutionContext("UserService#findAll");
        context.setTimestamp(LocalDateTime.of(2026, 12, 22, 9, 0));

        handler.handle(context);

        LgpdAuditAccessDTO registro = capturado.get();
        assertThat(registro.getOperacao()).isEqualTo(LgpdAuditAccess.OperationType.READ);
        assertThat(registro.getUserId()).isEqualTo("usuario");
        assertThat(registro.getDataAffected()).isEqualTo(DadosPessoaisDTO.class.getCanonicalName());
        assertThat(registro.getExecutionContext()).isEqualTo("UserService#findAll");
        // Base legal inferida da anotação da classe resolvida por entityType
        assertThat(registro.getLegalBasis()).isEqualTo("CONSENT");
        assertThat(registro.getOperationTimestamp()).isEqualTo(LocalDateTime.of(2026, 12, 22, 9, 0));
    }

    @Test
    @DisplayName("dataAffected recebe o entityType do contexto")
    void dataAffectedPadrao() {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubPersistencia(capturado);
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType(DadosPessoaisDTO.class.getCanonicalName());
        context.setOperationType(() -> OperationType.READ);
        context.setUserCode("usuario");

        handler.handle(context);

        assertThat(capturado.get().getDataAffected()).isEqualTo(DadosPessoaisDTO.class.getCanonicalName());
    }

    @Test
    @DisplayName("Classe sem anotações não grava")
    void semAnotacoesNaoGrava() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType(SemAnotacoesDTO.class.getCanonicalName());
        context.setOperationType(() -> OperationType.READ);

        assertThat(handler.handle(context)).isTrue();
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Tipo desconhecido não grava")
    void tipoDesconhecidoNaoGrava() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType("com.ia.inexistente.Desconhecido");
        context.setOperationType(() -> OperationType.READ);

        assertThat(handler.handle(context)).isTrue();
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Contexto técnico de READ com newValue não gera registro LGPD")
    void leituraComNewValueNaoGeraRegistroLgpd() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        context.setNewValue(new DadosPessoaisDTO());
        context.setEntityType(SemAnotacoesDTO.class.getCanonicalName());
        context.setOperationType(() -> OperationType.READ);
        context.setUserCode("usuario");

        assertThat(handler.handle(context)).isTrue();
        verifyNoInteractions(repository);
    }
}
