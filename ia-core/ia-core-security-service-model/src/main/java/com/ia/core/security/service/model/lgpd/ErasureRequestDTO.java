package com.ia.core.security.service.model.lgpd;

import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * DTO para requisição de eliminação de dados pessoais conforme
 * Artigo 18, inciso IV da LGPD.
 *
 * @author Israel Araújo
 * @see AbstractBaseEntityDTO
 * @since 1.0.0
 */
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ErasureRequestDTO
    extends AbstractBaseEntityDTO<Serializable> {
    /**
     * Serial UID para controle de versão da serialização.
     */
    private static final long serialVersionUID = -19560738760061623L;

    /**
     * Identificador do titular de dados.
     */
    @NotBlank(message = LgpdTranslator.VALIDATION.DATA_SUBJECT_ID_REQUIRED)
    @LgpdPersonalData(description = "Identificador do titular", category = LgpdPersonalData.Category.IDENTIFICATION)
    private String dataSubjectId;

    /**
     * Estratégia de eliminação (DELETE, ANONYMIZE, BLOCK, CRYPTO_SHRED).
     */
    @Default
    private String strategy = "ANONYMIZE";

    /**
     * Motivo legal para a eliminação.
     */
    private String legalReason = "Término do tratamento";

    /**
     * Retorna uma requisição de busca padrão para eliminações.
     *
     * @return instância de {@link SearchRequestDTO} configurada para busca de eliminações
     */
    public static SearchRequestDTO getSearchRequest() {
        return new ConsentSearchRequestDTO();
    }

    /**
     * Retorna o conjunto de propriedades disponíveis para filtragem.
     *
     * @return conjunto de strings representando as propriedades que podem ser usadas como filtros
     */
    public static java.util.Set<String> propertyFilters() {
        return getSearchRequest().propertyFilters();
    }

    /**
     * Cria uma cópia superficial (clone) deste objeto DTO.
     *
     * @return novo objeto {@link ErasureRequestDTO} com os mesmos valores de atributos
     */
    @Override
    public ErasureRequestDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Cria uma cópia deste objeto DTO utilizando a implementação da classe pai.
     *
     * @return cópia do objeto {@link ErasureRequestDTO}
     */
    @Override
    public ErasureRequestDTO copyObject() {
        return (ErasureRequestDTO) super.copyObject();
    }

    @Override
    public String toString() {
        return String.format("ErasureRequestDTO[dataSubjectId=%s, strategy=%s]", dataSubjectId, strategy);
    }

    @SuppressWarnings("javadoc")
    public static class CAMPOS
        extends AbstractBaseEntityDTO.CAMPOS {
        public static final String DATA_SUBJECT_ID = "dataSubjectId";
        public static final String STRATEGY = "strategy";
        public static final String LEGAL_REASON = "legalReason";

        /**
         * Retorna todos os nomes de campos deste DTO incluindo os da superclasse.
         *
         * @return conjunto de strings representando os nomes dos campos
         */
        public static java.util.Set<String> values() {
            var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
            var currentValues = java.util.Set.of(DATA_SUBJECT_ID, STRATEGY, LEGAL_REASON);
            var allValues = new java.util.HashSet<String>();
            allValues.addAll(baseValues);
            allValues.addAll(currentValues);
            return java.util.Collections.unmodifiableSet(allValues);
        }
    }
}
