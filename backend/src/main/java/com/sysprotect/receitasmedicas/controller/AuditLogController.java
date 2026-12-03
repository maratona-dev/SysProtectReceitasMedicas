package com.sysprotect.receitasmedicas.controller;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sysprotect.receitasmedicas.dto.response.AuditLogResponseDto;
import com.sysprotect.receitasmedicas.service.AuditLogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auditoria")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Auditoria", description = "Consulta de alterações registradas na API")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "Lista eventos de alteração com paginação e filtros")
    public ResponseEntity<Page<AuditLogResponseDto>> listar(
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
                    Pageable pageable,
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) Integer responseStatus,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new com.sysprotect.receitasmedicas.exception.RegraDeNegocioException(
                    "auditoria.intervalo.invalido");
        }
        return ResponseEntity.ok(auditLogService.findAll(
                pageable, actor, method, responseStatus, from, to));
    }
}
