package com.ia.core.security.view.authorization;

import com.ia.core.security.service.model.authorization.CoreSecurityAuthorizationManager.HasRoles;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes dos gerenciadores de autorização de views.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("Gerenciadores de autorização de view")
class CoreSecurityViewAuthorizationManagerTest {

  private final CoreViewAuthorizationManager manager = new CoreViewAuthorizationManager() {
    @Override
    public HasRoles getCurrentRoles() {
      return () -> List.of("Papel");
    }
  };

  @Test
  @DisplayName("nega acesso quando não há papéis registrados")
  void deveNegarSemPapeis() {
    assertThat(manager.check(String.class, true)).isFalse();
  }

  @Test
  @DisplayName("permite acesso quando o papel do usuário está registrado")
  void devePermitirComPapel() {
    manager.registerAccess(String.class, true, "Papel");

    assertThat(manager.check(String.class, true)).isTrue();
    assertThat(manager.getRoleAccess(String.class)).containsExactly("Papel");
    assertThat(manager.mustBeAuthenticated(String.class)).isTrue();
  }

  @Test
  @DisplayName("permite acesso a views que não exigem autenticação")
  void devePermitirSemAutenticacao() {
    manager.registerAccess(Integer.class, false);

    assertThat(manager.check(Integer.class, false)).isTrue();
    assertThat(manager.mustBeAuthenticated(Integer.class)).isFalse();
    assertThat(manager.getRoleAccess(Integer.class)).isEmpty();
  }

  @Test
  @DisplayName("nega acesso quando a view exige autenticação e o usuário não está autenticado")
  void deveNegarSemAutenticacao() {
    manager.registerAccess(Long.class, true, "Outro");

    assertThat(manager.check(Long.class, false)).isFalse();
    assertThat(manager.check(Long.class, true)).isFalse();
  }

  @Test
  @DisplayName("permite tudo quando todas as operações estão habilitadas")
  void devePermitirQuandoTudoHabilitado() {
    manager.enableAll(true);

    assertThat(manager.isEnabledAll()).isTrue();
    assertThat(manager.check(String.class, true)).isTrue();
    assertThat(manager.check(String.class, false)).isFalse();
    manager.registerAccess(String.class, false);
    assertThat(manager.check(String.class, false)).isTrue();
    assertThat(manager.getAccessMap()).containsKey(String.class);
    assertThat(manager.getAuthenticationMap()).containsEntry(String.class, false);
  }

  @Test
  @DisplayName("combina papéis já registrados")
  void deveCombinarPapeis() {
    manager.registerAccess(String.class, true, "A");
    manager.registerAccess(String.class, true, "B");

    assertThat(manager.getRoleAccess(String.class)).containsExactlyInAnyOrder("A", "B");
  }

  @Test
  @DisplayName("expõe as flags de operação")
  void deveExporFlags() {
    assertThat(manager.isUpdateEnabled()).isFalse();
    manager.setUpdateEnabled(true);
    manager.setDeleteEnabled(true);
    manager.setCreateEnabled(true);
    manager.setReadEnabled(true);
    manager.setUpdateEnabled(false);

    assertThat(manager.isUpdateEnabled()).isFalse();
    assertThat(manager.isDeleteEnabled()).isTrue();
    assertThat(manager.isCreateEnabled()).isTrue();
    assertThat(manager.isReadEnabled()).isTrue();
  }
}
