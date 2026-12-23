package com.ia.core.security.service.lgpd;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.CrudSecuredBaseService;
import com.ia.core.security.service.model.lgpd.LgpdAuditAccessDTO;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Testes de {@link LgpdReadAuditSupport} (T-022/T-023/T-030/T-031/T-032):
 * montagem do contexto de leitura, agregação/truncamento, guardas de exclusão e
 * deduplicação, modos de falha e configuração.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LgpdReadAuditSupport")
class LgpdReadAuditSupportTest {

    @Mock
    private AuditHandlerChain chain;

    @Mock
    private CrudSecuredBaseService.CrudSecuredBaseServiceConfig<TestEntity, AnotadoDTO> crudConfig;

    private LgpdReadAuditProperties properties;
    private LgpdReadAuditSupport support;
    private DefaultContextBuilder contextBuilder;

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }

    @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
    static class AnotadoDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;
        @LgpdPersonalData(description = "Segredo")
        private String segredo = "valor-sensivel";

        @Override
        public AnotadoDTO cloneObject() {
            return this;
        }
    }

    static class SemAnotacaoDTO extends AbstractBaseEntityDTO<TestEntity> {
        private static final long serialVersionUID = 1L;

        @Override
        public SemAnotacaoDTO cloneObject() {
            return this;
        }
    }

    /**
     * Derivado de um DTO da infraestrutura de auditoria: exclusão por padrão.
     */
    static class DerivadoDaAuditoriaDTO extends LgpdAuditAccessDTO {
    }

    static class ServicoDeLista extends CrudSecuredBaseService<TestEntity, AnotadoDTO> {
        ServicoDeLista(CrudSecuredBaseServiceConfig<TestEntity, AnotadoDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "TESTE";
        }
    }

    static class ServicoDeItem extends CrudSecuredBaseService<TestEntity, SemAnotacaoDTO> {
        ServicoDeItem(CrudSecuredBaseServiceConfig<TestEntity, SemAnotacaoDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "TESTE";
        }
    }

    @BeforeEach
    void setUp() {
        properties = new LgpdReadAuditProperties();
        support = new LgpdReadAuditSupport(properties);
        contextBuilder = new DefaultContextBuilder();
        contextBuilder.setUserDetails((userCodeLabel, userNameLabel, map) -> {
            map.put(userCodeLabel, "COD-TEST");
            map.put(userNameLabel, "Usuário Teste");
        });
        lenient().when(crudConfig.getValidators()).thenReturn(List.of());
    }

    @AfterEach
    void tearDown() {
        ReadAuditScope.clear();
        RequestContextHolder.resetRequestAttributes();
    }

    private static AnotadoDTO dto(Long id) {
        AnotadoDTO dto = new AnotadoDTO();
        dto.setId(id);
        return dto;
    }

    private static Page<AnotadoDTO> page(Long... ids) {
        List<AnotadoDTO> content = new ArrayList<>();
        for (Long id : ids) {
            content.add(dto(id));
        }
        return new PageImpl<>(content, PageRequest.of(0, Math.max(1, ids.length)), ids.length);
    }

    private AuditContext<java.io.Serializable> captureContext() {
        @SuppressWarnings("unchecked")
        ArgumentCaptor<AuditContext<java.io.Serializable>> captor =
            ArgumentCaptor.forClass(AuditContext.class);
        verify(chain).execute(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("Item anotado audita com id e contexto READ ITEM")
    void itemAnotadoAudita() {
        ReadAuditScope.enter();
        try {
            support.auditItem(ServicoDeLista.class, dto(99L), contextBuilder, chain);

            AuditContext<java.io.Serializable> context = captureContext();
            assertThat(context.getReadScope()).isEqualTo(AuditContext.ReadScope.ITEM);
            assertThat(context.getOperationType().value()).isEqualTo(OperationType.READ);
            assertThat(context.getEntityType()).isEqualTo(AnotadoDTO.class.getCanonicalName());
            assertThat(context.getEntityId()).isEqualTo(99L);
            assertThat(context.getAffectedIds()).containsExactly(99L);
            assertThat(context.getDataAffected()).isEqualTo("id=99");
            assertThat(context.getExecutionContext()).isEqualTo("ServicoDeLista#find");
            assertThat(context.getUserId()).isEqualTo("COD-TEST");
            assertThat(context.getSourceIp()).isNull();
        } finally {
            ReadAuditScope.close();
        }
    }

    @Test
    @DisplayName("Item nulo não audita")
    void itemNuloNaoAudita() {
        support.auditItem(ServicoDeLista.class, null, contextBuilder, chain);

        verifyNoInteractions(chain);
    }

    @Test
    @DisplayName("DTO não anotado não audita")
    void dtoNaoAnotadoNaoAudita() {
        support.auditItem(ServicoDeItem.class, new SemAnotacaoDTO(), contextBuilder, chain);

        verifyNoInteractions(chain);
    }

    @Test
    @DisplayName("Listagem anotada agrega ids e total")
    void listagemAgregaIdsETotal() {
        ReadAuditScope.enter();
        try {
            support.auditList(ServicoDeLista.class, page(1L, 2L, 3L), contextBuilder, chain);

            AuditContext<java.io.Serializable> context = captureContext();
            assertThat(context.getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
            assertThat(context.getAffectedIds()).containsExactly(1L, 2L, 3L);
            assertThat(context.getDataAffected()).isEqualTo("ids=[1,2,3] total=3");
            assertThat(context.getExecutionContext()).isEqualTo("ServicoDeLista#findAll");
        } finally {
            ReadAuditScope.close();
        }
    }

    @Test
    @DisplayName("Listagem vazia grava total=0 e lista vazia (tipo resolvido pelo serviço)")
    void listagemVaziaGravaTotalZero() {
        ReadAuditScope.enter();
        try {
            support.auditList(ServicoDeLista.class, Page.empty(), contextBuilder, chain);

            AuditContext<java.io.Serializable> context = captureContext();
            assertThat(context.getAffectedIds()).isEmpty();
            assertThat(context.getDataAffected()).isEqualTo("ids=[] total=0");
        } finally {
            ReadAuditScope.close();
        }
    }

    @Test
    @DisplayName("max-ids limita a quantidade de ids agregados")
    void maxIdsLimitaIds() {
        properties.setMaxIds(2);
        ReadAuditScope.enter();
        try {
            support.auditList(ServicoDeLista.class, page(1L, 2L, 3L), contextBuilder, chain);

            AuditContext<java.io.Serializable> context = captureContext();
            assertThat(context.getAffectedIds()).containsExactly(1L, 2L);
            assertThat(context.getDataAffected()).isEqualTo("ids=[1,2] total=3");
        } finally {
            ReadAuditScope.close();
        }
    }

    @Test
    @DisplayName("dataAffected é truncado no tamanho máximo do campo")
    void dataAffectedTruncado() {
        properties.setMaxIds(1000);
        Long[] ids = new Long[400];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = Long.MAX_VALUE - i;
        }
        ReadAuditScope.enter();
        try {
            support.auditList(ServicoDeLista.class, page(ids), contextBuilder, chain);

            String dataAffected = captureContext().getDataAffected();
            assertThat(dataAffected).hasSize(LgpdReadAuditSupport.MAX_DATA_AFFECTED_LENGTH);
            assertThat(dataAffected).startsWith("ids=[").endsWith("...[truncado]");
        } finally {
            ReadAuditScope.close();
        }
    }

    @Test
    @DisplayName("Tipos da infraestrutura de auditoria são excluídos por padrão (anti-loop)")
    void tiposDeAuditoriaExcluidosPorPadrao() {
        support.auditItem(ServicoDeLista.class, new DerivadoDaAuditoriaDTO(), contextBuilder, chain);

        verifyNoInteractions(chain);
    }

    @Test
    @DisplayName("excluded-types customizada é respeitada")
    void excludedTypesCustomizada() {
        properties.setExcludedTypes(List.of(AnotadoDTO.class.getSimpleName()));

        support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain);

        verifyNoInteractions(chain);
    }

    @Test
    @DisplayName("excluded-types customizada não exclui outros tipos anotados")
    void excludedTypesCustomizadaNaoExcluiOutros() {
        properties.setExcludedTypes(List.of("com.ia.OutroTipo"));

        ReadAuditScope.enter();
        try {
            support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain);

            assertThat(captureContext().getDataAffected()).isEqualTo("id=1");
        } finally {
            ReadAuditScope.close();
        }
    }

    @Test
    @DisplayName("enabled=false não audita")
    void desabilitadoNaoAudita() {
        properties.setEnabled(false);

        support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain);

        verifyNoInteractions(chain);
    }

    @Test
    @DisplayName("Sem ContextBuilder ou sem cadeia não audita")
    void semDependenciasNaoAudita() {
        support.auditItem(ServicoDeLista.class, dto(1L), null, chain);
        support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, null);

        verifyNoInteractions(chain);
    }

    @Test
    @DisplayName("Leitura repetida na mesma requisição é deduplicada")
    void leituraRepetidaDeduplicada() {
        RequestContextHolder.setRequestAttributes(
            new ServletRequestAttributes(new MockHttpServletRequest()));
        try {
            ReadAuditScope.enter();
            support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain);
            ReadAuditScope.close();

            ReadAuditScope.enter();
            support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain);
            ReadAuditScope.close();

            verify(chain).execute(any());
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    @DisplayName("failure-mode LOG não propaga a falha")
    void failureModeLogNaoPropaga() {
        doThrow(new IllegalStateException("db fora")).when(chain).execute(any());

        assertThatCode(() -> support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("failure-mode FAIL propaga a falha")
    void failureModeFailPropaga() {
        properties.setFailureMode(LgpdReadAuditProperties.FailureMode.FAIL);
        doThrow(new IllegalStateException("db fora")).when(chain).execute(any());

        assertThatThrownBy(() -> support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("db fora");
    }

    @Test
    @DisplayName("Registra sourceIp da requisição quando disponível")
    void sourceIpDaRequisicao() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "203.0.113.7, 10.0.0.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        ReadAuditScope.enter();
        try {
            support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain);

            assertThat(captureContext().getSourceIp()).isEqualTo("203.0.113.7");
        } finally {
            ReadAuditScope.close();
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    @DisplayName("Usa remoteAddr quando não há X-Forwarded-For")
    void sourceIpRemoteAddr() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("198.51.100.9");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        ReadAuditScope.enter();
        try {
            support.auditItem(ServicoDeLista.class, dto(1L), contextBuilder, chain);

            assertThat(captureContext().getSourceIp()).isEqualTo("198.51.100.9");
        } finally {
            ReadAuditScope.close();
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    @DisplayName("dataAffected nunca contém valores de campos do DTO")
    void dataAffectedSemValoresDeCampos() {
        ReadAuditScope.enter();
        try {
            support.auditList(ServicoDeLista.class, page(1L, 2L), contextBuilder, chain);

            assertThat(captureContext().getDataAffected())
                .isEqualTo("ids=[1,2] total=2")
                .doesNotContain("valor-sensivel");
        } finally {
            ReadAuditScope.close();
        }
    }
}
