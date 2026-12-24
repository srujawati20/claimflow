package com.claimflow.claimflow.controller;

import com.claimflow.claimflow.entity.Claim;
import com.claimflow.claimflow.service.ClaimService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping
    public List<Claim> getAllClaims() {
        return claimService.getAllClaims();
    }

    @GetMapping("/{id}")
    public Claim getClaimById(@PathVariable Long id) {
        return claimService.getClaimById(id);
    }

    @PostMapping
    public Claim createClaim(@RequestBody Claim claim) {
        return claimService.createClaim(claim);
    }

    @PatchMapping("/{id}/status")
    public Claim updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return claimService.updateStatus(id, status);
    }
}