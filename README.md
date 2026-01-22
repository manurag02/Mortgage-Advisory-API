# Mortgage Advisory API

A Spring Boot application for mortgage interest rates and mortgage eligibility assessment, built with Test-Driven Development (TDD) approach.

## Overview

This application provides mortgage advisory services through REST API endpoints:
- **POST /api/mortgage-check** - Assess mortgage eligibility and calculate monthly costs
- **GET /api/applications/{applicationId}** - Retrieve application status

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

## Getting Started

### Prerequisites
- Java 17
- PostgreSQL
- Maven

### Running the Application
```bash
# Clone the repository
git clone <repository-url>
cd mortgage-advisory

# Start PostgreSQL database
# Update application.yml with your database credentials

# Run the application
mvn spring-boot:run
```

### Running Tests
```bash
# Run all tests
mvn test

# Run with coverage report
mvn clean test jacoco:report
```

### API Documentation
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
