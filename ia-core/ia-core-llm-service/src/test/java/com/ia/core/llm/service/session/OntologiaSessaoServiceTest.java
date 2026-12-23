package com.ia.core.llm.service.session;

import com.ia.core.llm.model.ontologia.OntologyFormat;
import com.ia.core.llm.model.session.LlmSession;
import com.ia.core.llm.model.session.LlmSessionStatus;
import com.ia.core.llm.model.session.SessionType;
import com.ia.core.llm.service.model.ontologia.OntologiaDTO;
import com.ia.core.llm.service.model.session.LlmSessionDTO;
import com.ia.core.llm.service.session.port.LlmSessionRepositoryPort;
import com.ia.core.owl.service.DefaultOwlService;
import com.ia.core.owl.service.exception.OWLParserException;
import com.ia.core.owl.service.model.AnaliseInferenciaDTO;
import com.ia.core.owl.service.model.axioma.AxiomaDTO;
import com.ia.core.service.exception.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OntologiaSessaoServiceTest {

  @Mock
  private LlmSessionRepositoryPort llmSessionRepository;

  @Mock
  private DefaultOwlService owlService;

  private OntologiaSessaoService service;

  @BeforeEach
  void setUp() {
    service = new OntologiaSessaoService(llmSessionRepository, owlService);
  }

  private LlmSession sessaoOntologia(String sessionId) {
    return LlmSession.builder()
        .id(1L)
        .sessionId(sessionId)
        .tipoSessao(SessionType.CONVERSA_ONTOLOGIA)
        .usuarioId("u")
        .status(LlmSessionStatus.ATIVA)
        .contextoOntologia("Prefix: ctx: <http://example.com/ontologia/" + sessionId + "#>\n"
            + "Ontology: <http://example.com/ontologia/" + sessionId + ">\n\n")
        .totalAxiomasExtraidos(0)
        .ontologiaConsistente(true)
        .inconsistenciasCorrigidas(0)
        .build();
  }

  private AnaliseInferenciaDTO analise(boolean consistente, int total) {
    List<AxiomaDTO> inferidos = new java.util.ArrayList<>();
    for (int i = 0; i < total; i++) {
      inferidos.add(new AxiomaDTO());
    }
    return AnaliseInferenciaDTO.builder()
        .consistente(consistente)
        .inconsistencias(consistente ? List.of() : List.of("inconsistente"))
        .axiomasInferidos(inferidos)
        .totalInferencias(total)
        .build();
  }

  @Test
  @DisplayName("createOntologySession cria a sessão com ontologia inicial")
  void createOntologySession() {
    when(llmSessionRepository.existsBySessionId("sid")).thenReturn(false);
    when(llmSessionRepository.save(any(LlmSession.class))).thenAnswer(inv -> inv.getArgument(0));

    LlmSessionDTO dto = service.createOntologySession("sid", "u", "dominio");

    assertThat(dto.getSessionId()).isEqualTo("sid");
    assertThat(dto.getTipoSessao()).isEqualTo(SessionType.CONVERSA_ONTOLOGIA.name());
    assertThat(dto.getContextoOntologia()).contains("Prefix: ctx:");
    assertThat(dto.getOntologiaConsistente()).isTrue();
    assertThat(dto.getTotalAxiomasExtraidos()).isZero();
  }

  @Test
  @DisplayName("createOntologySession falha quando o sessionId já existe")
  void createOntologySessionJaExiste() {
    when(llmSessionRepository.existsBySessionId("sid")).thenReturn(true);

    assertThatThrownBy(() -> service.createOntologySession("sid", "u", "d"))
        .isInstanceOf(ServiceException.class);
  }

  @Test
  @DisplayName("findOntologySession retorna apenas sessões do tipo CONVERSA_ONTOLOGIA")
  void findOntologySession() {
    when(llmSessionRepository.findBySessionId("ont")).thenReturn(Optional.of(sessaoOntologia("ont")));
    when(llmSessionRepository.findBySessionId("chat")).thenReturn(Optional.of(LlmSession.builder()
        .sessionId("chat").tipoSessao(SessionType.CHAT).build()));
    when(llmSessionRepository.findBySessionId("none")).thenReturn(Optional.empty());

    assertThat(service.findOntologySession("ont")).isPresent();
    assertThat(service.findOntologySession("chat")).isEmpty();
    assertThat(service.findOntologySession("none")).isEmpty();
  }

  @Test
  @DisplayName("updateOntology adiciona o axioma e atualiza os contadores")
  void updateOntology() throws Exception {
    LlmSession sessao = sessaoOntologia("sid");
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessao));
    when(owlService.addAxiom(any(OntologiaDTO.class), eq("Class: ctx:A")))
        .thenReturn(new AxiomaDTO());
    when(owlService.checkInferrences(any(OntologiaDTO.class))).thenReturn(analise(true, 2));
    when(llmSessionRepository.save(sessao)).thenReturn(sessao);

    LlmSessionDTO dto = service.updateOntology("sid", "Class: ctx:A");

    assertThat(dto.getOntologiaConsistente()).isTrue();
    assertThat(dto.getTotalAxiomasExtraidos()).isEqualTo(2);
    assertThat(dto.getInconsistenciasCorrigidas()).isZero();
    verify(llmSessionRepository).save(sessao);
  }

  @Test
  @DisplayName("updateOntology com ontologia inconsistente incrementa correções")
  void updateOntologyInconsistente() throws Exception {
    LlmSession sessao = sessaoOntologia("sid");
    sessao.setInconsistenciasCorrigidas(3);
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessao));
    when(owlService.addAxiom(any(OntologiaDTO.class), anyString())).thenReturn(new AxiomaDTO());
    when(owlService.checkInferrences(any(OntologiaDTO.class))).thenReturn(analise(false, 0));
    when(llmSessionRepository.save(sessao)).thenReturn(sessao);

    LlmSessionDTO dto = service.updateOntology("sid", "Class: ctx:A");

    assertThat(dto.getOntologiaConsistente()).isFalse();
    assertThat(dto.getInconsistenciasCorrigidas()).isEqualTo(4);
  }

  @Test
  @DisplayName("updateOntology usa ontologia padrão quando o contexto está vazio")
  void updateOntologyContextoVazio() throws Exception {
    LlmSession sessao = sessaoOntologia("sid");
    sessao.setContextoOntologia("   ");
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessao));
    when(owlService.addAxiom(any(OntologiaDTO.class), anyString())).thenReturn(new AxiomaDTO());
    when(owlService.checkInferrences(any(OntologiaDTO.class))).thenReturn(analise(true, 0));
    when(llmSessionRepository.save(sessao)).thenReturn(sessao);

    LlmSessionDTO dto = service.updateOntology("sid", "Class: ctx:A");

    assertThat(dto).isNotNull();
    assertThat(sessao.getContextoOntologia()).contains("http://example.com/ontologia/sid");
  }

  @Test
  @DisplayName("updateOntology com analise sem axiomas inferidos usa zero")
  void updateOntologySemAxiomasInferidos() throws Exception {
    LlmSession sessao = sessaoOntologia("sid");
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessao));
    when(owlService.addAxiom(any(OntologiaDTO.class), anyString())).thenReturn(new AxiomaDTO());
    when(owlService.checkInferrences(any(OntologiaDTO.class))).thenReturn(AnaliseInferenciaDTO.builder()
        .consistente(true)
        .axiomasInferidos(null)
        .build());
    when(llmSessionRepository.save(sessao)).thenReturn(sessao);

    LlmSessionDTO dto = service.updateOntology("sid", "Class: ctx:A");

    assertThat(dto.getTotalAxiomasExtraidos()).isZero();
  }

  @Test
  @DisplayName("updateOntology falha quando a sessão não existe")
  void updateOntologySessaoInexistente() {
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.updateOntology("sid", "Class: ctx:A"))
        .isInstanceOf(ServiceException.class);
  }

  @Test
  @DisplayName("updateOntology falha quando a sessão não é de ontologia")
  void updateOntologyTipoInvalido() {
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(LlmSession.builder()
        .sessionId("sid").tipoSessao(SessionType.CHAT).build()));

    assertThatThrownBy(() -> service.updateOntology("sid", "Class: ctx:A"))
        .isInstanceOf(ServiceException.class);
  }

  @Test
  @DisplayName("updateOntology converte erro de parsing em ServiceException")
  void updateOntologyErroDeParsing() throws Exception {
    LlmSession sessao = sessaoOntologia("sid");
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessao));
    when(owlService.addAxiom(any(OntologiaDTO.class), anyString()))
        .thenThrow(new OWLParserException("axioma inválido"));

    assertThatThrownBy(() -> service.updateOntology("sid", "invalido"))
        .isInstanceOf(ServiceException.class);
  }

  @Test
  @DisplayName("updateOntologyFromDTO aplica o conteúdo e atualiza a sessão")
  void updateOntologyFromDTO() {
    LlmSession sessao = sessaoOntologia("sid");
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessao));
    when(owlService.checkInferrences(any(OntologiaDTO.class))).thenReturn(analise(true, 1));
    when(llmSessionRepository.save(sessao)).thenReturn(sessao);

    OntologiaDTO ontologia = OntologiaDTO.builder()
        .conteudo("Prefix: ctx: <http://example.com/#>\nOntology: <http://example.com/>\n")
        .formato(OntologyFormat.MANCHESTER)
        .iri("http://example.com/")
        .prefixo("ctx")
        .build();

    LlmSessionDTO dto = service.updateOntologyFromDTO("sid", ontologia);

    assertThat(dto.getTotalAxiomasExtraidos()).isEqualTo(1);
    assertThat(sessao.getContextoOntologia()).isEqualTo(ontologia.getConteudo());
  }

  @Test
  @DisplayName("updateOntologyFromDTO rejeita conteúdo vazio")
  void updateOntologyFromDTOConteudoVazio() {
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessaoOntologia("sid")));

    OntologiaDTO ontologia = OntologiaDTO.builder()
        .formato(OntologyFormat.MANCHESTER)
        .iri("http://example.com/")
        .prefixo("ctx")
        .build();

    assertThatThrownBy(() -> service.updateOntologyFromDTO("sid", ontologia))
        .isInstanceOf(ServiceException.class);
  }

  @Test
  @DisplayName("updateOntologyFromDTO converte erro do serviço OWL em ServiceException")
  void updateOntologyFromDTOErroOwl() {
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.of(sessaoOntologia("sid")));
    when(owlService.checkInferrences(any(OntologiaDTO.class)))
        .thenThrow(new IllegalStateException("falhou"));

    OntologiaDTO ontologia = OntologiaDTO.builder()
        .conteudo("Prefix: ctx: <http://example.com/#>\nOntology: <http://example.com/>\n")
        .formato(OntologyFormat.MANCHESTER)
        .iri("http://example.com/")
        .prefixo("ctx")
        .build();

    assertThatThrownBy(() -> service.updateOntologyFromDTO("sid", ontologia))
        .isInstanceOf(ServiceException.class);
  }

  @Test
  @DisplayName("updateOntologyFromDTO falha quando a sessão não existe")
  void updateOntologyFromDTOSessaoInexistente() {
    when(llmSessionRepository.findBySessionId("sid")).thenReturn(Optional.empty());

    OntologiaDTO ontologia = OntologiaDTO.builder()
        .conteudo("Prefix: ctx: <http://example.com/#>\nOntology: <http://example.com/>\n")
        .formato(OntologyFormat.MANCHESTER)
        .iri("http://example.com/")
        .prefixo("ctx")
        .build();

    assertThatThrownBy(() -> service.updateOntologyFromDTO("sid", ontologia))
        .isInstanceOf(ServiceException.class);
  }
}
