package com.claimflow.claimflow.controller;

import com.claimflow.claimflow.entity.Branch;
import com.claimflow.claimflow.service.BranchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/branches")
public class BranchController {

    private final BranchService service;

    public BranchController(BranchService service) {
        this.service = service;
    }

    @GetMapping
    public List<Branch> getAll() {
        return service.getAll();
    }

    @PostMapping
    public Branch create(@RequestBody Branch branch) {
        return service.create(branch);
    }
}