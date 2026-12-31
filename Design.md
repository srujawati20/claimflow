# ClaimFlow - Design Document

## 1. Line-by-Line Payable Calculation

### Project Requirement

The system must calculate payable amounts using individual claim estimate lines and calculate the total payable amount according to the documented business rules.

## 2. Business Rules

1. Repair estimates contain individual parts and labour lines.
2. Parts and labour amounts must be identified separately.
3. Labour charges must be checked against the applicable rate card.
4. Labour amounts exceeding the rate card are not payable without written approval.
5. Total payable must respect the plan's remaining payment limit.
6. Total payments under a plan, including repairs, cannot exceed the original invoice value.
7. Amounts are in whole rupees and must be rounded at the end of the calculation.
8. Monetary calculations must use decimal arithmetic, not floating-point calculations.

## 3. Estimate Line Details

Each estimate line contains:

- Description
- Type (PART or LABOUR)
- Claimed amount
- Approved amount

### Calculation and Validation Rules

- Estimate lines must not be empty.
- Each estimate line must contain the required details.
- Negative amounts are not allowed.
- Approved amount must not exceed claimed amount.
- Total claimed amount is the sum of all claimed estimate lines.
- Total payable amount is the sum of all approved estimate lines.
- Monetary calculations use Java `BigDecimal`.
- Totals are rounded to whole rupees after all lines have been added.

**Rounding implementation:** `HALF_UP` is currently used provisionally, consistent with the available replacement voucher example. The exact rounding mode still requires confirmation from the project contact.

## 4. Depreciation Rules

Depreciation is based on the product's age on the date of fault.

| Product age | Depreciated value percentage |
|---|---:|
| Up to 12 months | 100% |
| Up to 24 months | 80% |
| Up to 36 months | 65% |
| Up to 48 months | 50% |
| Beyond 48 months | 40% |

## 5. Beyond Economic Repair (BER)

If the repair estimate exceeds 70% of the depreciated value, the appliance is considered beyond economic repair.

- Repair approval must not proceed.
- A replacement voucher may be offered.

## 6. Client Example 1 - Service Job Sheet

| Estimate line | Type | Claimed amount | Approved amount |
|---|---|---:|---:|
| Compressor | Part | ₹6,800 | ₹6,800 |
| Gas charging | Labour | ₹1,200 | ₹900 |
| Visit charge | Labour | ₹350 | ₹350 |
| **Total** | | **₹8,350** | **₹8,050** |

### Hand Calculation

Claimed total:

₹6,800 + ₹1,200 + ₹350 = ₹8,350

Approved total:

₹6,800 + ₹900 + ₹350 = ₹8,050

The example demonstrates that an approved amount can be lower than the claimed amount.

The reason for the ₹300 labour reduction must be confirmed against the applicable rate card.

## 7. Client Example 2 - Replacement Voucher

| Particular | Amount |
|---|---:|
| Original invoice value | ₹32,990 |
| Depreciation percentage | 65% |
| Depreciated value before rounding | ₹21,443.50 |
| Depreciated value after rounding | ₹21,444 |
| Previous payments | ₹2,350 |
| **Replacement voucher amount** | **₹19,094** |

### Hand Calculation

- ₹32,990 × 65% = ₹21,443.50
- Rounded depreciated value = ₹21,444
- Voucher amount = ₹21,444 − ₹2,350 = ₹19,094

## 8. Testing Requirements

The implementation must eventually verify three review cases against hand calculations.

Each review case should verify, where applicable:

- Individual line payable amounts.
- Total claimed amount.
- Total approved/payable amount.
- Applicable depreciation.
- Remaining plan payment limit.
- Final rounded amount.

### Currently Available Test Coverage

The current test class contains five tests:

1. Calculates payable totals for the supplied repair estimate.
2. Rejects empty estimate lines.
3. Rejects approved amounts greater than claimed amounts.
4. Checks the replacement voucher example using a hand calculation in the test.
5. Checks that the service adds estimate lines before rounding the final totals.

The replacement voucher test currently checks the arithmetic directly; it does not test a voucher calculation method in the service.

## 9. Implementation Status

| Requirement | Status |
|---|---|
| Estimate line validation | Implemented |
| Claimed and approved total calculation | Implemented |
| BigDecimal monetary arithmetic | Implemented |
| Final total rounding using HALF_UP | Implemented provisionally |
| Repair estimate example | Tested |
| Replacement voucher hand calculation | Tested directly in test |
| Depreciation calculation in service | Pending |
| BER calculation in service | Pending |
| Labour rate-card validation | Pending |
| Remaining plan payment limit | Pending |
| Original invoice payment limit | Pending |
| Third client review case | Awaiting client information |

## 10. Open Points Requiring Confirmation

1. The applicable labour rate card has not been supplied.
2. The exact rounding mode needs confirmation.
3. The method for applying the remaining plan payment limit to individual estimate lines needs confirmation.
4. The third client review case has not been supplied.
5. Further information is required to implement the remaining invoice-value payment limit.

## 11. Conclusion

The current Java implementation validates estimate lines, calculates claimed and approved totals separately, and rounds the final totals using `BigDecimal` and provisional `HALF_UP` rounding.

The available repair estimate and replacement voucher examples are documented. Additional client information is required to complete the remaining business rules and verify all three requested review cases.
## Payable Calculation Implementation – Test Results

### Implementation

- The server processes each claim estimate line separately.
- Each line contains a description, type, claimed amount and approved amount.
- The service returns a separate payable amount for every estimate line.
- Approved amounts cannot exceed claimed amounts.
- Negative amounts and incomplete estimate lines are rejected.
- Monetary calculations use `BigDecimal`.
- Claimed and payable totals are calculated by adding all lines before rounding.
- Totals are rounded to whole rupees using `HALF_UP`.

### Verification

The following cases have been tested:

1. **Repair estimate:** Claimed total ₹8,350; payable total ₹8,050.
2. **Replacement voucher calculation:** Depreciated value ₹21,444; voucher amount ₹19,094.
3. **Rounding:** Multiple decimal-valued estimate lines are added before the totals are rounded.

### Automated Test Results

Command: `mvnw.cmd clean test`

- Total tests: 14
- Failures: 0
- Errors: 0
- Skipped: 0
- Result: BUILD SUCCESS

### Outstanding Client Confirmations

- A third actual client review case is still required.
- The labour rate card is not yet available.
- The rounding mode should be confirmed by the client.
- Payment-limit allocation rules require confirmation.

The replacement voucher calculation is currently verified through a direct unit test; it is not yet implemented as part of the payable calculation service.
## Three Payable Calculation Verification Scenarios

These scenarios are used for automated verification. Scenarios 1 and 2 are based on the available client examples. Scenario 3 is an illustrative test scenario, not an actual client review case.

### Scenario 1: Repair Estimate (Client Example 1)

| Estimate line | Claimed (₹) | Payable (₹) |
|---|---:|---:|
| Compressor part | 6,800 | 6,800 |
| Gas charging labour | 1,200 | 900 |
| Visit charge | 350 | 350 |
| **Total** | **8,350** | **8,050** |

Hand calculation:

- Claimed = 6,800 + 1,200 + 350 = ₹8,350
- Payable = 6,800 + 900 + 350 = ₹8,050

### Scenario 2: Replacement Voucher (Client Example 2)

Given:

- Original invoice = ₹32,990
- Depreciation rate = 65%
- Previous payments = ₹2,350

Hand calculation:

- Depreciated value = 32,990 × 0.65 = ₹21,443.50
- Rounded value = ₹21,444
- Voucher = 21,444 − 2,350 = ₹19,094

### Scenario 3: Multiple Estimate Lines (Illustrative Test)

This is an illustrative test of the rounding rule, not a client review case.

| Estimate line | Claimed (₹) | Payable (₹) |
|---|---:|---:|
| Part 1 | 100.25 | 80.25 |
| Part 2 | 100.25 | 80.25 |

Hand calculation:

- Claimed total = 100.25 + 100.25 = ₹200.50
- Rounded claimed total = ₹201
- Payable total = 80.25 + 80.25 = ₹160.50
- Rounded payable total = ₹161

### Verification Status

- All three scenarios have automated tests.
- Scenarios 1 and 2 use available client examples.
- Scenario 3 is illustrative.
- The actual third client review case has not been supplied.
- HALF_UP is implemented provisionally and requires client confirmation.
- Labour rate-card and payment-limit rules remain subject to client confirmation.
-
## Depreciation and Beyond Economic Repair (BER)

## Depreciation and Beyond Economic Repair (BER)

### 1. Depreciation calculation

Depreciated value is calculated using the product's age in months on the date of fault, measured from the invoice date.

| Product age at date of fault | Depreciated value |
|---|---:|
| Up to 12 months | 100% |
| Up to 24 months | 80% |
| Up to 36 months | 65% |
| Up to 48 months | 50% |
| Beyond 48 months | 40% |

The calculation uses `BigDecimal` to avoid floating-point precision errors. Amounts are expressed in whole rupees and rounded at the end.

### 2. Beyond Economic Repair (BER)

A repair is considered Beyond Economic Repair when the repair estimate exceeds 70% of the depreciated value.

**Formula:**

BER threshold = Depreciated value × 70%

- If the repair estimate is below the threshold, BER does not apply.
- If the repair estimate equals the threshold, BER does not apply.
- If the repair estimate exceeds the threshold, BER applies. Repair cannot be approved, and a replacement voucher is offered.

### 3. Verification

JUnit tests verify:
- All five depreciation tiers.
- Replacement voucher arithmetic.
- Repair estimate below the BER threshold.
- Repair estimate exactly at the BER threshold.
- Repair estimate above the BER threshold.
### 2. Beyond Economic Repair (BER)

A repair is considered Beyond Economic Repair when the repair estimate exceeds 70% of the depreciated value.

Formula:

BER threshold = Depreciated value × 70%

- If the repair estimate is below the threshold, BER does not apply.
- If the repair estimate equals the threshold, BER does not apply.
- If the repair estimate exceeds the threshold, BER applies.

### 3. Verification

JUnit tests verify:
- All five depreciation tiers.
- Replacement voucher arithmetic.
- Repair estimate below the BER threshold.
- Repair estimate exactly at the BER threshold.
- Repair estimate above the BER threshold.
