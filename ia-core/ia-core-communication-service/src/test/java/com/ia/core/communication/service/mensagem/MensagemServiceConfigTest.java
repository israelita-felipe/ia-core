package com.ia.core.communication.service.mensagem;

import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.service.model.mensagem.dto.MensagemDTO;
import com.ia.core.communication.service.estrategia.EstrategiaEnvioFactory;
import com.ia.core.communication.service.grupocontato.GrupoContatoRepository;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemRepository;
import com.ia.core.communication.service.modelomensagem.ModeloMensagemRepository;
import com.ia.core.communication.service.model.modelomensagem.dto.ProcessadorVariaveis;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemMapper;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.log.operation.AuditSink;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de caracterização para {@link MensagemService} - Configuração e métodos básicos.
 *
 * @author Israel Araújo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MensagemService - Configuração e Métodos Básicos")
class MensagemServiceConfigTest {

    private BaseEntityRepository<Mensagem> repository;
    private Mapper<Mensagem, MensagemDTO> mapper;
    private SearchRequestMapper searchRequestMapper;
    private Translator translator;
    private CoreAuthorizationManager authorizationManager;
    private LogOperationService logOperationService;
    private AuditSink auditSink;
    private LgpdAuditHandler lgpdAuditHandler;
    private AuditHandlerChain auditHandlerChain;
    private ContextBuilder contextBuilder;
    private ApplicationEventPublisher eventPublisher;
    private IServiceValidator<MensagemDTO> validator;
    private EstrategiaEnvioFactory estrategiaEnvioFactory;
    private GrupoContatoRepository grupoContatoRepository;
    private ContatoMensagemRepository contatoMensagemRepository;
    private ModeloMensagemRepository modeloMensagemRepository;
    private ProcessadorVariaveis processadorVariaveis;
    private ContatoMensagemMapper contatoMensagemMapper;

    private TestMensagemService service;

    @BeforeEach
    void setUp() {
        repository = (BaseEntityRepository<Mensagem>) Mockito.mock(BaseEntityRepository.class);
        mapper = (Mapper<Mensagem, MensagemDTO>) Mockito.mock(Mapper.class);
        searchRequestMapper = Mockito.mock(SearchRequestMapper.class);
        translator = Mockito.mock(Translator.class);
        authorizationManager = Mockito.mock(CoreAuthorizationManager.class);
        logOperationService = Mockito.mock(LogOperationService.class);
        auditSink = Mockito.mock(AuditSink.class);
        lgpdAuditHandler = Mockito.mock(LgpdAuditHandler.class);
        auditHandlerChain = Mockito.mock(AuditHandlerChain.class);
        contextBuilder = Mockito.mock(ContextBuilder.class);
        eventPublisher = Mockito.mock(ApplicationEventPublisher.class);
        validator = (IServiceValidator<MensagemDTO>) Mockito.mock(IServiceValidator.class);
        estrategiaEnvioFactory = Mockito.mock(EstrategiaEnvioFactory.class);
        grupoContatoRepository = Mockito.mock(GrupoContatoRepository.class);
        contatoMensagemRepository = Mockito.mock(ContatoMensagemRepository.class);
        modeloMensagemRepository = Mockito.mock(ModeloMensagemRepository.class);
        processadorVariaveis = Mockito.mock(ProcessadorVariaveis.class);
        contatoMensagemMapper = Mockito.mock(ContatoMensagemMapper.class);

        MensagemServiceConfig config = new MensagemServiceConfig(
                repository, mapper, searchRequestMapper, translator,
                authorizationManager, logOperationService,
                auditSink, lgpdAuditHandler, auditHandlerChain, contextBuilder,
                Collections.singletonList(validator), eventPublisher,
                estrategiaEnvioFactory, grupoContatoRepository,
                contatoMensagemRepository, modeloMensagemRepository,
                processadorVariaveis, contatoMensagemMapper);
        service = new TestMensagemService(config);
    }

    @Nested
    @DisplayName("Construtor")
    class TestesConstrutor {

        @Test
        @DisplayName("Deve criar serviço com configuração completa")
        void deveCriarServicoComConfiguracaoCompleta() {
            // Quando
            MensagemServiceConfig result = service.getConfig();

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getEstrategiaEnvioFactory()).isEqualTo(estrategiaEnvioFactory);
            assertThat(result.getGrupoContatoRepository()).isEqualTo(grupoContatoRepository);
            assertThat(result.getContatoMensagemRepository()).isEqualTo(contatoMensagemRepository);
            assertThat(result.getModeloMensagemRepository()).isEqualTo(modeloMensagemRepository);
            assertThat(result.getProcessadorVariaveis()).isEqualTo(processadorVariaveis);
            assertThat(result.getContatoMensagemMapper()).isEqualTo(contatoMensagemMapper);
        }
    }

    @Nested
    @DisplayName("getConfig")
    class TestesGetConfig {

        @Test
        @DisplayName("Deve retornar configuração com todas as dependências")
        void deveRetornarConfiguracaoComTodasDependencias() {
            // Quando
            MensagemServiceConfig result = service.getConfig();

            // Então
            assertThat(result).isNotNull();
            assertThat(result.getRepository()).isEqualTo(repository);
            assertThat(result.getMapper()).isEqualTo(mapper);
            assertThat(result.getSearchRequestMapper()).isEqualTo(searchRequestMapper);
            assertThat(result.getTranslator()).isEqualTo(translator);
            assertThat(result.getAuthorizationManager()).isEqualTo(authorizationManager);
            assertThat(result.getLogOperationService()).isEqualTo(logOperationService);
            assertThat(result.getAuditSink()).isEqualTo(auditSink);
            assertThat(result.getLgpdAuditHandler()).isEqualTo(lgpdAuditHandler);
            assertThat(result.getAuditHandlerChain()).isEqualTo(auditHandlerChain);
            assertThat(result.getContextBuilder()).isEqualTo(contextBuilder);
            assertThat(result.getValidators()).hasSize(1);
            assertThat(result.getEventPublisher()).isEqualTo(eventPublisher);
            assertThat(result.getEstrategiaEnvioFactory()).isEqualTo(estrategiaEnvioFactory);
            assertThat(result.getGrupoContatoRepository()).isEqualTo(grupoContatoRepository);
            assertThat(result.getContatoMensagemRepository()).isEqualTo(contatoMensagemRepository);
            assertThat(result.getModeloMensagemRepository()).isEqualTo(modeloMensagemRepository);
            assertThat(result.getProcessadorVariaveis()).isEqualTo(processadorVariaveis);
            assertThat(result.getContatoMensagemMapper()).isEqualTo(contatoMensagemMapper);
        }
    }

    @Nested
    @DisplayName("Métodos de acesso a repositórios")
    class TestesAcessoRepositorios {

        @Test
        @DisplayName("Deve retornar grupoContatoRepository")
        void deveRetornarGrupoContatoRepository() {
            // Quando
            GrupoContatoRepository result = service.getGrupoContatoRepository();

            // Então
            assertThat(result).isEqualTo(grupoContatoRepository);
        }

        @Test
        @DisplayName("Deve retornar contatoMensagemRepository")
        void deveRetornarContatoMensagemRepository() {
            // Quando
            ContatoMensagemRepository result = service.getContatoMensagemRepository();

            // Então
            assertThat(result).isEqualTo(contatoMensagemRepository);
        }

        @Test
        @DisplayName("Deve retornar modeloMensagemRepository")
        void deveRetornarModeloMensagemRepository() {
            // Quando
            ModeloMensagemRepository result = service.getModeloMensagemRepository();

            // Então
            assertThat(result).isEqualTo(modeloMensagemRepository);
        }

        @Test
        @DisplayName("Deve retornar processadorVariaveis")
        void deveRetornarProcessadorVariaveis() {
            // Quando
            ProcessadorVariaveis result = service.getProcessadorVariaveis();

            // Então
            assertThat(result).isEqualTo(processadorVariaveis);
        }

        @Test
        @DisplayName("Deve retornar contatoMensagemMapper")
        void deveRetornarContatoMensagemMapper() {
            // Quando
            ContatoMensagemMapper result = service.getContatoMensagemMapper();

            // Então
            assertThat(result).isEqualTo(contatoMensagemMapper);
        }
    }

    @Nested
    @DisplayName("getFunctionalityTypeName")
    class TestesGetFunctionalityTypeName {

        @Test
        @DisplayName("Deve retornar tipo de funcionalidade correto")
        void deveRetornarTipoDeFuncionalidadeCorreto() {
            // Quando
            String result = service.getFunctionalityTypeName();

            // Então
            assertThat(result).isEqualTo("mensagem");
        }
    }

    @Nested
    @DisplayName("Herança de CrudSecuredBaseService")
    class TestesHerancaCrudSecuredBaseService {

        @Test
        @DisplayName("Deve herdar getValidators")
        void deveHerdarGetValidators() {
            // Quando
            List<IServiceValidator<MensagemDTO>> result = service.getValidators();

            // Então
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(validator);
        }

        @Test
        @DisplayName("Deve herdar getAuthorizationManager")
        void deveHerdarGetAuthorizationManager() {
            // Quando
            CoreAuthorizationManager result = service.getAuthorizationManager();

            // Então
            assertThat(result).isEqualTo(authorizationManager);
        }

        @Test
        @DisplayName("Deve herdar getLogOperationService")
        void deveHerdarGetLogOperationService() {
            // Quando
            LogOperationService result = service.getLogOperationService();

            // Então
            assertThat(result).isEqualTo(logOperationService);
        }
    }

    // Implementação de teste concreta
    static class TestMensagemService
            extends MensagemService {

        TestMensagemService(MensagemServiceConfig config) {
            super(config);
        }

        // Expor métodos protegidos para teste
        protected GrupoContatoRepository getGrupoContatoRepository() {
            return super.getGrupoContatoRepository();
        }

        protected ContatoMensagemRepository getContatoMensagemRepository() {
            return super.getContatoMensagemRepository();
        }

        protected ModeloMensagemRepository getModeloMensagemRepository() {
            return super.getModeloMensagemRepository();
        }

        protected ProcessadorVariaveis getProcessadorVariaveis() {
            return super.getProcessadorVariaveis();
        }

        protected ContatoMensagemMapper getContatoMensagemMapper() {
            return super.getContatoMensagemMapper();
        }
    }
}