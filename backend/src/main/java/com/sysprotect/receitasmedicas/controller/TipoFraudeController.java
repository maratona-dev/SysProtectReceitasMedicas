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

import com.sysprotect.receitasmedicas.dto.request.TipoFraudeRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TipoFraudeResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.service.TipoFraudeService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tipos-fraude")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Tipos de Fraude", description = "Configuração das categorias de fraude")
public class TipoFraudeController {

    private final TipoFraudeService service;

    public TipoFraudeController(TipoFraudeService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<TipoFraudeResponseDto>> listar(
            @PageableDefault(size = 20, sort = "descricao") Pageable pageable,
            @RequestParam(required = false) String descricao,
            @RequestParam(required = false) CategoriaFraude codigo,
            @RequestParam(required = false) Integer severidade) {
        return ResponseEntity.ok(service.findAll(pageable, descricao, codigo, severidade));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoFraudeResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<TipoFraudeResponseDto> criar(
            @Valid @RequestBody TipoFraudeRequestDto request) {
        TipoFraudeResponseDto created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoFraudeResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody TipoFraudeRequestDto request) {
        return ResponseEntity.ok(service.update(id, request));
    }
}
