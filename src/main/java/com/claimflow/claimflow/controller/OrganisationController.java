package com.claimflow.claimflow.controller;

import com.claimflow.claimflow.entity.Organisation;
import com.claimflow.claimflow.service.OrganisationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organisations")
public class OrganisationController {

    private final OrganisationService service;

    public OrganisationController(OrganisationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Organisation> getAll() {
        return service.getAll();
    }

    @PostMapping
    public Organisation create(@RequestBody Organisation organisation) {
        return service.create(organisation);
    }
}