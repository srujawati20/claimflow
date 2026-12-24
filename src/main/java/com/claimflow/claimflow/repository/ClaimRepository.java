package com.claimflow.claimflow.repository;

import com.claimflow.claimflow.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    boolean existsByCompanyIdAndClaimNumber(
            Long companyId, String claimNumber);
}