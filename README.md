# ClaimFlow

ClaimFlow is a Spring Boot backend for managing insurance claims.

## Technologies

- Java 21
- Spring Boot
- PostgreSQL
- Spring Data JPA
- Flyway
- Maven
- JUnit 5

## Features

- Create claims
- List claims
- Find a claim by ID
- Update claim status
- Record claim status history
- Create and list organisations
- Create and list branches
- Validate insurance coverage on the date of fault
- Reject claims when cover is not in force
- Reject duplicate claim numbers

## Insurance Coverage Validation (BRD R8)

A claim can be registered only when the associated insurance plan
is in force on the date of fault.

### Behaviour

- Valid coverage allows claim registration.
- A fault before coverage starts is rejected.
- A fault after coverage ends is rejected.
- Rejected claims are not saved.
- The current implementation treats both coverage boundary dates
  as inclusive.

### Required Claim Fields

- companyId
- claimNumber
- customerName
- planId
- dateOfFault

### Example Claim Request

```json
{
  "companyId": 1,
  "claimNumber": "CLM100",
  "customerName": "Test Customer",
  "planId": 10,
  "dateOfFault": "2026-06-15"
}
```

The company and plan must exist in the database, and the fault
date must fall within the plan's effective coverage period.

## Setup

1. Install Java 21 and PostgreSQL.
2. Create a PostgreSQL database named `claimflow`.
3. Configure the database connection in `application.properties`
   or through your local environment settings.
4. Start the application. Flyway runs the database migrations.

## Run Tests

```powershell
.\mvnw.cmd test
```

Look for `BUILD SUCCESS`.

### Coverage Tests

`ClaimCoverageTests` verifies that

- A claim is registered when cover is in force.
- A claim is rejected when cover is not in force.
- A rejected claim is not saved.

The application context test currently requires a working
PostgreSQL connection.

## Start Application

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs on port 8080 by default.

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/claims` | List claims |
| GET | `/claims/{id}` | Find a claim |
| POST | `/claims` | Create a claim |
| PATCH | `/claims/{id}/status?status=IN_REVIEW` | Update status |
| GET | `/organisations` | List organisations |
| POST | `/organisations` | Create an organisation |
| GET | `/branches` | List branches |
| POST | `/branches` | Create a branch |

## Database Migrations

Flyway manages database migrations.

Migration V7 adds insurance plans, a plan reference to claims,
and the date of fault.

Existing claims may have no plan or fault date. New registrations
require both fields.

## Build

```powershell
.\mvnw.cmd clean package
```

The generated JAR is in the `target` folder.

## Run the JAR

```powershell
java -jar .\target\claimflow-0.0.1-SNAPSHOT.jar
```

## Documentation

- `Design.md` describes the project design and business rules.
- BRD R8 defines the claim coverage requirement.
- Extended-warranty effective dates require confirmation of the
  calculation discussed in BRD Section 15.

## Current Scope

The backend includes the claim, organisation and branch APIs
and the R8 coverage validation.

Other BRD requirements remain to be implemented.