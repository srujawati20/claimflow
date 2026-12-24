package com.claimflow.claimflow;

import com.claimflow.claimflow.entity.Branch;
import com.claimflow.claimflow.repository.BranchRepository;
import com.claimflow.claimflow.repository.OrganisationRepository;
import com.claimflow.claimflow.service.BranchService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BranchServiceTests {

    private final BranchRepository branches =
            mock(BranchRepository.class);

    private final OrganisationRepository organisations =
            mock(OrganisationRepository.class);

    private final BranchService service =
            new BranchService(branches, organisations);

    @Test
    void shouldCreateBranch() {
        Branch branch = new Branch();
        branch.setCompanyId(1L);
        branch.setBranchName("Test Main Branch");

        when(organisations.existsById(1L)).thenReturn(true);
        when(branches.save(branch)).thenReturn(branch);

        assertEquals("Test Main Branch",
                service.create(branch).getBranchName());
    }

    @Test
    void shouldRejectMissingCompany() {
        Branch branch = new Branch();
        branch.setCompanyId(99L);
        branch.setBranchName("Test Branch");

        when(organisations.existsById(99L)).thenReturn(false);

        assertThrows(ResponseStatusException.class,
                () -> service.create(branch));

        verify(branches, never()).save(any());
    }

    @Test
    void shouldRejectDuplicateBranch() {
        Branch branch = new Branch();
        branch.setCompanyId(1L);
        branch.setBranchName("Test Main Branch");

        when(organisations.existsById(1L)).thenReturn(true);
        when(branches.existsByCompanyIdAndBranchName(
                1L, "Test Main Branch")).thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> service.create(branch));

        verify(branches, never()).save(any());
    }
}