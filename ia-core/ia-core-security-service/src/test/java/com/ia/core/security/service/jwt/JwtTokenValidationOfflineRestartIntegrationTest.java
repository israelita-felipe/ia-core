package com.ia.core.security.service.jwt;

import com.github.benmanes.caffeine.cache.Caffeine;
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

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de integração que simula o cen�rio em que a app REST cai e a view continua
 * em execu��o: o token JWT continua v�lido mesmo ap�s reiniciar a app REST porque
 * o registro de token persiste no banco e a valida��o offline (via
 * {@link JwtTokenValidationService}) consulta esse registro independente da
 * inst�ncia da aplica��o.
 * <p>
 * Valida o Cen�rio 3 do {@code TC-JWT-001}: a valida\u00e7�o off-line consulta o
 * registro persistido (port/adapter) e exige {@code status = ACTIVE},
 * {@code exp} n�o expirado e {@code tipo} compat�vel. Mesmo ap�s um "rein�cio"
 * (nova inst�ncia do servi�o lendo o mesmo banco H2), o token permanece v�lido
 * enquanto o registro estiver ativo e n�o expirado; � rejeitado quando
 * expirado, revogado ou com tipo divergente.
 *
 * @see JwtTokenValidationService
 * @see JwtTokenRegistry
 * @see JwtTokenRecordRepositoryPort
 * @author Israel Araújo
 * @since 1.0.0
 */
@SpringBootTest(classes = JwtTestIntegrationConfig.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:jwtvalidacaoreinicio;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false;INIT=CREATE SCHEMA IF NOT EXISTS SECURITY",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false",
    "spring.jpa.properties.jakarta.persistence.schema-generation.create-database-schemas=true",
    "spring.jpa.properties.hibernate.hbm2ddl.create_schemas=true"
})
@DisplayName("Validação offline de token JWT após reinício da app REST")
class JwtTokenValidationOfflineRestartIntegrationTest {

    @Autowired
    private JwtTokenRegistry registry;

    @Autowired
    private JwtTokenRecordRepositoryPort repositoryPort;

    private static final String JTI = "jti-acesso-1";
    private static final String SUB = "usuario";
    private static final String CLIENT_ID = "client-1";
    private static final Instant NOW = Instant.now();
    private static final Instant EXP = NOW.plusSeconds(3600);

    @BeforeEach
    void limparBanco() {
        for (JwtTokenRecord record : repositoryPort.findAll()) {
            repositoryPort.deleteById(record.getId());
        }
    }

    private JwtTokenValidationService novaInstanciaValidacao() {
        // Simula uma nova inst�ncia do servi�o de valida��o ap�s rein�cio da app REST,
        // lendo o mesmo banco de dados (mesmo H2 em mem�ria compartilhado).
        return new JwtTokenValidationService(registry, Caffeine.newBuilder().build());
    }

    @Test
    @DisplayName("Token continua v�lido ap�s rein�cio da app REST (registro persiste no banco)")
    void tokenContinuaValidoAposReinicioDaAppRest() {
        // Sess�o anterior da app REST: registra o token emitido ap�s autentica��o.
        registry.register(JTI, SUB, CLIENT_ID,
            JwtTokenValidationService.TIPO_ACCESS, NOW, EXP, null, null, null);

        // Valida��o na sess�o atual.
        assertThat(novaInstanciaValidacao().isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isTrue();

        // Rein�cio da app REST: nova inst�ncia do servi�o lendo o MESMO banco.
        // O token continua v�lido porque o registro persiste ativo e n�o expirado.
        assertThat(novaInstanciaValidacao().isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isTrue();
    }

    @Test
    @DisplayName("Ap�s rein�cio, token expirado (exp persistido) é rejeitado")
    void aposReinicioTokenExpiradoERejeitado() {
        Instant expPassado = NOW.minusSeconds(3600);
        registry.register(JTI, SUB, CLIENT_ID,
            JwtTokenValidationService.TIPO_ACCESS, NOW, expPassado, null, null, null);

        assertThat(novaInstanciaValidacao().isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
    }

    @Test
    @DisplayName("Ap�s rein�cio, token revogado (status persistido) é rejeitado")
    void aposReinicioTokenRevogadoERejeitado() {
        registry.register(JTI, SUB, CLIENT_ID,
            JwtTokenValidationService.TIPO_ACCESS, NOW, EXP, null, null, null);
        registry.updateStatus(JTI, JwtTokenStatus.REVOKED);

        assertThat(novaInstanciaValidacao().isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
    }

    @Test
    @DisplayName("Ap�s rein�cio, tipo divergente (tipo persistido) é rejeitado")
    void aposReinicioTipoDivergenteERejeitado() {
        registry.register(JTI, SUB, CLIENT_ID,
            JwtTokenValidationService.TIPO_REFRESH, NOW, EXP, null, null, null);

        assertThat(novaInstanciaValidacao().isValid(JTI, JwtTokenValidationService.TIPO_ACCESS)).isFalse();
        assertThat(novaInstanciaValidacao().isValid(JTI, JwtTokenValidationService.TIPO_REFRESH)).isTrue();
    }
}
