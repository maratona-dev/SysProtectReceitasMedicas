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

import com.sysprotect.receitasmedicas.dto.request.UsuarioCreateRequestDto;
import com.sysprotect.receitasmedicas.dto.request.UsuarioUpdateRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AppUserResponseDto;
import com.sysprotect.receitasmedicas.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Usuários", description = "Gerenciamento de contas, perfis e unidades associadas")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Lista usuários paginados com filtros")
    public ResponseEntity<Page<AppUserResponseDto>> listar(
            @PageableDefault(size = 20, sort = "username") Pageable pageable,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) Boolean enabled) {
        return ResponseEntity.ok(usuarioService.findAll(pageable, username, fullName, enabled));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppUserResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(usuarioService.findById(id));
    }

    @PostMapping
    public ResponseEntity<AppUserResponseDto> criar(@Valid @RequestBody UsuarioCreateRequestDto request) {
        AppUserResponseDto created = usuarioService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppUserResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody UsuarioUpdateRequestDto request) {
        return ResponseEntity.ok(usuarioService.update(id, request));
    }
}
