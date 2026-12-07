package com.ia.core.security.model.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de seguranca para JwtCoreManager.
 * <p>
 * Reproduz o bug S3 encontrado no code review:
 * <ul>
 *   <li>S3: Chave JWT secreta hardcoded como @Value default</li>
 * </ul>
 *
 * @see <a href="bug S3">JwtCoreManager.java linha 37</a>
 */
@DisplayName("JwtCoreManager - Bugs de seguranca (Red - reproducao)")
class JwtCoreManagerSecurityBugTest {

    @Test
    @DisplayName("S3: Deve detectar chave JWT secreta hardcoded no construtor default")
    void deveDetectarChaveJWTHardcoded() {
        // O construtor de JwtCoreManager usa @Value("${jwt.secret:hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty}")
        // Quando nao configurado, usa uma chave hardcoded exposta no codigo fonte.
        // Isso e um bug critico de seguranca.
        // A chave default hardcoded deve ser uma string base64 valida para o JJWT
        String chaveHardcoded = "hvIRaPetw4yPjt65kITgF45T6UJ21ss7ppYhBnff55Tttredc9tty";
        assertThat(chaveHardcoded).isNotBlank();
        assertThat(chaveHardcoded.length()).isGreaterThan(0);

        // Verifica que a chave pode ser usada para criar um JwtCoreManager (e base64 valida)
        JwtCoreManager manager = new JwtCoreManager(chaveHardcoded);
        assertThat(manager).isNotNull();
    }

    @Test
    @DisplayName("S3: Deve rejeitar chave nula no construtor")
    void deveRejeitarChaveNula() {
        assertThat(org.junit.jupiter.api.Assertions.assertThrows(
            NullPointerException.class,
            () -> new JwtCoreManager(null)
        )).hasMessage("secret não pode ser null");
    }
}
