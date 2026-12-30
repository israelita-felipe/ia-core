package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.log.operation.UserDetailsKeys;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.security.service.model.lgpd.RopaReportDTO;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.mapper.BaseEntityMapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link LgpdAuditService}: consultas de auditoria, relatório ROPA e
 * processamento de um {@link AuditContext} na cadeia de auditoria LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdAuditService")
class LgpdAuditServiceTest {

    @Mock
    private com.ia.core.security.service.lgpd.port.LgpdAuditAccessRepositoryPort repository;

    @Mock
    private BaseEntityMapper<LgpdAuditAccess, LgpdAuditAccessDTO> mapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    private LgpdAuditServiceConfig config;
    private LgpdAuditService service;
    private LgpdAuditSaveHandler handler;

    @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
    static class DadosPessoaisDTO implements DTO<Long> {
        @LgpdPersonalData(description = "CPF")
        private String cpf;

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
        config = new LgpdAuditServiceConfig(repository, mapper, searchRequestMapper, translator, List.of());
        service = new LgpdAuditService(config);
        handler = new LgpdAuditSaveHandler(service, null);
        lenient().when(translator.getTranslation(anyString(), any(Object[].class))).thenReturn("mensagem");
    }

    private LgpdAuditAccessDTO stubSaveFlow(AtomicReference<LgpdAuditAccessDTO> capturado) {
        LgpdAuditAccess entity = new LgpdAuditAccess();
        entity.setId(1L);
        LgpdAuditAccessDTO saved = LgpdAuditAccessDTO.builder().userId("salvo").build();
        when(mapper.toModel(any(LgpdAuditAccessDTO.class))).thenAnswer(invocation -> {
            capturado.set(invocation.getArgument(0));
            return entity;
        });
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(saved);
        return saved;
    }

    private static AuditContext<DadosPessoaisDTO> context(DadosPessoaisDTO dto) {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        context.setNewValue(dto);
        context.setEntityType(DadosPessoaisDTO.class.getCanonicalName());
        context.setEntityId(5L);
        context.setOperationType(() -> OperationType.INSERT);
        context.setUserCode("usuario");
        context.setTimestamp(LocalDateTime.of(2026, 1, 2, 3, 4));
        context.setSourceIp("10.0.0.1");
        context.setLogOperationId(99L);
        return context;
    }

    @Test
    @DisplayName("Acessores retornam os componentes da configuração")
    void acessores() {
        assertThat(service.getConfig()).isSameAs(config);
        assertThat(service.getRepository()).isSameAs(repository);
        assertThat(service.getSearchRequestMapper()).isSameAs(searchRequestMapper);
        assertThat(service.getValidators()).isEmpty();
    }

    @Test
    @DisplayName("Consulta auditoria por usuário, operação e período")
    void consultas() {
        List<LgpdAuditAccess> registros = List.of(new LgpdAuditAccess());
        when(repository.findByUserId("usuario")).thenReturn(registros);
        when(repository.findByOperacao(LgpdAuditAccess.OperationType.READ)).thenReturn(registros);
        LocalDateTime inicio = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 1, 31, 23, 59);
        when(repository.findByOperationTimestampBetween(inicio, fim)).thenReturn(registros);

        assertThat(service.getAuditByUser("usuario")).isSameAs(registros);
        assertThat(service.getAuditByOperation(LgpdAuditAccess.OperationType.READ)).isSameAs(registros);
        assertThat(service.getAuditByPeriod(inicio, fim)).isSameAs(registros);
    }

    @Test
    @DisplayName("Gera relatório ROPA a partir do período consultado")
    void generateRopaReport() {
        LocalDateTime inicio = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 1, 31, 23, 59);
        LgpdAuditAccess registro = LgpdAuditAccess.builder()
            .userId("usuario")
            .operacao(LgpdAuditAccess.OperationType.CREATE)
            .legalBasis("CONSENT")
            .executionContext("CrudSecuredBaseService")
            .operationTimestamp(LocalDateTime.of(2026, 1, 10, 8, 0))
            .build();
        when(repository.findByOperationTimestampBetween(inicio, fim)).thenReturn(List.of(registro));

        RopaReportDTO report = service.generateRopaReport(inicio, fim);

        assertThat(report.start()).isEqualTo(inicio);
        assertThat(report.end()).isEqualTo(fim);
        assertThat(report.totalOperations()).isEqualTo(1);
        assertThat(report.operations()).hasSize(1);
        assertThat(report.operations().getFirst().userId()).isEqualTo("usuario");
    }

    @Test
    @DisplayName("Contexto nulo é rejeitado")
    void logContextoNulo() {
        assertThatThrownBy(() -> service.log((LgpdAuditAccessDTO) null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Contexto sem valores não grava auditoria")
    void logSemValores() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        assertThat(handler.handle(context)).isTrue();
        assertThat(context.isLgpdProcessed()).isFalse();
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("DTO sem anotações LGPD não grava auditoria")
    void logSemAnotacoes() {
        AuditContext<SemAnotacoesDTO> context = new AuditContext<>();
        context.setNewValue(new SemAnotacoesDTO());

        assertThat(handler.handle(context)).isTrue();
    }

    @Test
    @DisplayName("Usa oldValue quando newValue é nulo (DELETE)")
    void logComOldValue() {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubSaveFlow(capturado);
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        context.setOldValue(new DadosPessoaisDTO());
        context.setEntityType(DadosPessoaisDTO.class.getCanonicalName());
        context.setOperationType(() -> OperationType.DELETE);
        context.setUserCode("usuario");

        handler.handle(context);

        assertThat(capturado.get().getOperacao()).isEqualTo(LgpdAuditAccess.OperationType.DELETE);
        assertThat(capturado.get().getDataAffected()).isEqualTo(DadosPessoaisDTO.class.getCanonicalName());
        assertThat(capturado.get().getExecutionContext()).isEqualTo("CrudSecuredBaseService");
        assertThat(capturado.get().getLegalBasis()).isEqualTo("CONSENT");
        assertThat(capturado.get().getOperationTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Preenche campos explícitos do contexto e resolve o usuário do mapa de detalhes")
    void logComCamposExplicitos() {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubSaveFlow(capturado);
        AuditContext<DadosPessoaisDTO> context = context(new DadosPessoaisDTO());
        context.setUserCode(" ");
        context.setUserCode(null);
        context.setUserDetails(Map.of(UserDetailsKeys.USER_CODE_PARAMETER, "COD-DETALHE"));
        context.setLegalBasis("LEGITIMATE_INTEREST");
        context.setExecutionContext("MeuContexto");

        handler.handle(context);

        LgpdAuditAccessDTO registro = capturado.get();
        assertThat(registro.getUserId()).isEqualTo("COD-DETALHE");
        assertThat(registro.getLegalBasis()).isEqualTo("LEGITIMATE_INTEREST");
        assertThat(registro.getDataAffected()).isEqualTo(DadosPessoaisDTO.class.getCanonicalName());
        assertThat(registro.getExecutionContext()).isEqualTo("MeuContexto");
        assertThat(registro.getSourceIp()).isEqualTo("10.0.0.1");
        assertThat(registro.getLogOperationId()).isEqualTo(99L);
        assertThat(registro.getOperationTimestamp()).isEqualTo(LocalDateTime.of(2026, 1, 2, 3, 4));
    }

    @Test
    @DisplayName("Resolve o usuário pelo userCode quando não há mapa de detalhes")
    void logComUserCode() {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubSaveFlow(capturado);
        AuditContext<DadosPessoaisDTO> context = context(new DadosPessoaisDTO());

        handler.handle(context);

        assertThat(capturado.get().getUserId()).isEqualTo("usuario");
    }

    @Test
    @DisplayName("Base legal em branco usa a inferida da anotação")
    void logComLegalBasisEmBranco() {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubSaveFlow(capturado);
        AuditContext<DadosPessoaisDTO> context = context(new DadosPessoaisDTO());
        context.setLegalBasis(" ");

        handler.handle(context);

        assertThat(capturado.get().getLegalBasis()).isEqualTo("CONSENT");
    }

    @Test
    @DisplayName("Base legal ausente e sem anotação usa LEGITIMATE_INTEREST")
    void logComLegalBasisPadrao() {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubSaveFlow(capturado);
        AuditContext<SoDadosPessoaisDTO> context = new AuditContext<>();
        context.setNewValue(new SoDadosPessoaisDTO());
        context.setUserCode("usuario");

        handler.handle(context);

        assertThat(capturado.get().getLegalBasis()).isEqualTo("LEGITIMATE_INTEREST");
    }

    static class SoDadosPessoaisDTO implements DTO<Long> {
        @LgpdPersonalData(description = "Nome")
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static Stream<Arguments> operationTypes() {
        return Stream.of(
            Arguments.of((OperationType) null, LgpdAuditAccess.OperationType.CREATE),
            Arguments.of((OperationType) () -> OperationType.INSERT, LgpdAuditAccess.OperationType.CREATE),
            Arguments.of((OperationType) () -> "CREATE", LgpdAuditAccess.OperationType.CREATE),
            Arguments.of((OperationType) () -> "CREATED", LgpdAuditAccess.OperationType.CREATE),
            Arguments.of((OperationType) () -> OperationType.UPDATE, LgpdAuditAccess.OperationType.UPDATE),
            Arguments.of((OperationType) () -> "UPDATED", LgpdAuditAccess.OperationType.UPDATE),
            Arguments.of((OperationType) () -> OperationType.DELETE, LgpdAuditAccess.OperationType.DELETE),
            Arguments.of((OperationType) () -> "DELETED", LgpdAuditAccess.OperationType.DELETE),
            Arguments.of((OperationType) () -> OperationType.READ, LgpdAuditAccess.OperationType.READ),
            Arguments.of((OperationType) () -> "DESCONHECIDA", LgpdAuditAccess.OperationType.CREATE));
    }

    @ParameterizedTest(name = "{index}: {0} -> {1}")
    @MethodSource("operationTypes")
    @DisplayName("Mapeia o tipo de operação CRUD para o tipo LGPD")
    void logMapeiaOperacao(OperationType operationType, LgpdAuditAccess.OperationType esperado) {
        AtomicReference<LgpdAuditAccessDTO> capturado = new AtomicReference<>();
        stubSaveFlow(capturado);
        AuditContext<DadosPessoaisDTO> context = context(new DadosPessoaisDTO());
        context.setOperationType(operationType);

        if (esperado == LgpdAuditAccess.OperationType.READ) {
            context.setNewValue(null);
            new LgpdAuditReadHandler(service, new LgpdReadAuditService(service), null)
                .handle(context);
        } else {
            handler.handle(context);
        }

        assertThat(capturado.get().getOperacao()).isEqualTo(esperado);
    }
}
