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

import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoAtivoResponseDto;
import com.sysprotect.receitasmedicas.service.TalaoAtivoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/taloes-ativos")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Talões Ativos", description = "Gerenciamento de faixas de talões ativos por unidade gestora")
public class TalaoAtivoController {

    private final TalaoAtivoService talaoAtivoService;

    public TalaoAtivoController(TalaoAtivoService talaoAtivoService) {
        this.talaoAtivoService = talaoAtivoService;
    }

    @GetMapping
    @Operation(summary = "Lista talões ativos paginados com filtros opcionais")
    public ResponseEntity<Page<TalaoAtivoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "dataCriacao") Pageable pageable,
            @RequestParam(required = false) UUID unidadeGestoraId,
            @RequestParam(required = false) String serie) {
        return ResponseEntity.ok(talaoAtivoService.findAll(pageable, unidadeGestoraId, serie));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um talão ativo pelo ID")
    public ResponseEntity<TalaoAtivoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(talaoAtivoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo talão ativo")
    public ResponseEntity<TalaoAtivoResponseDto> criar(@Valid @RequestBody TalaoAtivoRequestDto request) {
        TalaoAtivoResponseDto created = talaoAtivoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um talão ativo existente")
    public ResponseEntity<TalaoAtivoResponseDto> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody TalaoAtivoRequestDto request) {
        return ResponseEntity.ok(talaoAtivoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um talão ativo")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        talaoAtivoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
