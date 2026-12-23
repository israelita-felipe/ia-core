package com.ia.core.rest.control.lgpd;

import com.ia.core.security.service.model.lgpd.AccessRequestDTO;
import com.ia.core.security.service.model.lgpd.ConsentRequestDTO;
import com.ia.core.security.service.model.lgpd.ConsentResponseDTO;
import com.ia.core.security.service.model.lgpd.ErasureRequestDTO;
import com.ia.core.security.service.model.lgpd.TransferRequestDTO;
import com.ia.core.security.service.lgpd.LgpdAccessService;
import com.ia.core.security.service.lgpd.LgpdConsentService;
import com.ia.core.security.service.lgpd.LgpdErasureService;
import com.ia.core.security.service.lgpd.LgpdTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para operações de conformidade LGPD.
 * <p>
 * Expõe endpoints para gerenciamento de consentimento, eliminação de dados,
 * acesso do titular, portabilidade e transferência internacional conforme
 * a Lei Geral de Proteção de Dados (LGPD - Lei 13.709/2018).
 * <p>
 * Todos os endpoints requerem autenticação e a função ROLE_DPO.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdConsentService
 * @see LgpdErasureService
 * @see LgpdAccessService
 * @see LgpdTransferService
 */
@Tag(name = "LGPD", description = "Operações de conformidade com a LGPD (Lei 13.709/2018)")
@Validated
@RestController
@RequestMapping("/lgpd")
@PreAuthorize("hasRole('DPO')")
public class LgpdController {

  private final LgpdConsentService consentService;
  private final LgpdErasureService erasureService;
  private final LgpdAccessService accessService;
  private final LgpdTransferService transferService;

  public LgpdController(LgpdConsentService consentService,
                        LgpdErasureService erasureService,
                        LgpdAccessService accessService,
                        LgpdTransferService transferService) {
    this.consentService = consentService;
    this.erasureService = erasureService;
    this.accessService = accessService;
    this.transferService = transferService;
  }

  /**
   * Registra um novo consentimento do titular de dados.
   *
   * @param dto dados do consentimento
   * @return consentimento registrado
   */
  @Operation(
      summary = "Registrar consentimento do titular",
      description = "Registra um novo consentimento conforme Artigo 7º, inciso I da LGPD",
      security = {}
  /**
   * Executa registrar consent.
   *
   * @param dto DTO
   * @return registrar consent
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Consentimento registrado",
          content = @Content(schema = @Schema(implementation = ConsentResponseDTO.class))),
      @ApiResponse(responseCode = "400", description = "Dados inválidos"),
      @ApiResponse(responseCode = "403", description = "Acesso negado - função DPO necessária")
  })
  @PostMapping("/consent")
  public ResponseEntity<ConsentResponseDTO> registerConsent(
      @Parameter(description = "Dados do consentimento", required = true)
      @Validated @RequestBody ConsentRequestDTO dto) {
    var consent = consentService.registerConsent(
        dto.getDataSubjectId(), dto.getDataController(), dto.getPurpose(),
        dto.getLegalBasis(),
        com.ia.core.security.model.lgpd.LgpdConsent.IndicationMethod.valueOf(dto.getIndicationMethod()));
    return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(consent));
  }

  /**
   * Revoga o consentimento de um titular.
   *
   * @param dataSubjectId identificador do titular
   * @return consentimento revogado
   */
  @Operation(
      summary = "Revogar consentimento",
      description = "Revoga o consentimento do titular conforme Artigo 18, inciso VI da LGPD",
      security = {}
  /**
   * Executa revoke consent.
   *
   * @param dataSubjectId parâmetro dataSubjectId
   * @return revoke consent
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Consentimento revogado",
          content = @Content(schema = @Schema(implementation = ConsentResponseDTO.class))),
      @ApiResponse(responseCode = "404", description = "Consentimento não encontrado")
  })
  @PostMapping("/consent/{dataSubjectId}/revoke")
  public ResponseEntity<ConsentResponseDTO> revokeConsent(
      @Parameter(description = "Identificador do titular", required = true)
      @PathVariable String dataSubjectId) {
    return consentService.revokeConsent(dataSubjectId)
        .map(consent -> ResponseEntity.ok(toResponse(consent)))
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Consulta o consentimento ativo de um titular.
   *
   * @param dataSubjectId identificador do titular
   * @return consentimento ativo
   */
  @Operation(
      summary = "Consultar consentimento",
      description = "Consulta o consentimento ativo de um titular de dados",
      security = {}
  /**
   * @return consent
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Consentimento encontrado",
          content = @Content(schema = @Schema(implementation = ConsentResponseDTO.class))),
      @ApiResponse(responseCode = "404", description = "Consentimento não encontrado")
  })
  @GetMapping("/consent/{dataSubjectId}")
  public ResponseEntity<ConsentResponseDTO> getConsent(
      @Parameter(description = "Identificador do titular", required = true)
      @PathVariable String dataSubjectId) {
    return consentService.getActiveConsent(dataSubjectId)
        .map(consent -> ResponseEntity.ok(toResponse(consent)))
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Gera comprovante de consentimento (Consent Receipt) conforme ISO/IEC TS 27560:2023.
   *
   * @param consentId identificador do consentimento
   * @return comprovante de consentimento em JSON
   */
  @Operation(
      summary = "Gerar comprovante de consentimento",
      description = "Gera comprovante de consentimento conforme ISO/IEC TS 27560:2023",
      security = {}
  /**
   * @return consent receipt
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Comprovante gerado"),
      @ApiResponse(responseCode = "404", description = "Consentimento não encontrado")
  })
  @GetMapping("/consent/{consentId}/receipt")
  public ResponseEntity<String> getConsentReceipt(
      @Parameter(description = "Identificador do consentimento", required = true)
      @PathVariable Long consentId) {
    return consentService.getActiveConsent("") // placeholder - seria buscado por ID
        .map(c -> ResponseEntity.ok(consentService.generateConsentReceipt(consentId)))
        .orElse(ResponseEntity.notFound().build());
  }

  /**
   * Solicita eliminação de dados pessoais do titular.
   *
   * @param dto dados da solicitação de eliminação
   * @return resultado da eliminação
   */
  @Operation(
      summary = "Solicitar eliminação de dados",
      description = "Solicita eliminação, anonimização ou bloqueio de dados pessoais conforme Artigo 18, inciso IV",
      security = {}
  /**
   * Executa request erasure.
   *
   * @param dto DTO
   * @return request erasure
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Eliminação executada"),
      @ApiResponse(responseCode = "400", description = "Dados inválidos")
  })
  @PostMapping("/erasure")
  public ResponseEntity<LgpdErasureService.ErasureResult> requestErasure(
      @Parameter(description = "Dados da solicitação de eliminação", required = true)
      @Validated @RequestBody ErasureRequestDTO dto) {
    var strategy =         com.ia.core.security.model.lgpd.LgpdForgettablePayload.ErasureStrategy.valueOf(dto.getStrategy());
    var result = erasureService.erase(dto.getDataSubjectId(), strategy, dto.getLegalReason());
    return ResponseEntity.ok(result);
  }

  /**
   * Solicita acesso aos dados pessoais do titular (Artigo 18, inciso II).
   *
   * @param dto dados da solicitação de acesso
   * @return dossiê de dados pessoais
   */
  @Operation(
      summary = "Solicitar acesso aos dados",
      description = "Solicita acesso aos dados pessoais do titular conforme Artigo 18, inciso II",
      security = {}
  /**
   * Executa request access.
   *
   * @param dto DTO
   * @return request access
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Dados do titular retornados")
  })
  @PostMapping("/access")
  public ResponseEntity<LgpdAccessService.SubjectDataDossier> requestAccess(
      @Parameter(description = "Dados da solicitação de acesso", required = true)
      @Validated @RequestBody AccessRequestDTO dto) {
    var dossier = accessService.requestAccess(dto.getDataSubjectId());
    return ResponseEntity.ok(dossier);
  }

  /**
   * Solicita portabilidade de dados (Artigo 18, inciso V).
   *
   * @param dto dados da solicitação de portabilidade
   * @return dados em formato portável JSON
   */
  @Operation(
      summary = "Solicitar portabilidade de dados",
      description = "Solicita portabilidade de dados pessoais conforme Artigo 18, inciso V",
      security = {}
  /**
   * Executa request portability.
   *
   * @param dto DTO
   * @return request portability
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Dados em formato portável")
  })
  @PostMapping("/portability")
  public ResponseEntity<String> requestPortability(
      @Parameter(description = "Dados da solicitação de portabilidade", required = true)
      @Validated @RequestBody AccessRequestDTO dto) {
    var portability = accessService.requestPortability(dto.getDataSubjectId());
    return ResponseEntity.ok(portability);
  }

  /**
   * Valida e registra transferência internacional de dados (Artigo 33).
   *
   * @param dto dados da solicitação de transferência
   * @return resultado da validação
   */
  @Operation(
      summary = "Validar transferência internacional",
      description = "Valida transferência internacional de dados conforme Artigo 33 da LGPD",
      security = {}
  /**
   * Executa validate transfer.
   *
   * @param dto DTO
   * @return validate transfer
   */
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Transferência validada"),
      @ApiResponse(responseCode = "400", description = "Transferência não autorizada")
  })
  @PostMapping("/transfer")
  public ResponseEntity<LgpdTransferService.TransferRecord> validateTransfer(
      @Parameter(description = "Dados da solicitação de transferência", required = true)
      @Validated @RequestBody TransferRequestDTO dto) {
    var hypothesis = LgpdTransferService.TransferHypothesis.valueOf(dto.getHypothesis());
    var authorized = transferService.validateTransfer(dto.getDestinationCountry(), hypothesis, dto.isHasSafeguards());
    if (!authorized) {
      return ResponseEntity.badRequest().build();
    }
    var record = transferService.recordTransfer(dto.getDestinationCountry(), hypothesis, dto.getDataSubjectId());
    return ResponseEntity.ok(record);
  }

  /**
   * Lista todos os consentimentos de um titular.
   *
   * @param dataSubjectId identificador do titular
   * @return lista de consentimentos
   */
  @GetMapping("/consent/{dataSubjectId}/all")
  public ResponseEntity<List<ConsentResponseDTO>> listConsents(
      @Parameter(description = "Identificador do titular", required = true)
      @PathVariable String dataSubjectId) {
    var consents = consentService.listConsents(dataSubjectId);
    var response = consents.stream().map(this::toResponse).collect(Collectors.toList());
    return ResponseEntity.ok(response);
  }

  private ConsentResponseDTO toResponse(com.ia.core.security.model.lgpd.LgpdConsent consent) {
    return ConsentResponseDTO.builder()
        .id(consent.getId())
        .version(consent.getVersion())
        .dataSubjectId(consent.getDataSubjectId())
        .dataController(consent.getDataController())
        .purpose(consent.getPurpose())
        .legalBasis(consent.getLegalBasis().name())
        .consentStatus(consent.getConsentStatus().name())
        .indicationMethod(consent.getIndicationMethod().name())
        .indicationAtTime(consent.getIndicationAtTime())
        .termsVersion(consent.getTermsVersion())
        .build();
  }
}
