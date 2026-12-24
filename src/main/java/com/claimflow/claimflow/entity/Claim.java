package com.claimflow.claimflow.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long claimId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "claim_number", nullable = false)
    private String claimNumber;

    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "claim_status", nullable = false)
    private String claimStatus;

    @Column(name = "plan_id")
    private Long planId;

    @Column(name = "date_of_fault")
    private LocalDate dateOfFault;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getClaimId() {
        return claimId;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public void setClaimNumber(String claimNumber) {
        this.claimNumber = claimNumber;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getClaimStatus() {
        return claimStatus;
    }

    public void setClaimStatus(String claimStatus) {
        this.claimStatus = claimStatus;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public LocalDate getDateOfFault() {
        return dateOfFault;
    }

    public void setDateOfFault(LocalDate dateOfFault) {
        this.dateOfFault = dateOfFault;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}