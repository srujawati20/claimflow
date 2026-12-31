
package com.claimflow.claimflow.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class PayableCalculationService {

    public record EstimateLine(
            String description,
            String type,
            BigDecimal claimedAmount,
            BigDecimal approvedAmount
    ) {}

    public record PayableLine(
            String description,
            String type,
            BigDecimal claimedAmount,
            BigDecimal payableAmount
    ) {}

    public record CalculationResult(
            List<PayableLine> lines,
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

        List<PayableLine> payableLines = new ArrayList<>();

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

            BigDecimal linePayable = line.approvedAmount();

            payableLines.add(new PayableLine(
                    line.description(),
                    line.type(),
                    line.claimedAmount(),
                    linePayable
            ));

            totalClaimed = totalClaimed.add(line.claimedAmount());
            totalPayable = totalPayable.add(linePayable);
        }

        totalClaimed = totalClaimed.setScale(
                0, RoundingMode.HALF_UP);

        totalPayable = totalPayable.setScale(
                0, RoundingMode.HALF_UP);

        return new CalculationResult(
                List.copyOf(payableLines),
                totalClaimed,
                totalPayable
        );
    }
}
