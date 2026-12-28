package com.ia.core.security.service.log.operation;

import com.ia.core.model.operation.OperationType;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.ia.core.security.model.log.operation.LogOperation;
import com.ia.core.security.service.lgpd.AuditContext;
import com.ia.core.security.service.lgpd.LogOperationSaveHandler;
import com.ia.core.security.service.log.port.LogOperationRepositoryPort;
import com.ia.core.security.service.model.log.operation.LogOperationDTO;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.Serializable;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de mascaramento LGPD na trilha de auditoria: {@code oldValue} e
 * {@code newValue} não guardam o valor cru de campos anotados, preservam os
 * demais campos e cobrem DTO aninhado e campo herdado.
 * <p>
 * O mascaramento agora é executado pelo {@link LogOperationSaveHandler} (via
 * {@link com.ia.core.security.service.lgpd.AbstractLogOperationHandler#toJson(Serializable)},
 * que usa um Gson com máscara LGPD) em vez do serviço de log.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LogOperationSaveHandler (mascaramento LGPD)")
class LogOperationMaskingTest {

    static class ContatoAuditoria implements Serializable {
        private static final long serialVersionUID = 1L;
        @LgpdPersonalData(description = "E-mail", mask = MaskType.EMAIL)
        private String email;
        private String telefone;

        ContatoAuditoria(String email, String telefone) {
            this.email = email;
            this.telefone = telefone;
        }
    }

    static class UsuarioBaseAuditoria implements Serializable {
        private static final long serialVersionUID = 1L;
        @LgpdPersonalData(description = "Documento", mask = MaskType.DOCUMENT)
        private String documento;

        UsuarioBaseAuditoria(String documento) {
            this.documento = documento;
        }
    }

    static class UsuarioAuditoria extends UsuarioBaseAuditoria {
        private static final long serialVersionUID = 1L;
        @LgpdPersonalData(description = "Nome", mask = MaskType.PARTIAL)
        private String nome;
        private ContatoAuditoria contato;
        private String codigo;

        UsuarioAuditoria(String nome, String codigo, String documento, ContatoAuditoria contato) {
            super(documento);
            this.nome = nome;
            this.codigo = codigo;
            this.contato = contato;
        }
    }

    @Mock
    private LogOperationRepositoryPort repository;

    @Mock
    private LogOperationMapper mapper;

    @Mock
    private SearchRequestMapper searchRequestMapper;

    @Mock
    private Translator translator;

    private LogOperationSaveHandler handler;

    @BeforeEach
    void setUp() {
        LogOperationService service = new LogOperationService(
            new LogOperationServiceConfig(repository, mapper, searchRequestMapper, translator, List.of()));
        handler = new LogOperationSaveHandler(service, null);
    }

    @Test
    @DisplayName("oldValue e newValue mascaram apenas os campos anotados")
    void mascaraOldENewValue() {
        LogOperation entity = new LogOperation();
        LogOperationDTO saved = LogOperationDTO.builder()
            .userCode("COD")
            .type("UsuarioAuditoria")
            .valueId(1L)
            .operation(com.ia.core.security.model.functionality.OperationEnum.UPDATE)
            .build();
        when(mapper.toModel(any(LogOperationDTO.class))).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(saved);

        AuditContext<UsuarioAuditoria> context = new AuditContext<>();
        context.setOldValue(new UsuarioAuditoria("João Silva", "COD",
            "12345678901", new ContatoAuditoria("joao@exemplo.com", "1199")));
        context.setNewValue(new UsuarioAuditoria("João Souza", "COD",
            "12345678901", new ContatoAuditoria("jose@exemplo.com", "1188")));
        context.setOperationType(() -> OperationType.UPDATE);
        context.setEntityType("UsuarioAuditoria");
        context.setEntityId(1L);
        context.setUserCode("COD");
        context.setUserName("Nome");

        handler.handle(context);

        ArgumentCaptor<LogOperationDTO> captor = ArgumentCaptor.forClass(LogOperationDTO.class);
        verify(mapper).toModel(captor.capture());
        String oldJson = captor.getValue().getOldValue();
        String newJson = captor.getValue().getNewValue();

        assertThat(oldJson)
            .contains("\"nome\":\"Jo******va\"")
            .contains("\"documento\":\"***.***.***-01\"")
            .contains("\"email\":\"j***@exemplo.com\"")
            .contains("\"codigo\":\"COD\"")
            .contains("\"telefone\":\"1199\"")
            .doesNotContain("João Silva")
            .doesNotContain("joao@exemplo.com");
        assertThat(newJson)
            .contains("\"nome\":\"Jo******za\"")
            .contains("\"email\":\"j***@exemplo.com\"")
            .contains("\"telefone\":\"1188\"")
            .doesNotContain("João Souza")
            .doesNotContain("jose@exemplo.com");
    }
}
