package com.ia.core.security.service.lgpd;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.service.log.operation.UserDetailsKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes complementares de {@link AuditContext}: acessores, mapa de detalhes
 * do usuário e detecção de anotações LGPD em old/newValue.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("AuditContext")
class AuditContextCoverageTest {

    static class DadosPessoaisDTO implements com.ia.core.service.dto.DTO<Long> {
        @com.ia.core.security.model.lgpd.annotations.LgpdPersonalData(description = "cpf")
        private String cpf;

        @Override
        public com.ia.core.service.dto.DTO<Long> cloneObject() {
            return this;
        }
    }

    @Test
    @DisplayName("Acessores e flags do contexto")
    void acessores() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        DadosPessoaisDTO dto = new DadosPessoaisDTO();
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 1, 10, 0);

        context.setUserName("Nome");
        context.setUserCode("COD");
        context.setUserId("USER");
        context.setEntity("entidade");
        context.setOperationType(() -> OperationType.INSERT);
        context.setLogOperationId(7L);
        context.setPersonalDataProcessing(true);
        context.setEntityId(3L);
        context.setEntityType("Tipo");
        context.setDataAffected("cpf");
        context.setLegalBasis("CONSENT");
        context.setExecutionContext("Servico");
        context.setSourceIp("127.0.0.1");
        context.setTimestamp(timestamp);
        context.setOldValue(dto);
        context.setNewValue(dto);

        assertThat(context.getUserName()).isEqualTo("Nome");
        assertThat(context.getUserCode()).isEqualTo("COD");
        assertThat(context.getUserId()).isEqualTo("USER");
        assertThat(context.getEntity()).isEqualTo("entidade");
        assertThat(context.getOperationType().value()).isEqualTo(OperationType.INSERT);
        assertThat(context.getLogOperationId()).isEqualTo(7L);
        assertThat(context.isPersonalDataProcessing()).isTrue();
        assertThat(context.getEntityId()).isEqualTo(3L);
        assertThat(context.getEntityType()).isEqualTo("Tipo");
        assertThat(context.getDataAffected()).isEqualTo("cpf");
        assertThat(context.getLegalBasis()).isEqualTo("CONSENT");
        assertThat(context.getExecutionContext()).isEqualTo("Servico");
        assertThat(context.getSourceIp()).isEqualTo("127.0.0.1");
        assertThat(context.getTimestamp()).isEqualTo(timestamp);
        assertThat(context.getOldValue()).isSameAs(dto);
        assertThat(context.getNewValue()).isSameAs(dto);
    }

    @Test
    @DisplayName("markLgpdProcessed marca o contexto como processado")
    void markLgpdProcessed() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();

        assertThat(context.isLgpdProcessed()).isFalse();
        context.markLgpdProcessed();

        assertThat(context.isLgpdProcessed()).isTrue();
    }

    @Test
    @DisplayName("Detalhes do usuário: valores ausentes ou não textuais retornam null")
    void detalhesDoUsuario() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();

        assertThat(context.getUserCodeFromDetails()).isNull();
        assertThat(context.getUserNameFromDetails()).isNull();

        Map<String, Object> details = new ConcurrentHashMap<>();
        details.put(UserDetailsKeys.USER_CODE_PARAMETER, 123);
        details.put(UserDetailsKeys.USER_NAME_PARAMETER, "Nome");
        context.setUserDetails(details);

        assertThat(context.getUserCodeFromDetails()).isNull();
        assertThat(context.getUserNameFromDetails()).isEqualTo("Nome");
    }

    @Test
    @DisplayName("setUserDetails nulo mantém mapa vazio não nulo")
    void setUserDetailsNulo() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();

        context.setUserDetails(null);

        assertThat(context.getUserDetails()).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("hasPersonalDataAnnotations usa oldValue quando newValue é nulo")
    void anotacoesComOldValue() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        context.setOldValue(new DadosPessoaisDTO());

        assertThat(context.hasPersonalDataAnnotations()).isTrue();
    }

    @Test
    @DisplayName("hasPersonalDataAnnotations é falso sem valores")
    void anotacoesSemValores() {
        assertThat(new AuditContext<>().hasPersonalDataAnnotations()).isFalse();
    }
}
