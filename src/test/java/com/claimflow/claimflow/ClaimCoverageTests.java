package com.claimflow.claimflow;

import com.claimflow.claimflow.entity.Claim;
import com.claimflow.claimflow.entity.InsurancePlan;
import com.claimflow.claimflow.repository.ClaimRepository;
import com.claimflow.claimflow.repository.InsurancePlanRepository;
import com.claimflow.claimflow.service.ClaimService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClaimCoverageTests {

    private final ClaimRepository claims =
            mock(ClaimRepository.class);

    private final InsurancePlanRepository plans =
            mock(InsurancePlanRepository.class);

    private final JdbcTemplate jdbc =
            mock(JdbcTemplate.class);

    private final ClaimService service =
            new ClaimService(claims, jdbc, plans);

    private InsurancePlan plan;

    @BeforeEach
    void setup() {

        plan = new InsurancePlan();
        plan.setCompanyId(1L);
        plan.setPlanNumber("PLAN001");
        plan.setCoverStartDate(LocalDate.of(2026, 1, 1));
        plan.setCoverEndDate(LocalDate.of(2026, 12, 31));

        when(plans.findById(10L))
                .thenReturn(Optional.of(plan));

        when(jdbc.queryForObject(
                "SELECT COUNT(*) FROM organisation WHERE company_id = ?",
                Integer.class, 1L))
                .thenReturn(1);
    }

    private Claim makeClaim(LocalDate faultDate) {

        Claim claim = new Claim();
        claim.setCompanyId(1L);
        claim.setClaimNumber("CLM100");
        claim.setCustomerName("Test Customer");
        claim.setPlanId(10L);
        claim.setDateOfFault(faultDate);

        return claim;
    }

    @Test
    void shouldRegisterClaimWhenCoverIsInForce() {

        Claim claim = makeClaim(
                LocalDate.of(2026, 6, 15));

        when(claims.save(claim)).thenReturn(claim);

        Claim result = service.createClaim(claim);

        assertNotNull(result);
        assertEquals("NEW", result.getClaimStatus());

        verify(claims).save(claim);
    }

    @Test
    void shouldRejectClaimWhenCoverIsNotInForce() {

        Claim claim = makeClaim(
                LocalDate.of(2027, 1, 10));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.createClaim(claim)
        );

        assertEquals(
                HttpStatus.UNPROCESSABLE_ENTITY,
                error.getStatusCode()
        );

        verify(claims, never()).save(any());
    }
}