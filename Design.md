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

## Application Structure
- Controller: Handles API requests
- Service: Handles claim operations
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

## Business Rule - Insurance Coverage Validation
A claim can be registered only if the insurance plan is in force on the date of fault.

## Expected Behaviour
- Allow registration when cover is in force on the date of fault.
- Reject registration when the date of fault is before cover starts.
- Reject registration when the date of fault is after cover ends.

## Coverage Validation Status
Implementation pending. Confirm the rule against BRD requirement R8.

## Example Claim Statuses
- NEW
- IN_REVIEW
- APPROVED
- REJECTED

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
- Run Maven tests
- Verify claim creation
- Verify status changes
- Verify status history
- Verify duplicate rejection
- Test successful registration when cover is in force
- Test rejection when cover is not in force

## Future Features
- User management
- Role management