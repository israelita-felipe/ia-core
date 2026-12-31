package com.ia.core.view.help.documentation;

import com.vaadin.flow.component.Component;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO contendo metadados de um campo de formulário.
 *
 * <p>Esta classe armazena informações sobre um campo individual,
 * incluindo label, tipo, texto de ajuda e outros metadados.
 *
 * @author Israel Araújo
 */
@Getter
@Setter
public class FieldMetadata {

    private String fieldName;
    private String fieldType;
    private String helpText;
    private String helperText;
    private boolean required;
    private boolean readOnly;
    private String placeholder;
    private String tooltip;

    /**
     * Cria FieldMetadata a partir de um componente.
     *
     * @param component componente Vaadin
     * @return FieldMetadata preenchido
     */
    public static FieldMetadata fromComponent(Component component) {
        FieldMetadata metadata = new FieldMetadata();
        metadata.setFieldType(component.getClass().getSimpleName());
        return metadata;
    }
}
