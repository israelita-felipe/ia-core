package com.ia.core.security.service.lgpd.dto;

import com.ia.core.model.filter.FieldType;
import com.ia.core.security.service.model.lgpd.LgpdTranslator;
import com.ia.core.service.dto.filter.FilterProperty;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * SearchRequest para Consentimento LGPD.
 * <p>
 * Define os filtros disponíveis para pesquisa de consentimentos,
 * incluindo filtros por titular de dados e propósito.
 *
 * @since 1.0.0
 */
class ConsentSearchRequestDTO
    extends SearchRequestDTO {

    private static final Map<FilterProperty, Collection<FilterRequestDTO>> filterMap = new HashMap<>();

    /**
     * Construtor padrão.
     */
    protected ConsentSearchRequestDTO() {
        createFilters(filterMap, LgpdTranslator.DATA_SUBJECT_ID, ConsentRequestDTO.CAMPOS.DATA_SUBJECT_ID,
                      FieldType.STRING, OperatorDTO.LIKE, OperatorDTO.EQUAL,
                      OperatorDTO.NOT_EQUAL);
        createFilters(filterMap, LgpdTranslator.PURPOSE, ConsentRequestDTO.CAMPOS.PURPOSE,
                      FieldType.STRING, OperatorDTO.LIKE, OperatorDTO.EQUAL,
                      OperatorDTO.NOT_EQUAL);
        createFilters(filterMap, LgpdTranslator.CONSENT_STATUS, ConsentRequestDTO.CAMPOS.CONSENT_STATUS,
                      FieldType.ENUM, OperatorDTO.EQUAL, OperatorDTO.NOT_EQUAL);
    }

    @Override
    public Map<FilterProperty, Collection<FilterRequestDTO>> getAvaliableFilters() {
        return filterMap;
    }
}
