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

import com.sysprotect.receitasmedicas.dto.request.CondicaoTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CondicaoTesteResponseDto;
import com.sysprotect.receitasmedicas.service.CondicaoTesteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/condicoes-teste")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Condições de Teste", description = "Gerenciamento de condições de teste para detecção de fraudes")
public class CondicaoTesteController {

    private final CondicaoTesteService condicaoTesteService;

    public CondicaoTesteController(CondicaoTesteService condicaoTesteService) {
        this.condicaoTesteService = condicaoTesteService;
    }

    @GetMapping
    @Operation(summary = "Lista condições de teste paginadas com filtros opcionais")
    public ResponseEntity<Page<CondicaoTesteResponseDto>> listar(
            @PageableDefault(size = 20, sort = "campoAlvo") Pageable pageable,
            @RequestParam(required = false) UUID tipoFraudeId,
            @RequestParam(required = false) String campoAlvo,
            @RequestParam(required = false) Boolean ativa) {
        return ResponseEntity.ok(condicaoTesteService.findAll(pageable, tipoFraudeId, campoAlvo, ativa));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma condição de teste pelo ID")
    public ResponseEntity<CondicaoTesteResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(condicaoTesteService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cadastra uma nova condição de teste")
    public ResponseEntity<CondicaoTesteResponseDto> criar(@Valid @RequestBody CondicaoTesteRequestDto request) {
        CondicaoTesteResponseDto created = condicaoTesteService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualiza uma condição de teste existente")
    public ResponseEntity<CondicaoTesteResponseDto> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CondicaoTesteRequestDto request) {
        return ResponseEntity.ok(condicaoTesteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Exclui uma condição de teste")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        condicaoTesteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
