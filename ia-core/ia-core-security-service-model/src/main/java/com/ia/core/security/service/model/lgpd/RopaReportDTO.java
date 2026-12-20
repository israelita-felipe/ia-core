package com.ia.core.security.service.model.lgpd;

import com.ia.core.security.model.lgpd.LgpdAuditAccess;
import com.ia.core.service.dto.DTO;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Relatório de Operações de Tratamento (ROPA - Art. 30/37 da LGPD).
 * <p>
 * Estrutura o resultado das consultas de auditoria LGPD por período em vez de
 * texto pré-formatado, permitindo que a camada de apresentação decida o formato
 * de exibição. {@link #toText()} mantém a representação textual anterior.
 *
 * @param start           início do período consultado
 * @param end             fim do período consultado
 * @param totalOperations quantidade de operações no período
 * @param operations      operações de tratamento encontradas
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdAuditAccess
 */
public record RopaReportDTO(LocalDateTime start,
                            LocalDateTime end,
                            int totalOperations,
                            List<OperationEntry> operations)
    implements DTO<Serializable> {

    /**
     * O relatório é imutável, então a cópia é ele mesmo.
     *
     * @return este relatório
     */
    @Override
    public DTO<Serializable> cloneObject() {
        return this;
    }

    /**
     * Uma operação de tratamento de dados pessoais do relatório.
     *
     * @param operationTimestamp timestamp da operação
     * @param userId             identificador do usuário responsável
     * @param operacao           tipo de operação LGPD
     * @param legalBasis         base legal aplicada
     * @param executionContext   contexto de execução
     */
    public record OperationEntry(LocalDateTime operationTimestamp,
                                 String userId,
                                 LgpdAuditAccess.OperationType operacao,
                                 String legalBasis,
                                 String executionContext) {
    }

    /**
     * Renderiza o relatório no formato textual usado anteriormente.
     *
     * @return relatório ROPA em formato de texto
     */
    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Relatório de Operações de Tratamento (ROPA)\n");
        sb.append("Período: ").append(start).append(" a ").append(end).append("\n");
        sb.append("Total de operações: ").append(totalOperations).append("\n\n");
        for (OperationEntry operation : operations) {
            sb.append(String.format("%s | %s | %s | %s | %s%n",
                operation.operationTimestamp(), operation.userId(),
                operation.operacao(), operation.legalBasis(),
                operation.executionContext()));
        }
        return sb.toString();
    }
}
