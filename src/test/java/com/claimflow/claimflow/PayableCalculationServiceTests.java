
package com.claimflow.claimflow;

import com.claimflow.claimflow.service.PayableCalculationService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PayableCalculationServiceTests {

    private final PayableCalculationService service =
            new PayableCalculationService();

    @Test
    void shouldCalculatePayableForRepairLines() {

        var lines = List.of(
                new PayableCalculationService.EstimateLine(
                        "Compressor part",
                        "PART",
                        new BigDecimal("6800"),
                        new BigDecimal("6800")
                ),
                new PayableCalculationService.EstimateLine(
                        "Gas charging labour",
                        "LABOUR",
                        new BigDecimal("1200"),
                        new BigDecimal("900")
                ),
                new PayableCalculationService.EstimateLine(
                        "Visit charge",
                        "LABOUR",
                        new BigDecimal("350"),
                        new BigDecimal("350")
                )
        );

        var result = service.calculate(lines);

        // Verify individual line payable amounts
        assertEquals(
                new BigDecimal("6800"),
                result.lines().get(0).approvedAmount()
        );

        assertEquals(
                new BigDecimal("900"),
                result.lines().get(1).approvedAmount()
        );

        assertEquals(
                new BigDecimal("350"),
                result.lines().get(2).approvedAmount()
        );

        // Verify total amounts
        assertEquals(new BigDecimal("8350"), result.totalClaimed());
        assertEquals(new BigDecimal("8050"), result.totalPayable());
    }

    @Test
    void shouldRejectEmptyEstimateLines() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculate(List.of())
        );
    }

    @Test
    void shouldRejectApprovedAmountGreaterThanClaimedAmount() {

        var lines = List.of(
                new PayableCalculationService.EstimateLine(
                        "Compressor part",
                        "PART",
                        new BigDecimal("1000"),
                        new BigDecimal("1200")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculate(lines)
        );
    }

    @Test
    void shouldCalculateReplacementVoucher() {

        BigDecimal invoiceValue = new BigDecimal("32990");
        BigDecimal depreciationRate = new BigDecimal("0.65");
        BigDecimal previouslyPaid = new BigDecimal("2350");

        BigDecimal depreciatedValue = invoiceValue
                .multiply(depreciationRate);

        BigDecimal roundedValue = depreciatedValue
                .setScale(0, RoundingMode.HALF_UP);

        BigDecimal voucherAmount =
                roundedValue.subtract(previouslyPaid);

        assertEquals(new BigDecimal("21444"), roundedValue);
        assertEquals(new BigDecimal("19094"), voucherAmount);
    }

    @Test
    void shouldRoundAmountsAtTheEnd() {

        var lines = List.of(
                new PayableCalculationService.EstimateLine(
                        "Part 1",
                        "PART",
                        new BigDecimal("100.25"),
                        new BigDecimal("80.25")
                ),
                new PayableCalculationService.EstimateLine(
                        "Part 2",
                        "PART",
                        new BigDecimal("100.25"),
                        new BigDecimal("80.25")
                )
        );

        var result = service.calculate(lines);

        // 100.25 + 100.25 = 200.50, rounded to 201
        assertEquals(new BigDecimal("201"), result.totalClaimed());

        // 80.25 + 80.25 = 160.50, rounded to 161
        assertEquals(new BigDecimal("161"), result.totalPayable());
    }
}
