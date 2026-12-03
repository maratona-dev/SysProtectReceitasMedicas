package com.sysprotect.receitasmedicas.security;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mock.web.MockFilterChain;

import com.sysprotect.receitasmedicas.service.AuditLogService;

@ExtendWith(MockitoExtension.class)
class AuditLoggingFilterTest {

    @Mock
    private AuditLogService auditLogService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void recordsMutationPathWithoutQueryParameters() throws Exception {
        AuditLoggingFilter filter = new AuditLoggingFilter(auditLogService);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/usuarios");
        request.setQueryString("password=must-not-be-recorded");
        MockHttpServletResponse response = new MockHttpServletResponse();
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("admin", "n/a", java.util.List.of()));

        filter.doFilter(request, response, new MockFilterChain());

        verify(auditLogService).record("admin", "POST", "/api/v1/usuarios", 200);
    }

    @Test
    void doesNotRecordReadRequests() throws Exception {
        AuditLoggingFilter filter = new AuditLoggingFilter(auditLogService);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/pacientes");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        verifyNoInteractions(auditLogService);
    }
}
