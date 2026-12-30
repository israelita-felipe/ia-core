package com.ia.core.security.service.model.log.operation;

import com.ia.core.service.dto.DTO;
import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * Detalhes de um item de operação de log.
 * <p>
 * Representa uma propriedade específica que foi modificada em uma operação,
 * contendo o nome da propriedade e seus valores antigo e novo. Opcionalmente
 * carrega o nome canônico do DTO auditado ({@code entityType}) para permitir a
 * tradução do campo na view de detalhes.
 *
 * @author Israel Araújo
 * @see LogOperationDetailsDTO
 * @since 1.0.0
 */
@SuperBuilder(toBuilder = true)
@Data
public class OperationItemDetailsDTO
  implements DTO<String>, Comparable<OperationItemDetailsDTO> {
  private static final long serialVersionUID = 6428653331930122948L;

  /**
   * Nome da propriedade que foi modificada.
   */
  private final String property;

  /**
   * Valor antigo da propriedade.
   */
  private final Object oldValue;

  /**
   * Novo valor da propriedade.
   */
  private final Object newValue;

  /**
   * Nome canônico do DTO auditado (ex.: {@code com.ia.core.security.service.model.user.UserDTO}).
   * Opcional; pode ser {@code null} em itens criados sem essa informação.
   */
  private final String entityType;

  /**
   * Cria um item de detalhes sem tipo de entidade.
   *
   * @param property  nome da propriedade
   * @param oldValue  valor antigo da propriedade
   * @param newValue  novo valor da propriedade
   */
  public OperationItemDetailsDTO(String property, Object oldValue, Object newValue) {
    this(property, oldValue, newValue, null);
  }

  /**
   * Cria um item de detalhes com o tipo do DTO auditado.
   *
   * @param property   nome da propriedade
   * @param oldValue   valor antigo da propriedade
   * @param newValue   novo valor da propriedade
   * @param entityType nome canônico do DTO auditado
   */
  public OperationItemDetailsDTO(String property,
                                 Object oldValue,
                                 Object newValue,
                                 String entityType) {
    this.property = property;
    this.oldValue = oldValue;
    this.newValue = newValue;
    this.entityType = entityType;
  }

  /**
   * Compara este item com outro baseado na propriedade.
   *
   * @param arg0 item a ser comparado
   * @return valor negativo, zero ou positivo se este item for menor, igual ou maior
   */
  @Override
  public int compareTo(OperationItemDetailsDTO arg0) {
    return property.compareToIgnoreCase(arg0.property);
  }

  /**
   * Cria uma cópia superficial (clone) deste objeto.
   *
   * @return novo objeto {@link OperationItemDetailsDTO} com os mesmos valores
   */
  @Override
  public OperationItemDetailsDTO cloneObject() {
    return toBuilder().build();
  }

  /**
   * Constantes para nomes dos campos deste DTO, conforme ADR-040.
   */
  @SuppressWarnings("javadoc")
  public static class CAMPOS {
    public static final String PROPERTY = "property";
    public static final String OLD_VALUE = "oldValue";
    public static final String NEW_VALUE = "newValue";
    public static final String ENTITY_TYPE = "entityType";
  }

  /**
   * Retorna uma representação em string deste objeto.
   *
   * @return string contendo informações do item
   */
  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    builder.append("OperationItemDetailsDTO [");
    if (property != null) {
      builder.append("property=");
      builder.append(property);
      builder.append(", ");
    }
    if (oldValue != null) {
      builder.append("oldValue=");
      builder.append(oldValue);
      builder.append(", ");
    }
    if (newValue != null) {
      builder.append("newValue=");
      builder.append(newValue);
    }
    if (entityType != null) {
      builder.append(", entityType=");
      builder.append(entityType);
    }
    builder.append("]");
    return builder.toString();
  }
}
