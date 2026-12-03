package com.sysprotect.receitasmedicas.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sysprotect.receitasmedicas.dto.request.MedicamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.LookupOptionDto;
import com.sysprotect.receitasmedicas.dto.response.MedicamentoResponseDto;
import com.sysprotect.receitasmedicas.service.MedicamentoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/medicamentos")
@Tag(name = "Medicamentos", description = "Consulta e manutenção do catálogo de medicamentos")
public class MedicamentoController {

    private final MedicamentoService medicamentoService;

    public MedicamentoController(MedicamentoService medicamentoService) {
        this.medicamentoService = medicamentoService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<MedicamentoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String principioAtivo,
            @RequestParam(required = false) Boolean controlado,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(
                medicamentoService.findAll(pageable, nome, principioAtivo, controlado, ativo));
    }

    @GetMapping("/lookup")
    @Operation(summary = "Lista somente opções de medicamentos ativos para seleção")
    public ResponseEntity<Page<LookupOptionDto>> lookup(
            @PageableDefault(size = 100, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(medicamentoService.findAll(pageable, null, null, null, true)
                .map(medicamento -> new LookupOptionDto(
                        medicamento.id(), medicamento.nome(), medicamento.principioAtivo())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicamentoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(medicamentoService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicamentoResponseDto> criar(
            @Valid @RequestBody MedicamentoRequestDto request) {
        MedicamentoResponseDto created = medicamentoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicamentoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody MedicamentoRequestDto request) {
        return ResponseEntity.ok(medicamentoService.update(id, request));
    }
}
