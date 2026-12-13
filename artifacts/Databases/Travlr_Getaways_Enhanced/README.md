
# Travlr Getaways — Enhanced Full Stack Application

## Project Information

- **Developer:** Savannah Pierce
- **Institution:** Southern New Hampshire University
- **Degree:** Bachelor of Science in Computer Science
- **Original Course:** CS 465 – Full Stack Development
- **Enhancement Course:** CS 499 – Computer Science Capstone
- **Enhancement Category:** Databases
- **Career Focus:** Artificial Intelligence and Machine Learning Engineering

## Project Overview

Travlr Getaways is a full stack travel booking application developed using the MEAN stack (MongoDB, Express, Angular, and Node.js). The application provides a customer-facing website for browsing vacation packages and an administrative single-page application (SPA) for managing trip information.

The original application was developed during CS 465. It provided basic database operations, REST API endpoints, and JWT-based authentication for administrative operations.

For my CS 499 capstone, I enhanced the application to demonstrate advanced database design, data integrity, query optimization, statistical reporting, application reliability, and secure database operations.

## Original Artifact

The original application included:

- A MongoDB database for storing vacation packages.
- Mongoose schemas and models.
- Express REST API endpoints.
- A Handlebars customer-facing website.
- An Angular administrative application.
- Trip creation, retrieval, and modification.
- JWT-based authentication.
- User registration and login.

Although the original application was functional, opportunities existed to improve database validation, indexing, query flexibility, statistical reporting, and application reliability.

Original repository:

https://github.com/piercesavannahmarie-png/cs465-fullstack

## CS 499 Enhancements

### 1. Database Schema Redesign

The enhanced Mongoose schema provides stronger validation and more consistent data storage.

Improvements include:

- Converted trip prices from strings to numeric values.
- Normalized trip codes using uppercase conversion and whitespace trimming.
- Enforced unique trip codes through a database index.
- Added required field validation.
- Added maximum field length restrictions.
- Restricted trip codes to letters, numbers, and hyphens.
- Enforced minimum and maximum price values.
- Rejected non-finite numeric prices.
- Added automatic creation and modification timestamps.

A separate database named `travlr_cs499` was created to preserve the original CS 465 database while implementing and testing the enhancements.

### 2. Database Indexing and Query Optimization

Individual and compound indexes were implemented to support common database access patterns.

| Index | Type | Purpose |
|---|---|---|
| `_id_` | Default unique | Document identification |
| `code_1` | Unique | Trip code lookup and duplicate prevention |
| `name_1` | Single-field | Trip name queries |
| `start_1` | Single-field | Date-based queries |
| `perPerson_1` | Single-field | Price filtering and sorting |
| `resort_1_perPerson_1` | Compound | Resort and price queries |
| `start_1_perPerson_1` | Compound | Date and price queries |

Read-only database operations also use Mongoose's `lean()` method to avoid unnecessary document hydration.

Index usage was verified using MongoDB Compass and its Explain Plan functionality.

### 3. Advanced Search and Filtering

The enhanced REST API supports:

- Case-insensitive search by trip name, code, or resort.
- Resort filtering.
- Minimum and maximum price filtering.
- Ascending and descending price sorting.
- Ascending and descending name sorting.
- Ascending and descending date sorting.
- Optional pagination.
- Pagination metadata through HTTP response headers.
- Consistent ordering across paginated results.

These features provide a more flexible foundation for future administrative tools and customer-facing search interfaces.

### 4. Database Aggregation and Statistical Reporting

A new statistical reporting endpoint uses MongoDB aggregation pipelines to calculate:

- Total number of trips.
- Average trip price.
- Minimum trip price.
- Maximum trip price.
- Trip counts grouped by resort.
- Average, minimum, and maximum prices by resort.
- Trip distribution across price ranges.

The aggregation pipeline uses MongoDB operators including:

- `$facet`
- `$group`
- `$project`
- `$sort`
- `$bucket`
- `$round`

These operations allow statistical summaries to be calculated directly within the database instead of transferring all records to the application for processing.

### 5. Security and Input Validation

Security enhancements include:

- Query parameter allowlisting.
- Writable field allowlisting.
- Regular expression escaping.
- Numeric input validation.
- Pagination limits.
- Trip code validation and normalization.
- HTML description sanitization.
- Duplicate trip code handling.
- Validation during database updates.
- Standardized API error responses.
- Protection against exposing internal database errors.
- Environment-based JWT secret configuration.
- JWT secret validation during application startup.

JWT authentication is required for trip creation and modification. Public trip retrieval and statistical reporting remain accessible without authentication.

HTML sanitization preserves approved formatting while removing unsafe HTML elements and attributes.

### 6. Database Connection Reliability

The database connection module was modernized to improve reliability and resource management.

Enhancements include:

- Asynchronous database connection handling.
- Configured connection timeouts.
- Explicit initial connection failure handling.
- Database connection event logging.
- Graceful asynchronous database shutdown.
- Duplicate shutdown protection.
- Reduced exposure of database connection information in logs.

The application terminates with an error when the initial database connection cannot be established.

### 7. Application Integration

Additional Express application improvements include:

- CORS configuration for the Angular administrative application.
- Exposure of pagination metadata headers.
- JSON error responses for unmatched API routes.
- Standardized API error handling.
- Preservation of customer-facing HTML error pages.
- Startup validation of required authentication configuration.

The original customer-facing website and Angular administrative application were preserved and regression tested after these enhancements.

## System Architecture

The application uses a layered architecture that separates presentation, application logic, and database operations.

| Component | Responsibility |
|---|---|
| Angular SPA | Administrative interface |
| Handlebars | Customer-facing website |
| Express | HTTP routing and middleware |
| REST API | Application and database communication |
| Mongoose | Database modeling and validation |
| MongoDB | Persistent data storage |
| Passport | User authentication |
| JSON Web Tokens | Authentication for protected API operations |
| Sanitize HTML | Safe handling of HTML descriptions |

### Application Data Flow

1. A customer or administrative user interacts with the application.
2. The application sends an HTTP request to the Express server.
3. Routing and authentication middleware process the request.
4. The API controller validates the request.
5. Mongoose performs the requested database operation.
6. MongoDB returns the requested data or operation result.
7. The API returns a response to the application.

## Database Schema

### Trips Collection

Database: `travlr_cs499`

Collection: `trips`

| Field | Data Type | Description |
|---|---|---|
| `_id` | ObjectId | MongoDB document identifier |
| `code` | String | Unique normalized trip code |
| `name` | String | Vacation package name |
| `length` | String | Duration of the trip |
| `start` | Date | Trip start date |
| `resort` | String | Resort information |
| `perPerson` | Number | Price per person |
| `image` | String | Trip image filename |
| `description` | String | Sanitized trip description |
| `createdAt` | Date | Document creation timestamp |
| `updatedAt` | Date | Document modification timestamp |

All eight primary trip fields are required. MongoDB and Mongoose manage the document identifier and timestamp fields.

## REST API Documentation

Base URL:

`http://localhost:3000/api`

### Available Endpoints

| Method | Endpoint | Authentication | Description |
|---|---|---|---|
| GET | `/trips` | No | Retrieve trips |
| GET | `/trips/stats` | No | Retrieve statistical summaries |
| GET | `/trips/:tripCode` | No | Retrieve a trip by code |
| POST | `/trips` | JWT | Create a trip |
| PUT | `/trips/:tripCode` | JWT | Update a trip |
| POST | `/register` | No | Register a user |
| POST | `/login` | No | Authenticate a user |

### Supported Query Parameters

| Parameter | Description |
|---|---|
| `search` | Search trip names, codes, and resorts |
| `resort` | Filter trips by resort |
| `minPrice` | Minimum price |
| `maxPrice` | Maximum price |
| `sort` | Select a supported sorting option |
| `page` | Select a page of results |
| `limit` | Set the number of results per page |

Supported sorting options:

- `priceAsc`
- `priceDesc`
- `nameAsc`
- `nameDesc`
- `dateAsc`
- `dateDesc`

Pagination limits are restricted to a maximum of 100 records per page and a maximum page number of 10,000.

### Example API Requests

Retrieve all trips:

    GET /api/trips

Retrieve a specific trip:

    GET /api/trips/GALR210214

Search for trips:

    GET /api/trips?search=Gale

Filter by resort:

    GET /api/trips?resort=Gale

Filter by price range:

    GET /api/trips?minPrice=500&maxPrice=1500

Sort by ascending price:

    GET /api/trips?sort=priceAsc

Retrieve paginated results:

    GET /api/trips?page=1&limit=2

Combine filtering, sorting, and pagination:

    GET /api/trips?minPrice=500&maxPrice=1500&sort=priceAsc&page=1&limit=10

Retrieve statistical reports:

    GET /api/trips/stats

### Pagination Response Headers

- `X-Total-Count`
- `X-Page`
- `X-Limit`
- `X-Total-Pages`

These headers are exposed through CORS so they can be accessed by the Angular application.

### HTTP Response Codes

| Status Code | Description |
|---|---|
| 200 | Successful retrieval or update |
| 201 | Successful trip creation |
| 400 | Invalid input or validation failure |
| 401 | Missing or invalid authentication |
| 404 | Unmatched API endpoint or update target not found |
| 409 | Duplicate trip code |
| 500 | Unexpected server or database error |

For compatibility with the original application, a valid trip code that does not match an existing record returns an empty array with HTTP 200.

## Technologies and Tools

- JavaScript
- TypeScript
- HTML and CSS
- MongoDB
- Mongoose
- Express.js
- Angular
- Node.js
- Handlebars
- Passport
- JSON Web Tokens
- Sanitize HTML
- Dotenv
- MongoDB Compass
- Postman
- Visual Studio Code
- Git and GitHub

## Project Structure

    Travlr_Getaways_Enhanced/
    |
    |-- app_admin/
    |   |-- src/
    |   |-- angular.json
    |   |-- package.json
    |
    |-- app_api/
    |   |-- config/
    |   |-- controllers/
    |   |-- models/
    |   |-- routes/
    |
    |-- app_server/
    |   |-- controllers/
    |   |-- routes/
    |   |-- views/
    |
    |-- bin/
    |-- data/
    |-- public/
    |-- app.js
    |-- package.json
    |-- .gitignore
    |-- README.md

## Installation and Setup

### Prerequisites

- Node.js and npm compatible with the project's dependencies.
- MongoDB Community Server.
- MongoDB Compass (recommended).
- Angular CLI compatible with the administrative application.
- Postman (recommended for API testing).

### 1. Obtain the Source Code

Clone the CS 499 ePortfolio repository or download the enhanced Travlr Getaways project.

Open a terminal in the enhanced project's root directory.

### 2. Install Backend Dependencies

    npm install

### 3. Configure Environment Variables

Create a `.env` file in the root project directory.

Add the following configuration:

    JWT_SECRET=replace_with_a_long_random_secret
    DB_HOST=127.0.0.1

Replace the example JWT secret with a strong, randomly generated secret.

The `.env` file must remain private and must not be committed to GitHub.

The application uses the database name `travlr_cs499`.

### 4. Prepare MongoDB

Start the MongoDB service and connect using MongoDB Compass.

The default local connection address is:

    mongodb://127.0.0.1:27017

Create or select the `travlr_cs499` database.

To reproduce the demonstration dataset, import the original trip data into the `trips` collection and ensure it conforms to the enhanced schema.

Before using an existing dataset:

- Back up the original database.
- Convert string-based trip prices to numeric values.
- Normalize trip codes.
- Resolve duplicate trip codes.
- Verify that all required fields contain valid values.
- Verify the expected indexes after application startup.

The application does not automatically migrate legacy trip data.

Existing user credentials are not included in the public source code. Create a local user account through the registration endpoint when necessary.

### 5. Start the Backend

From the project root, run:

    npm start

A successful database connection displays:

    Mongoose connected to database: travlr_cs499

The customer-facing website is available at:

    http://localhost:3000

The REST API is available at:

    http://localhost:3000/api/trips

### 6. Start the Angular Administrative Application

Open a second terminal and navigate to the `app_admin` directory.

    cd app_admin
    npm install
    npx ng serve

The administrative application is available at:

    http://localhost:4200

The Express backend and Angular administrative application must run simultaneously.

## Testing and Validation

The enhanced application underwent 53 targeted manual regression tests using Postman, MongoDB Compass, browser-based testing, and terminal verification.

### Final Test Results

| Testing Category | Tests Passed | Total Tests |
|---|---:|---:|
| Preliminary application testing | 8 | 8 |
| Read-only API testing | 9 | 9 |
| Input validation testing | 9 | 9 |
| Authentication testing | 3 | 3 |
| Authenticated database operations | 11 | 11 |
| MongoDB Compass testing | 5 | 5 |
| Angular administrative testing | 8 | 8 |
| **Total** | **53** | **53** |

All 53 planned manual regression checks passed.

### Preliminary Application Testing

| ID | Test | Result |
|---|---|---|
| T01 | Database connection | Passed |
| T02 | Graceful database shutdown | Passed |
| T03 | Application restart and reconnection | Passed |
| T04 | Customer website loads | Passed |
| T05 | Travel page loads | Passed |
| T06 | Trip API responds | Passed |
| T07 | Statistics API responds | Passed |
| T08 | Invalid API endpoint returns JSON error | Passed |

### Read-Only API Testing

| ID | Test | Result |
|---|---|---|
| T09 | Retrieve all trips | Passed |
| T10 | Retrieve a specific trip | Passed |
| T11 | Case-insensitive trip code lookup | Passed |
| T12 | Search functionality | Passed |
| T13 | Price range filtering | Passed |
| T14 | Ascending price sorting | Passed |
| T15 | Descending price sorting | Passed |
| T16 | Pagination and response headers | Passed |
| T17 | Statistical aggregation | Passed |

### Input Validation Testing

| ID | Test | Result |
|---|---|---|
| T18 | Negative price rejected | Passed |
| T19 | Non-numeric price rejected | Passed |
| T20 | Invalid price range rejected | Passed |
| T21 | Invalid page number rejected | Passed |
| T22 | Excessive pagination limit rejected | Passed |
| T23 | Invalid sorting option rejected | Passed |
| T24 | Unsupported query parameter rejected | Passed |
| T25 | Invalid trip code rejected | Passed |
| T26 | Object-based query input rejected | Passed |

### Authentication Testing

| ID | Test | Result |
|---|---|---|
| T27 | Unauthenticated POST rejected | Passed |
| T28 | Unauthenticated PUT rejected | Passed |
| T29 | Invalid JWT rejected | Passed |

### Authenticated Database Operations

| ID | Test | Result |
|---|---|---|
| T30 | Successful login and JWT generation | Passed |
| T31 | Authenticated trip creation | Passed |
| T32 | Trip code normalization | Passed |
| T33 | Numeric price storage | Passed |
| T34 | HTML sanitization | Passed |
| T35 | Automatic timestamps | Passed |
| T36 | Duplicate trip prevention | Passed |
| T37 | Authenticated trip update | Passed |
| T38 | Invalid price update rejected | Passed |
| T39 | Data integrity after rejected update | Passed |
| T40 | Required field validation during update | Passed |

### MongoDB Compass Testing

| ID | Test | Result |
|---|---|---|
| T41 | Correct enhanced database selected | Passed |
| T42 | Temporary record and data integrity verified | Passed |
| T43 | All seven expected indexes verified | Passed |
| T44 | No remaining string-based prices | Passed |
| T45 | Indexed query execution verified | Passed |

### Angular Administrative Testing

| ID | Test | Result |
|---|---|---|
| T46 | Angular application loads | Passed |
| T47 | Trip listing displays | Passed |
| T48 | Administrative login | Passed |
| T49 | Edit trip navigation | Passed |
| T50 | Save updated trip | Passed |
| T51 | Database persistence after refresh | Passed |
| T52 | Administrative logout | Passed |
| T53 | API and frontend consistency | Passed |

### Test Data Cleanup

A temporary trip identified by the code `CS499-FINAL-TEST` was used to test database creation, normalization, validation, sanitization, duplicate prevention, and updates.

The temporary record was removed from the enhanced database after testing was completed.

The original CS 465 database was not used for these modification tests.

## Database Query Performance

MongoDB Compass Explain Plan was used to verify index utilization for a trip code lookup.

Query:

    { "code": "GALR210214" }

Observed results:

| Metric | Observed Result |
|---|---|
| Documents returned | 1 |
| Documents examined | 1 |
| Index keys examined | 1 |
| Index used | `code_1` |
| Execution stage | `EXPRESS_IXSCAN` |
| In-memory sorting | None |
| Compass summary execution time | 41 ms |
| Individual execution stage time | 0 ms |

The indexed query examined only one document and one index key to retrieve the matching trip.

These results demonstrate successful index utilization and efficient document examination for the tested query.

The reported execution times represent a single local observation. They do not establish a general performance improvement or production-level benchmark.

Standard indexes may also provide limited benefits for unanchored, case-insensitive regular expression searches. Additional performance testing would be necessary to evaluate larger datasets and more complex queries.

## Course Outcome Alignment

### Course Outcome 1: Collaborative Environments

The application's layered architecture, consistent naming conventions, API documentation, and reproducible setup instructions support collaboration and technical knowledge sharing.

Although this was an individual academic project, the documentation and separation of responsibilities provide a foundation for future collaborative development.

### Course Outcome 2: Professional Communication

The README, API endpoint documentation, database schema descriptions, and testing results communicate technical information to developers and other stakeholders.

The documentation explains both the implemented features and the reasoning behind important design decisions.

### Course Outcome 3: Computing Solutions and Design Trade-Offs

The enhanced application demonstrates the evaluation of database design decisions involving indexing, numeric data storage, pagination, query flexibility, and aggregation.

Trade-offs include the additional storage and write overhead associated with indexes, the scalability limitations of offset-based pagination, and the performance characteristics of regular expression searches.

### Course Outcome 4: Innovative Techniques and Tools

MongoDB aggregation pipelines, compound indexes, asynchronous database operations, Mongoose validation, and Explain Plan analysis were used to implement practical database improvements.

These techniques support data-driven application functionality and demonstrate skills relevant to modern software development and data engineering.

### Course Outcome 5: Security Mindset

Security considerations were incorporated through input validation, field allowlisting, HTML sanitization, JWT authentication, environment-based configuration, duplicate prevention, and controlled error responses.

Regression testing verified that the application rejected the selected invalid and unauthorized requests while preserving valid database records.

## Known Limitations

The enhanced application is an academic demonstration and is not intended to represent a fully production-ready travel booking platform.

Current limitations include:

- Pagination is optional, allowing unpaginated requests to retrieve the complete trip collection.
- Offset-based pagination may become inefficient for large datasets.
- Case-insensitive regular expression searches may not fully benefit from standard indexes.
- Numeric prices use standard Number storage rather than Decimal128 or integer cents.
- Statistical reporting is available through the API but does not have a dedicated analytics dashboard.
- Authentication does not include role-based administrative authorization.
- The API does not provide a trip deletion endpoint.
- CORS configuration is designed for local development.
- Regression testing was manual and did not constitute a comprehensive security audit.
- Query performance testing used a small local dataset.
- Production deployment, load testing, and dependency security auditing were outside the scope of this enhancement.

## Future Improvements

Potential future enhancements include:

- Role-based access control.
- Automated API integration testing.
- Continuous integration and deployment pipelines.
- Dedicated administrative analytics dashboards.
- Cursor-based pagination.
- Advanced search indexing.
- Database monitoring and performance benchmarking.
- Production-ready security configuration.
- Automated database migration tools.
- More precise currency storage.
- Cloud-based database deployment.

Future artificial intelligence and machine learning opportunities include:

- Personalized travel recommendations.
- Vacation package demand forecasting.
- Customer preference analysis.
- Price prediction.
- Anomaly detection in travel package data.

These AI and machine learning features are proposed future improvements and are not implemented in the current application.

## Professional Reflection

Enhancing Travlr Getaways strengthened my understanding of database architecture, data integrity, application security, and the relationship between database design and application performance.

The project demonstrated that a functional database application requires more than basic data storage and retrieval. Reliable systems must also account for validation, efficient queries, error handling, security, maintainability, and future scalability.

The experience also reinforced the importance of testing database changes across multiple application layers. Postman, MongoDB Compass, and browser-based testing allowed me to verify both individual database operations and their integration with the complete application.

These skills support my professional goal of pursuing artificial intelligence and machine learning engineering. Reliable, structured, and validated data is essential for developing effective analytical systems and machine learning models.

## AI Use Acknowledgment

Generative artificial intelligence, specifically ChatGPT, was used as a supporting tool throughout the enhancement process.

AI assistance included:

- Reviewing existing source code.
- Exploring database design improvements.
- Developing and refining validation logic.
- Troubleshooting implementation issues.
- Planning regression tests.
- Reviewing security considerations.
- Organizing technical documentation.

I reviewed the suggested changes, implemented the enhancements in my development environment, and performed manual testing to verify application behavior.

AI-generated suggestions were evaluated for compatibility, accuracy, and relevance to the project requirements.

## Author

Savannah Pierce

Bachelor of Science in Computer Science

Southern New Hampshire University

Career Focus: Artificial Intelligence and Machine Learning Engineering

### Professional ePortfolio

https://piercesavannahmarie-png.github.io/CS499-ePortfolio/

### GitHub

https://github.com/piercesavannahmarie-png
