\# ClaimFlow



ClaimFlow is a Spring Boot backend for managing insurance claims.



\## Technologies

\- Java 21

\- Spring Boot

\- PostgreSQL

\- Spring Data JPA

\- Flyway

\- Maven



\## Features

\- Create claims

\- List claims

\- Find a claim by ID

\- Update claim status

\- Record claim status history



\## Setup



1\. Install Java 21 and PostgreSQL.

2\. Create a PostgreSQL database named claimflow.

3\. Configure the database connection in application.properties.

4\. Start the application. Flyway runs the database migrations.



\## Run tests



```powershell

.\\mvnw.cmd test

```



\## Start application



```powershell

.\\mvnw.cmd spring-boot:run

```



\## API endpoints



| Method | Endpoint | Purpose |

|---|---|---|

| GET | /claims | List claims |

| GET | /claims/{id} | Find a claim |

| POST | /claims | Create a claim |

| PATCH | /claims/{id}/status?status=IN\_REVIEW | Update status |



\## Build



```powershell

.\\mvnw.cmd clean package

```

## Organisation API
- GET /organisations
- POST /organisations

## Branch API
- GET /branches
- POST /branches

The generated JAR is in the target folder.

