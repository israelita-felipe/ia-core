package com.ia.core.llm.service.model.acp;

import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * DTO para representação de erros no protocolo ACP (Agent Communication Protocol).
 * <p>
 * Representa um erro retornado pelo agente via ACP, contendo código do erro,
 * mensagem descritiva e detalhes adicionais opcionais.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AcpError
    extends AbstractBaseEntityDTO<AcpError> {

    /** Serial UID */
    private static final long serialVersionUID = -112233445566778899L;

    /**
     * Código do erro (ex: "INVALID_REQUEST", "MODEL_UNAVAILABLE", "RATE_LIMIT_EXCEEDED").
     * <p>
     * Campo obrigatório. Permite tratamento programático de tipos de erro específicos.
     */
    @NotBlank(message = "{acp.error.codigo.required}")
    @Size(min = 1, max = 50, message = "{acp.error.codigo.size}")
    private String codigo;

    /**
     * Mensagem descritiva do erro para exibição ao usuário.
     * <p>
     * Campo obrigatório. Mensagem legível explicando o que aconteceu.
     */
    @NotBlank(message = "{acp.error.mensagem.required}")
    @Size(min = 1, max = 500, message = "{acp.error.mensagem.size}")
    private String mensagem;

    /**
     * Detalhes técnicos adicionais do erro.
     * <p>
     * Campo opcional. Pode conter stack trace, parâmetros inválidos, ou informações
     * para debugging. Não deve ser exposto diretamente ao usuário final.
     */
    @Size(max = 2000, message = "{acp.error.detalhe.size}")
    private String detalhe;

    @Override
    public AcpError cloneObject() {
        return toBuilder().build();
    }

    @Override
    public AcpError copyObject() {
        AcpError copy = (AcpError) super.copyObject();
        copy.setId(null);
        copy.setVersion(com.ia.core.model.HasVersion.DEFAULT_VERSION);
        return copy;
    }

    /**
     * Retorna uma representação em string deste objeto.
     * <p>
     * Não expõe detalhes técnicos sensíveis. Apenas inclui código e mensagem.
     *
     * @return string contendo código e mensagem do erro
     */
    @Override
    public String toString() {
        return String.format("AcpError{codigo=%s, mensagem=%s}", codigo, mensagem);
    }

    /**
     * Constantes de campos para referência type-safe.
     */
    @SuppressWarnings("javadoc")
    public static class CAMPOS
        extends AbstractBaseEntityDTO.CAMPOS {
        public static final String CODIGO = "codigo";
        public static final String MENSAGEM = "mensagem";
        public static final String DETALHE = "detalhe";
        public static final String PROPERTY_CHANGE_SUPPORT = "propertyChangeSupport";

        /**
         * Retorna todos os nomes de campos deste DTO incluindo os da superclasse.
         *
         * @return conjunto imutável de strings com os nomes dos campos
         */
        public static Set<String> values() {
            var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
            var currentValues = Set.of(CODIGO, MENSAGEM, DETALHE);
            var allValues = new HashSet<String>();
            allValues.addAll(baseValues);
            allValues.addAll(currentValues);
            return Collections.unmodifiableSet(allValues);
        }
    }
}