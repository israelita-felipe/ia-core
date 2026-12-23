package com.ia.core.security.service.adapter;

import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.model.privilege.Privilege;
import com.ia.core.security.model.privilege.PrivilegeType;
import com.ia.core.security.model.role.Role;
import com.ia.core.security.model.user.User;
import com.ia.core.security.service.log.adapter.LogOperationJpaRepositoryAdapter;
import com.ia.core.security.service.log.operation.LogOperationRepository;
import com.ia.core.security.service.privilege.PrivilegeRepository;
import com.ia.core.security.service.privilege.adapter.PrivilegeJpaRepositoryAdapter;
import com.ia.core.security.service.role.RoleRepository;
import com.ia.core.security.service.role.adapter.RoleJpaRepositoryAdapter;
import com.ia.core.security.service.user.UserRepository;
import com.ia.core.security.service.user.adapter.UserJpaRepositoryAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos adaptadores JPA das portas de usuário, papel, privilégio e
 * log de operações: cada método delega ao repositório Spring Data subjacente.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Adaptadores JPA")
class JpaRepositoryAdaptersTest {

    @Nested
    @DisplayName("UserJpaRepositoryAdapter")
    class UserAdapter {

        @Mock
        private UserRepository repository;

        @Test
        @DisplayName("Delega todas as operações ao repositório")
        void delega() {
            UserJpaRepositoryAdapter adapter = new UserJpaRepositoryAdapter(repository);
            User entity = new User();
            when(repository.findAll()).thenReturn(List.of(entity));
            when(repository.findById(1L)).thenReturn(Optional.of(entity));
            when(repository.save(entity)).thenReturn(entity);
            when(repository.existsById(1L)).thenReturn(true);
            when(repository.count()).thenReturn(1L);
            when(repository.findByUserName("joao")).thenReturn(Optional.of(entity));
            when(repository.findByEnabledTrue()).thenReturn(List.of(entity));
            when(repository.existsByUserCode("joao")).thenReturn(true);
            when(repository.findByUserCode("joao")).thenReturn(Optional.of(entity));

            assertThat(adapter.findAll()).containsExactly(entity);
            assertThat(adapter.findById(1L)).contains(entity);
            assertThat(adapter.save(entity)).isSameAs(entity);
            adapter.deleteById(1L);
            assertThat(adapter.existsById(1L)).isTrue();
            assertThat(adapter.count()).isEqualTo(1L);
            assertThat(adapter.getJpaRepository()).isSameAs(repository);
            assertThat(adapter.findByUserName("joao")).contains(entity);
            assertThat(adapter.findAtivos()).containsExactly(entity);
            assertThat(adapter.existsByUserCode("joao")).isTrue();
            assertThat(adapter.findByUserCode("joao")).contains(entity);

            verify(repository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("RoleJpaRepositoryAdapter")
    class RoleAdapter {

        @Mock
        private RoleRepository repository;

        @Test
        @DisplayName("Delega todas as operações ao repositório")
        void delega() {
            RoleJpaRepositoryAdapter adapter = new RoleJpaRepositoryAdapter(repository);
            Role entity = new Role();
            when(repository.findAll()).thenReturn(List.of(entity));
            when(repository.findById(1L)).thenReturn(Optional.of(entity));
            when(repository.save(entity)).thenReturn(entity);
            when(repository.existsById(1L)).thenReturn(true);
            when(repository.count()).thenReturn(1L);
            when(repository.findByName("ADMIN")).thenReturn(Optional.of(entity));

            assertThat(adapter.findAll()).containsExactly(entity);
            assertThat(adapter.findById(1L)).contains(entity);
            assertThat(adapter.save(entity)).isSameAs(entity);
            adapter.deleteById(1L);
            assertThat(adapter.existsById(1L)).isTrue();
            assertThat(adapter.count()).isEqualTo(1L);
            assertThat(adapter.getJpaRepository()).isSameAs(repository);
            assertThat(adapter.findByName("ADMIN")).contains(entity);

            verify(repository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("PrivilegeJpaRepositoryAdapter")
    class PrivilegeAdapter {

        @Mock
        private PrivilegeRepository repository;

        @Test
        @DisplayName("Delega todas as operações ao repositório")
        void delega() {
            PrivilegeJpaRepositoryAdapter adapter = new PrivilegeJpaRepositoryAdapter(repository);
            Privilege entity = Privilege.builder().name("ADMIN").build();
            when(repository.findAll()).thenReturn(List.of(entity));
            when(repository.findById(1L)).thenReturn(Optional.of(entity));
            when(repository.save(entity)).thenReturn(entity);
            when(repository.existsById(1L)).thenReturn(true);
            when(repository.count()).thenReturn(1L);
            when(repository.findByType(PrivilegeType.SYSTEM)).thenReturn(List.of(entity));
            when(repository.existsByName("ADMIN")).thenReturn(true);

            assertThat(adapter.findAll()).containsExactly(entity);
            assertThat(adapter.findById(1L)).contains(entity);
            assertThat(adapter.save(entity)).isSameAs(entity);
            adapter.deleteById(1L);
            assertThat(adapter.existsById(1L)).isTrue();
            assertThat(adapter.count()).isEqualTo(1L);
            assertThat(adapter.getJpaRepository()).isSameAs(repository);
            assertThat(adapter.findByType(PrivilegeType.SYSTEM)).containsExactly(entity);
            assertThat(adapter.existsByName("ADMIN")).isTrue();

            verify(repository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("LogOperationJpaRepositoryAdapter")
    class LogOperationAdapter {

        @Mock
        private LogOperationRepository repository;

        @Test
        @DisplayName("Delega todas as operações ao repositório")
        void delega() {
            LogOperationJpaRepositoryAdapter adapter = new LogOperationJpaRepositoryAdapter(repository);
            LogOperation entity = new LogOperation();
            LocalDateTime inicio = LocalDateTime.of(2026, 1, 1, 0, 0);
            LocalDateTime fim = LocalDateTime.of(2026, 1, 31, 0, 0);
            when(repository.findAll()).thenReturn(List.of(entity));
            when(repository.findById(1L)).thenReturn(Optional.of(entity));
            when(repository.save(entity)).thenReturn(entity);
            when(repository.existsById(1L)).thenReturn(true);
            when(repository.count()).thenReturn(1L);
            when(repository.findByUserCode("joao")).thenReturn(List.of(entity));
            when(repository.findByDateTimeOperationBetween(inicio, fim)).thenReturn(List.of(entity));

            assertThat(adapter.findAll()).containsExactly(entity);
            assertThat(adapter.findById(1L)).contains(entity);
            assertThat(adapter.save(entity)).isSameAs(entity);
            adapter.deleteById(1L);
            assertThat(adapter.existsById(1L)).isTrue();
            assertThat(adapter.count()).isEqualTo(1L);
            assertThat(adapter.getJpaRepository()).isSameAs(repository);
            assertThat(adapter.findByUserCode("joao")).containsExactly(entity);
            assertThat(adapter.findByPeriodo(inicio, fim)).containsExactly(entity);

            verify(repository).deleteById(1L);
            verify(repository).findByDateTimeOperationBetween(inicio, fim);
        }
    }

    @Nested
    @DisplayName("Operações genéricas")
    class GenericOperations {

        @Mock
        private RoleRepository repository;

        @Test
        @DisplayName("findAll vazio e findById ausente são propagados")
        void valoresAusentes() {
            RoleJpaRepositoryAdapter adapter = new RoleJpaRepositoryAdapter(repository);
            when(repository.findAll()).thenReturn(List.of());
            when(repository.findById(2L)).thenReturn(Optional.empty());

            assertThat(adapter.findAll()).isEmpty();
            assertThat(adapter.findById(2L)).isEmpty();
            verify(repository).findById(2L);
            verify(repository, org.mockito.Mockito.never()).save(any());
        }
    }
}
