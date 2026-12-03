package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleRepository repository;

    @InjectMocks
    private RoleServiceImpl service;

    @Test
    void findAllReturnsSafeRoleDetails() {
        UUID id = UUID.randomUUID();
        RoleModel role = new RoleModel("ROLE_USER", true);
        role.setId(id);
        when(repository.findAll()).thenReturn(List.of(role));

        assertThat(service.findAll())
                .containsExactly(new com.sysprotect.receitasmedicas.dto.response.RoleResponseDto(
                        id, "ROLE_USER", true));
    }
}
