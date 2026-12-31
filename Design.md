# ClaimFlow – Design Document

## 1. Project Overview

ClaimFlow is a Spring Boot backend application for managing insurance claims, organisations, branches, insurance plans and claim status history.

The application uses Java 21, Spring Boot, PostgreSQL, Spring Data JPA, Flyway, Maven and JUnit 5.

## 2. Claim Registration and Insurance Coverage

A claim can be registered only when the associated insurance plan is in force on the date of fault.

### Business Rules

- Company ID is required.
- Claim number is required and must be unique within a company.
- Customer name is required.
- Insurance plan ID and date of fault are required.
- The insurance plan must belong to the same company as the claim.
- The date of fault must fall within the plan's coverage period.
- Both coverage start and end dates are inclusive.
- Claims outside the coverage period must be rejected.
- Rejected claims must not be saved.

### Implementation Status

Implemented in `ClaimService` and `InsurancePlan`.

JUnit tests in `ClaimCoverageTests` verify successful registration and rejection when cover is not in force.

## 3. Line-by-Line Payable Calculation

Repair estimates contain individual parts and labour lines.

Each estimate line contains:
- Description
- Type (PART or LABOUR)
- Claimed amount
- Approved amount

### Validation Rules

- Estimate lines cannot be empty.
- Required line values cannot be null.
- Negative amounts are not allowed.
- Approved amounts cannot exceed claimed amounts.
- Claimed and approved amounts are calculated separately.
- Monetary calculations use Java `BigDecimal`.
- Totals are rounded to whole rupees after all lines have been added.

### Rounding

`HALF_UP` is currently implemented provisionally. The final rounding rule requires confirmation from the project contact.

### Implementation Status

Implemented in `PayableCalculationService`.

The supplied repair estimate example is tested:
- Total claimed: ₹8,350
- Total payable: ₹8,050

Labour rate-card validation is not yet implemented because the applicable rate card has not been supplied.

## 4. Depreciation Rules

Depreciation is based on the product's age in months on the date of fault, measured from the invoice date.

| Product age | Depreciated value |
|---|---:|
| Up to 12 months | 100% |
| Up to 24 months | 80% |
| Up to 36 months | 65% |
| Up to 48 months | 50% |
| Beyond 48 months | 40% |

### Implementation Status

The `calculateDepreciatedValue()` method is implemented in `PayableCalculationService`.

All five depreciation tiers are covered by unit tests.

However, automatic calculation of product age from invoice date and date of fault is not yet connected to the claim workflow.

## 5. Beyond Economic Repair (BER)

An appliance is considered Beyond Economic Repair when the repair estimate exceeds 70% of its depreciated value.

Formula:

BER threshold = Depreciated value × 70%

Rules:
- Below 70%: BER does not apply.
- Exactly 70%: BER does not apply.
- Above 70%: BER applies.
- Repair approval must not proceed when BER applies.
- A replacement voucher may be offered.

### Implementation Status

The `isBeyondEconomicRepair()` method is implemented and tested for estimates below, equal to and above the threshold.

Integration with the actual claim approval workflow is still pending.

## 6. Replacement Voucher

The replacement voucher is calculated using:

Voucher amount = Depreciated value − Previous payments under the plan.

### Available Client Example

| Particular | Amount |
|---|---:|
| Original invoice value | ₹32,990 |
| Depreciation percentage | 65% |
| Depreciated value before rounding | ₹21,443.50 |
| Depreciated value after rounding | ₹21,444 |
| Previous payments | ₹2,350 |
| Replacement voucher | ₹19,094 |

### Implementation Status

The example's arithmetic is verified by a unit test.

A dedicated voucher calculation method and integration with the claim workflow are still pending.

## 7. Plan Payment Limits

The total amount paid under a plan, including repair payments, must not exceed the original invoice value.

The payable calculation must also respect the remaining payment limit under the plan.

### Implementation Status

These payment-limit rules are not yet implemented in the application workflow.

The allocation method and required historical payment information need to be confirmed.

## 8. Testing and Verification

The project uses JUnit 5 and Mockito for automated testing.

### Current Test Coverage

- Branch service tests.
- Claim registration and coverage tests.
- Claim service tests.
- Payable calculation tests.
- Depreciation tier tests.
- BER threshold tests.
- Application context test.

### Latest Reported Test Results

Command: `.\mvnw.cmd clean test`

- Total tests: 19
- Failures: 0
- Errors: 0
- Skipped: 0
- Result: BUILD SUCCESS

These results verify the current automated tests, not full BRD compliance.

## 9. Open Requirements

The following items still require implementation or confirmation:

1. Automatic depreciation using invoice date and date of fault.
2. BER enforcement during claim approval.
3. Replacement voucher calculation in the service.
4. Previous payment tracking and plan payment limits.
5. Labour rate-card validation.
6. Approval authority limits.
7. Claim frequency and repeat-fault rules.
8. Claim workflow transition restrictions.
9. Attachments and required document validation.
10. Service partner assignment and access restrictions.
11. Full claim history with user and timestamp.
12. The actual third client review case.
13. Confirmation of the rounding rule and other outstanding client decisions.

## 10. Implementation Plan

The remaining work will be completed in this order:

1. Implement automatic depreciation based on invoice and fault dates.
2. Integrate BER validation into claim approval.
3. Implement replacement voucher calculation.
4. Implement plan payment limits.
5. Implement remaining business rules when the required information is available.
6. Add JUnit tests for new functionality.
7. Verify the complete claim workflow.
8. Run the full Maven test suite.
9. Commit and push the completed changes to GitHub.

## 11. Conclusion

ClaimFlow currently supports organisation, branch and claim management, insurance coverage validation, claim status history and standalone payable, depreciation and BER calculations.

The existing automated tests pass.

Further business-rule implementation and end-to-end workflow verification are required before claiming full compliance with the BRD.