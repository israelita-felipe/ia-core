package com.ia.core.security.view.components.login;

import com.ia.core.security.model.authentication.AuthenticationRequest;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.view.authentication.AuthenticationDetails;
import com.ia.core.view.components.form.viewModel.FormViewModel;
import java.util.function.Consumer;

/**
 * @author Israel Araújo
 */
public abstract class LoginViewModel
  extends FormViewModel<AuthenticationRequest> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LoginViewModel.class);


  /**
   * @param readOnly
   */
  public LoginViewModel(LoginViewModelConfig config) {
    super(config);
  }

  @Override
  public LoginViewModelConfig getConfig() {
    return super.getConfig().cast();
  }

  /**
   * @return primeiro login
   */
  public boolean isFirstLogin() {
    return getConfig().getDetails().initializeSecurity();
  }

  /**
   * Cria o primeiro usuário do sistema.
   *
   * @param onSucess callback de sucesso
   * @param onFail   callback de falha
   */
  public void createFirstUser(Consumer<UserDTO> onSucess, Runnable onFail) {
    try {
      AuthenticationDetails details = getConfig().getDetails();
      details.createFirstUser(getModel());
      UserDTO user = details.getAuthenticatedUser();
      if (user != null) {
        onSucess.accept(user);
        log.info("Usuário {} logado", user);
      }
    } catch (Exception error) {
      onFail.run();
      log.info("Falha ao criar primeiro usuário.\n{}",
               error.getLocalizedMessage());
    }
  }

  /**
   * Executa o login.
   *
   * @param onSucess callback de sucesso
   * @param onFail   callback de falha
   */
  public void login(Consumer<UserDTO> onSucess, Runnable onFail) {
    try {
      AuthenticationDetails details = getConfig().getDetails();
      details.authenticate(getModel());
      UserDTO user = details.getAuthenticatedUser();
      if (user != null) {
        onSucess.accept(user);
        log.info("Usuário {} logado", user);
      }
    } catch (Exception error) {
      onFail.run();
      log.info("Falha de autenticação.\n{}", error.getLocalizedMessage());
    }
  }

}
