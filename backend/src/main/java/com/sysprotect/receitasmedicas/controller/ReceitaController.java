package com.sysprotect.receitasmedicas.controller;

import java.net.URI;
import java.io.IOException;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sysprotect.receitasmedicas.dto.request.AtualizarSituacaoReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaResponseDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaProcessamentoResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import com.sysprotect.receitasmedicas.service.ReceitaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/receitas")
@Tag(name = "Receitas", description = "Submissão, consulta e análise de receitas médicas")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista receitas paginadas com filtros opcionais")
    public ResponseEntity<Page<ReceitaResponseDto>> listar(
            @PageableDefault(size = 20, sort = "dataEmissao") Pageable pageable,
            @RequestParam(required = false) String codigoReceita,
            @RequestParam(required = false) SituacaoAnalise situacaoAnalise,
            @RequestParam(required = false) UUID pacienteId,
            @RequestParam(required = false) UUID medicoId,
            @RequestParam(required = false) UUID unidadeGestoraId) {
        return ResponseEntity.ok(receitaService.findAll(
                pageable, codigoReceita, situacaoAnalise, pacienteId, medicoId, unidadeGestoraId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Busca detalhes completos de uma receita pelo ID")
    public ResponseEntity<ReceitaResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(receitaService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cadastra uma receita, executa validações síncronas e envia para análise assíncrona via RabbitMQ")
    public ResponseEntity<ReceitaResponseDto> criar(@Valid @RequestBody ReceitaRequestDto request) {
        ReceitaResponseDto created = receitaService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping(value = "/com-imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Cadastra uma receita com imagem para leitura OCR e análise assíncrona")
    public ResponseEntity<ReceitaProcessamentoResponseDto> criarComImagem(
            @Valid @RequestPart("dados") ReceitaRequestDto request,
            @RequestPart("imagem") MultipartFile imagem,
            Authentication authentication) throws IOException {
        ReceitaResponseDto receita = receitaService.createComImagem(
                request,
                imagem.getBytes(),
                imagem.getOriginalFilename(),
                imagem.getContentType(),
                authentication.getName());
        return ResponseEntity.accepted().body(new ReceitaProcessamentoResponseDto(
                receita.id(), receita.codigoReceita(), StatusProcessamentoReceita.PENDENTE));
    }

    @PatchMapping("/{id}/situacao")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualiza a situação de análise de uma receita")
    public ResponseEntity<ReceitaResponseDto> atualizarSituacao(
            @PathVariable UUID id,
            @Valid @RequestBody AtualizarSituacaoReceitaRequestDto request) {
        return ResponseEntity.ok(receitaService.atualizarSituacao(id, request.situacaoAnalise()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Exclui uma receita")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        receitaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
