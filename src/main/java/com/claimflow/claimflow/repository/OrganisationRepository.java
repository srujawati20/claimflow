package com.claimflow.claimflow.repository;

import com.claimflow.claimflow.entity.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganisationRepository
        extends JpaRepository<Organisation, Long> {
}