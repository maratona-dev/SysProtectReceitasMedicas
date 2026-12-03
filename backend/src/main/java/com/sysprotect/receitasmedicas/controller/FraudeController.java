package com.sysprotect.receitasmedicas.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sysprotect.receitasmedicas.dto.response.FraudeResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.service.FraudeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/fraudes")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Fraudes", description = "Consulta e resolução de ocorrências de fraude detectadas")
public class FraudeController {

    private final FraudeService fraudeService;

    public FraudeController(FraudeService fraudeService) {
        this.fraudeService = fraudeService;
    }

    @GetMapping
    @Operation(summary = "Lista ocorrências de fraude paginadas com filtros opcionais")
    public ResponseEntity<Page<FraudeResponseDto>> listar(
            @PageableDefault(size = 20, sort = "dataDeteccao") Pageable pageable,
            @RequestParam(required = false) UUID receitaId,
            @RequestParam(required = false) CategoriaFraude tipoFraude,
            @RequestParam(required = false) Boolean resolvida) {
        return ResponseEntity.ok(fraudeService.findAll(pageable, receitaId, tipoFraude, resolvida));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma ocorrência de fraude pelo ID")
    public ResponseEntity<FraudeResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(fraudeService.findById(id));
    }

    @GetMapping("/receita/{receitaId}")
    @Operation(summary = "Lista todas as fraudes associadas a uma receita")
    public ResponseEntity<List<FraudeResponseDto>> listarPorReceita(@PathVariable UUID receitaId) {
        return ResponseEntity.ok(fraudeService.findByReceitaId(receitaId));
    }

    @PatchMapping("/{id}/resolucao")
    @Operation(summary = "Atualiza o status de resolução de uma fraude")
    public ResponseEntity<FraudeResponseDto> atualizarResolucao(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "true") boolean resolvida) {
        return ResponseEntity.ok(fraudeService.atualizarResolucao(id, resolvida));
    }
}
