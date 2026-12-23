package com.ia.core.rest.lgpd.masking;

import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.ia.core.security.service.lgpd.masking.LgpdMaskingContext;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingService;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * Serializer que mascara valores textuais de propriedades anotadas com
 * {@link com.ia.core.security.model.lgpd.annotations.LgpdPersonalData}
 * enquanto o {@link LgpdMaskingContext} estiver ativo (respostas de listagem).
 * <p>
 * Fora do contexto de listagem - detalhe, edição ou escrita - o valor é
 * delegado ao serializer original, sem alteração. A desserialização não é
 * afetada.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdMaskingJacksonModule
 */
public class LgpdMaskingJsonSerializer extends ValueSerializer<Object> {

    private final ValueSerializer<Object> delegate;
    private final MaskType maskType;

    /**
     * Cria o serializer.
     *
     * @param delegate serializer original da propriedade, pode ser {@code null}
     * @param maskType estratégia de mascaramento declarada no campo
     */
    public LgpdMaskingJsonSerializer(ValueSerializer<Object> delegate, MaskType maskType) {
        this.delegate = delegate;
        this.maskType = maskType;
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt)
        throws JacksonException {
        if (value instanceof String text && LgpdMaskingContext.isActive()) {
            gen.writeString(LgpdMaskingService.mask(maskType, text));
            return;
        }
        if (delegate != null) {
            delegate.serialize(value, gen, ctxt);
        } else {
            ctxt.findValueSerializer(value.getClass()).serialize(value, gen, ctxt);
        }
    }
}
