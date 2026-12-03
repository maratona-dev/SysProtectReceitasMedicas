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

import com.sysprotect.receitasmedicas.dto.request.MedicoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.LookupOptionDto;
import com.sysprotect.receitasmedicas.dto.response.MedicoResponseDto;
import com.sysprotect.receitasmedicas.service.MedicoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/medicos")
@Tag(name = "Médicos", description = "Consulta e manutenção dos profissionais de saúde")
public class MedicoController {

    private final MedicoService medicoService;

    public MedicoController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<MedicoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String crm,
            @RequestParam(required = false) String ufCrm,
            @RequestParam(required = false) Boolean crmAtivo) {
        return ResponseEntity.ok(medicoService.findAll(pageable, nome, crm, ufCrm, crmAtivo));
    }

    @GetMapping("/lookup")
    @Operation(summary = "Lista identificadores e nomes de médicos com CRM ativo")
    public ResponseEntity<Page<LookupOptionDto>> lookup(
            @PageableDefault(size = 100, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(medicoService.findAll(pageable, null, null, null, true)
                .map(medico -> new LookupOptionDto(
                        medico.id(), medico.nome(), "CRM " + medico.crm() + "/" + medico.ufCrm())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(medicoService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicoResponseDto> criar(@Valid @RequestBody MedicoRequestDto request) {
        MedicoResponseDto created = medicoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MedicoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody MedicoRequestDto request) {
        return ResponseEntity.ok(medicoService.update(id, request));
    }
}
