package com.ia.core.view.components.list;

import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingIntrospector;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingService;
import com.vaadin.flow.data.renderer.TextRenderer;

/**
 * Renderer de célula que exibe o valor de uma propriedade mascarado conforme a
 * anotação LGPD do campo.
 * <p>
 * Delega para {@link TextRenderer} com o valor já mascarado no servidor: o
 * valor completo nunca é enviado ao DOM.
 *
 * @param <T> tipo do item exibido na lista
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdGridMaskingConfigurer
 * @see LgpdMaskingService
 */
public class LgpdMaskingRenderer<T> extends TextRenderer<T> {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o renderer para uma propriedade mascarada.
     *
     * @param propertyPath caminho da propriedade no bean (ex.: {@code email},
     *                     {@code contato.email})
     * @param maskType     estratégia de mascaramento declarada no campo
     */
    public LgpdMaskingRenderer(String propertyPath, MaskType maskType) {
        super(item -> maskValue(item, propertyPath, maskType));
    }

    private static <T> String maskValue(T item, String propertyPath, MaskType maskType) {
        String value = LgpdMaskingIntrospector.readStringValue(item, propertyPath);
        String masked = LgpdMaskingService.mask(maskType, value);
        // TextRenderer não aceita label nulo: campo nulo é exibido como vazio.
        return masked == null ? "" : masked;
    }
}
