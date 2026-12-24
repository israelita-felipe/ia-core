package com.ia.core.view.utils;

import com.vaadin.flow.component.Unit;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * Representação de um tamanho;
 *
 * @author Israel Araújo
 */
@Data
@RequiredArgsConstructor
@SuperBuilder
public class Size {
  /** Tamanho */
  private final float size;
  /** Unidade */
  private final Unit unit;

  /**
   * Valor deste tamanho em CSS, como {@code 800px}.
   *
   * @return valor numérico sem casas decimais desnecessárias seguido da
   *         unidade CSS
   */
  public String toCss() {
    return BigDecimal.valueOf(size).stripTrailingZeros().toPlainString()
      + unit.getSymbol();
  }
}
