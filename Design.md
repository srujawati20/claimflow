\# ClaimFlow Design



\## Project Goal

ClaimFlow is a Spring Boot backend for managing insurance claims.



\## Technology

\- Java 21

\- Spring Boot

\- PostgreSQL

\- Spring Data JPA

\- Flyway

\- Maven



\## Application Structure

\- Controller: Handles API requests

\- Service: Handles claim operations

\- Repository: Reads and saves database records

\- Entity: Represents database tables



\## Database Tables

\- organisation

\- branch

\- app\_user

\- role

\- claim

\- claim\_stage\_history



\## Claim Features

\- Create a claim

\- List claims

\- Find a claim by ID

\- Update claim status

\- Record status changes

\- Validate required claim details

\- Reject duplicate claim numbers

\- Check that the company exists



\## Example Claim Statuses

\- NEW

\- IN\_REVIEW

\- APPROVED

\- REJECTED



\## API Endpoints

\- GET /claims

\- GET /claims/{id}

\- POST /claims

\- PATCH /claims/{id}/status?status=IN\_REVIEW



\## Testing

\- Run Maven tests

\- Verify claim creation

\- Verify status changes

\- Verify status history

\- Verify duplicate rejection



\## Future Features

\- Organisation management

\- Branch management

\- User management

\- Role management

