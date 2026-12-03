package com.sysprotect.receitasmedicas.controller;

import com.sysprotect.receitasmedicas.dto.response.ReceitaImagemProcessamentoResponseDto;
import com.sysprotect.receitasmedicas.service.ReceitaImagemProcessamentoService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/receitas/{receitaId}/processamento")
@PreAuthorize("hasRole('ADMIN')")
public class ReceitaImagemProcessamentoController {

    private final ReceitaImagemProcessamentoService processamentoService;

    public ReceitaImagemProcessamentoController(ReceitaImagemProcessamentoService processamentoService) {
        this.processamentoService = processamentoService;
    }

    @GetMapping
    public ResponseEntity<ReceitaImagemProcessamentoResponseDto> consultar(@PathVariable UUID receitaId) {
        return ResponseEntity.ok(processamentoService.consultar(receitaId));
    }

    @PostMapping("/reprocessar")
    public ResponseEntity<Void> reprocessar(@PathVariable UUID receitaId) {
        processamentoService.reprocessar(receitaId);
        return ResponseEntity.accepted().build();
    }
}
