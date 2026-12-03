package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.sysprotect.receitasmedicas.model.AuditLog;
import com.sysprotect.receitasmedicas.repository.AuditLogRepository;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock
    private AuditLogRepository repository;

    @InjectMocks
    private AuditLogServiceImpl service;

    @Test
    void recordPersistsActorMethodPathAndResponseStatus() {
        service.record("admin", "POST", "/api/v1/receitas", 201);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getActorUsername()).isEqualTo("admin");
        assertThat(captor.getValue().getHttpMethod()).isEqualTo("POST");
        assertThat(captor.getValue().getRequestPath()).isEqualTo("/api/v1/receitas");
        assertThat(captor.getValue().getResponseStatus()).isEqualTo(201);
    }

    @Test
    void findAllMapsAuditRecordsAndBuildsFilters() {
        Instant createdAt = Instant.parse("2026-01-02T03:04:05Z");
        UUID id = UUID.randomUUID();
        AuditLog log = org.mockito.Mockito.mock(AuditLog.class);
        when(log.getId()).thenReturn(id);
        when(log.getActorUsername()).thenReturn("admin");
        when(log.getHttpMethod()).thenReturn("POST");
        when(log.getRequestPath()).thenReturn("/api/v1/receitas");
        when(log.getResponseStatus()).thenReturn(201);
        when(log.getCreatedAt()).thenReturn(createdAt);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenReturn(new PageImpl<>(List.of(log)));

        var result = service.findAll(
                Pageable.unpaged(),
                " Admin ",
                " post ",
                201,
                createdAt.minusSeconds(1),
                createdAt.plusSeconds(1));

        assertThat(result.getContent()).containsExactly(
                new com.sysprotect.receitasmedicas.dto.response.AuditLogResponseDto(
                        id, "admin", "POST", "/api/v1/receitas", 201, createdAt));
    }

    @Test
    void findAllEvaluatesFilterPredicatesAndAcceptsEmptyFilters() {
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        assertThat(service.findAll(
                Pageable.unpaged(), "admin", "POST", 200, Instant.EPOCH, Instant.now())).isEmpty();
        assertThat(service.findAll(Pageable.unpaged(), " ", null, null, null, null)).isEmpty();
    }
}
