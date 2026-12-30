
package com.claimflow.claimflow.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class PayableCalculationService {

    public record EstimateLine(
            String description,
            String type,
            BigDecimal claimedAmount,
            BigDecimal approvedAmount
    ) {}

    public record CalculationResult(
            List<EstimateLine> lines,
            BigDecimal totalClaimed,
            BigDecimal totalPayable
    ) {}

    public CalculationResult calculate(List<EstimateLine> lines) {

        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one estimate line is required");
        }

        BigDecimal totalClaimed = BigDecimal.ZERO;
        BigDecimal totalPayable = BigDecimal.ZERO;

        for (EstimateLine line : lines) {

            if (line == null
                    || line.description() == null
                    || line.description().isBlank()
                    || line.type() == null
                    || line.type().isBlank()
                    || line.claimedAmount() == null
                    || line.approvedAmount() == null) {

                throw new IllegalArgumentException(
                        "Estimate line details are required");
            }

            if (line.claimedAmount().signum() < 0
                    || line.approvedAmount().signum() < 0) {

                throw new IllegalArgumentException(
                        "Amounts cannot be negative");
            }

            if (line.approvedAmount()
                    .compareTo(line.claimedAmount()) > 0) {

                throw new IllegalArgumentException(
                        "Approved amount cannot exceed claimed amount");
            }

            // Add each estimate line separately.
            totalClaimed = totalClaimed.add(line.claimedAmount());

            totalPayable = totalPayable.add(line.approvedAmount());
        }

        // Round only after all lines have been added.
        totalClaimed = totalClaimed.setScale(
                0, RoundingMode.HALF_UP);

        totalPayable = totalPayable.setScale(
                0, RoundingMode.HALF_UP);

        return new CalculationResult(
                List.copyOf(lines),
                totalClaimed,
                totalPayable
        );
    }
}
