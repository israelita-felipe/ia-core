package com.ia.core.service.attachment.dto;

import com.ia.core.model.filter.FieldType;
import com.ia.core.service.dto.filter.FilterProperty;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Filtro para um {@link AttachmentDTO}
 *
 * @author Israel Araújo
 */
public class AttachmentSearchRequestDTO
  extends SearchRequestDTO {
  /** Serial UID */
  private static final long serialVersionUID = 7464468034452533005L;
  /**
   * Filtros disponíveis
   */
  private static final Map<FilterProperty, Collection<FilterRequestDTO>> filterMap = new HashMap<>();

  /**
   * Construtor padrão
   */
  public AttachmentSearchRequestDTO() {
    createFilters(filterMap, AttachmentTranslator.NOME,
        AttachmentDTO.CAMPOS.FILE_NAME,
        FieldType.STRING,
        OperatorDTO.LIKE, OperatorDTO.EQUAL, OperatorDTO.NOT_EQUAL);
    createFilters(filterMap, AttachmentTranslator.DESCRICAO,
        AttachmentDTO.CAMPOS.DESCRIPTION,
        FieldType.STRING,
        OperatorDTO.LIKE, OperatorDTO.EQUAL, OperatorDTO.NOT_EQUAL);
  }

  @Override
  public Map<FilterProperty, Collection<FilterRequestDTO>> getAvaliableFilters() {
    return filterMap;
  }
}
