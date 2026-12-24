package com.claimflow.claimflow.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "insurance_plan")
public class InsurancePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long planId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "plan_number", nullable = false)
    private String planNumber;

    @Column(name = "cover_start_date", nullable = false)
    private LocalDate coverStartDate;

    @Column(name = "cover_end_date", nullable = false)
    private LocalDate coverEndDate;

    public Long getPlanId() {
        return planId;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getPlanNumber() {
        return planNumber;
    }

    public void setPlanNumber(String planNumber) {
        this.planNumber = planNumber;
    }

    public LocalDate getCoverStartDate() {
        return coverStartDate;
    }

    public void setCoverStartDate(LocalDate coverStartDate) {
        this.coverStartDate = coverStartDate;
    }

    public LocalDate getCoverEndDate() {
        return coverEndDate;
    }

    public void setCoverEndDate(LocalDate coverEndDate) {
        this.coverEndDate = coverEndDate;
    }

    public boolean isInForceOn(LocalDate dateOfFault) {
        return dateOfFault != null
                && coverStartDate != null
                && coverEndDate != null
                && !dateOfFault.isBefore(coverStartDate)
                && !dateOfFault.isAfter(coverEndDate);
    }
}