package com.sysprotect.receitasmedicas.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import org.mockito.Answers;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.PredicateSpecification;

import static org.mockito.Mockito.mock;

final class PredicateSpecificationTestSupport {

    private PredicateSpecificationTestSupport() {
    }

    static Answer<Page<?>> emptyPageAfterEvaluatingSpecification() {
        return invocation -> {
            evaluate(invocation);
            return Page.empty();
        };
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void evaluate(InvocationOnMock invocation) {
        PredicateSpecification specification = invocation.getArgument(0);
        From from = mock(From.class, Answers.RETURNS_DEEP_STUBS);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class, Answers.RETURNS_DEEP_STUBS);
        specification.toPredicate(from, criteriaBuilder);
    }
}
