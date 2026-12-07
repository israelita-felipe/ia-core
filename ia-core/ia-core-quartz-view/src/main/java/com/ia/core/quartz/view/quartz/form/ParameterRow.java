package com.ia.core.quartz.view.quartz.form;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para representar uma linha de parâmetro no Grid da UI.
 * <p>
 * Contém a chave, valor e flag indicando se o valor é sensível (deve ser mascarado na UI).
 *
 * @author Israel Araújo
 * @since 1.1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParameterRow {

    /**
     * Nome do parâmetro (chave).
     */
    private String key;

    /**
     * Valor do parâmetro.
     */
    private String value;

    /**
     * Indica se o valor é sensível e deve ser mascarado na UI.
     * Detectado automaticamente baseado no nome da chave (contém "key", "secret", "password", "token", "credential").
     */
    private boolean sensitive;

}