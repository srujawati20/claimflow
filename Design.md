# ClaimFlow – Design Document

## Task: Insurance Coverage Validation

### 1. Business Rule

According to BRD Requirement R8, a claim can be registered only if the insurance plan is in force on the date of fault. If the plan is not active on the date of fault, the system must reject the claim and return an appropriate error.

### 2. Expected Behaviour

- If the date of fault falls within the effective coverage period, claim registration should be allowed.
- If the date of fault is before the coverage start date, claim registration should be rejected.
- If the date of fault is after the coverage end date, claim registration should be rejected.

### 3. Unit Testing

Two JUnit tests will be implemented:

1. Test successful claim registration when coverage is active on the date of fault.
2. Test claim rejection with an error when coverage is inactive on the date of fault.

### 4. Verification

Run the following command:

`mvn test`

Both test cases must pass.
