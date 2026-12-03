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

import com.sysprotect.receitasmedicas.dto.request.TipoFraudeRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TipoFraudeResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.service.TipoFraudeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tipos-fraude")
@Tag(name = "Tipos de Fraude", description = "Gerenciamento de tipos de fraude")
public class TipoFraudeController {

    private final TipoFraudeService tipoFraudeService;

    public TipoFraudeController(TipoFraudeService tipoFraudeService) {
        this.tipoFraudeService = tipoFraudeService;
    }

    @GetMapping
    @Operation(summary = "Lista tipos de fraude paginados com filtros opcionais")
    public ResponseEntity<Page<TipoFraudeResponseDto>> listar(
            @PageableDefault(size = 20, sort = "codigo") Pageable pageable,
            @RequestParam(required = false) String descricao,
            @RequestParam(required = false) CategoriaFraude codigo,
            @RequestParam(required = false) Integer severidade) {
        return ResponseEntity.ok(tipoFraudeService.findAll(pageable, descricao, codigo, severidade));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um tipo de fraude pelo ID")
    public ResponseEntity<TipoFraudeResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(tipoFraudeService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cadastra um novo tipo de fraude")
    public ResponseEntity<TipoFraudeResponseDto> criar(@Valid @RequestBody TipoFraudeRequestDto request) {
        TipoFraudeResponseDto created = tipoFraudeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualiza um tipo de fraude existente")
    public ResponseEntity<TipoFraudeResponseDto> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody TipoFraudeRequestDto request) {
        return ResponseEntity.ok(tipoFraudeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Exclui um tipo de fraude")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        tipoFraudeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
