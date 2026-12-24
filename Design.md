# ClaimFlow Design

## Project Goal
ClaimFlow is a Spring Boot backend for managing insurance claims.

## Technology
- Java 21
- Spring Boot
- PostgreSQL
- Spring Data JPA
- Flyway
- Maven
- JUnit 5

## Application Structure
- Controller: Handles API requests
- Service: Handles business operations
- Repository: Reads and saves database records
- Entity: Represents database tables

## Database Tables
- organisation
- branch
- app_user
- role
- claim
- claim_stage_history

## Claim Features
- Create a claim
- List claims
- Find a claim by ID
- Update claim status
- Record status changes
- Validate required claim details
- Reject duplicate claim numbers
- Check that the company exists

## Insurance Coverage Validation (BRD R8)

### Business Rule
A claim can be registered only when its associated insurance plan
is in force on the date of fault.

The system must refuse claim registration if the plan was not
in force on that date.

### BRD Section 11 - Coverage Period
- Extended warranty starts after the manufacturer warranty ends.
- Extended warranty lasts 1, 2 or 3 years depending on plan type.
- Damage protection starts on the invoice date and lasts one year.
- Manufacturer warranty normally lasts 12 months.
- Certain TV brands have a 24-month manufacturer warranty.

### Expected Behaviour
- Allow registration when the plan is in force on the date of fault.
- Reject registration when the fault occurred before cover starts.
- Reject registration when the fault occurred after cover ends.
- Return an appropriate error when registration is rejected.
- Do not save rejected claims.

### Proposed Implementation
- Add an InsurancePlan entity.
- Add a plan reference to the Claim entity.
- Add a dateOfFault field to the Claim entity.
- Store the effective coverage dates for each plan.
- Create a new Flyway migration for the required database changes.
- Validate coverage in ClaimService before saving a claim.

### Open Point
BRD Section 15 identifies an open question about calculating the
correct extended-warranty start date when the supplied plan file
uses the invoice date.

Confirm the calculation with the project contact before using
those dates for imported plans.

### Coverage Validation Status
- BRD R8 confirmed
- Business rule documented
- Implementation pending
- JUnit coverage tests pending

## Example Claim Statuses
- NEW
- IN_REVIEW
- APPROVED
- REJECTED

These are the current example statuses. The complete claim
workflow must follow BRD requirements R11 and R12.

## API Endpoints
- GET /claims
- GET /claims/{id}
- POST /claims
- PATCH /claims/{id}/status?status=IN_REVIEW
- GET /organisations
- POST /organisations
- GET /branches
- POST /branches

## Testing

### Existing Tests
- Run Maven tests
- Verify claim lookup
- Verify invalid status handling
- Verify branch creation
- Verify missing company handling
- Verify duplicate branch rejection

### Required Coverage Tests

#### Test 1 - Cover Is In Force
- Arrange a plan with a known coverage period.
- Set the date of fault within the coverage period.
- Register the claim.
- Confirm that the claim is saved successfully.

#### Test 2 - Cover Is Not In Force
- Arrange a plan with a known coverage period.
- Set the date of fault outside the coverage period.
- Attempt to register the claim.
- Confirm that an error is returned.
- Confirm that the claim is not saved.

### Additional Coverage Tests
- Fault before cover starts
- Fault after cover ends
- Fault on the first covered date
- Fault on the last covered date

Confirm date boundary rules before finalising these tests.

### Run Tests
.\mvnw.cmd test

### Build Application
.\mvnw.cmd clean package

## Remaining BRD Features
- Insurance plan management and loading
- Coverage validation
- Complete claim stage transitions
- Claim history with person and time
- Document handling
- Service partner assignment
- Estimate validation
- Repair or replacement decisions
- Plan claim limits
- Organisation and branch management
- User and role management

## Reference
- SuvidhaAssure BRD v1.0
- Requirement R8 - Claim registration
- Section 11 - Business rules
- Section 15 - Open points