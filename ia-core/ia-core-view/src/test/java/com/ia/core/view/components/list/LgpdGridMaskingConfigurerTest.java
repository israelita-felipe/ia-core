package com.ia.core.view.components.list;

import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.model.lgpd.annotations.MaskType;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.Renderer;
import com.vaadin.flow.data.renderer.Rendering;
import com.vaadin.flow.data.renderer.TextRenderer;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.internal.JacksonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.node.ObjectNode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de {@link LgpdGridMaskingConfigurer}: somente colunas de propriedades
 * anotadas são mascaradas, cobrindo herança e caminho aninhado, e o valor
 * completo não é renderizado.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("LgpdGridMaskingConfigurer")
class LgpdGridMaskingConfigurerTest {

    public static class EnderecoDTO {
        @LgpdPersonalData(description = "E-mail", category = LgpdPersonalData.Category.CONTACT, mask = MaskType.EMAIL)
        private String email;

        EnderecoDTO(String email) {
            this.email = email;
        }

        public String getEmail() {
            return email;
        }
    }

    public static class ClienteBaseDTO {
        @LgpdPersonalData(description = "Documento", mask = MaskType.DOCUMENT)
        private String documento;

        public String getDocumento() {
            return documento;
        }

        void setDocumento(String documento) {
            this.documento = documento;
        }
    }

    public static class ClienteDTO extends ClienteBaseDTO {
        @LgpdPersonalData(description = "Nome", mask = MaskType.PARTIAL)
        private String nome;
        private String codigo;
        private EnderecoDTO contato;

        public String getNome() {
            return nome;
        }

        void setNome(String nome) {
            this.nome = nome;
        }

        public String getCodigo() {
            return codigo;
        }

        void setCodigo(String codigo) {
            this.codigo = codigo;
        }

        public EnderecoDTO getContato() {
            return contato;
        }

        void setContato(EnderecoDTO contato) {
            this.contato = contato;
        }
    }

    private Grid<ClienteDTO> grid;
    private ClienteDTO cliente;

    @BeforeEach
    void setUp() {
        grid = new Grid<>(ClienteDTO.class, false);
        grid.addColumn("nome");
        grid.addColumn("codigo");
        grid.addColumn("documento");
        grid.addColumn("contato.email");
        grid.addColumn(cliente -> cliente.getNome()); // sem chave: renderer customizado

        cliente = new ClienteDTO();
        cliente.setNome("João Silva");
        cliente.setCodigo("COD-123");
        cliente.setDocumento("12345678901");
        cliente.setContato(new EnderecoDTO("joao@exemplo.com"));

        LgpdGridMaskingConfigurer.configure(grid, ClienteDTO.class);
    }

    @Test
    @DisplayName("Coluna anotada exibe o valor mascarado")
    void colunaAnotadaExibeMascarado() {
        assertThat(grid.getColumnByKey("nome").getRenderer()).isInstanceOf(LgpdMaskingRenderer.class);

        String rendered = render("nome");

        assertThat(rendered).isEqualTo("Jo******va").doesNotContain("João Silva");
    }

    @Test
    @DisplayName("Coluna não anotada permanece integral")
    void colunaNaoAnotadaPermaneceIntegral() {
        assertThat(grid.getColumnByKey("codigo").getRenderer()).isNotInstanceOf(LgpdMaskingRenderer.class);

        assertThat(renderUnmasked("codigo")).isEqualTo("COD-123");
    }

    @Test
    @DisplayName("Campo herdado de superclasse é mascarado")
    void campoHerdado() {
        assertThat(grid.getColumnByKey("documento").getRenderer()).isInstanceOf(LgpdMaskingRenderer.class);

        assertThat(render("documento")).isEqualTo("***.***.***-01").doesNotContain("12345678901");
    }

    @Test
    @DisplayName("Caminho aninhado é mascarado")
    void caminhoAninhado() {
        assertThat(grid.getColumnByKey("contato.email").getRenderer()).isInstanceOf(LgpdMaskingRenderer.class);

        assertThat(render("contato.email")).isEqualTo("j***@exemplo.com").doesNotContain("joao@exemplo.com");
    }

    @Test
    @DisplayName("Coluna sem chave não é alterada")
    void colunaSemChaveNaoEhAlterada() {
        assertThat(grid.getColumns()).hasSize(5);
        assertThat(grid.getColumns().get(4).getKey()).isNull();
        assertThat(grid.getColumns().get(4).getRenderer()).isNotInstanceOf(LgpdMaskingRenderer.class);
    }

    @Test
    @DisplayName("Valor nulo é exibido vazio, sem exceção")
    void valorNulo() {
        cliente.setNome(null);

        assertThat(render("nome")).isEmpty();
    }

    @Test
    @DisplayName("Configuração tolera grid e tipo nulos")
    void toleraNulos() {
        LgpdGridMaskingConfigurer.configure(null, ClienteDTO.class);
        LgpdGridMaskingConfigurer.configure(grid, null);

        assertThat(grid.getColumnByKey("codigo").getRenderer()).isNotInstanceOf(LgpdMaskingRenderer.class);
    }

    @SuppressWarnings("unchecked")
    private String render(String key) {
        TextRenderer<ClienteDTO> renderer = (TextRenderer<ClienteDTO>) grid.getColumnByKey(key).getRenderer();
        Component component = renderer.createComponent(cliente);
        return component.getElement().getTextRecursively();
    }

    @SuppressWarnings("unchecked")
    private String renderUnmasked(String key) {
        Renderer<ClienteDTO> renderer = grid.getColumnByKey(key).getRenderer();
        Rendering<ClienteDTO> rendering = renderer.render(new Element("div"), null, "renderer-" + key);
        ObjectNode node = JacksonUtils.createObjectNode();
        rendering.getDataGenerator().orElseThrow().generateData(cliente, node);
        return node.properties().iterator().next().getValue().asString();
    }
}
