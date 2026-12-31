
package com.claimflow.claimflow;

import com.claimflow.claimflow.service.PayableCalculationService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PayableCalculationServiceTests {

    private final PayableCalculationService service =
            new PayableCalculationService();

    @Test
    void shouldCalculatePayableForRepairLines() {

        var lines = List.of(
                new PayableCalculationService.EstimateLine(
                        "Compressor", "PART",
                        new BigDecimal("6800"),
                        new BigDecimal("6800")),
                new PayableCalculationService.EstimateLine(
                        "Gas charging", "LABOUR",
                        new BigDecimal("1200"),
                        new BigDecimal("900")),
                new PayableCalculationService.EstimateLine(
                        "Visit charge", "LABOUR",
                        new BigDecimal("350"),
                        new BigDecimal("350"))
        );

        var result = service.calculate(lines);

        assertEquals(new BigDecimal("8350"), result.totalClaimed());
        assertEquals(new BigDecimal("8050"), result.totalPayable());
        assertEquals(3, result.lines().size());
    }

    @Test
    void shouldCalculateReplacementVoucherAfterDepreciation() {

        BigDecimal invoiceValue = new BigDecimal("32990");
        BigDecimal previousPayments = new BigDecimal("2350");

        BigDecimal depreciatedValue =
                service.calculateDepreciatedValue(invoiceValue, 30);

        BigDecimal voucherAmount =
                depreciatedValue.subtract(previousPayments);

        assertEquals(new BigDecimal("21444"), depreciatedValue);
        assertEquals(new BigDecimal("19094"), voucherAmount);
    }

    @Test
    void shouldCalculatePayableWithWholeRupeeRounding() {

        var lines = List.of(
                new PayableCalculationService.EstimateLine(
                        "Part 1", "PART",
                        new BigDecimal("100.40"),
                        new BigDecimal("100.40")),
                new PayableCalculationService.EstimateLine(
                        "Part 2", "PART",
                        new BigDecimal("200.30"),
                        new BigDecimal("200.30")),
                new PayableCalculationService.EstimateLine(
                        "Labour", "LABOUR",
                        new BigDecimal("50.20"),
                        new BigDecimal("50.20"))
        );

        var result = service.calculate(lines);

        assertEquals(new BigDecimal("351"), result.totalClaimed());
        assertEquals(new BigDecimal("351"), result.totalPayable());
    }

    @Test
    void shouldRejectEmptyEstimateLines() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculate(List.of()));
    }

    @Test
    void shouldRejectApprovedAmountGreaterThanClaimedAmount() {

        var lines = List.of(
                new PayableCalculationService.EstimateLine(
                        "Part", "PART",
                        new BigDecimal("1000"),
                        new BigDecimal("1200"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculate(lines));
    }

    @Test
    void shouldCalculateAllDepreciationTiers() {

        BigDecimal invoiceValue = new BigDecimal("10000");

        assertEquals(
                new BigDecimal("10000"),
                service.calculateDepreciatedValue(invoiceValue, 12));

        assertEquals(
                new BigDecimal("8000"),
                service.calculateDepreciatedValue(invoiceValue, 24));

        assertEquals(
                new BigDecimal("6500"),
                service.calculateDepreciatedValue(invoiceValue, 36));

        assertEquals(
                new BigDecimal("5000"),
                service.calculateDepreciatedValue(invoiceValue, 48));

        assertEquals(
                new BigDecimal("4000"),
                service.calculateDepreciatedValue(invoiceValue, 49));
    }

    @Test
    void shouldRejectNegativeProductAge() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateDepreciatedValue(
                        new BigDecimal("10000"), -1));
    }

    @Test
    void shouldNotConsiderRepairBelow70PercentAsBer() {

        boolean result = service.isBeyondEconomicRepair(
                new BigDecimal("13000"),
                new BigDecimal("20000"));

        assertFalse(result);
    }

    @Test
    void shouldNotConsiderRepairExactlyAt70PercentAsBer() {

        boolean result = service.isBeyondEconomicRepair(
                new BigDecimal("14000"),
                new BigDecimal("20000"));

        assertFalse(result);
    }

    @Test
    void shouldConsiderRepairAbove70PercentAsBer() {

        boolean result = service.isBeyondEconomicRepair(
                new BigDecimal("15000"),
                new BigDecimal("20000"));

        assertTrue(result);
    }
}
