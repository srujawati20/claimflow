## Line-by-Line Payable Calculation

### Project Requirement

The system must calculate the payable amount for each claim estimate line and calculate the total payable amount using the business rules documented in the BRD.

### Business Rules

1. Repair estimates contain individual parts and labour lines.
2. Parts and labour amounts must be calculated separately.
3. Labour charges must be checked against the applicable rate card.
4. Labour amounts exceeding the rate card are not payable without written approval.
5. The total payable amount must respect the plan's remaining payment limit.
6. The total amount paid on a plan, including repairs, cannot exceed the original invoice value.
7. Amounts are in whole rupees and must be rounded at the end of the calculation.
8. Monetary calculations must use decimal arithmetic, not floating-point calculations.

### Depreciation Rules

Depreciation is based on the product's age on the date of fault.

| Product age | Depreciated value percentage |
|---|---:|
| Up to 12 months | 100% |
| Up to 24 months | 80% |
| Up to 36 months | 65% |
| Up to 48 months | 50% |
| Beyond 48 months | 40% |

### Beyond Economic Repair (BER)

If the repair estimate exceeds 70% of the depreciated value, the appliance is considered beyond economic repair.

Repair approval must not proceed, and a replacement voucher may be offered.

### Client Example 1 - Service Job Sheet

| Estimate line | Type | Claimed amount | Approved amount |
|---|---|---:|---:|
| Compressor | Part | â‚¹6,800 | â‚¹6,800 |
| Gas charging | Labour | â‚¹1,200 | â‚¹900 |
| Visit charge | Labour | â‚¹350 | â‚¹350 |
| **Total** | | **â‚¹8,350** | **â‚¹8,050** |

Hand calculation:

- Claimed total = â‚¹6,800 + â‚¹1,200 + â‚¹350 = â‚¹8,350.
- Approved total = â‚¹6,800 + â‚¹900 + â‚¹350 = â‚¹8,050.

The example demonstrates that the approved amount can be lower than the claimed amount.

The reason for the â‚¹300 labour reduction must be confirmed against the applicable rate card.

### Client Example 2 - Replacement Voucher

| Particular | Amount |
|---|---:|
| Original invoice value | â‚¹32,990 |
| Depreciation percentage | 65% |
| Depreciated value before rounding | â‚¹21,443.50 |
| Depreciated value after rounding | â‚¹21,444 |
| Previous payments | â‚¹2,350 |
| **Replacement voucher amount** | **â‚¹19,094** |

Hand calculation:

- â‚¹32,990 Ã— 65% = â‚¹21,443.50.
- Rounded depreciated value = â‚¹21,444.
- Voucher amount = â‚¹21,444 âˆ’ â‚¹2,350 = â‚¹19,094.

### Rounding and Monetary Precision

- Follow the BRD rule: amounts are in whole rupees, rounded at the end.
- The replacement voucher example rounds â‚¹21,443.50 to â‚¹21,444.
- Use Java BigDecimal for monetary calculations.
- Do not use float or double for money.
- Confirm the exact rounding mode and when rounding is applied to individual lines.

### Open Points Requiring Confirmation

1. The applicable labour rate card has not been supplied.
2. The exact rounding mode needs confirmation.
3. The method for applying the remaining plan payment limit to individual estimate lines needs confirmation.
4. Only two relevant worked examples are currently available; the third review case has not been supplied.

### Testing Requirements

The implementation must eventually verify three review cases against hand calculations.

Each test should check:

- Individual line payable amounts.
- Total claimed amount.
- Total approved/payable amount.
- Applicable depreciation, where relevant.
- Remaining plan payment limit.
- Final rounded amount.

### Implementation Status

- BRD calculation rules documented.
- Two client examples documented.
- Java payable calculation pending.
- Three review-case tests pending.
- Labour rate-card confirmation pending.
- Section 11 - Business rules
- Section 15 - Open points
- ## Line-by-Line Payable Calculation

### Business Rule
The system must calculate the payable amount for each estimate line separately and then calculate the total payable amount.

### Estimate Line Details
Each estimate line contains:
- Description
- Type (PART or LABOUR)
- Claimed amount
- Approved amount

### Calculation Rules
- Each line must be validated before calculation.
- Approved amount must not exceed claimed amount.
- Negative amounts are not allowed.
- The total claimed amount is the sum of all claimed estimate lines.
- The total payable amount is the sum of all approved estimate lines.
- Amounts must be represented using BigDecimal.
- Amounts are in whole rupees and must be rounded at the end.
- Use HALF_UP rounding as a provisional implementation consistent with the available example; confirm the exact rounding mode with the project contact.

### Available Review Case 1 - Repair Estimate
| Description | Claimed | Approved |
|---|---:|---:|
| Compressor part | â‚¹6,800 | â‚¹6,800 |
| Gas charging labour | â‚¹1,200 | â‚¹900 |
| Visit charge | â‚¹350 | â‚¹350 |
| **Total** | **â‚¹8,350** | **â‚¹8,050** |

### Available Review Case 2 - Replacement Voucher
- Invoice value: â‚¹32,990
- Depreciation rate: 65%
- Depreciated value: â‚¹21,443.50
- Rounded depreciated value: â‚¹21,444
- Previously paid amount: â‚¹2,350
- Replacement voucher: â‚¹19,094

### Open Points
- The third review case has not been supplied.
- The labour rate card has not been supplied.
- The rule for allocating remaining plan limits across individual estimate lines has not been supplied.
- Confirm the exact rounding mode and line-level calculation rules with the project contact.

### Testing
Verify the available review cases against hand calculations. Add the third review case when its source data becomes available.
## Payable Calculation

### Business Rule
The payable amount is calculated using individual claim estimate lines. The total payable is the sum of the approved amounts for all lines. Amounts are calculated using `BigDecimal` and rounded to whole rupees at the end using HALF_UP rounding, provisionally pending confirmation of the exact documented rounding mode.

### Repair Estimate Review Case

| Description | Claimed (â‚¹) | Approved (â‚¹) |
|---|---:|---:|
| Compressor part | 6,800 | 6,800 |
| Gas charging labour | 1,200 | 900 |
| Visit charge | 350 | 350 |
| **Total** | **8,350** | **8,050** |

### Replacement Voucher Review Case

- Invoice value: â‚¹32,990
- Depreciation: 65%
- Depreciated value: â‚¹21,443.50
- Rounded value: â‚¹21,444
- Previously paid: â‚¹2,350
- Voucher amount: â‚¹19,094


### Validation
- Estimate lines must not be empty.
- Amounts cannot be negative.
- Approved amounts cannot exceed claimed amounts.
- Calculations use `BigDecimal`.

### Outstanding Information
- Third review case is not yet available.
- Labour rate-card rules are not available.
- Exact rounding mode needs confirmation.
- Rules for allocating remaining plan limits need confirmation.
