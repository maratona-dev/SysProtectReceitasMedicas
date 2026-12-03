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

import com.sysprotect.receitasmedicas.dto.request.TalaoSuspensoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoSuspensoResponseDto;
import com.sysprotect.receitasmedicas.service.TalaoSuspensoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/taloes-suspensos")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Talões Suspensos", description = "Gerenciamento de faixas de talões suspensos por unidade gestora")
public class TalaoSuspensoController {

    private final TalaoSuspensoService talaoSuspensoService;

    public TalaoSuspensoController(TalaoSuspensoService talaoSuspensoService) {
        this.talaoSuspensoService = talaoSuspensoService;
    }

    @GetMapping
    @Operation(summary = "Lista talões suspensos paginados com filtros opcionais")
    public ResponseEntity<Page<TalaoSuspensoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "dataCriacao") Pageable pageable,
            @RequestParam(required = false) UUID unidadeGestoraId,
            @RequestParam(required = false) String serie) {
        return ResponseEntity.ok(talaoSuspensoService.findAll(pageable, unidadeGestoraId, serie));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um talão suspenso pelo ID")
    public ResponseEntity<TalaoSuspensoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(talaoSuspensoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo talão suspenso")
    public ResponseEntity<TalaoSuspensoResponseDto> criar(@Valid @RequestBody TalaoSuspensoRequestDto request) {
        TalaoSuspensoResponseDto created = talaoSuspensoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um talão suspenso existente")
    public ResponseEntity<TalaoSuspensoResponseDto> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody TalaoSuspensoRequestDto request) {
        return ResponseEntity.ok(talaoSuspensoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um talão suspenso")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        talaoSuspensoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
