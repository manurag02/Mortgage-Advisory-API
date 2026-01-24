# Mortgage Advisory API

A Spring Boot application for mortgage interest rates and mortgage eligibility assessment, built with Test-Driven Development (TDD) approach.

## Overview

This application provides mortgage advisory services through REST API endpoints:
- **POST /api/mortgage-check** - Assess mortgage eligibility and calculate monthly costs
- **GET /api/applications/{applicationId}** - Retrieve application status
- **GET /api/mortgage-rates** - Retrieve all available mortgage rates

## Project Structure

```
mortgage-advisory/
├── src/
│   ├── main/
│   │   ├── java/com/mortgage/app/
│   │   │   ├── MortgageApplication.java          # Main Spring Boot application
│   │   │   ├── config/
│   │   │   │   └── MortgageRateDataInitializer.java  # Data initialization on startup
│   │   │   ├── controller/
│   │   │   │   └── MortgageCheckController.java  # Mortgage advisory endpoints
│   │   │   ├── dto/
│   │   │   │   ├── MortgageCheckRequest.java     # Request DTO for mortgage check
│   │   │   │   ├── MortgageCheckResponse.java    # Response DTO for mortgage check
│   │   │   │   └── MortgageRateResponse.java     # Response DTO for mortgage rates
│   │   │   ├── entity/
│   │   │   │   ├── MortgageApplication.java      # JPA entity for applications
│   │   │   │   └── MortgageRate.java             # JPA entity for rates
│   │   │   ├── exception/
│   │   │   │   ├── ApplicationNotFoundException.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── NoRatesAvailableException.java
│   │   │   │   └── TooManyApplicationsException.java
│   │   │   ├── repository/
│   │   │   │   ├── MortgageApplicationRepository.java
│   │   │   │   └── MortgageRateRepository.java
│   │   │   └── service/
│   │   │       ├── ApplicationNumberGenerator.java
│   │   │       ├── MortgageCheckService.java
│   │   │       └── MortgageCheckServiceImpl.java
│   │   └── resources/
│   │       ├── application.yml                   # Main configuration
│   │       └── db/migration/
│   │           ├── V1__Create_mortgage_rates_table.sql
│   │           └── V2__Create_mortgage_applications_table.sql
│   └── test/
│       ├── java/com/mortgage/app/
│       │   ├── controller/                       # Controller unit tests
│       │   ├── service/                          # Service unit tests
│       │   └── integration/                      # Integration tests
│       └── resources/
│           └── application-test.yml              # Test configuration
├── pom.xml                                       # Maven dependencies
└── README.md
```

## Data Models

### MortgageRate Entity
- `lenderName` (String) - Name of the lending institution
- `maturityPeriod` (Integer) - Loan maturity period in years
- `interestRate` (BigDecimal) - Annual interest rate as percentage
- `annualPercentageRate` (BigDecimal) - APR including fees
- `minCreditScore` (Integer) - Minimum credit score required
- `lastUpdate` (LocalDateTime) - When the rate was last updated

### MortgageCheckRequest DTO
- `email` (String) - Applicant's email address
- `income` (BigDecimal) - Applicant's annual income
- `loanAmount` (BigDecimal) - Requested loan amount
- `homeValue` (BigDecimal) - Estimated home/property value

### MortgageCheckResponse DTO
- `applicationId` (String) - Unique application identifier
- `isFeasible` (Boolean) - Whether the mortgage is feasible
- `monthlyCosts` (BigDecimal) - Calculated monthly mortgage payment

## Key Features

### 1. Mortgage Eligibility Assessment
- Evaluates loan-to-value ratio and debt-to-income ratio
- Applies business rules for mortgage approval
- Generates unique application IDs
- Rate limiting (max 3 applications per day per email)

### 2. TDD Approach Structure
- **Unit Tests**: Individual component testing (controllers, services)
- **Integration Tests**: End-to-end API testing with Testcontainers
- **Test Structure**: Following TDD principles with tests written before implementation

### 3. Production-Ready Features
- **Validation**: Input validation using Bean Validation annotations
- **Exception Handling**: Global exception handling with proper HTTP status codes
- **Caching**: Caffeine caching for performance optimization
- **Documentation**: OpenAPI/Swagger documentation
- **Monitoring**: Spring Boot Actuator for health checks and metrics
- **Database**: PostgreSQL with Flyway migrations
- **Logging**: Structured logging with different levels

### 4. API Endpoints

#### POST /api/mortgage-check
Assesses mortgage eligibility and calculates monthly payment:
```json
// Request
{
  "email": "applicant@example.com",
  "income": 75000.00,
  "loanAmount": 300000.00,
  "homeValue": 350000.00
}

// Response
{
  "applicationId": "MTG2601221234",
  "isFeasible": true,
  "monthlyCosts": 1432.25
}
```

#### GET /api/applications/{applicationId}
Retrieve application status:
```json
// Response
{
  "applicationId": "MTG2601221234",
  "isFeasible": true,
  "monthlyCosts": 1432.25
}
```

#### GET /api/mortgage-rates
Retrieve all available mortgage rates, ordered by latest update:
```json
// Response
[
  {
    "maturityPeriod": 10,
    "interestRate": 3.5,
    "lastUpdate": "2026-01-23T10:30:00"
  },
  {
    "maturityPeriod": 15,
    "interestRate": 4.0,
    "lastUpdate": "2026-01-23T09:45:00"
  }
  // ... more rates ...
]
```

## Business Logic

### Mortgage Eligibility Assessment
- **Loan-to-Value Ratio**: loanAmount / homeValue should be ≤ 95%
- **Debt-to-Income Ratio**: Monthly payment should be ≤ 43% of monthly income
- **Monthly Payment Calculation**: Standard amortization formula (6.5% APR, 30 years)
- **Rate Limiting**: Maximum 3 applications per day per email address

### Application ID Generation
- Format: MTG + YYMMDD + 4-digit random number
- Ensures uniqueness in database

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.1**
- **Spring Data JPA**
- **PostgreSQL** (Production)
- **H2** (Testing)
- **Flyway** (Database migrations)
- **JUnit 5** (Testing framework)
- **Testcontainers** (Integration testing)
- **Caffeine** (Caching)
- **OpenAPI 3** (API documentation)
- **Lombok** (Boilerplate code reduction)
- **Maven** (Build tool)

## Setup Instructions

### 1. Prerequisites
- Java 17
- Maven
- Docker (for running PostgreSQL locally)

### 2. Start PostgreSQL with Docker
Create a `docker-compose.yml` file in the project root with the following content:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16
    container_name: mortgage_postgres
    environment:
      POSTGRES_DB: mortgagedb
      POSTGRES_USER: mortgage_user
      POSTGRES_PASSWORD: mortgage_pass
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
volumes:
  pgdata:
```

Start the database:
```sh
docker-compose up -d
```

### 3. Configure Spring Boot for PostgreSQL
Ensure your `application.yml` contains the following profile for PostgreSQL:

```yaml
spring:
  config:
    activate:
      on-profile: postgres
  datasource:
    url: jdbc:postgresql://localhost:5432/mortgagedb
    username: mortgage_user
    password: mortgage_pass
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  flyway:
    enabled: true
    locations: classpath:db/migration
```

Activate the profile by setting the environment variable:
```sh
export SPRING_PROFILES_ACTIVE=postgres
```

### 4. Run the Application
```sh
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

### 5. Run Tests
```sh
mvn test
```

### 6. API Documentation
Once running, visit: http://localhost:8080/swagger-ui.html

## Implementation Notes

This project provides:
1. **Clear Separation of Concerns**: Controllers, Services, Repositories, DTOs
2. **Complete Implementation**: Fully functional mortgage eligibility assessment
3. **Production-Ready Setup**: Exception handling, validation, monitoring
4. **Database Design**: Proper schema with migrations
5. **Comprehensive Testing**: Unit and integration tests with real implementations

The Mortgage Advisory API is a focused, clean implementation that demonstrates:
- Professional Spring Boot application structure
- Proper business logic implementation
- Complete test coverage with meaningful test cases
- Real-world mortgage assessment functionality

All code is production-ready and follows Spring Boot best practices.
