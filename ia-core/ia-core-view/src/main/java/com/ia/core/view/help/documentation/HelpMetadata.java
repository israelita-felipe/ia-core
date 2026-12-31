package com.ia.core.view.help.documentation;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO contendo metadados de help de uma view.
 *
 * <p>Esta classe é usada para transportar informações de ajuda
 * entre o extrator e o gerador de Markdown.
 *
 * @author Israel Araújo
 */
@Getter
@Setter
public class HelpMetadata {

    private String viewName;
    private String title;
    private String description;
    private String route;
    private List<FieldMetadata> fields = new ArrayList<>();

    /**
     * Adiciona um campo à lista.
     *
     * @param field metadados do campo
     */
    public void addField(FieldMetadata field) {
        this.fields.add(field);
    }
}
