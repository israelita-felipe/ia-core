package com.ia.core.llm.model.template;

import com.ia.core.llm.model.LLMModel;
import com.ia.core.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.Builder.Default;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade que representa um template para questionamento com modelo de linguagem.
 * <p>
 * Define o conteúdo do prompt a ser enviado ao LLM, incluindo parâmetros
 * configuráveis e flag de exigência de contexto.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see TemplateParameter
 */
@Entity
@Table(name = Template.TABLE_NAME, schema = Template.SCHEMA_NAME)
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Template extends BaseEntity {
    /** Serial UID */
    private static final long serialVersionUID = 5644976387280082125L;

    /** NOME DA TABELA */
    public static final String TABLE_NAME = LLMModel.TABLE_PREFIX + "TEMPLATE";
    /** NOME DO SCHEMA */
    public static final String SCHEMA_NAME = LLMModel.SCHEMA;

    /**
     * Título do template.
     */
    @Column(name = "titulo", unique = true, nullable = false)
    private String titulo;

    /**
     * Identificador único do template.
     */
    @Column(name = "identificador", unique = true, nullable = false, length = 255)
    private String identificador;

    /**
     * Conteúdo do template.
     */
    @Lob
    @Column(name = "conteudo")
    private String conteudo;

    /**
     * Flag indicativa de exigência de contexto.
     */
    @Default
    @Column(name = "flg_exige_contexto", nullable = false, length = 1)
    private boolean exigeContexto = false;

    /**
     * Parâmetros do template.
     */
    @Default
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true,
               mappedBy = "template", fetch = FetchType.LAZY)
    private List<TemplateParameter> parametros = new ArrayList<>();

}
