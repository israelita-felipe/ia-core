package com.ia.core.security.service.model.lgpd;

import com.ia.core.model.filter.FieldType;
import com.ia.core.service.dto.filter.FilterProperty;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * SearchRequest para LgpdAuditAccess.
 * <p>
 * Define os filtros disponíveis para pesquisa de auditoria LGPD,
 * incluindo filtros por usuário, operação, base legal e timestamp.
 *
 * @since 1.0.0
 */
class LgpdAuditAccessSearchRequestDTO
  extends SearchRequestDTO {

  private static final Map<FilterProperty, Collection<FilterRequestDTO>> filterMap = new HashMap<>();

  /**
   * Construtor padrão.
   */
  protected LgpdAuditAccessSearchRequestDTO() {
    createFilters(filterMap, LgpdAuditAccessTranslator.USER_ID, LgpdAuditAccessDTO.CAMPOS.USER_ID,
                  FieldType.STRING, OperatorDTO.LIKE, OperatorDTO.EQUAL,
                  OperatorDTO.NOT_EQUAL);
    createFilters(filterMap, LgpdAuditAccessTranslator.OPERACAO, LgpdAuditAccessDTO.CAMPOS.OPERACAO,
                  FieldType.STRING, OperatorDTO.EQUAL, OperatorDTO.NOT_EQUAL);
    createFilters(filterMap, LgpdAuditAccessTranslator.LEGAL_BASIS, LgpdAuditAccessDTO.CAMPOS.LEGAL_BASIS,
                  FieldType.STRING, OperatorDTO.LIKE, OperatorDTO.EQUAL,
                  OperatorDTO.NOT_EQUAL);
    createFilters(filterMap, LgpdAuditAccessTranslator.OPERATION_TIMESTAMP, LgpdAuditAccessDTO.CAMPOS.OPERATION_TIMESTAMP,
                  FieldType.DATE_TIME, OperatorDTO.GREATER_THAN, OperatorDTO.LESS_THAN,
                  OperatorDTO.GREATER_THAN_OR_EQUAL_TO, OperatorDTO.LESS_THAN_OR_EQUAL_TO,
                  OperatorDTO.EQUAL, OperatorDTO.NOT_EQUAL);
  }

  @Override
  public Map<FilterProperty, Collection<FilterRequestDTO>> getAvaliableFilters() {
    return filterMap;
  }
}