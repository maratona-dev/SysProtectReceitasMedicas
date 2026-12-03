package com.sysprotect.receitasmedicas.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sysprotect.receitasmedicas.dto.response.RoleResponseDto;
import com.sysprotect.receitasmedicas.service.RoleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/roles")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Perfis", description = "Perfis disponíveis para associação com usuários")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    @Operation(summary = "Lista os perfis disponíveis")
    public ResponseEntity<List<RoleResponseDto>> listar() {
        return ResponseEntity.ok(roleService.findAll());
    }
}
