package com.sysprotect.receitasmedicas.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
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
            @Valid @RequestBody IaProcessamentoRequestDto request) {

        UUID sguid = iaProcessamentoService.enviarParaProcessamento(request);

        return ResponseEntity.accepted().body(sguid);
    }
}
