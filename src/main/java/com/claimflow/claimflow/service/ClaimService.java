package com.claimflow.claimflow.service;

import com.claimflow.claimflow.entity.Claim;
import com.claimflow.claimflow.entity.InsurancePlan;
import com.claimflow.claimflow.repository.ClaimRepository;
import com.claimflow.claimflow.repository.InsurancePlanRepository;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final JdbcTemplate jdbcTemplate;
    private final InsurancePlanRepository planRepository;

    public ClaimService(
            ClaimRepository claimRepository,
            JdbcTemplate jdbcTemplate,
            InsurancePlanRepository planRepository) {

        this.claimRepository = claimRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.planRepository = planRepository;
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    @Transactional
    public Claim createClaim(Claim claim) {

        if (claim.getCompanyId() == null ||
                claim.getCompanyId() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Company ID is required");
        }

        if (claim.getClaimNumber() == null ||
                claim.getClaimNumber().isBlank() ||
                claim.getClaimNumber().length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid claim number");
        }

        if (claim.getCustomerName() == null ||
                claim.getCustomerName().isBlank() ||
                claim.getCustomerName().length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid customer name");
        }

        Integer companyCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM organisation WHERE company_id = ?",
                Integer.class,
                claim.getCompanyId()
        );

        if (companyCount == null || companyCount == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Company not found");
        }

        if (claimRepository.existsByCompanyIdAndClaimNumber(
                claim.getCompanyId(), claim.getClaimNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Claim number already exists");
        }

        // R8: A plan and date of fault are required.
        if (claim.getPlanId() == null ||
                claim.getDateOfFault() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Plan ID and date of fault are required");
        }

        InsurancePlan plan = planRepository
                .findById(claim.getPlanId())
                .filter(p -> claim.getCompanyId().equals(p.getCompanyId()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Insurance plan not found"));

        // Refuse registration when cover is not in force.
        if (!plan.isInForceOn(claim.getDateOfFault())) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Cover is not in force on the date of fault");
        }

        claim.setClaimStatus("NEW");
        return claimRepository.save(claim);
    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Claim not found"));
    }

    @Transactional
    public Claim updateStatus(Long id, String status) {

        Set<String> allowedStatuses = Set.of(
                "NEW", "IN_REVIEW", "APPROVED", "REJECTED");

        if (status == null || !allowedStatuses.contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid status");
        }

        Claim claim = getClaimById(id);
        String previousStatus = claim.getClaimStatus();

        if (status.equals(previousStatus)) {
            return claim;
        }

        claim.setClaimStatus(status);
        Claim updated = claimRepository.save(claim);

        jdbcTemplate.update(
                "INSERT INTO claim_stage_history " +
                "(company_id, claim_id, previous_stage, new_stage) " +
                "VALUES (?, ?, ?, ?)",
                claim.getCompanyId(), claim.getClaimId(),
                previousStatus, status
        );

        return updated;
    }
}