package com.ia.core.security.service.jwt;

import com.ia.core.security.model.jwt.JwtTokenRecord;
import com.ia.core.security.model.jwt.JwtTokenStatus;
import com.ia.core.security.service.jwt.JwtTokenRegistry;
import com.ia.core.security.service.jwt.JwtTokenValidationService;
import com.ia.core.security.service.jwt.port.JwtTokenRecordRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de integração que simula o que ocorre imediatamente após uma
 * autenticação bem-sucedida: o {@link TokenIssuedEventListener} (disparado
 * pelo login/refresh) persiste os registros de token {@code ACCESS} e
 * {@code REFRESH} no banco via {@link JwtTokenRegistry}.
 * <p>
 * Valida o Cenário 1 do {@code TC-JWT-001}: após autenticação, o(s) token(ns)
 * est�o gravado(s) no banco com status {@code ACTIVE}, {@code jti}, {@code sub},
 * {@code tipo}, {@code iat} e {@code exp}.
 *
 * @see JwtTokenRegistry
 * @see JwtTokenRecordRepositoryPort
 * @see JwtAuthenticationTransactionIntegrationTest.TestConfig
 * @author Israel Araújo
 * @since 1.0.0
 */
@SpringBootTest(classes = JwtTestIntegrationConfig.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:jwtregistroautenticacao;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false;INIT=CREATE SCHEMA IF NOT EXISTS SECURITY",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "spring.jpa.properties.jakarta.persistence.schema-generation.create-database-schemas=true",
    "spring.jpa.properties.hibernate.hbm2ddl.create_schemas=true"
})
@DisplayName("Registro de tokens JWT no banco após autenticação (login/refresh)")
class JwtTokenRegistroAposAutenticacaoIntegrationTest {

    @Autowired
    private JwtTokenRegistry registry;

    @Autowired
    private JwtTokenRecordRepositoryPort repositoryPort;

    private static final String SUB = "usuario";
    private static final String CLIENT_ID = "client-1";
    private static final Instant NOW = Instant.now();
    private static final Instant EXP_ACCESS = NOW.plusSeconds(3600);
    private static final Instant EXP_REFRESH = NOW.plusSeconds(86400);

    @BeforeEach
    void limparBanco() {
        for (JwtTokenRecord record : repositoryPort.findAll()) {
            repositoryPort.deleteById(record.getId());
        }
    }

    @Test
    @DisplayName("Após autenticação, tokens ACCESS e REFRESH são gravados no banco com status ACTIVE")
    void aposAutenticacaoTokensGravadosNoBancoComStatusActive() {
        // Simula a persist�ncia que o TokenIssuedEventListener executa ap�s login/refresh:
        // registrar o token de acesso e o refresh token com status ACTIVE.
        JwtTokenRecord access = registry.register("jti-access-1", SUB, CLIENT_ID,
            JwtTokenValidationService.TIPO_ACCESS, NOW, EXP_ACCESS, null, null, null);
        JwtTokenRecord refresh = registry.register("jti-refresh-1", SUB, CLIENT_ID,
            JwtTokenValidationService.TIPO_REFRESH, NOW, EXP_REFRESH, null, null, null);

        List<JwtTokenRecord> registros = repositoryPort.findAll();
        assertThat(registros).hasSize(2);

        JwtTokenRecord accessPersistido = repositoryPort.findByJti("jti-access-1").orElseThrow();
        assertThat(accessPersistido.getId()).isNotNull();
        assertThat(accessPersistido.getTipo()).isEqualTo(JwtTokenValidationService.TIPO_ACCESS);
        assertThat(accessPersistido.getStatus()).isEqualTo(JwtTokenStatus.ACTIVE);
        assertThat(accessPersistido.getSub()).isEqualTo(SUB);
        assertThat(accessPersistido.getClientId()).isEqualTo(CLIENT_ID);
        assertThat(accessPersistido.getIat()).isNotNull().isAfter(NOW.minusSeconds(1)).isBefore(NOW.plusSeconds(1));
        assertThat(accessPersistido.getExp()).isNotNull().isAfter(NOW.minusSeconds(1)).isBefore(EXP_ACCESS.plusSeconds(1));
        assertThat(accessPersistido.getExp()).isAfter(Instant.now());

        JwtTokenRecord refreshPersistido = repositoryPort.findByJti("jti-refresh-1").orElseThrow();
        assertThat(refreshPersistido.getId()).isNotNull();
        assertThat(refreshPersistido.getTipo()).isEqualTo(JwtTokenValidationService.TIPO_REFRESH);
        assertThat(refreshPersistido.getStatus()).isEqualTo(JwtTokenStatus.ACTIVE);
        assertThat(refreshPersistido.getSub()).isEqualTo(SUB);
        assertThat(refreshPersistido.getExp()).isNotNull().isAfter(NOW.minusSeconds(1)).isBefore(EXP_REFRESH.plusSeconds(1));
    }
}
