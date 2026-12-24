package com.claimflow.claimflow.service;

import com.claimflow.claimflow.entity.Branch;
import com.claimflow.claimflow.repository.BranchRepository;
import com.claimflow.claimflow.repository.OrganisationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final OrganisationRepository organisationRepository;

    public BranchService(
            BranchRepository branchRepository,
            OrganisationRepository organisationRepository) {
        this.branchRepository = branchRepository;
        this.organisationRepository = organisationRepository;
    }

    public List<Branch> getAll() {
        return branchRepository.findAll();
    }

    public Branch create(Branch branch) {
        if (branch.getCompanyId() == null ||
                !organisationRepository.existsById(branch.getCompanyId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Valid company ID required");
        }

        String name = branch.getBranchName();

        if (name == null || name.isBlank() || name.length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid branch name");
        }

        if (branchRepository.existsByCompanyIdAndBranchName(
                branch.getCompanyId(), name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Branch already exists");
        }

        return branchRepository.save(branch);
    }
}