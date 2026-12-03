package com.sysprotect.receitasmedicas.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;

@RestController
@RequestMapping("/api/ia")
public class IaProcessamentoController {

    private final IaProcessamentoService iaProcessamentoService;

    public IaProcessamentoController(
            IaProcessamentoService iaProcessamentoService) {
        this.iaProcessamentoService = iaProcessamentoService;
    }

    @PostMapping("/processar")
    public ResponseEntity<UUID> processar(
            @RequestBody IaProcessamentoRequestDto request) {

        UUID sguid = iaProcessamentoService.enviarParaProcessamento(request);

        return ResponseEntity.accepted().body(sguid);
    }
}