package com.sysprotect.receitasmedicas.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaProcessamentoStatusResponseDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/ia")
@Tag(name = "Processamento IA", description = "Envio manual de receitas para análise assíncrona via RabbitMQ")
public class IaProcessamentoController {

    private final IaProcessamentoService iaProcessamentoService;

    public IaProcessamentoController(
            IaProcessamentoService iaProcessamentoService) {
        this.iaProcessamentoService = iaProcessamentoService;
    }

    @PostMapping("/processar")
    @Operation(summary = "Publica uma solicitação de processamento de IA na fila RabbitMQ")
    public ResponseEntity<UUID> processar(
            @Valid @RequestBody IaProcessamentoRequestDto request,
            @AuthenticationPrincipal UserDetails usuario) {

        String username = usuario == null ? null : usuario.getUsername();
        UUID sguid = iaProcessamentoService.enviarParaProcessamento(request, username);

        return ResponseEntity.accepted().body(sguid);
    }

    @GetMapping("/{sguid}")
    @Operation(summary = "Consulta o status e o resultado do processamento de IA")
    public ResponseEntity<IaProcessamentoStatusResponseDto> consultar(
            @PathVariable UUID sguid,
            @AuthenticationPrincipal UserDetails usuario) {
        String username = usuario == null ? null : usuario.getUsername();
        return ResponseEntity.ok(iaProcessamentoService.consultar(sguid, username));
    }

    @GetMapping("/receitas/{receitaId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Consulta o processamento de IA mais recente de uma receita")
    public ResponseEntity<IaProcessamentoStatusResponseDto> consultarPorReceita(
            @PathVariable UUID receitaId) {
        return ResponseEntity.ok(iaProcessamentoService.consultarPorReceita(receitaId));
    }
}
