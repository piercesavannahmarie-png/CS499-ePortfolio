# Travlr Getaways - Enhanced Database Setup

## Project Information

- Developer: Savannah Pierce
- Course: CS 499 - Computer Science Capstone
- Milestone: Milestone Four - Enhancement Three
- Category: Databases
- Original Artifact: CS 465 - Full Stack Development

## 1. Project Overview

This enhanced version of Travlr Getaways builds upon the original MEAN stack application developed in CS 465.

The enhancement focuses on database design, data integrity, query efficiency, statistical reporting, scalability, security, and application reliability.

The original database was preserved, and a separate database named `travlr_cs499` was created for the capstone enhancement.

## 2. Required Software

The following software is required or recommended to run and test the application:

- Node.js and npm
- MongoDB Community Server
- MongoDB Compass
- Angular CLI
- Visual Studio Code (recommended)
- Postman (recommended)

Node.js and Angular CLI versions must be compatible with the project's dependencies.

## 3. Install Project Dependencies

Open a terminal in the enhanced project's root directory and run:

```powershell
npm install
```

Next, install the Angular administrative application dependencies:

```powershell
cd app_admin
npm install
cd ..
```

The enhanced application includes the sanitize-html dependency for HTML sanitization. This dependency is included in the root package.json file.

Installed dependencies are not included in the public repository and must be installed locally.

## 4. Configure Environment Variables

Copy `.env.example` to `.env` in the root project directory.

Generate a private random secret locally using:

```powershell
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

Use the generated value only in your private `.env` file.

The environment configuration should contain the following variables:

```env
DB_HOST=127.0.0.1
JWT_SECRET=REPLACE_WITH_YOUR_OWN_SECURE_RANDOM_SECRET
```

Replace the JWT_SECRET placeholder with the securely generated secret before running the application.

The application validates that the JWT secret is present during startup.

The `.env` file must not be committed to GitHub or distributed with authentication secrets.

The `.env.example` file is provided as a safe configuration template and does not contain actual credentials.

## 5. Create the Enhanced Database

1. Start the MongoDB service.
2. Open MongoDB Compass.
3. Connect using:

   mongodb://127.0.0.1:27017

4. Create a database named `travlr_cs499`.
5. Create a collection named `trips`.
6. Open the trips collection.
7. Select Add Data and Import JSON or CSV File.
8. Import `data/trips.json` into the empty trips collection.

The public sample file contains three trips with numeric prices and normalized trip codes.

The sample dataset is not a complete export of the developer's local testing database. Private database backups and user records are intentionally excluded from the public repository.

Do not import the sample file again into a populated collection.

### Convert Sample Dates

Open the MongoDB shell within MongoDB Compass.

Select the enhanced database:

```javascript
use travlr_cs499
```

Convert imported ISO date strings to BSON Date values:

```javascript
db.trips.updateMany(
    { start: { $type: "string" } },
    [
        {
            $set: {
                start: { $toDate: "$start" }
            }
        }
    ]
)
```

### Initialize Sample Timestamps

Initialize missing creation timestamps:

```javascript
db.trips.updateMany(
    { createdAt: { $exists: false } },
    [
        {
            $set: {
                createdAt: "$$NOW"
            }
        }
    ]
)
```

Initialize missing modification timestamps:

```javascript
db.trips.updateMany(
    { updatedAt: { $exists: false } },
    [
        {
            $set: {
                updatedAt: "$$NOW"
            }
        }
    ]
)
```

These timestamps represent the initialization of the sample records rather than their historical creation dates.

Run these commands only against the newly created sample database.

Direct MongoDB imports bypass Mongoose validation, automatic timestamp generation, and application-level HTML sanitization. Use only reviewed sample data that conforms to the enhanced schema.

### Verify Sample Data

Verify the number of imported trips:

```javascript
db.trips.countDocuments({})
```

Expected result for a fresh sample database:

```text
3
```

Verify that all prices are numeric:

```javascript
db.trips.countDocuments({
    perPerson: {
        $not: {
            $type: "number"
        }
    }
})
```

Expected result:

```text
0
```

Verify that all start dates use the BSON Date type:

```javascript
db.trips.countDocuments({
    start: {
        $not: {
            $type: "date"
        }
    }
})
```

Expected result:

```text
0
```

The original `travlr` database is not modified during this process.

## 6. Migrate Existing Database Records

This section documents the original legacy-data migration performed during the CS 499 enhancement.

Skip this section when using the updated public sample dataset.

For existing legacy records, create a private backup before performing any migration. Inspect required fields, trip codes, dates, price boundaries, and descriptions before modifying records.

Perform the migration before starting the enhanced Express server.

Open the MongoDB shell within MongoDB Compass.

Select the enhanced database:

```javascript
use travlr_cs499
```

Confirm the selected database:

```javascript
db.getName()
```

Expected result:

```text
travlr_cs499
```

### Check for Duplicate Normalized Trip Codes

```javascript
db.trips.aggregate([
    {
        $group: {
            _id: {
                $toUpper: {
                    $trim: {
                        input: "$code"
                    }
                }
            },
            count: { $sum: 1 }
        }
    },
    {
        $match: {
            count: { $gt: 1 }
        }
    }
])
```

An empty result indicates that no duplicate normalized trip codes were detected.

### Check for Invalid Price Conversions

```javascript
db.trips.aggregate([
    {
        $project: {
            code: 1,
            convertedPrice: {
                $convert: {
                    input: "$perPerson",
                    to: "double",
                    onError: null,
                    onNull: null
                }
            }
        }
    },
    {
        $match: {
            convertedPrice: null
        }
    }
])
```

Resolve duplicate codes and invalid prices before proceeding.

Also verify that all prices are finite and within the permitted range of 0 to 1,000,000.

These preliminary checks do not replace complete schema validation.

### Convert Prices and Normalize Trip Codes

```javascript
db.trips.updateMany(
    {},
    [
        {
            $set: {
                perPerson: {
                    $toDouble: "$perPerson"
                },
                code: {
                    $toUpper: {
                        $trim: {
                            input: "$code"
                        }
                    }
                }
            }
        }
    ]
)
```

### Verify Numeric Price Storage

```javascript
db.trips.countDocuments({
    perPerson: {
        $not: {
            $type: "number"
        }
    }
})
```

Expected result:

```text
0
```

Verify that no string-based prices remain:

```javascript
db.trips.countDocuments({
    perPerson: {
        $type: "string"
    }
})
```

Expected result:

```text
0
```

Legacy records should also be reviewed for valid BSON dates, required fields, field length restrictions, valid trip code formats, and safe HTML descriptions.

Historical records may not contain creation and modification timestamps.

The application does not automatically migrate existing database records.

## 7. Configure Database Indexes

The enhanced Mongoose schema defines individual and compound indexes to support database queries and data integrity.

Confirm that the selected database is `travlr_cs499` before creating or modifying indexes.

### Inspect Existing Indexes

```javascript
db.trips.getIndexes()
```

If a non-unique code_1 index already exists, inspect the index and remove it before creating the unique replacement.

Only if code_1 exists and is not unique, run:

```javascript
db.trips.dropIndex("code_1")
```

Do not remove an existing unique code index.

### Create the Unique Trip Code Index

After resolving any duplicate trip codes, run:

```javascript
db.trips.createIndex(
    { code: 1 },
    { unique: true }
)
```

The unique index prevents duplicate trip codes from being stored in the database.

### Create the Remaining Indexes

```javascript
db.trips.createIndex({ name: 1 })

db.trips.createIndex({ start: 1 })

db.trips.createIndex({ perPerson: 1 })

db.trips.createIndex({
    resort: 1,
    perPerson: 1
})

db.trips.createIndex({
    start: 1,
    perPerson: 1
})
```

### Verify the Indexes

```javascript
db.trips.getIndexes()
```

Expected indexes:

| Index | Purpose |
| --- | --- |
| _id_ | Default document identifier |
| code_1 | Unique trip code lookup |
| name_1 | Trip name queries |
| start_1 | Date-based queries |
| perPerson_1 | Price filtering and sorting |
| resort_1_perPerson_1 | Resort and price queries |
| start_1_perPerson_1 | Date and price queries |

Seven indexes are expected, including the default MongoDB document identifier index.

Indexes can improve selected query operations but also introduce storage requirements and additional overhead during database writes.

## 8. Start the Express Application

Open a terminal in the project's root directory.

Run:

```powershell
npm start
```

The Express application should connect to:

```text
mongodb://127.0.0.1/travlr_cs499
```

A successful connection should display:

```text
Mongoose connected to database: travlr_cs499
```

The customer-facing website is available at:

```text
http://localhost:3000
```

The Travel page is available at:

```text
http://localhost:3000/travel
```

The trip API is available at:

```text
http://localhost:3000/api/trips
```

The statistical reporting API is available at:

```text
http://localhost:3000/api/trips/stats
```

### Database Connection Reliability

The enhanced database connection module includes:

- Asynchronous database connection handling.
- Configured connection timeouts.
- Initial connection failure handling.
- Database connection event logging.
- Graceful asynchronous shutdown.
- Duplicate shutdown protection.

To stop the Express application, press Ctrl+C in the terminal.

A successful graceful shutdown should display:

```text
Mongoose disconnected
Mongoose disconnected through application termination
```

Restart the application using `npm start` when necessary.

## 9. Start the Angular Administrative Application

Open a separate terminal.

Navigate to the app_admin directory:

```powershell
cd app_admin
```

Start the Angular development server:

```powershell
npx ng serve
```

The administrative application is available at:

```text
http://localhost:4200
```

Both the Express and Angular servers must remain running when testing the administrative application.

The Express application includes CORS configuration that permits requests from the local Angular development server.

## 10. Register a Local Test Account

The original user collection and private database backups are not included in the public repository.

A new local test account must be registered.

Using Postman, create a POST request to:

```text
http://localhost:3000/api/register
```

Select Body, raw, and JSON.

Provide the following fields using your own test credentials:

```json
{
    "name": "Local Test User",
    "email": "test@example.com",
    "password": "REPLACE_WITH_YOUR_OWN_TEST_PASSWORD"
}
```

Replace the example password with a private test password before sending the request.

The application should create the user record in the enhanced database and return an authentication token.

Use the newly registered credentials to log into the Angular administrative application.

Authentication tokens, actual passwords, and private user records should not be included in the project repository or submission.

### Authenticate Through the API

To authenticate using Postman, create a POST request to:

```text
http://localhost:3000/api/login
```

Provide the registered email address and password:

```json
{
    "email": "test@example.com",
    "password": "REPLACE_WITH_YOUR_OWN_TEST_PASSWORD"
}
```

A successful login returns a JWT.

For protected API requests, select Authorization in Postman, choose Bearer Token, and enter the returned JWT.

The application requires valid authentication for trip creation and modification.

The current application does not distinguish between authenticated administrative roles. Registration and authentication are intended for local academic demonstration purposes.

## 11. Enhanced API Endpoints

Base URL:

```text
http://localhost:3000/api
```

### Retrieve All Trips

```text
GET /api/trips
```

### Search Trips

```text
GET /api/trips?search=reef
```

Searches trip names, trip codes, and resort names.

### Filter by Resort

```text
GET /api/trips?resort=Emerald
```

### Filter by Price Range

```text
GET /api/trips?minPrice=500&maxPrice=1000
```

### Sort Trips by Price

```text
GET /api/trips?sort=priceAsc
```

Supported sorting options:

- priceAsc
- priceDesc
- nameAsc
- nameDesc
- dateAsc
- dateDesc

### Paginate Results

```text
GET /api/trips?page=1&limit=2
```

Pagination metadata is returned through the following headers:

- X-Total-Count
- X-Page
- X-Limit
- X-Total-Pages

The maximum pagination limit is 100 records per page.

The maximum permitted page number is 10,000.

Pagination metadata headers are exposed through CORS for use by the Angular application.

### Combine Query Parameters

```text
GET /api/trips?minPrice=500&maxPrice=1500&sort=priceAsc&page=1&limit=10
```

Supported query parameters can be combined to retrieve more specific results.

Unsupported query parameters are rejected.

### Retrieve Trip Statistics

```text
GET /api/trips/stats
```

Returns:

- Total number of trips.
- Average trip price.
- Minimum trip price.
- Maximum trip price.
- Resort-specific statistics.
- Price range distributions.

The endpoint uses MongoDB aggregation pipelines to perform statistical calculations directly within the database.

### Retrieve a Specific Trip

```text
GET /api/trips/GALR210214
```

Trip codes are normalized before lookup.

A valid trip code that does not match an existing record returns an empty array with HTTP status 200 to preserve compatibility with the original application.

### Create a Trip

```text
POST /api/trips
```

Requires a valid JWT Bearer Token.

### Update a Trip

```text
PUT /api/trips/:tripCode
```

Requires a valid JWT Bearer Token.

### HTTP Response Codes

| Status Code | Description |
| --- | --- |
| 200 | Successful retrieval or update |
| 201 | Successful trip creation |
| 400 | Invalid input or validation failure |
| 401 | Missing or invalid authentication |
| 404 | Unmatched API endpoint or update target not found |
| 409 | Duplicate trip code |
| 500 | Unexpected server or database error |

The application returns standardized JSON error responses for API errors.

The customer-facing website continues to use HTML error pages.

## 12. Database Schema Enhancements

The enhanced trip schema includes:

| Field | Data Type | Purpose |
| --- | --- | --- |
| _id | ObjectId | MongoDB document identifier |
| code | String | Unique normalized trip identifier |
| name | String | Trip name |
| length | String | Trip duration |
| start | Date | Trip start date |
| resort | String | Resort information |
| perPerson | Number | Numeric price per person |
| image | String | Trip image filename |
| description | String | Sanitized trip description |
| createdAt | Date | Record creation timestamp |
| updatedAt | Date | Record modification timestamp |

All eight primary trip fields are required.

Automatic timestamps apply to newly created records and subsequent updates through Mongoose.

Historical records imported from the original database may not contain both timestamps.

### Validation Requirements

| Field | Validation |
| --- | --- |
| code | Required, unique, uppercase, trimmed, maximum 30 characters |
| name | Required, trimmed, maximum 150 characters |
| length | Required, trimmed, maximum 100 characters |
| start | Required, valid date |
| resort | Required, trimmed, maximum 200 characters |
| perPerson | Required, finite number between 0 and 1,000,000 |
| image | Required, trimmed, maximum 255 characters |
| description | Required, maximum 10,000 characters |

Trip codes are restricted to letters, numbers, and hyphens.

HTML descriptions submitted through the API are sanitized before storage.

The enhanced schema improves data consistency and supports more reliable numerical comparisons, sorting, and statistical calculations.

## 13. Database Performance Testing

MongoDB's explain() functionality was used to compare an indexed query against a full collection scan.

### Indexed Query

```javascript
db.trips.find({
    code: "GALR210214"
})
.hint("code_1")
.explain("executionStats")
```

### Collection Scan Query

```javascript
db.trips.find({
    code: "GALR210214"
})
.hint({ $natural: 1 })
.explain("executionStats")
```

### Original Enhancement Results

| Metric | Indexed | Collection Scan |
| --- | --- | --- |
| Documents returned | 1 | 1 |
| Documents examined | 1 | 5 |
| Index keys examined | 1 | 0 |
| Execution time | 47 ms | 39 ms |
| Execution stage | IXSCAN / FETCH | COLLSCAN |

The indexed query demonstrated an 80% reduction in the number of documents examined.

The indexed query did not demonstrate faster execution time during this test.

The small dataset and execution overhead limit the usefulness of timing comparisons.

### Final Regression Performance Verification

During final regression testing, MongoDB Compass Explain Plan was used to verify that the trip code index continued to function correctly.

Query:

```javascript
{ "code": "GALR210214" }
```

Observed results:

| Metric | Final Observed Result |
| --- | --- |
| Documents returned | 1 |
| Documents examined | 1 |
| Index keys examined | 1 |
| Index used | code_1 |
| Execution stage | EXPRESS_IXSCAN |
| In-memory sorting | None |
| Compass summary execution time | 41 ms |
| Individual execution stage time | 0 ms |

The final indexed query examined one document and one index key to retrieve the matching record.

These results confirm successful index utilization for the tested query.

The recorded execution times represent individual local observations rather than comprehensive production performance benchmarks.

Temporary test records were removed after testing.

The public sample dataset contains three trips and differs from the developer's local testing dataset. Subsequent performance measurements may therefore differ.

Additional testing with larger datasets would be necessary to evaluate scalability and the effectiveness of individual and compound indexes.

## 14. Security Enhancements

The enhanced application includes:

- JWT-protected trip creation and update operations.
- Query parameter allowlisting.
- Regular expression escaping.
- Numeric price validation.
- Pagination limits.
- Writable field restrictions.
- Trip code normalization and validation.
- Duplicate trip code prevention.
- Validation during database updates.
- Standardized API error responses.
- Generic responses for unexpected internal errors.
- HTML sanitization before database storage.
- HTML sanitization before customer-facing rendering.
- Environment-based JWT secret configuration.
- Startup validation of required authentication configuration.

HTML sanitization uses the sanitize-html library to remove unsafe HTML elements and attributes while preserving basic description formatting.

This defense-in-depth approach mitigates the potential stored cross-site scripting vulnerability associated with rendering unescaped HTML descriptions.

The original customer-facing website and Angular administrative application remain compatible with the enhanced API.

### Security Considerations for Public Distribution

The following files and information are intentionally excluded from the public repository:

- Actual .env files.
- Private JWT secrets.
- Authentication tokens.
- Private database backups.
- User account exports.
- Actual login credentials.
- Private keys and certificates.
- Installed dependencies.
- Generated Angular cache and build files.

The .gitignore file contains exclusion rules to reduce the risk of accidentally committing sensitive or unnecessary files.

The .env.example file provides configuration guidance without exposing private credentials.

The current application is intended for local academic demonstration and is not configured for production deployment.

## 15. Testing Summary

The enhanced application underwent 53 targeted manual regression tests using Postman, MongoDB Compass, browser-based testing, and terminal verification.

### Final Regression Results

| Testing Category | Tests Passed | Total Tests |
| --- | ---: | ---: |
| Preliminary application testing | 8 | 8 |
| Read-only API testing | 9 | 9 |
| Input validation testing | 9 | 9 |
| Authentication testing | 3 | 3 |
| Authenticated database operations | 11 | 11 |
| MongoDB Compass testing | 5 | 5 |
| Angular administrative testing | 8 | 8 |
| Total | 53 | 53 |

All 53 planned manual regression checks passed in the developer's local environment.

### Verified Functionality

The following functionality was successfully tested during the enhancement process:

- Database connection.
- Graceful database shutdown.
- Application restart and reconnection.
- Customer-facing website compatibility.
- Travel page compatibility.
- Trip retrieval.
- Advanced searching.
- Resort filtering.
- Price range filtering.
- Sorting.
- Pagination.
- Pagination response headers.
- Aggregation pipelines.
- Invalid query parameter rejection.
- Unsafe query structure rejection.
- Invalid trip code rejection.
- Unauthorized database write rejection.
- Invalid JWT rejection.
- Authenticated trip creation.
- Trip code normalization.
- Numeric price storage.
- Duplicate trip code rejection.
- Invalid price rejection.
- Automatic timestamp generation.
- Authenticated trip updates.
- Nonexistent trip update rejection.
- Required field validation.
- Data integrity after rejected updates.
- Indexed and collection-scan query execution.
- HTML sanitization.
- Preservation of safe HTML formatting.
- Administrative application compatibility.
- Administrative login and logout.
- Administrative trip editing.
- Database persistence after refreshing the application.
- Consistency between the API and frontend.

### MongoDB Compass Verification

Final database verification confirmed:

- The correct enhanced database was selected.
- Temporary test data was stored correctly.
- All seven expected indexes were present.
- The trip code index enforced uniqueness.
- No trip prices remained stored as strings.
- Indexed trip code retrieval examined one document.

### Test Data Cleanup

A temporary trip identified by the code `CS499-FINAL-TEST` was created during final regression testing.

The record was used to verify:

- Authenticated trip creation.
- Trip code normalization.
- Numeric price storage.
- HTML sanitization.
- Automatic timestamps.
- Duplicate prevention.
- Database update validation.
- Administrative trip editing.
- Database persistence.
- API and frontend consistency.

The temporary record was removed from the enhanced database after testing was completed.

The original CS 465 database was preserved.

### Testing Scope

The complete list of 53 final regression tests is available in README.md.

The tests represent targeted manual evaluations of the enhanced application.

They do not constitute automated integration testing, a comprehensive security audit, or production performance benchmarking.

The revised public sample installation instructions have not yet been independently verified through a fresh repository installation.

## 16. Limitations and Future Improvements

The enhanced application is an academic demonstration and is not intended to represent a fully production-ready travel booking platform.

Current limitations and potential future improvements include:

- Role-based authorization for administrative operations.
- Restricting account registration and administrative access.
- Decimal128 or integer-based currency storage for improved monetary precision.
- Performance testing with larger datasets.
- Automated database migration scripts.
- Automated integration and security testing.
- Continuous integration and deployment pipelines.
- Further evaluation of compound index effectiveness.
- Cursor-based pagination for larger datasets.
- Advanced search indexing.
- Dedicated administrative analytics dashboards.
- Production-ready CORS and security configuration.
- Database monitoring and performance benchmarking.
- Cloud-based database deployment.

Pagination is currently optional, meaning that requests without pagination parameters can retrieve the complete trip collection.

Offset-based pagination may become inefficient as the database grows.

Case-insensitive regular expression searches may receive limited performance benefits from standard database indexes.

The application does not currently provide a trip deletion API endpoint.

### Future Artificial Intelligence and Machine Learning Opportunities

Potential future enhancements include:

- Personalized travel recommendations.
- Vacation package demand forecasting.
- Customer preference analysis.
- Price prediction.
- Anomaly detection in travel package data.

These features are proposed future improvements and are not implemented in the current application.

The enhanced database provides a stronger foundation for future data-driven development through improved data consistency, validation, numerical storage, and statistical reporting.

## 17. AI Acknowledgment

OpenAI's ChatGPT was used as a supplemental resource during enhancement planning, code development, troubleshooting, testing, security evaluation, source code review, and documentation.

All enhancements were implemented and tested by the developer in the local development environment.

AI-generated suggestions were reviewed for compatibility, accuracy, and relevance to the project requirements.

The documented testing results reflect observed application behavior during the enhancement and final regression testing processes.

## Author

Savannah Pierce

Bachelor of Science in Computer Science

Southern New Hampshire University

Career Focus: Artificial Intelligence and Machine Learning Engineering

### Professional ePortfolio

https://piercesavannahmarie-png.github.io/CS499-ePortfolio/

### GitHub

https://github.com/piercesavannahmarie-png