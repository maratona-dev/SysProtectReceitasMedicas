package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.sysprotect.receitasmedicas.dto.request.MedicoRequestDto;
import com.sysprotect.receitasmedicas.dto.request.MedicamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.request.PacienteRequestDto;
import com.sysprotect.receitasmedicas.dto.request.TipoFraudeRequestDto;
import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.request.UsuarioCreateRequestDto;
import com.sysprotect.receitasmedicas.dto.request.UsuarioUpdateRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AppUserResponseDto;
import com.sysprotect.receitasmedicas.dto.response.AuditLogResponseDto;
import com.sysprotect.receitasmedicas.dto.response.EnumCatalogResponseDto;
import com.sysprotect.receitasmedicas.dto.response.LookupOptionDto;
import com.sysprotect.receitasmedicas.dto.response.MedicoResponseDto;
import com.sysprotect.receitasmedicas.dto.response.MedicamentoResponseDto;
import com.sysprotect.receitasmedicas.dto.response.PacienteResponseDto;
import com.sysprotect.receitasmedicas.dto.response.RoleResponseDto;
import com.sysprotect.receitasmedicas.dto.response.TipoFraudeResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.service.AuditLogService;
import com.sysprotect.receitasmedicas.service.EnumCatalogService;
import com.sysprotect.receitasmedicas.service.MedicoService;
import com.sysprotect.receitasmedicas.service.MedicamentoService;
import com.sysprotect.receitasmedicas.service.PacienteService;
import com.sysprotect.receitasmedicas.service.RoleService;
import com.sysprotect.receitasmedicas.service.TipoFraudeService;
import com.sysprotect.receitasmedicas.service.UnidadeGestoraService;
import com.sysprotect.receitasmedicas.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class AdministrativeControllerTest {

    @Mock
    private PacienteService pacienteService;

    @Mock
    private MedicoService medicoService;

    @Mock
    private MedicamentoService medicamentoService;

    @Mock
    private UnidadeGestoraService unidadeGestoraService;

    @Mock
    private TipoFraudeService tipoFraudeService;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private RoleService roleService;

    @Mock
    private EnumCatalogService enumCatalogService;

    @Mock
    private AuditLogService auditLogService;

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void patientEndpointsDelegateAndBuildLookupOptions() {
        Pageable pageable = Pageable.unpaged();
        UUID id = UUID.randomUUID();
        PacienteResponseDto response = new PacienteResponseDto(
                id, "Paciente", "12345678901", LocalDate.of(1990, 1, 1), true);
        PacienteRequestDto request = new PacienteRequestDto(
                "Paciente", "12345678901", LocalDate.of(1990, 1, 1), true);
        Page<PacienteResponseDto> page = new PageImpl<>(List.of(response));
        PacienteController controller = new PacienteController(pacienteService);
        when(pacienteService.findAll(pageable, "Paciente", null, true)).thenReturn(page);
        when(pacienteService.findAll(pageable, null, null, true)).thenReturn(page);
        when(pacienteService.findById(id)).thenReturn(response);
        when(pacienteService.create(request)).thenReturn(response);
        when(pacienteService.update(id, request)).thenReturn(response);

        assertThat(controller.listar(pageable, "Paciente", null, true).getBody()).isEqualTo(page);
        assertThat(controller.lookup(pageable).getBody().getContent())
                .containsExactly(new LookupOptionDto(id, "Paciente", null));
        assertThat(controller.buscarPorId(id).getBody()).isEqualTo(response);
        bindPost("/api/v1/pacientes");
        assertThat(controller.criar(request).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.atualizar(id, request).getBody()).isEqualTo(response);
    }

    @Test
    void doctorEndpointsDelegateAndFormatLookupDetails() {
        Pageable pageable = Pageable.unpaged();
        UUID id = UUID.randomUUID();
        MedicoResponseDto response = new MedicoResponseDto(id, "Médica", "123", "SP", "Clínica", true);
        MedicoRequestDto request = new MedicoRequestDto("Médica", "123", "SP", "Clínica", true);
        Page<MedicoResponseDto> page = new PageImpl<>(List.of(response));
        MedicoController controller = new MedicoController(medicoService);
        when(medicoService.findAll(pageable, null, null, null, null)).thenReturn(Page.empty());
        when(medicoService.findAll(pageable, null, null, null, true)).thenReturn(page);
        when(medicoService.findById(id)).thenReturn(response);
        when(medicoService.create(request)).thenReturn(response);
        when(medicoService.update(id, request)).thenReturn(response);

        assertThat(controller.listar(pageable, null, null, null, null).getBody()).isEmpty();
        assertThat(controller.lookup(pageable).getBody().getContent())
                .containsExactly(new LookupOptionDto(id, "Médica", "CRM 123/SP"));
        assertThat(controller.buscarPorId(id).getBody()).isEqualTo(response);
        bindPost("/api/v1/medicos");
        assertThat(controller.criar(request).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.atualizar(id, request).getBody()).isEqualTo(response);
    }

    @Test
    void medicineEndpointsDelegateAndExposeActiveLookupDetails() {
        Pageable pageable = Pageable.unpaged();
        UUID id = UUID.randomUUID();
        MedicamentoResponseDto response = new MedicamentoResponseDto(
                id, "Medicamento", "ANVISA-1", "Princípio", null, null, false, true);
        MedicamentoRequestDto request = new MedicamentoRequestDto(
                "Medicamento", "ANVISA-1", "Princípio", null, null, false, true);
        Page<MedicamentoResponseDto> page = new PageImpl<>(List.of(response));
        MedicamentoController controller = new MedicamentoController(medicamentoService);
        when(medicamentoService.findAll(pageable, null, null, null, null)).thenReturn(Page.empty());
        when(medicamentoService.findAll(pageable, null, null, null, true)).thenReturn(page);
        when(medicamentoService.findById(id)).thenReturn(response);
        when(medicamentoService.create(request)).thenReturn(response);
        when(medicamentoService.update(id, request)).thenReturn(response);

        assertThat(controller.listar(pageable, null, null, null, null).getBody()).isEmpty();
        assertThat(controller.lookup(pageable).getBody().getContent())
                .containsExactly(new LookupOptionDto(id, "Medicamento", "Princípio"));
        assertThat(controller.buscarPorId(id).getBody()).isEqualTo(response);
        bindPost("/api/v1/medicamentos");
        assertThat(controller.criar(request).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.atualizar(id, request).getBody()).isEqualTo(response);
    }

    @Test
    void unitEndpointsDelegateAndUseAuthenticatedUserForLookup() {
        Pageable pageable = Pageable.unpaged();
        UUID id = UUID.randomUUID();
        UnidadeGestoraResponseDto response = new UnidadeGestoraResponseDto(id, "UG-1", "Unidade", null, true);
        UnidadeGestoraRequestDto request = new UnidadeGestoraRequestDto("UG-1", "Unidade", null, true);
        Page<UnidadeGestoraResponseDto> page = new PageImpl<>(List.of(response));
        UnidadeGestoraController controller = new UnidadeGestoraController(unidadeGestoraService);
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(authentication.getName()).thenReturn("user");
        when(unidadeGestoraService.findAll(pageable, null, null, null)).thenReturn(page);
        when(unidadeGestoraService.findAvailableForUser("user"))
                .thenReturn(List.of(new LookupOptionDto(id, "Unidade", "UG-1")));
        when(unidadeGestoraService.findById(id)).thenReturn(response);
        when(unidadeGestoraService.create(request)).thenReturn(response);
        when(unidadeGestoraService.update(id, request)).thenReturn(response);

        assertThat(controller.listar(pageable, null, null, null).getBody()).isEqualTo(page);
        assertThat(controller.minhasUnidades(authentication).getBody())
                .containsExactly(new LookupOptionDto(id, "Unidade", "UG-1"));
        assertThat(controller.buscarPorId(id).getBody()).isEqualTo(response);
        bindPost("/api/v1/unidades-gestoras");
        assertThat(controller.criar(request).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.atualizar(id, request).getBody()).isEqualTo(response);
        verify(unidadeGestoraService).findAvailableForUser("user");
    }

    @Test
    void fraudTypeEndpointsDelegateAllCrudOperations() {
        Pageable pageable = Pageable.unpaged();
        UUID id = UUID.randomUUID();
        TipoFraudeResponseDto response = new TipoFraudeResponseDto(
                id, CategoriaFraude.MEDICO_INVALIDO, "Descrição", 2);
        TipoFraudeRequestDto request = new TipoFraudeRequestDto(
                CategoriaFraude.MEDICO_INVALIDO, "Descrição", 2);
        Page<TipoFraudeResponseDto> page = new PageImpl<>(List.of(response));
        TipoFraudeController controller = new TipoFraudeController(tipoFraudeService);
        when(tipoFraudeService.findAll(pageable, "Descrição", CategoriaFraude.MEDICO_INVALIDO, 2))
                .thenReturn(page);
        when(tipoFraudeService.findById(id)).thenReturn(response);
        when(tipoFraudeService.create(request)).thenReturn(response);
        when(tipoFraudeService.update(id, request)).thenReturn(response);

        assertThat(controller.listar(pageable, "Descrição", CategoriaFraude.MEDICO_INVALIDO, 2).getBody())
                .isEqualTo(page);
        assertThat(controller.buscarPorId(id).getBody()).isEqualTo(response);
        bindPost("/api/v1/tipos-fraude");
        assertThat(controller.criar(request).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.atualizar(id, request).getBody()).isEqualTo(response);
    }

    @Test
    void userEndpointsDelegateReadCreateAndUpdateOperations() {
        Pageable pageable = Pageable.unpaged();
        UUID id = UUID.randomUUID();
        AppUserResponseDto response = new AppUserResponseDto(id, "user", "User", true, Set.of(), Set.of());
        UsuarioCreateRequestDto createRequest = new UsuarioCreateRequestDto(
                "user", "senha-segura", "User", true, Set.of(UUID.randomUUID()), Set.of());
        UsuarioUpdateRequestDto updateRequest = new UsuarioUpdateRequestDto(
                "User", null, true, Set.of(UUID.randomUUID()), Set.of());
        Page<AppUserResponseDto> page = new PageImpl<>(List.of(response));
        UsuarioController controller = new UsuarioController(usuarioService);
        when(usuarioService.findAll(pageable, "user", null, true)).thenReturn(page);
        when(usuarioService.findById(id)).thenReturn(response);
        when(usuarioService.create(createRequest)).thenReturn(response);
        when(usuarioService.update(id, updateRequest)).thenReturn(response);

        assertThat(controller.listar(pageable, "user", null, true).getBody()).isEqualTo(page);
        assertThat(controller.buscarPorId(id).getBody()).isEqualTo(response);
        bindPost("/api/v1/usuarios");
        assertThat(controller.criar(createRequest).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(controller.atualizar(id, updateRequest).getBody()).isEqualTo(response);
    }

    @Test
    void auditControllerForwardsFiltersAndRejectsReversedTimeRange() {
        Pageable pageable = Pageable.unpaged();
        Instant from = Instant.parse("2026-01-01T00:00:00Z");
        Instant to = Instant.parse("2026-01-02T00:00:00Z");
        AuditLogResponseDto log = new AuditLogResponseDto(
                UUID.randomUUID(), "admin", "POST", "/api/v1/receitas", 201, from);
        Page<AuditLogResponseDto> page = new PageImpl<>(List.of(log));
        AuditLogController controller = new AuditLogController(auditLogService);
        when(auditLogService.findAll(pageable, "admin", "POST", 201, from, to)).thenReturn(page);

        assertThat(controller.listar(pageable, "admin", "POST", 201, from, to).getBody()).isEqualTo(page);
        assertThatThrownBy(() -> controller.listar(pageable, null, null, null, to, from))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void roleAndEnumControllersReturnServiceResults() {
        RoleController roleController = new RoleController(roleService);
        EnumCatalogController enumController = new EnumCatalogController(enumCatalogService);
        List<RoleResponseDto> roles = List.of(new RoleResponseDto(UUID.randomUUID(), "ROLE_USER", true));
        EnumCatalogResponseDto catalog = new EnumCatalogResponseDto(List.of(), List.of(), List.of(), List.of());
        when(roleService.findAll()).thenReturn(roles);
        when(enumCatalogService.listar()).thenReturn(catalog);

        assertThat(roleController.listar().getBody()).isEqualTo(roles);
        assertThat(enumController.listar().getBody()).isEqualTo(catalog);
    }

    private static void bindPost(String path) {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", path)));
    }
}
