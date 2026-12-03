package com.sysprotect.receitasmedicas.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.response.LookupOptionDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.service.UnidadeGestoraService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/unidades-gestoras")
@Tag(name = "Unidades Gestoras", description = "Consulta e manutenção das unidades gestoras")
public class UnidadeGestoraController {

    private final UnidadeGestoraService service;

    public UnidadeGestoraController(UnidadeGestoraService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<UnidadeGestoraResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(service.findAll(pageable, codigo, nome, ativo));
    }

    @GetMapping("/mine")
    @Operation(summary = "Lista somente as unidades gestoras associadas ao usuário autenticado")
    public ResponseEntity<java.util.List<LookupOptionDto>> minhasUnidades(Authentication authentication) {
        return ResponseEntity.ok(service.findAvailableForUser(authentication.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UnidadeGestoraResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UnidadeGestoraResponseDto> criar(
            @Valid @RequestBody UnidadeGestoraRequestDto request) {
        UnidadeGestoraResponseDto created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UnidadeGestoraResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody UnidadeGestoraRequestDto request) {
        return ResponseEntity.ok(service.update(id, request));
    }
}
