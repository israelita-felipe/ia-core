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
 * DTO para requisição de transferência internacional de dados conforme
 * Artigo 33 da LGPD.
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
public class TransferRequestDTO
    extends AbstractBaseEntityDTO<Serializable> {
    /**
     * Serial UID para controle de versão da serialização.
     */
    private static final long serialVersionUID = -19560738760061623L;

    /**
     * País de destino da transferência internacional.
     */
    @NotBlank(message = LgpdTranslator.VALIDATION.DESTINATION_COUNTRY_REQUIRED)
    private String destinationCountry;

    /**
     * Hipótese legal do Artigo 33 para a transferência.
     */
    @Default
    private String hypothesis = "CONTRACTUAL_CLAUSES";

    /**
     * Indica se há garantias contratuais para a transferência.
     */
    @Default
    private boolean hasSafeguards = false;

    /**
     * Identificador do titular de dados.
     */
    @NotBlank(message = LgpdTranslator.VALIDATION.DATA_SUBJECT_ID_REQUIRED)
    @LgpdPersonalData(description = "Identificador do titular", category = LgpdPersonalData.Category.IDENTIFICATION)
    private String dataSubjectId;

    /**
     * Retorna uma requisição de busca padrão para transferências.
     *
     * @return instância de {@link SearchRequestDTO} configurada para busca de transferências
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
     * @return novo objeto {@link TransferRequestDTO} com os mesmos valores de atributos
     */
    @Override
    public TransferRequestDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Cria uma cópia deste objeto DTO utilizando a implementação da classe pai.
     *
     * @return cópia do objeto {@link TransferRequestDTO}
     */
    @Override
    public TransferRequestDTO copyObject() {
        return (TransferRequestDTO) super.copyObject();
    }

    @Override
    public String toString() {
        return String.format("TransferRequestDTO[dataSubjectId=%s, destinationCountry=%s]",
            dataSubjectId, destinationCountry);
    }

    @SuppressWarnings("javadoc")
    public static class CAMPOS
        extends AbstractBaseEntityDTO.CAMPOS {
        public static final String DESTINATION_COUNTRY = "destinationCountry";
        public static final String HYPOTHESIS = "hypothesis";
        public static final String HAS_SAFEGUARDS = "hasSafeguards";
        public static final String DATA_SUBJECT_ID = "dataSubjectId";

        /**
         * Retorna todos os nomes de campos deste DTO incluindo os da superclasse.
         *
         * @return conjunto de strings representando os nomes dos campos
         */
        public static java.util.Set<String> values() {
            var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
            var currentValues = java.util.Set.of(DESTINATION_COUNTRY, HYPOTHESIS, HAS_SAFEGUARDS, DATA_SUBJECT_ID);
            var allValues = new java.util.HashSet<String>();
            allValues.addAll(baseValues);
            allValues.addAll(currentValues);
            return java.util.Collections.unmodifiableSet(allValues);
        }
    }
}
