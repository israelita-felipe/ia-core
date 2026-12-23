package com.ia.core.security.service.functionality;

import com.ia.core.security.model.functionality.Functionality;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.model.privilege.PrivilegeType;
import com.ia.core.security.service.model.functionality.FunctionalityMapper;
import com.ia.core.security.service.model.functionality.HasFunctionality;
import com.ia.core.security.service.privilege.port.PrivilegeRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de {@link DefaultFunctionalityManager}: registro automático das
 * funcionalidades dos serviços e persistência dos privilégios.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultFunctionalityManager")
class DefaultFunctionalityManagerTest {

    @Mock
    private PrivilegeRepositoryPort privilegeRepository;

    @Mock
    private FunctionalityMapper functionalityMapper;

    private static HasFunctionality service(String nome) {
        return new HasFunctionality() {
            @Override
            public String getFunctionalityTypeName() {
                return nome;
            }

            @Override
            public java.util.Set<Functionality> registryFunctionalities(
                com.ia.core.security.service.model.functionality.FunctionalityManager manager) {
                manager.addFunctionality(getFunctionalityTypeName(), PrivilegeType.SYSTEM);
                return java.util.Set.of();
            }
        };
    }

    @Test
    @DisplayName("Registra as funcionalidades dos serviços informados no construtor")
    void construtorRegistraFuncionalidades() {
        when(privilegeRepository.existsByName("USER")).thenReturn(false);
        when(privilegeRepository.save(any(Privilege.class))).thenAnswer(inv -> inv.getArgument(0));

        new DefaultFunctionalityManager(privilegeRepository, List.of(service("USER")), functionalityMapper);

        ArgumentCaptor<Privilege> captor = ArgumentCaptor.forClass(Privilege.class);
        verify(privilegeRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("USER");
        assertThat(captor.getValue().getType()).isEqualTo(PrivilegeType.SYSTEM);
    }

    @Test
    @DisplayName("Coleção de serviços nula não causa erro")
    void servicosNulos() {
        DefaultFunctionalityManager manager =
            new DefaultFunctionalityManager(privilegeRepository, null, functionalityMapper);

        manager.registryFunctionalities(null);

        verify(privilegeRepository, never()).existsByName(any());
    }

    @Test
    @DisplayName("Serviço nulo na coleção é ignorado")
    void servicoNuloNaColecao() {
        DefaultFunctionalityManager manager =
            new DefaultFunctionalityManager(privilegeRepository, null, functionalityMapper);

        manager.registryFunctionalities(java.util.Arrays.asList(null, service("ROLE")));

        verify(privilegeRepository).existsByName("ROLE");
    }

    @Test
    @DisplayName("Privilégio existente não é salvo novamente")
    void privilegioExistente() {
        when(privilegeRepository.existsByName("USER")).thenReturn(true);
        DefaultFunctionalityManager manager =
            new DefaultFunctionalityManager(privilegeRepository, null, functionalityMapper);

        manager.addFunctionality("USER", PrivilegeType.SYSTEM);

        verify(privilegeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Falha de acesso a dados ao salvar privilégio não propaga exceção")
    void falhaAoSalvarPrivilegio() {
        when(privilegeRepository.existsByName("USER")).thenReturn(false);
        when(privilegeRepository.save(any(Privilege.class)))
            .thenThrow(new DataIntegrityViolationException("duplicado"));
        DefaultFunctionalityManager manager =
            new DefaultFunctionalityManager(privilegeRepository, null, functionalityMapper);
        Functionality functionality = mock(Functionality.class);
        when(functionality.getName()).thenReturn("USER");
        when(functionality.getType()).thenReturn(PrivilegeType.SYSTEM);

        manager.addFunctionality(functionality);

        verify(privilegeRepository).save(any(Privilege.class));
    }
}
