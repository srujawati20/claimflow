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
| Compressor | Part | ₹6,800 | ₹6,800 |
| Gas charging | Labour | ₹1,200 | ₹900 |
| Visit charge | Labour | ₹350 | ₹350 |
| **Total** | | **₹8,350** | **₹8,050** |

Hand calculation:

- Claimed total = ₹6,800 + ₹1,200 + ₹350 = ₹8,350.
- Approved total = ₹6,800 + ₹900 + ₹350 = ₹8,050.

The example demonstrates that the approved amount can be lower than the claimed amount.

The reason for the ₹300 labour reduction must be confirmed against the applicable rate card.

### Client Example 2 - Replacement Voucher

| Particular | Amount |
|---|---:|
| Original invoice value | ₹32,990 |
| Depreciation percentage | 65% |
| Depreciated value before rounding | ₹21,443.50 |
| Depreciated value after rounding | ₹21,444 |
| Previous payments | ₹2,350 |
| **Replacement voucher amount** | **₹19,094** |

Hand calculation:

- ₹32,990 × 65% = ₹21,443.50.
- Rounded depreciated value = ₹21,444.
- Voucher amount = ₹21,444 − ₹2,350 = ₹19,094.

### Rounding and Monetary Precision

- Follow the BRD rule: amounts are in whole rupees, rounded at the end.
- The replacement voucher example rounds ₹21,443.50 to ₹21,444.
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
