package com.ia.core.security.service.lgpd;

import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.service.dto.DTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da extensão de leitura de {@link AuditContext}: escopo, ids afetados
 * e resolução da classe auditável sem instância do DTO (T-010).
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("AuditContext (leitura)")
class AuditContextReadTest {

    @LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
    static class DadosPessoaisDTO implements DTO<Long> {
        @LgpdPersonalData(description = "Nome")
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    static class SemAnotacoesDTO implements DTO<Long> {
        private String nome;

        @Override
        public DTO<Long> cloneObject() {
            return this;
        }
    }

    @Test
    @DisplayName("Resolve a classe auditável a partir de newValue")
    void resolveDeNewValue() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        context.setNewValue(new DadosPessoaisDTO());

        assertThat(context.resolveAuditClass()).isEqualTo(DadosPessoaisDTO.class);
    }

    @Test
    @DisplayName("Resolve a classe auditável a partir de oldValue")
    void resolveDeOldValue() {
        AuditContext<DadosPessoaisDTO> context = new AuditContext<>();
        context.setOldValue(new DadosPessoaisDTO());

        assertThat(context.resolveAuditClass()).isEqualTo(DadosPessoaisDTO.class);
    }

    @Test
    @DisplayName("Resolve a classe auditável a partir de entityType (canonical name) em leitura")
    void resolveDeEntityType() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType(DadosPessoaisDTO.class.getCanonicalName());

        assertThat(context.resolveAuditClass()).isEqualTo(DadosPessoaisDTO.class);
        // Segunda chamada usa o cache (mesma classe)
        assertThat(context.resolveAuditClass()).isEqualTo(DadosPessoaisDTO.class);
    }

    @Test
    @DisplayName("Tipo desconhecido retorna null e não gera auditoria")
    void tipoDesconhecidoRetornaNull() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType("com.ia.inexistente.TipoQueNaoExiste");

        assertThat(context.resolveAuditClass()).isNull();
        assertThat(context.hasPersonalDataAnnotations()).isFalse();
    }

    @Test
    @DisplayName("Sem valores nem entityType retorna null")
    void semReferenciasRetornaNull() {
        assertThat(new AuditContext<>().resolveAuditClass()).isNull();
    }

    @Test
    @DisplayName("entityType vazio retorna null")
    void entityTypeVazioRetornaNull() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType(" ");

        assertThat(context.resolveAuditClass()).isNull();
    }

    @Test
    @DisplayName("Detecta anotações LGPD a partir de entityType, sem instância do DTO")
    void detectaAnotacoesPorEntityType() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType(DadosPessoaisDTO.class.getCanonicalName());

        assertThat(context.hasPersonalDataAnnotations()).isTrue();
    }

    @Test
    @DisplayName("Classe sem anotações por entityType não é considerada dado pessoal")
    void semAnotacoesPorEntityType() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setEntityType(SemAnotacoesDTO.class.getCanonicalName());

        assertThat(context.hasPersonalDataAnnotations()).isFalse();
    }

    @Test
    @DisplayName("Escopo de leitura e ids afetados são expostos")
    void escopoEIdsAfetados() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setReadScope(AuditContext.ReadScope.LIST);
        context.setAffectedIds(java.util.List.of(1L, 2L));

        assertThat(context.getReadScope()).isEqualTo(AuditContext.ReadScope.LIST);
        assertThat(context.getAffectedIds()).containsExactly(1L, 2L);
    }

    @Test
    @DisplayName("setAffectedIds nulo mantém lista vazia não nula")
    void idsAfetadosNulo() {
        AuditContext<java.io.Serializable> context = new AuditContext<>();
        context.setAffectedIds(null);

        assertThat(context.getAffectedIds()).isNotNull().isEmpty();
    }
}
