package com.claimflow.claimflow;

import com.claimflow.claimflow.entity.Claim;
import com.claimflow.claimflow.repository.ClaimRepository;
import com.claimflow.claimflow.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClaimServiceTests {

    private final ClaimRepository repository =
            mock(ClaimRepository.class);

  private final ClaimService service =
        new ClaimService(
                repository,
                mock(JdbcTemplate.class),
                mock(com.claimflow.claimflow.repository.InsurancePlanRepository.class)
        );

    @Test
    void shouldFindExistingClaim() {
        Claim claim = new Claim();
        claim.setClaimNumber("CLM001");

        when(repository.findById(2L))
                .thenReturn(Optional.of(claim));

        assertEquals("CLM001",
                service.getClaimById(2L).getClaimNumber());
    }

    @Test
    void shouldReturnNotFoundForMissingClaim() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.getClaimById(99L));
    }

    @Test
    void shouldRejectInvalidStatus() {
        assertThrows(ResponseStatusException.class,
                () -> service.updateStatus(2L, "INVALID"));
    }
}