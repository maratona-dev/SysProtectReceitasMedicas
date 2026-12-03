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

import com.sysprotect.receitasmedicas.dto.request.PacienteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.LookupOptionDto;
import com.sysprotect.receitasmedicas.dto.response.PacienteResponseDto;
import com.sysprotect.receitasmedicas.service.PacienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/pacientes")
@Tag(name = "Pacientes", description = "Consulta e manutenção dos pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<PacienteResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String cpf,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(pacienteService.findAll(pageable, nome, cpf, ativo));
    }

    @GetMapping("/lookup")
    @Operation(summary = "Lista somente identificador e nome de pacientes ativos para seleção")
    public ResponseEntity<Page<LookupOptionDto>> lookup(
            @PageableDefault(size = 100, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(pacienteService.findAll(pageable, null, null, true)
                .map(paciente -> new LookupOptionDto(paciente.id(), paciente.nome(), null)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PacienteResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(pacienteService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PacienteResponseDto> criar(@Valid @RequestBody PacienteRequestDto request) {
        PacienteResponseDto created = pacienteService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PacienteResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody PacienteRequestDto request) {
        return ResponseEntity.ok(pacienteService.update(id, request));
    }
}
