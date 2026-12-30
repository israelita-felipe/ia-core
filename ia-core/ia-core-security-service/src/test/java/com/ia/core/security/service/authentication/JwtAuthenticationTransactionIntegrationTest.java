package com.ia.core.security.service.authentication;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.authentication.event.TokenIssuedEventListener;
import com.ia.core.security.service.authentication.event.TokenIssuedEventPublisher;
import com.ia.core.security.service.config.SecurityConfigurationProvider;
import com.ia.core.security.service.config.SecurityProperties;
import com.ia.core.security.service.jwt.JwtTokenRecordRepository;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenRegistryService;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.jwt.adapter.JwtTokenRecordRepositoryAdapter;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;
import com.ia.core.security.service.user.port.UserRepositoryPort;
import com.ia.core.service.mapper.BaseEntityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Teste de integração da transação de escrita e da persistência dos registros
 * de token no login e no refresh, usando H2 e os componentes reais de
 * persistência/validação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtAuthenticationService
 * @see TokenIssuedEventListener
 * @see JwtTokenRecordRepositoryPort
 */
@SpringBootTest(classes = JwtAuthenticationTransactionIntegrationTest.TestConfig.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:jwttransaction;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false;INIT=CREATE SCHEMA IF NOT EXISTS SECURITY",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "spring.jpa.properties.jakarta.persistence.schema-generation.create-database-schemas=true",
    "spring.jpa.properties.hibernate.hbm2ddl.create_schemas=true"
})
@DisplayName("Login/refresh JWT - transação de escrita e rollback")
class JwtAuthenticationTransactionIntegrationTest {

    private static final byte[] KEY_BYTES = new byte[32];
    private static final String SECRET;

    static {
        for (int i = 0; i < KEY_BYTES.length; i++) {
            KEY_BYTES[i] = (byte) (i + 1);
        }
        SECRET = Base64.getEncoder().encodeToString(KEY_BYTES);
    }

    /**
     * Porta controlável para simular falha de persistência em um tipo de token.
     */
    static class ToggleFailingPort implements JwtTokenRecordRepositoryPort {

        private final JwtTokenRecordRepositoryPort delegate;
        private final AtomicReference<String> failingTipo = new AtomicReference<>();

        ToggleFailingPort(JwtTokenRecordRepositoryPort delegate) {
            this.delegate = delegate;
        }

        void failOnTipo(String tipo) {
            failingTipo.set(tipo);
        }

        void reset() {
            failingTipo.set(null);
        }

        @Override
        public Optional<JwtTokenRecord> findByJti(String jti) {
            return delegate.findByJti(jti);
        }

        @Override
        public List<JwtTokenRecord> findBySub(String sub) {
            return delegate.findBySub(sub);
        }

        @Override
        public List<JwtTokenRecord> findBySubAndStatus(String sub, JwtTokenStatus status) {
            return delegate.findBySubAndStatus(sub, status);
        }

        @Override
        public List<JwtTokenRecord> findByClientId(String clientId) {
            return delegate.findByClientId(clientId);
        }

        @Override
        public List<JwtTokenRecord> findByStatus(JwtTokenStatus status) {
            return delegate.findByStatus(status);
        }

        @Override
        public List<JwtTokenRecord> findByExpBefore(Instant exp) {
            return delegate.findByExpBefore(exp);
        }

        @Override
        public long count() {
            return delegate.count();
        }

        @Override
        public List<JwtTokenRecord> findAll() {
            return delegate.findAll();
        }

        @Override
        public <S extends JwtTokenRecord> S save(S entity) {
            if (entity != null && entity.getTipo() != null
                && entity.getTipo().equals(failingTipo.get())) {
                throw new IllegalStateException("Falha simulada ao persistir token " + entity.getTipo());
            }
            return delegate.save(entity);
        }

        @Override
        public void deleteById(Long id) {
            delegate.deleteById(id);
        }

        @Override
        public Optional<JwtTokenRecord> findById(Long id) {
            return delegate.findById(id);
        }

        @Override
        public boolean existsById(Long id) {
            return delegate.existsById(id);
        }
    }

    @Configuration
    @ImportAutoConfiguration({
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        DataJpaRepositoriesAutoConfiguration.class,
        TransactionAutoConfiguration.class
    })
    @EnableTransactionManagement
    @EntityScan(basePackages = "com.ia.core.security.model.jwt")
    @EnableJpaRepositories(basePackages = "com.ia.core.security.service.jwt")
    static class TestConfig {

        @Bean
        ToggleFailingPort jwtTokenRecordRepositoryPort(JwtTokenRecordRepository repository) {
            return new ToggleFailingPort(new JwtTokenRecordRepositoryAdapter(repository));
        }

        @Bean
        JwtTokenRegistry jwtTokenRegistry(ToggleFailingPort port) {
            return new JwtTokenRegistryService(port);
        }

        @Bean
        JwtTokenValidationService jwtTokenValidationService(JwtTokenRegistry registry) {
            return new JwtTokenValidationService(registry, Caffeine.newBuilder().build());
        }

        @Bean
        TokenIssuedEventPublisher tokenIssuedEventPublisher(ApplicationEventPublisher publisher) {
            return new TokenIssuedEventPublisher(publisher);
        }

        @Bean
        TokenIssuedEventListener tokenIssuedEventListener(JwtTokenRegistry registry) {
            return new TokenIssuedEventListener(registry);
        }

        @Bean
        SecurityConfigurationProvider securityConfigurationProvider() {
            SecurityProperties properties = new SecurityProperties();
            properties.getJwt().setSecret(SECRET);
            properties.getJwt().setExpiration(3_600_000L);
            properties.getJwt().setRefreshExpiration(86_400_000L);
            SecurityConfigurationProvider provider = mock(SecurityConfigurationProvider.class);
            when(provider.getSecurityProperties()).thenReturn(properties);
            return provider;
        }

        @Bean
        JwtCoreManager jwtCoreManager(SecurityConfigurationProvider provider,
                                      TokenIssuedEventPublisher publisher,
                                      JwtTokenValidationService validationService) {
            return new JwtCoreManager(provider, publisher, validationService);
        }

        @Bean
        UserRepositoryPort userRepositoryPort() {
            UserRepositoryPort repository = mock(UserRepositoryPort.class);
            when(repository.findByUserCode("usuario")).thenReturn(Optional.of(new User()));
            return repository;
        }

        @Bean
        PrivilegeRepositoryPort privilegeRepositoryPort() {
            return mock(PrivilegeRepositoryPort.class);
        }

        @SuppressWarnings("unchecked")
        @Bean
        BaseEntityMapper<User, com.ia.core.security.service.model.user.UserDTO> baseEntityMapper() {
            BaseEntityMapper<User, com.ia.core.security.service.model.user.UserDTO> mapper =
                mock(BaseEntityMapper.class);
            when(mapper.toDTO(any())).thenReturn(
                com.ia.core.security.service.model.user.UserDTO.builder()
                    .userCode("usuario")
                    .userName("Nome")
                    .password("senha")
                    .build());
            return mapper;
        }

        @Bean
        JwtAuthenticationService jwtAuthenticationService(
            UserRepositoryPort userRepository,
            PrivilegeRepositoryPort privilegeRepository,
            BaseEntityMapper<User, com.ia.core.security.service.model.user.UserDTO> mapper,
            JwtCoreManager jwtCoreManager,
            SecurityConfigurationProvider securityConfigurationProvider) {
            return new CoreJwtAuthenticationService(userRepository, privilegeRepository,
                mapper, jwtCoreManager, securityConfigurationProvider);
        }
    }

    @Autowired
    private JwtAuthenticationService authenticationService;

    @Autowired
    private ToggleFailingPort port;

    @Autowired
    private JwtTokenRecordRepositoryPort repositoryPort;

    @Autowired
    private JwtCoreManager jwtCoreManager;

    @BeforeEach
    void limpar() {
        port.reset();
        for (JwtTokenRecord record : repositoryPort.findAll()) {
            repositoryPort.deleteById(record.getId());
        }
    }

    private SecretKey signingKey() {
        return JwtUtil.buildSecretKey(SECRET);
    }

    private String jtiDe(String token) {
        return JwtUtil.extractClaim(token, signingKey(), JwtUtil.CLAIM_JTI_KEY, String.class);
    }

    private JwtAuthenticationResponseDTO login() throws Exception {
        return (JwtAuthenticationResponseDTO) authenticationService.login(
            new AuthenticationRequest("usuario", "senha"),
            (armazenada, informada) -> true);
    }

    @Test
    @DisplayName("Login persiste ACCESS e REFRESH ACTIVE em transação de escrita")
    void loginPersisteRegistrosAccessERefresh() throws Exception {
        JwtAuthenticationResponseDTO response = login();

        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getRefreshToken()).isNotBlank();
        String accessJti = jtiDe(response.getToken());
        String refreshJti = jtiDe(response.getRefreshToken());

        List<JwtTokenRecord> registros = repositoryPort.findAll();
        assertThat(registros).hasSize(2);

        JwtTokenRecord access = repositoryPort.findByJti(accessJti).orElseThrow();
        assertThat(access.getTipo()).isEqualTo(JwtTokenValidationService.TIPO_ACCESS);
        assertThat(access.getStatus()).isEqualTo(JwtTokenStatus.ACTIVE);
        assertThat(access.getSub()).isEqualTo("usuario");
        assertThat(access.getIat()).isNotNull();
        assertThat(access.getExp()).isAfter(Instant.now());

        JwtTokenRecord refresh = repositoryPort.findByJti(refreshJti).orElseThrow();
        assertThat(refresh.getTipo()).isEqualTo(JwtTokenValidationService.TIPO_REFRESH);
        assertThat(refresh.getStatus()).isEqualTo(JwtTokenStatus.ACTIVE);
        assertThat(refresh.getSub()).isEqualTo("usuario");
        assertThat(refresh.getIat()).isNotNull();
        assertThat(refresh.getExp()).isAfter(Instant.now());

        assertThat(jwtCoreManager.validateToken(response.getToken())).isTrue();
        assertThat(jwtCoreManager.validateRefreshToken(response.getRefreshToken())).isTrue();
    }

    @Test
    @DisplayName("Falha ao persistir REFRESH no login reverte o ACCESS e não entrega tokens")
    void falhaAoPersistirRefreshNoLoginReverteTransacao() {
        port.failOnTipo(JwtTokenValidationService.TIPO_REFRESH);

        assertThatThrownBy(this::login)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("REFRESH");

        assertThat(repositoryPort.count()).isZero();
    }

    @Test
    @DisplayName("Refresh gera novo ACCESS e mantém o REFRESH na mesma transação")
    void refreshGeraNovoAccessEMantemRefresh() throws Exception {
        JwtAuthenticationResponseDTO login = login();
        String refreshJti = jtiDe(login.getRefreshToken());

        AuthenticationRequest refreshRequest =
            new AuthenticationRequest(login.getRefreshToken());
        JwtAuthenticationResponseDTO refreshed = (JwtAuthenticationResponseDTO)
            authenticationService.refreshToken(refreshRequest);

        assertThat(refreshed.getToken()).isNotEqualTo(login.getToken());
        assertThat(refreshed.getRefreshToken()).isEqualTo(login.getRefreshToken());
        String novoAccessJti = jtiDe(refreshed.getToken());
        assertThat(novoAccessJti).isNotEqualTo(jtiDe(login.getToken()));

        List<JwtTokenRecord> registros = repositoryPort.findAll();
        assertThat(registros).hasSize(3);
        assertThat(repositoryPort.findByJti(novoAccessJti)).isPresent()
            .get()
            .satisfies(record -> {
                assertThat(record.getTipo()).isEqualTo(JwtTokenValidationService.TIPO_ACCESS);
                assertThat(record.getStatus()).isEqualTo(JwtTokenStatus.ACTIVE);
            });
        assertThat(repositoryPort.findByJti(refreshJti)).isPresent();
    }

    @Test
    @DisplayName("Falha ao persistir novo ACCESS no refresh reverte a transação")
    void falhaAoPersistirAccessNoRefreshReverteTransacao() throws Exception {
        JwtAuthenticationResponseDTO login = login();
        long registrosAntes = repositoryPort.count();
        port.failOnTipo(JwtTokenValidationService.TIPO_ACCESS);

        assertThatThrownBy(() -> authenticationService.refreshToken(
            new AuthenticationRequest(login.getRefreshToken())))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("ACCESS");

        assertThat(repositoryPort.count()).isEqualTo(registrosAntes);
        assertThat(jwtCoreManager.validateRefreshToken(login.getRefreshToken())).isTrue();
    }
}
