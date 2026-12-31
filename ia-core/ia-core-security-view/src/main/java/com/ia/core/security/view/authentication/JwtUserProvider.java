package com.ia.core.security.view.authentication;

import com.ia.core.security.service.model.authentication.JwtAuthenticationResponseDTO;
import com.ia.core.security.service.model.authentication.JwtUtil;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.security.service.model.user.UserPrivilegeDTO;
import com.ia.core.security.view.login.UserProvider;

import java.util.Collection;
import java.util.stream.Collectors;
import lombok.NoArgsConstructor;
/**
 * Provedor de jwt user.
 * <p>
 * Responsável por gerenciar as funcionalidades relacionadas a JwtUserProvider
 * dentro do sistema.
 * <p>
 * Utiliza {@link JwtUtil} estaticamente para extrair claims do token JWT,
 * obtendo a chave de assinatura via {@link JwtUtil#getSigningKey()} (que lê
 * o segredo da variável de ambiente {@code JWT_SECRET}).
 *
 * @since 1.0
 */
@NoArgsConstructor
public class JwtUserProvider
  implements UserProvider<JwtAuthenticationResponseDTO> {

  @Override
  public UserDTO get(JwtAuthenticationResponseDTO response) {
    if (response != null) {
      String token = response.getToken();
      String userCode = JwtUtil.extractSubject(token, JwtUtil.getSigningKey());
      String userName = JwtUtil.extractClaim(token, JwtUtil.getSigningKey(), JwtUtil.CLAIM_USER_NAME_KEY, String.class);
      Collection<String> functionalities = JwtUtil
          .extractClaim(token, JwtUtil.getSigningKey(), JwtUtil.CLAIM_FUNCTIONALITIES_KEY, Collection.class);
      return UserDTO.builder().userCode(userCode).userName(userName)
          .password(token).privileges(getPrivileges(functionalities))
          .build();
    }
    return UserDTO.builder().build();
  }

  /**
   * @param functionalities
   * @return
   */
  protected Collection<UserPrivilegeDTO> getPrivileges(Collection<String> functionalities) {
    return functionalities.stream().map(functionality -> {
      return UserPrivilegeDTO.builder()
          .privilege(PrivilegeDTO.builder().name(functionality).build())
          .build();
    }).collect(Collectors.toList());
  }

}
