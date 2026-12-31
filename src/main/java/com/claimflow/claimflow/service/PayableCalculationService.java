
package com.claimflow.claimflow.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class PayableCalculationService {

    public record EstimateLine(
            String description,
            String type,
            BigDecimal claimedAmount,
            BigDecimal approvedAmount) {
    }

    public record PayableLine(
            String description,
            String type,
            BigDecimal claimedAmount,
            BigDecimal payableAmount) {
    }

    public record CalculationResult(
            List<PayableLine> lines,
            BigDecimal totalClaimed,
            BigDecimal totalPayable) {
    }

    public CalculationResult calculate(List<EstimateLine> estimateLines) {

        if (estimateLines == null || estimateLines.isEmpty()) {
            throw new IllegalArgumentException(
                    "Estimate lines cannot be empty");
        }

        List<PayableLine> payableLines = new ArrayList<>();

        BigDecimal totalClaimed = BigDecimal.ZERO;
        BigDecimal totalPayable = BigDecimal.ZERO;

        for (EstimateLine line : estimateLines) {

            if (line == null
                    || line.description() == null
                    || line.type() == null
                    || line.claimedAmount() == null
                    || line.approvedAmount() == null) {
                throw new IllegalArgumentException(
                        "Estimate line values cannot be null");
            }

            if (line.claimedAmount().signum() < 0
                    || line.approvedAmount().signum() < 0) {
                throw new IllegalArgumentException(
                        "Amounts cannot be negative");
            }

            if (line.approvedAmount().compareTo(line.claimedAmount()) > 0) {
                throw new IllegalArgumentException(
                        "Approved amount cannot exceed claimed amount");
            }

            payableLines.add(new PayableLine(
                    line.description(),
                    line.type(),
                    line.claimedAmount(),
                    line.approvedAmount()));

            totalClaimed = totalClaimed.add(line.claimedAmount());
            totalPayable = totalPayable.add(line.approvedAmount());
        }

        return new CalculationResult(
                List.copyOf(payableLines),
                totalClaimed.setScale(0, RoundingMode.HALF_UP),
                totalPayable.setScale(0, RoundingMode.HALF_UP));
    }

    public BigDecimal calculateDepreciatedValue(
            BigDecimal originalInvoiceValue,
            int ageInMonths) {

        if (originalInvoiceValue == null
                || originalInvoiceValue.signum() < 0) {
            throw new IllegalArgumentException(
                    "Original invoice value cannot be null or negative");
        }

        if (ageInMonths < 0) {
            throw new IllegalArgumentException(
                    "Product age cannot be negative");
        }

        BigDecimal depreciationRate;

        if (ageInMonths <= 12) {
            depreciationRate = new BigDecimal("1.00");
        } else if (ageInMonths <= 24) {
            depreciationRate = new BigDecimal("0.80");
        } else if (ageInMonths <= 36) {
            depreciationRate = new BigDecimal("0.65");
        } else if (ageInMonths <= 48) {
            depreciationRate = new BigDecimal("0.50");
        } else {
            depreciationRate = new BigDecimal("0.40");
        }

        return originalInvoiceValue
                .multiply(depreciationRate)
                .setScale(0, RoundingMode.HALF_UP);
    }

    public boolean isBeyondEconomicRepair(
            BigDecimal repairEstimate,
            BigDecimal depreciatedValue) {

        if (repairEstimate == null
                || depreciatedValue == null
                || repairEstimate.signum() < 0
                || depreciatedValue.signum() < 0) {
            throw new IllegalArgumentException(
                    "Repair estimate and depreciated value must be non-null and non-negative");
        }

        BigDecimal threshold = depreciatedValue
                .multiply(new BigDecimal("0.70"));

        return repairEstimate.compareTo(threshold) > 0;
    }
}
