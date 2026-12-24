package com.claimflow.claimflow.repository;

import com.claimflow.claimflow.entity.InsurancePlan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsurancePlanRepository
        extends JpaRepository<InsurancePlan, Long> {
}