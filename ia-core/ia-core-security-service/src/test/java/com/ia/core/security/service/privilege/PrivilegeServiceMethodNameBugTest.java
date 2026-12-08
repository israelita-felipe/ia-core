package com.ia.core.security.service.privilege;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;

/**
 * Testes de funcionamento para PrivilegeService.
 * <p>
 * Reproduz o bug F2 encontrado no code review:
 * <ul>
 *   <li>F2: Metodo exitsByName com erro de digitação (deveria ser existsByName)</li>
 * </ul>
 *
 * @see <a href="bug F2">PrivilegeService.java linha 75</a>
 */
@DisplayName("PrivilegeService - Bug de nome do metodo (Red - reproducao)")
class PrivilegeServiceMethodNameBugTest {

    @Test
    @DisplayName("F2: Deve confirmar que existsByName existe (nome correto)")
    void deveConfirmarQueExistsByNameExiste() {
        boolean metodoExistsExiste = java.util.Arrays.stream(PrivilegeService.class.getDeclaredMethods())
            .anyMatch(m -> m.getName().equals("existsByName"));

        // CORRIGIDO: O metodo agora esta nomeado corretamente "existsByName"
        assertThat(metodoExistsExiste).isTrue();
    }

    @Test
    @DisplayName("F2: Deve confirmar que exitsByName (nome errado) existe como deprecated")
    void deveConfirmarQueExitsByNameExisteComoDeprecated() {
        boolean metodoExitsExiste = java.util.Arrays.stream(PrivilegeService.class.getDeclaredMethods())
            .anyMatch(m -> m.getName().equals("exitsByName"));

        // O metodo com nome errado ainda existe como deprecated para compatibilidade
        assertThat(metodoExitsExiste).isTrue();
    }
}
