package com.ia.core.security.service.log.operation;

import static org.assertj.core.api.Assertions.assertThat;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import com.ia.core.security.service.log.operation.LogOperationService.LogOperationEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de estado para LogOperationService.
 * <p>
 * Reproduz o bug C2 encontrado no code review:
 * <ul>
 *   <li>C2: listeners e listenerEvaluator estaticos compartilhados entre instancias</li>
 * </ul>
 *
 * @see <a href="bug C2">LogOperationService.java linhas 47-50</a>
 */
@DisplayName("LogOperationService - Bugs de estado compartilhado (Red - reproducao)")
class LogOperationServiceBugTest {

    @Test
    @DisplayName("C2: Deve detectar que listeners NAO e mais estatico (de instancia)")
    void deveDetectarListenersNaoEstaticoPorReflexao() throws Exception {
        Field listenersField = LogOperationService.class.getDeclaredField("listeners");
        int modifiers = listenersField.getModifiers();

        // CORRIGIDO: listeners nao e mais static, e de instancia.
        // Cada instancia tem seu proprio mapa de listeners.
        assertThat(Modifier.isStatic(modifiers)).isFalse();
    }

    @Test
    @DisplayName("C2: Deve detectar que listenerEvaluator NAO e mais estatico (de instancia)")
    void deveDetectarListenerEvaluatorNaoEstaticoPorReflexao() throws Exception {
        Field evaluatorField = LogOperationService.class.getDeclaredField("listenerEvaluator");
        int modifiers = evaluatorField.getModifiers();

        // CORRIGIDO: listenerEvaluator nao e mais static, e de instancia.
        assertThat(Modifier.isStatic(modifiers)).isFalse();
    }

    @Test
    @DisplayName("C2: LogOperationEnum possui valores esperados")
    void deveTerValoresDeOperacaoEsperados() {
        assertThat(LogOperationEnum.values()).containsExactly(
            LogOperationEnum.BEFORE_PERSIST,
            LogOperationEnum.BEFORE_UPDATE,
            LogOperationEnum.BEFORE_DELETE,
            LogOperationEnum.AFTER_PERSIST,
            LogOperationEnum.AFTER_UPDATE,
            LogOperationEnum.AFTER_DELETE,
            LogOperationEnum.ANY
        );
    }
}
