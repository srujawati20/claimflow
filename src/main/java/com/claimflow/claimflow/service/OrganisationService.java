package com.claimflow.claimflow.service;

import com.claimflow.claimflow.entity.Organisation;
import com.claimflow.claimflow.repository.OrganisationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrganisationService {

    private final OrganisationRepository repository;

    public OrganisationService(OrganisationRepository repository) {
        this.repository = repository;
    }

    public List<Organisation> getAll() {
        return repository.findAll();
    }

    public Organisation create(Organisation organisation) {
        String name = organisation.getCompanyName();

        if (name == null || name.isBlank() || name.length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid company name");
        }

        return repository.save(organisation);
    }
}