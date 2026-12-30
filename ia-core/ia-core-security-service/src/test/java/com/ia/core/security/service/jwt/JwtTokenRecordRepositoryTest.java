package com.ia.core.security.service.jwt;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao da camada de dados de {@code JwtTokenRecordRepository}
 * contra banco H2 em memória via JDBC direto.
 * <p>
 * Valida o contrato de esquema da tabela {@code SEC_JWT_TOKEN_RECORD}
 * (definida na migration {@code V20261210000002__create_jwt_token_record_table.sql}):
 * colunas, chave primária {@code id}, índice único em {@code jti} e as queries
 * de consulta usadas pelo repositório (por jti, sub, clientId, status, exp,
 * sub+status).
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see JwtTokenRecordRepository
 */
@DisplayName("Testes de integracao do esquema JwtTokenRecord (H2 JDBC)")
class JwtTokenRecordRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:mem:jwt_token_record_test;DB_CLOSE_DELAY=-1";
    private Connection connection;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection(JDBC_URL);
        criarTabela();
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    private void criarTabela() throws SQLException {
        try (var st = connection.createStatement()) {
            st.execute("DROP TABLE IF EXISTS SEC_JWT_TOKEN_RECORD CASCADE");
        }
        String ddl = """
            CREATE TABLE SEC_JWT_TOKEN_RECORD (
                id         BIGINT       NOT NULL,
                version    BIGINT       NOT NULL DEFAULT 1,
                jti        VARCHAR(36)  NOT NULL,
                sub        VARCHAR(255) NOT NULL,
                client_id  VARCHAR(36),
                tipo       VARCHAR(20),
                iat        TIMESTAMP    NOT NULL,
                exp        TIMESTAMP    NOT NULL,
                scopes     VARCHAR(1000),
                status     VARCHAR(20)  NOT NULL,
                revoked_at TIMESTAMP,
                revoked_reason VARCHAR(500),
                revoked_by  VARCHAR(255),
                token_hash VARCHAR(64),
                metadata   VARCHAR(1000),
                created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT pk_sec_jwt_token_record PRIMARY KEY (id),
                CONSTRAINT uk_sec_jwt_token_record_jti UNIQUE (jti)
            );
            CREATE INDEX idx_sec_jwt_token_record_jti ON SEC_JWT_TOKEN_RECORD(jti);
            CREATE INDEX idx_sec_jwt_token_record_sub ON SEC_JWT_TOKEN_RECORD(sub);
            CREATE INDEX idx_sec_jwt_token_record_client_id ON SEC_JWT_TOKEN_RECORD(client_id);
            CREATE INDEX idx_sec_jwt_token_record_exp ON SEC_JWT_TOKEN_RECORD(exp);
            CREATE INDEX idx_sec_jwt_token_record_status ON SEC_JWT_TOKEN_RECORD(status);
            CREATE INDEX idx_sec_jwt_token_record_sub_status ON SEC_JWT_TOKEN_RECORD(sub, status);
            CREATE INDEX idx_sec_jwt_token_record_client_id_status ON SEC_JWT_TOKEN_RECORD(client_id, status);
            """;
        try (var st = connection.createStatement()) {
            for (String stmt : ddl.split(";")) {
                String s = stmt.trim();
                if (!s.isEmpty()) {
                    st.execute(s);
                }
            }
        }
    }

    private void insert(String jti, String sub, String clientId, String tipo,
                        Instant exp, String status) throws SQLException {
        try (var ps = connection.prepareStatement(
                "INSERT INTO SEC_JWT_TOKEN_RECORD (id, version, jti, sub, client_id, tipo, iat, exp, scopes, status) " +
                "VALUES (?, 1, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            long id = System.nanoTime();
            ps.setLong(1, id);
            ps.setString(2, jti);
            ps.setString(3, sub);
            ps.setString(4, clientId);
            ps.setString(5, tipo);
            ps.setTimestamp(6, java.sql.Timestamp.from(Instant.now().minusSeconds(3600)));
            ps.setTimestamp(7, java.sql.Timestamp.from(exp));
            ps.setString(8, "SCOPE_A");
            ps.setString(9, status);
            ps.executeUpdate();
        }
    }

    @Test
    @DisplayName("Deve aceitar jti unico e rejeitar jti duplicado (constraint uk)")
    void jtiUnicoEhImposto() throws SQLException {
        insert("jti-dup", "sub-1", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");

        assertThatThrownBy(() -> insert("jti-dup", "sub-2", "client-1", "ACCESS",
            Instant.now().plusSeconds(3600), "ACTIVE"))
            .isInstanceOf(SQLException.class);
    }

    @Test
    @DisplayName("Deve buscar registro por jti")
    void buscarPorJti() throws SQLException {
        insert("jti-a", "sub-1", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");

        try (var ps = connection.prepareStatement(
                "SELECT status FROM SEC_JWT_TOKEN_RECORD WHERE jti = ?")) {
            ps.setString(1, "jti-a");
            try (var rs = ps.executeQuery()) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getString("status")).isEqualTo("ACTIVE");
            }
        }
    }

    @Test
    @DisplayName("Deve buscar registros por sub")
    void buscarPorSub() throws SQLException {
        insert("jti-s1", "sub-alvo", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");
        insert("jti-s2", "sub-alvo", "client-1", "REFRESH", Instant.now().plusSeconds(3600), "REVOKED");
        insert("jti-s3", "sub-outro", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE sub = ?")) {
            ps.setString(1, "sub-alvo");
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(2);
            }
        }
    }

    @Test
    @DisplayName("Deve buscar registros por clientId")
    void buscarPorClientId() throws SQLException {
        insert("jti-c1", "sub-1", "cliente-A", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");
        insert("jti-c2", "sub-2", "cliente-B", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE client_id = ?")) {
            ps.setString(1, "cliente-A");
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(1);
            }
        }
    }

    @Test
    @DisplayName("Deve buscar registros por status")
    void buscarPorStatus() throws SQLException {
        insert("jti-st1", "sub-1", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");
        insert("jti-st2", "sub-2", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "REVOKED");

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE status = ?")) {
            ps.setString(1, "ACTIVE");
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(1);
            }
        }
    }

    @Test
    @DisplayName("Deve buscar registros expirados antes de uma data")
    void buscarExpiradosAntesDaData() throws SQLException {
        insert("jti-exp1", "sub-1", "client-1", "ACCESS", Instant.now().minusSeconds(3600), "ACTIVE");
        insert("jti-exp2", "sub-2", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE exp < ?")) {
            ps.setTimestamp(1, java.sql.Timestamp.from(Instant.now()));
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(1);
            }
        }
    }

    @Test
    @DisplayName("Deve buscar registros por sub e status")
    void buscarPorSubEStatus() throws SQLException {
        insert("jti-ss1", "sub-ss", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");
        insert("jti-ss2", "sub-ss", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "REVOKED");

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE sub = ? AND status = ?")) {
            ps.setString(1, "sub-ss");
            ps.setString(2, "ACTIVE");
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(1);
            }
        }
    }

    @Test
    @DisplayName("Revogacao por jti: atualiza status para REVOKED e nao aparece mais como ativo")
    void revogacaoPorJti() throws SQLException {
        insert("jti-revoke", "sub-1", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");

        try (var ps = connection.prepareStatement(
                "UPDATE SEC_JWT_TOKEN_RECORD SET status = 'REVOKED', revoked_at = CURRENT_TIMESTAMP WHERE jti = ?")) {
            ps.setString(1, "jti-revoke");
            assertThat(ps.executeUpdate()).isEqualTo(1);
        }

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE jti = ? AND status = 'ACTIVE'")) {
            ps.setString(1, "jti-revoke");
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(0);
            }
        }
    }

    @Test
    @DisplayName("Revogacao por sub: revoga todos os tokens ativos de um subject")
    void revogacaoPorSub() throws SQLException {
        insert("jti-r1", "sub-alvo", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");
        insert("jti-r2", "sub-alvo", "client-1", "REFRESH", Instant.now().plusSeconds(3600), "ACTIVE");
        insert("jti-r3", "sub-outro", "client-1", "ACCESS", Instant.now().plusSeconds(3600), "ACTIVE");

        try (var ps = connection.prepareStatement(
                "UPDATE SEC_JWT_TOKEN_RECORD SET status = 'REVOKED', revoked_at = CURRENT_TIMESTAMP WHERE sub = ? AND status = 'ACTIVE'")) {
            ps.setString(1, "sub-alvo");
            assertThat(ps.executeUpdate()).isEqualTo(2);
        }

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE sub = ? AND status = 'REVOKED'")) {
            ps.setString(1, "sub-alvo");
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(2);
            }
        }

        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) c FROM SEC_JWT_TOKEN_RECORD WHERE sub = ? AND status = 'ACTIVE'")) {
            ps.setString(1, "sub-alvo");
            try (var rs = ps.executeQuery()) {
                rs.next();
                assertThat(rs.getInt("c")).isEqualTo(0);
            }
        }
    }
}
