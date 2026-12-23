package com.ia.core.security.service.model.lgpd;

import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.security.model.lgpd.annotations.LgpdLegalBasis;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * DTO para requisição de registro de consentimento do titular de dados
 * conforme Artigo 7º, inciso I da LGPD.
 *
 * @author Israel Araújo
 * @see LgpdConsent
 * @see AbstractBaseEntityDTO
 * @since 1.0.0
 */
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@LgpdLegalBasis(LgpdLegalBasis.LawfulBasis.CONSENT)
public class ConsentRequestDTO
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
     * Identificador do controlador de dados.
     */
    @NotBlank(message = LgpdTranslator.VALIDATION.DATA_CONTROLLER_REQUIRED)
    private String dataController;

    /**
     * Finalidade do consentimento.
     */
    @NotBlank(message = LgpdTranslator.VALIDATION.PURPOSE_REQUIRED)
    @Size(max = 500, message = LgpdTranslator.VALIDATION.PURPOSE_SIZE)
    private String purpose;

    /**
     * Base legal para o tratamento conforme Artigo 7º da LGPD.
     */
    @NotBlank(message = LgpdTranslator.VALIDATION.LEGAL_BASIS_REQUIRED)
    private String legalBasis;

    /**
     * Método de indicação do consentimento.
     */
    @Default
    private String indicationMethod = "EXPLICIT_CONSENT";

    /**
     * Retorna uma requisição de busca padrão para consentimentos.
     *
     * @return instância de {@link SearchRequestDTO} configurada para busca de consentimentos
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
     * @return novo objeto {@link ConsentRequestDTO} com os mesmos valores de atributos
     */
    @Override
    public ConsentRequestDTO cloneObject() {
        return toBuilder().build();
    }

    /**
     * Cria uma cópia deste objeto DTO utilizando a implementação da classe pai.
     *
     * @return cópia do objeto {@link ConsentRequestDTO}
     */
    @Override
    public ConsentRequestDTO copyObject() {
        return (ConsentRequestDTO) super.copyObject();
    }

    @Override
    public String toString() {
        return String.format("ConsentRequestDTO[dataSubjectId=%s, purpose=%s]", dataSubjectId, purpose);
    }

    @SuppressWarnings("javadoc")
    public static class CAMPOS
        extends AbstractBaseEntityDTO.CAMPOS {
        public static final String DATA_SUBJECT_ID = "dataSubjectId";
        public static final String DATA_CONTROLLER = "dataController";
        public static final String PURPOSE = "purpose";
        public static final String LEGAL_BASIS = "legalBasis";
        public static final String INDICATION_METHOD = "indicationMethod";

        /**
         * Retorna todos os nomes de campos deste DTO incluindo os da superclasse.
         *
         * @return conjunto de strings representando os nomes dos campos
         */
        public static java.util.Set<String> values() {
            var baseValues = AbstractBaseEntityDTO.CAMPOS.values();
            var currentValues = java.util.Set.of(DATA_SUBJECT_ID, DATA_CONTROLLER, PURPOSE, LEGAL_BASIS, INDICATION_METHOD);
            var allValues = new java.util.HashSet<String>();
            allValues.addAll(baseValues);
            allValues.addAll(currentValues);
            return java.util.Collections.unmodifiableSet(allValues);
        }
    }
}
