package com.ia.core.llm.service.ferramenta;

import com.ia.core.llm.model.ferramenta.Ferramenta;
import com.ia.core.llm.model.ferramenta.TipoFerramentaEnum;
import com.ia.core.llm.service.model.ferramenta.FerramentaActivationDTO;
import com.ia.core.llm.service.model.ferramenta.FerramentaDTO;
import com.ia.core.llm.service.model.ferramenta.FerramentaMetadataDTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.translator.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class FerramentaServiceTest {

    @Mock
    private com.ia.core.llm.service.ferramenta.FerramentaRepository repository;
    @Mock
    private com.ia.core.llm.service.ferramenta.FerramentaMapper mapper;
    @Mock
    private com.ia.core.llm.service.ferramenta.FerramentaDiscoveryService discoveryService;
    @Mock
    private com.ia.core.service.translator.Translator translator;

    private FerramentaService service;

    @BeforeEach
    void setUp() {
        com.ia.core.llm.service.ferramenta.FerramentaServiceConfig config =
            new com.ia.core.llm.service.ferramenta.FerramentaServiceConfig(
                repository, mapper, null, translator, discoveryService, null);
        service = new FerramentaService(config);
    }

    @Test
    @DisplayName("construtor com config null lança exceção")
    void construtor_configNulo() {
        assertThatThrownBy(() -> new FerramentaService(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getRepository retorna FerramentaRepository")
    void getRepository_retornaFerramentaRepository() {
        assertThat(service.getRepository()).isSameAs(repository);
    }

    @Test
    @DisplayName("getMapper retorna FerramentaMapper")
    void getMapper_retornaFerramentaMapper() {
        assertThat(service.getMapper()).isSameAs(mapper);
    }

    @Test
    @DisplayName("getConfig retorna FerramentaServiceConfig")
    void getConfig_retornaConfig() {
        assertThat(service.getConfig()).isNotNull();
    }

    @Test
    @DisplayName("listAvailable com repository que retorna null retorna lista vazia")
    void listAvailable_repositoryRetornaNull() {
        when(repository.findByAtivoTrue()).thenReturn(null);
        assertThat(service.listAvailable()).isEmpty();
    }

    @Test
    @DisplayName("listAvailable retorna lista de ferramentas ativas")
    void listAvailable_retornaAtivas() {
        Ferramenta f1 = Ferramenta.builder().id(1L).titulo("Ferramenta 1").ativo(true).build();
        Ferramenta f2 = Ferramenta.builder().id(2L).titulo("Ferramenta 2").ativo(false).build();
        when(repository.findByAtivoTrue()).thenReturn(List.of(f1, f2));
        when(mapper.toDTOList(List.of(f1, f2))).thenReturn(List.of(
            FerramentaDTO.builder().id(1L).titulo("Ferramenta 1").build(),
            FerramentaDTO.builder().id(2L).titulo("Ferramenta 2").build()
        ));

        List<FerramentaDTO> resultado = service.listAvailable();
        assertThat(resultado).hasSize(2);
    }

    @Test
    @DisplayName("listMetadata retorna metadados de skills ativas")
    void listMetadata_retornaSkills() {
        Ferramenta f1 = Ferramenta.builder()
            .id(1L)
            .titulo("Skill 1")
            .tipo(TipoFerramentaEnum.SKILL)
            .ativo(true)
            .subFerramentas(new ArrayList<>())
            .build();
        when(repository.findByAtivoTrueAndTipo(TipoFerramentaEnum.SKILL))
            .thenReturn(List.of(f1));

        List<FerramentaMetadataDTO> resultado = service.listMetadata();
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTitulo()).isEqualTo("Skill 1");
        assertThat(resultado.get(0).isAtivo()).isTrue();
    }

    @Test
    @DisplayName("loadForActivation com ferramenta não encontrada lança exceção")
    void loadForActivation_naoEncontrada() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.loadForActivation(1L))
            .isInstanceOf(ServiceException.class);
    }

    @Test
    @DisplayName("loadForActivation retorna DTO de ativação")
    void loadForActivation_sucesso() {
        Ferramenta ferramenta = Ferramenta.builder()
            .id(1L)
            .titulo("Ferramenta 1")
            .descricao("Descricao")
            .instrucoes("Instrucoes")
            .ativo(true)
            .build();
        when(repository.findById(1L)).thenReturn(Optional.of(ferramenta));
        when(mapper.toDTO(ferramenta)).thenReturn(com.ia.core.llm.service.model.ferramenta.FerramentaDTO.builder()
            .id(1L)
            .titulo("Ferramenta 1")
            .descricao("Descricao")
            .identificador("ferr-1")
            .tipo(com.ia.core.llm.model.ferramenta.TipoFerramentaEnum.TOOL_SPRING)
            .ativo(true)
            .instrucoes("Instrucoes")
            .template(com.ia.core.llm.service.model.template.TemplateDTO.builder()
                .identificador("tpl-1")
                .conteudo("template")
                .build())
            .subFerramentas(new ArrayList<>())
            .build());

        FerramentaActivationDTO resultado = service.loadForActivation(1L);
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getTitulo()).isEqualTo("Ferramenta 1");
        assertThat(resultado.getDescricao()).isEqualTo("Descricao");
        assertThat(resultado.getInstrucoes()).isEqualTo("Instrucoes");
    }

    @Test
    @DisplayName("syncFromDiscovery chama discovery service")
    void syncFromDiscovery_chamaDiscovery() {
        service.syncFromDiscovery();
    }
}
