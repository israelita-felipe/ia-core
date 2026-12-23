package com.ia.core.security.view.functionality;

import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.view.privilege.PrivilegeManager;
import com.ia.core.view.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes do gerenciador de funcionalidades da view.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultViewFunctionalityManager")
class DefaultViewFunctionalityManagerTest {

  @Mock
  private PrivilegeManager privilegeManager;

  @Mock
  private FunctionalityMapper functionalityMapper;

  @Mock
  private HasFunctionality hasFunctionality;

  @Mock
  private Functionality functionality;

  @Test
  @DisplayName("registra as funcionalidades das views informadas")
  void deveRegistrarFuncionalidades() {
    when(hasFunctionality.registryFunctionalities(any()))
        .thenReturn(Set.of());

    new DefaultViewFunctionalityManager(privilegeManager, Arrays.asList(hasFunctionality, null),
        functionalityMapper);

    verify(hasFunctionality).registryFunctionalities(any());
  }

  @Test
  @DisplayName("tolera coleção nula de funcionalidades")
  void deveTolerarColecaoNula() {
    DefaultViewFunctionalityManager manager = new DefaultViewFunctionalityManager(
        privilegeManager, null, functionalityMapper);

    manager.registryFunctionalities(null);

    verify(hasFunctionality, never()).registryFunctionalities(any());
  }

  @Test
  @DisplayName("salva o privilégio quando ele ainda não existe")
  void deveSalvarPrivilegioNovo() {
    DefaultViewFunctionalityManager manager = new DefaultViewFunctionalityManager(
        privilegeManager, List.of(), functionalityMapper);
    when(functionality.getName()).thenReturn("Papel");
    when(functionality.getType()).thenReturn(
        com.ia.core.security.model.privilege.PrivilegeType.USER);
    when(privilegeManager.existsByName("Papel")).thenReturn(false);

    manager.addFunctionality(functionality);

    verify(privilegeManager).save(any(PrivilegeDTO.class));
  }

  @Test
  @DisplayName("não salva privilégio já existente")
  void naoDeveSalvarPrivilegioExistente() {
    DefaultViewFunctionalityManager manager = new DefaultViewFunctionalityManager(
        privilegeManager, List.of(), functionalityMapper);
    when(functionality.getName()).thenReturn("Papel");
    when(privilegeManager.existsByName("Papel")).thenReturn(true);

    manager.addFunctionality(functionality);

    verify(privilegeManager, never()).save(any());
  }

  @Test
  @DisplayName("tolera erro de validação ao salvar o privilégio")
  void deveTolerarErroDeValidacao() {
    DefaultViewFunctionalityManager manager = new DefaultViewFunctionalityManager(
        privilegeManager, List.of(), functionalityMapper);
    when(functionality.getName()).thenReturn("Papel");
    when(privilegeManager.existsByName("Papel")).thenReturn(false);
    when(privilegeManager.save(any())).thenThrow(new ValidationException("invalido"));

    manager.addFunctionality(functionality);

    verify(privilegeManager).save(any());
  }
}
