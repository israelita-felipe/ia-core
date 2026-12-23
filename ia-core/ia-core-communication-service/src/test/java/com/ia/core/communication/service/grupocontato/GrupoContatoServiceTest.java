package com.ia.core.communication.service.grupocontato;

import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoTranslator;
import com.ia.core.security.service.authorization.CoreAuthorizationManager;
import com.ia.core.security.service.lgpd.AuditHandlerChain;
import com.ia.core.security.service.lgpd.ContextBuilder;
import com.ia.core.security.service.lgpd.LgpdAuditHandler;
import com.ia.core.security.service.log.operation.LogOperationService;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.IServiceValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link GrupoContatoService} e sua configuração.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GrupoContatoService")
class GrupoContatoServiceTest {

  @Mock
  private BaseEntityRepository<GrupoContato> repository;
  @Mock
  private Mapper<GrupoContato, GrupoContatoDTO> mapper;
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
  @Mock
  private ContextBuilder contextBuilder;
  @Mock
  private IServiceValidator<GrupoContatoDTO> validator;
  @Mock
  private ApplicationEventPublisher eventPublisher;

  private GrupoContatoServiceConfig config;
  private GrupoContatoService service;

  @BeforeEach
  void setUp() {
    config = new GrupoContatoServiceConfig(repository, mapper, searchRequestMapper,
        translator, authorizationManager, logOperationService, lgpdAuditHandler,
        auditHandlerChain, contextBuilder, List.of(validator), eventPublisher);
    service = new GrupoContatoService(config);
  }

  @Test
  @DisplayName("deve expor o tipo de funcionalidade")
  void deveExporTipoFuncionalidade() {
    assertThat(service.getFunctionalityTypeName()).isEqualTo(GrupoContatoTranslator.GRUPO_CONTATO);
  }

  @Test
  @DisplayName("deve expor a configuração")
  void deveExporConfiguracao() {
    assertThat(service.getConfig()).isSameAs(config);
    assertThat(config.getValidators()).containsExactly(validator);
    assertThat(config.getRepository()).isSameAs(repository);
    assertThat(config.getMapper()).isSameAs(mapper);
    assertThat(config.getTranslator()).isSameAs(translator);
    assertThat(config.getAuthorizationManager()).isSameAs(authorizationManager);
  }
}
