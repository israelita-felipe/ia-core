package com.ia.core.llm.service.template;

import com.ia.core.llm.model.template.Template;
import com.ia.core.llm.service.model.template.TemplateDTO;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class TemplateServiceTest {

    @Mock
    private com.ia.core.llm.service.template.TemplateRepository repository;
    @Mock
    private com.ia.core.llm.service.template.TemplateMapper mapper;
    @Mock
    private Translator translator;

    private TemplateService service;

    @BeforeEach
    void setUp() {
        com.ia.core.llm.service.template.TemplateServiceConfig config =
            new com.ia.core.llm.service.template.TemplateServiceConfig(
                repository, mapper, null, translator, null);
        service = new TemplateService(config);
    }

    @Test
    @DisplayName("construtor com config null lança exceção")
    void construtor_configNulo() {
        assertThatThrownBy(() -> new TemplateService(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("loadById com templateId null lança exceção")
    void loadById_templateIdNulo() {
        assertThatThrownBy(() -> service.loadById(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("loadById retorna empty quando template não existe")
    void loadById_naoExiste() {
        when(repository.findByIdentificador("tpl-1")).thenReturn(Optional.empty());
        assertThat(service.loadById("tpl-1")).isEmpty();
    }

    @Test
    @DisplayName("processTemplate com template nulo lança exceção")
    void processTemplate_templateNulo() {
        assertThatThrownBy(() -> service.processTemplate(null, new HashMap<>()))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("processTemplate com conteúdo nulo retorna string vazia")
    void processTemplate_conteudoNulo() {
        TemplateDTO template = TemplateDTO.builder()
            .identificador("tpl-1")
            .conteudo(null)
            .build();
        assertThat(service.processTemplate(template, new HashMap<>())).isEqualTo("");
    }

    @Test
    @DisplayName("processTemplate sem parâmetros retorna conteúdo original")
    void processTemplate_semParametros() {
        TemplateDTO template = TemplateDTO.builder()
            .identificador("tpl-1")
            .conteudo("Olá mundo")
            .build();
        assertThat(service.processTemplate(template, new HashMap<>())).isEqualTo("Olá mundo");
    }

    @Test
    @DisplayName("processTemplate com parâmetros nulos retorna conteúdo original")
    void processTemplate_parametrosNulos() {
        TemplateDTO template = TemplateDTO.builder()
            .identificador("tpl-1")
            .conteudo("Olá mundo")
            .build();
        assertThat(service.processTemplate(template, null)).isEqualTo("Olá mundo");
    }

    @Test
    @DisplayName("processTemplate substitui parâmetros corretamente")
    void processTemplate_substituiParametros() {
        TemplateDTO template = TemplateDTO.builder()
            .identificador("tpl-1")
            .conteudo("Olá {nome}, bem-vindo ao {sistema}")
            .build();
        Map<String, Object> params = new HashMap<>();
        params.put("nome", "João");
        params.put("sistema", "Sistema X");

        String resultado = service.processTemplate(template, params);
        assertThat(resultado).isEqualTo("Olá João, bem-vindo ao Sistema X");
    }

    @Test
    @DisplayName("processTemplate com parâmetro null substitui por string vazia")
    void processTemplate_parametroNulo() {
        TemplateDTO template = TemplateDTO.builder()
            .identificador("tpl-1")
            .conteudo("Olá {nome}")
            .build();
        Map<String, Object> params = new HashMap<>();
        params.put("nome", null);

        String resultado = service.processTemplate(template, params);
        assertThat(resultado).isEqualTo("Olá ");
    }

    @Test
    @DisplayName("getRepository retorna TemplateRepository")
    void getRepository_retornaTemplateRepository() {
        assertThat(service.getRepository()).isSameAs(repository);
    }
}
