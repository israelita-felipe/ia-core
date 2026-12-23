package com.ia.core.quartz.service.rest;

import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.service.SchedulerConfigService;
import com.ia.core.service.annotations.TransactionalReadOnly;
import com.ia.core.service.annotations.TransactionalWrite;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;


/**
 * Controlador REST para configurações do Scheduler Quartz.
 * <p>
 * Expõe endpoints para gerenciamento de parâmetros customizados de jobs.
 *
 * @author Israel Araújo
 * @since 1.1.0
 */
@RestController
@RequestMapping("${feign.url.quartz}")
public class SchedulerConfigController {

    /**
     * Serviço do controlador.
     */
    private final SchedulerConfigService schedulerConfigService;

    /**
     * Construtor do controlador.
     *
     * @param schedulerConfigService Serviço de configuração do scheduler
     */
    public SchedulerConfigController(SchedulerConfigService schedulerConfigService) {
        this.schedulerConfigService = schedulerConfigService;
    }

    /**
     * Obtém uma configuração de scheduler por ID.
     *
     * @param id ID da configuração
     * @return DTO da configuração
     */
    /**
     * @return configuração
     */
    @TransactionalReadOnly
    @Operation(
        summary = "Obtém configuração do scheduler",
        description = "Retorna a configuração completa do scheduler por ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Configuração retornada com sucesso",
            content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Configuração não encontrada"),
        @ApiResponse(responseCode = "401", description = "Token inválido ou expirado")
    })
    @SecurityRequirement(name = "TOKEN_AUTENTICACAO")
    @GetMapping("/{id}")
    public ResponseEntity<SchedulerConfigDTO> getConfig(@PathVariable("id") Long id) {
        SchedulerConfigDTO schedulerConfigDTO = schedulerConfigService.find(id);
        return ResponseEntity.ok(schedulerConfigDTO);
    }

    /**
     * Atualiza uma configuração de scheduler.
     *
     * @param id ID da configuração
     * @param schedulerConfigDTO DTO com os dados atualizados
     * @return DTO da configuração atualizada
     * @throws ServiceException se ocorrer erro de validação
     */
    /**
     * Atualiza a configuração de agendamento.
     *
     * @param id                 identificador
     * @param schedulerConfigDTO dados atualizados
     * @return configuração atualizada
     */
    @TransactionalWrite
    @Operation(
        summary = "Atualiza configuração do scheduler",
        description = "Atualiza a configuração completa do scheduler"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Configuração atualizada com sucesso",
            content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Configuração não encontrada"),
        @ApiResponse(responseCode = "401", description = "Token inválido ou expirado")
    })
    @SecurityRequirement(name = "TOKEN_AUTENTICACAO")
    @PutMapping("/{id}")
    public ResponseEntity<SchedulerConfigDTO> updateConfig(@PathVariable("id") Long id,
                                                            @RequestBody SchedulerConfigDTO schedulerConfigDTO) {
        SchedulerConfigDTO updated = schedulerConfigService.save(schedulerConfigDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Lista as configurações de scheduler ativas.
     *
     * @return configurações ativas
     */
    @GetMapping("/ativos")
    public ResponseEntity<java.util.List<SchedulerConfigDTO>> findAtivos() {
        return ResponseEntity.ok(schedulerConfigService.findAtivos());
    }

    /**
     * Verifica atualizações do scheduler.
     */
    @PostMapping("/verificar")
    public ResponseEntity<Void> verificarAtualizacoes() {
        schedulerConfigService.verificarAtualizacoes();
        return ResponseEntity.noContent().build();
    }

    /**
     * Inicia os jobs agendados.
     */
    @PostMapping("/iniciar")
    public ResponseEntity<Void> iniciarJobs() {
        schedulerConfigService.iniciarJobs();
        return ResponseEntity.noContent().build();
    }
}
