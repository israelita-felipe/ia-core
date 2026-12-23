package com.ia.core.security.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.DefaultContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Teste de regressão de integridade de escrita (REQ-MASK-007): um valor
 * mascarado reenviado por um cliente nunca sobrescreve o valor real
 * persistido.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SaveSecuredBaseService (integridade de valores mascarados)")
class LgpdMaskedValueSaveTest {

    @Mock
    private CrudSecuredBaseService.CrudSecuredBaseServiceConfig<TestEntity, TestMaskedDTO> config;

    @Mock
    private BaseEntityRepository<TestEntity> repository;

    @Mock
    private Mapper<TestEntity, TestMaskedDTO> mapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    @Mock
    private CoreAuthorizationManager authorizationManager;

    @Mock
    private LogOperationService logOperationService;

    @Mock
    private LgpdAuditHandler lgpdAuditHandler;

    @Mock
    private AuditHandlerChain auditHandlerChain;

    private final ContextBuilder contextBuilder = new DefaultContextBuilder();

    private TestableCrudSecuredService service;

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
        private String email;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    static class TestMaskedDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;
        @LgpdPersonalData(description = "E-mail", mask = MaskType.EMAIL)
        private String email;
        private String codigo;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getCodigo() {
            return codigo;
        }

        public void setCodigo(String codigo) {
            this.codigo = codigo;
        }

        @Override
        public TestMaskedDTO cloneObject() {
            return this;
        }
    }

    static class TestableCrudSecuredService extends CrudSecuredBaseService<TestEntity, TestMaskedDTO> {
        TestableCrudSecuredService(CrudSecuredBaseServiceConfig<TestEntity, TestMaskedDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "TESTE";
        }
    }

    private TestEntity persisted;
    private TestMaskedDTO current;

    @BeforeEach
    void setUp() {
        lenient().when(config.getRepository()).thenReturn(repository);
        lenient().when(config.getMapper()).thenReturn(mapper);
        lenient().when(config.getSearchRequestMapper()).thenReturn(searchRequestMapper);
        lenient().when(config.getTranslator()).thenReturn(translator);
        lenient().when(config.getAuthorizationManager()).thenReturn(authorizationManager);
        lenient().when(config.getLogOperationService()).thenReturn(logOperationService);
        lenient().when(config.getAuditHandlerChain()).thenReturn(auditHandlerChain);
        lenient().when(config.getContextBuilder()).thenReturn(contextBuilder);
        lenient().when(config.getLgpdAuditHandler()).thenReturn(lgpdAuditHandler);
        lenient().when(config.getValidators()).thenReturn(List.of());

        service = new TestableCrudSecuredService(config);

        persisted = new TestEntity();
        persisted.setId(1L);
        persisted.setEmail("real@exemplo.com");
        current = new TestMaskedDTO();
        current.setId(1L);
        current.setEmail("real@exemplo.com");
    }

    private void stubUpdate() {
        when(authorizationManager.canUpdate(eq(service), any(SearchRequestDTO.class))).thenReturn(true);
        when(repository.findById(1L)).thenReturn(Optional.of(persisted));
        when(mapper.toDTO(persisted)).thenReturn(current);
        when(mapper.toModel(any(TestMaskedDTO.class))).thenAnswer(invocation -> {
            TestMaskedDTO dto = invocation.getArgument(0);
            TestEntity entity = new TestEntity();
            entity.setId(dto.getId());
            entity.setEmail(dto.getEmail());
            return entity;
        });
        when(repository.save(any(TestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(auditHandlerChain.execute(any())).thenReturn(true);
    }

    @Test
    @DisplayName("Valor mascarado reenviado não sobrescreve o valor real persistido")
    void valorMascaradoNaoSobrescreve() throws Exception {
        stubUpdate();
        TestMaskedDTO incoming = new TestMaskedDTO();
        incoming.setId(1L);
        incoming.setEmail("r***@exemplo.com");

        service.save(incoming);

        ArgumentCaptor<TestEntity> captor = ArgumentCaptor.forClass(TestEntity.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("real@exemplo.com");
    }

    @Test
    @DisplayName("Valor novo legítimo é mantido como enviado")
    void valorNovoEhMantido() throws Exception {
        stubUpdate();
        TestMaskedDTO incoming = new TestMaskedDTO();
        incoming.setId(1L);
        incoming.setEmail("novo@exemplo.com");

        service.save(incoming);

        ArgumentCaptor<TestEntity> captor = ArgumentCaptor.forClass(TestEntity.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("novo@exemplo.com");
    }
}
