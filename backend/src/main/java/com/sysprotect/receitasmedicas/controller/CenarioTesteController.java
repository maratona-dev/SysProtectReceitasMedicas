package com.sysprotect.receitasmedicas.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sysprotect.receitasmedicas.dto.request.CenarioTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CenarioTesteResponseDto;
import com.sysprotect.receitasmedicas.service.CenarioTesteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/cenarios-teste")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Cenários de Teste", description = "Gerenciamento de cenários de teste das regras de fraude")
public class CenarioTesteController {

    private final CenarioTesteService cenarioTesteService;

    public CenarioTesteController(CenarioTesteService cenarioTesteService) {
        this.cenarioTesteService = cenarioTesteService;
    }

    @GetMapping
    @Operation(summary = "Lista cenários de teste paginados com filtros opcionais")
    public ResponseEntity<Page<CenarioTesteResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) UUID condicaoTesteId,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Boolean fraudeEsperada) {
        return ResponseEntity.ok(cenarioTesteService.findAll(pageable, condicaoTesteId, nome, fraudeEsperada));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um cenário de teste pelo ID")
    public ResponseEntity<CenarioTesteResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(cenarioTesteService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cadastra um novo cenário de teste")
    public ResponseEntity<CenarioTesteResponseDto> criar(@Valid @RequestBody CenarioTesteRequestDto request) {
        CenarioTesteResponseDto created = cenarioTesteService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualiza um cenário de teste existente")
    public ResponseEntity<CenarioTesteResponseDto> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CenarioTesteRequestDto request) {
        return ResponseEntity.ok(cenarioTesteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Exclui um cenário de teste")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        cenarioTesteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
