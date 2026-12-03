package com.sysprotect.receitasmedicas.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sysprotect.receitasmedicas.dto.response.EnumCatalogResponseDto;
import com.sysprotect.receitasmedicas.service.EnumCatalogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/enums")
@Tag(name = "Enumerações", description = "Códigos e descrições legíveis para os valores de domínio")
public class EnumCatalogController {

    private final EnumCatalogService enumCatalogService;

    public EnumCatalogController(EnumCatalogService enumCatalogService) {
        this.enumCatalogService = enumCatalogService;
    }

    @GetMapping
    @Operation(summary = "Lista os valores de enumeração e suas descrições para a interface")
    public ResponseEntity<EnumCatalogResponseDto> listar() {
        return ResponseEntity.ok(enumCatalogService.listar());
    }
}
