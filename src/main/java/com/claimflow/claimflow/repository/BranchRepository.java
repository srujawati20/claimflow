package com.claimflow.claimflow.repository;

import com.claimflow.claimflow.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    boolean existsByCompanyIdAndBranchName(
            Long companyId, String branchName);
}