package com.ia.core.rest.lgpd.masking;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.filter.SearchRequest;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.ia.core.security.service.CrudSecuredBaseService;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.DefaultContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.rest.control.DefaultBaseController;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.usecase.CrudUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.data.web.config.SpringDataJackson3Configuration;
import org.springframework.data.web.config.SpringDataWebSettings;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes MockMvc do mascaramento LGPD nas respostas REST: listagem mascarada,
 * detalhe completo e escrita inalterada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mascaramento LGPD nas respostas REST")
class LgpdMaskingRestTest {

    @Mock
    private CrudSecuredBaseService.CrudSecuredBaseServiceConfig<TestEntity, TestDTO> config;

    @Mock
    private BaseEntityRepository<TestEntity> repository;

    @Mock
    private Mapper<TestEntity, TestDTO> mapper;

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

    private MockMvc mockMvc;
    private TestableService service;
    private TestEntity entity;
    private TestDTO dto;

    public static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
        private String email;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    public static class TestDTO extends AbstractBaseEntityDTO<TestEntity> {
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
        public TestDTO cloneObject() {
            return this;
        }
    }

    static class TestableService extends CrudSecuredBaseService<TestEntity, TestDTO> {
        TestableService(CrudSecuredBaseServiceConfig<TestEntity, TestDTO> config) {
            super(config);
        }

        @Override
        public String getFunctionalityTypeName() {
            return "TESTE";
        }
    }

    @RestController
    @RequestMapping("/api/v1.0.0/lgpd")
    public static class TestController extends DefaultBaseController<TestEntity, TestDTO> {
        TestController(CrudUseCase<TestDTO> service) {
            super(service);
        }
    }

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

        service = new TestableService(config);
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController(service))
            .setMessageConverters(new JacksonJsonHttpMessageConverter(
                JsonMapper.builder()
                    .addModule(new LgpdMaskingJacksonModule())
                    .addModule(new SpringDataJackson3Configuration.PageModule(
                        new SpringDataWebSettings(EnableSpringDataWebSupport.PageSerializationMode.DIRECT)))
                    .build()))
            .build();

        entity = new TestEntity();
        entity.setId(1L);
        entity.setEmail("joao@exemplo.com");
        dto = new TestDTO();
        dto.setId(1L);
        dto.setEmail("joao@exemplo.com");
        dto.setCodigo("COD-1");
    }

    private SearchRequest modelRequest() {
        return SearchRequest.builder().page(0).size(10).build();
    }

    @Test
    @DisplayName("Listagem mascara campos anotados e preserva os demais")
    void listagemMascarada() throws Exception {
        when(authorizationManager.canRead(eq(service), any())).thenReturn(true);
        when(searchRequestMapper.toModel(any())).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);

        mockMvc.perform(post("/api/v1.0.0/lgpd/all")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].email").value("j***@exemplo.com"))
            .andExpect(jsonPath("$.content[0].codigo").value("COD-1"));
    }

    @Test
    @DisplayName("Detalhe permanece completo para preencher o formulário")
    void detalheCompleto() throws Exception {
        when(authorizationManager.canRead(eq(service), any())).thenReturn(true);
        when(searchRequestMapper.toModel(any())).thenReturn(modelRequest());
        when(repository.findAll(any(SearchRequest.class)))
            .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);

        mockMvc.perform(get("/api/v1.0.0/lgpd/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("joao@exemplo.com"));
    }

    @Test
    @DisplayName("Escrita recebe e devolve o valor enviado, sem mascarar")
    void escritaInalterada() throws Exception {
        TestEntity novo = new TestEntity();
        TestDTO salvo = new TestDTO();
        salvo.setEmail("novo@exemplo.com");
        salvo.setCodigo("COD-2");
        when(authorizationManager.canCreate(eq(service), any())).thenReturn(true);
        when(mapper.toModel(any(TestDTO.class))).thenAnswer(invocation -> {
            TestDTO received = invocation.getArgument(0);
            TestEntity model = new TestEntity();
            model.setId(received.getId());
            model.setEmail(received.getEmail());
            return model;
        });
        when(repository.save(any(TestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toDTO(any(TestEntity.class))).thenReturn(salvo);
        when(auditHandlerChain.execute(any())).thenReturn(true);

        mockMvc.perform(post("/api/v1.0.0/lgpd")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"novo@exemplo.com\",\"codigo\":\"COD-2\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("novo@exemplo.com"));

        ArgumentCaptor<TestDTO> captor = ArgumentCaptor.forClass(TestDTO.class);
        verify(mapper, org.mockito.Mockito.atLeastOnce()).toModel(captor.capture());
        assertThat(captor.getAllValues()).allMatch(received -> "novo@exemplo.com".equals(received.getEmail()));
    }
}
