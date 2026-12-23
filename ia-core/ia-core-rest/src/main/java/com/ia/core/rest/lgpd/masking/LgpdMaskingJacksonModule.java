package com.ia.core.rest.lgpd.masking;

import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingIntrospector;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.List;

/**
 * Módulo Jackson que aplica mascaramento LGPD na serialização de DTOs.
 * <p>
 * Para cada propriedade anotada com
 * {@link LgpdPersonalData} e {@code mask != NONE}, o serializer original é
 * substituído por {@link LgpdMaskingJsonSerializer}, que só mascara enquanto o
 * {@link com.ia.core.security.service.lgpd.masking.LgpdMaskingContext} estiver
 * ativo - ou seja, nas respostas de listagem. Detalhe, edição e escrita
 * permanecem completos, e a desserialização não é alterada.
 * <p>
 * Registrado como bean em {@link LgpdMaskingJacksonConfig} e incorporado
 * automaticamente ao mapper do Spring Boot.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdMaskingJsonSerializer
 */
public class LgpdMaskingJacksonModule extends SimpleModule {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o módulo registrando o modificador de serializers de propriedades.
     */
    public LgpdMaskingJacksonModule() {
        super("lgpd-masking-module");
        setSerializerModifier(new LgpdMaskingSerializerModifier());
    }

    /**
     * Modificador que troca o serializer das propriedades anotadas.
     * <p>
     * Na API Jackson 3 o antigo {@code BeanSerializerModifier} chama-se
     * {@link ValueSerializerModifier}.
     */
    static class LgpdMaskingSerializerModifier extends ValueSerializerModifier {

        private static final long serialVersionUID = 1L;

        @Override
        public List<BeanPropertyWriter> changeProperties(SerializationConfig config,
                                                        BeanDescription.Supplier beanDesc,
                                                        List<BeanPropertyWriter> beanProperties) {
            for (BeanPropertyWriter writer : beanProperties) {
                LgpdPersonalData annotation = writer.getAnnotation(LgpdPersonalData.class);
                if (annotation == null || annotation.mask() == MaskType.NONE) {
                    continue;
                }
                if (!String.class.equals(writer.getType().getRawClass())) {
                    LgpdMaskingIntrospector.warnUnsupportedTypeOnce(beanDesc.getBeanClass(), writer.getName());
                    continue;
                }
                writer.assignSerializer(new LgpdMaskingJsonSerializer(writer.getSerializer(), annotation.mask()));
            }
            return beanProperties;
        }
    }
}
