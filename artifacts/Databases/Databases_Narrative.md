# CS 499 Final Enhancement: Databases

**Artifact: Travlr Getaways**

## Artifact Description

The artifact I selected for the databases category is the Travlr Getaways full-stack web application that I originally developed in CS 465: Full Stack Development. The application was developed using the MEAN stack, which consists of MongoDB, Express, Angular, and Node.js. The application includes a customer-facing website that displays available travel destinations and an administrative single-page application that allows authenticated users to create and update trip information. MongoDB serves as the application's database, while a RESTful API facilitates communication between the database and the application interfaces.

The original artifact demonstrated my ability to develop a functional full-stack application, integrate a NoSQL database, and implement authentication using JSON Web Tokens (JWTs). For this enhancement, I focused on improving database efficiency, data integrity, querying capabilities, scalability, security, and application reliability while maintaining the functionality of the original application.

## Justification and Enhancement

I selected this artifact for my ePortfolio because it demonstrates my ability to work with databases within a complete software application. Database management is particularly relevant to my career goal of becoming an artificial intelligence and machine learning engineer because reliable data storage, retrieval, validation, and processing are essential components of developing effective machine learning systems.

One of the primary improvements I made was restructuring the database schema. In the original application, trip prices were stored as strings, which limited the effectiveness of numerical comparisons and statistical calculations. I migrated the existing price values to a numeric data type and enhanced the Mongoose schema with additional validation requirements, field length restrictions, price boundaries, and automatic timestamps. I also normalized trip codes through uppercase conversion and whitespace removal and implemented a unique index to prevent duplicate trip codes.

To preserve the original artifact, I created a separate MongoDB database named `travlr_cs499`. This allowed me to perform data migration, implement database enhancements, and test database operations without modifying the original CS 465 database.

To improve database query capabilities, I implemented individual and compound indexes, advanced searching, resort filtering, numerical price range filtering, sorting, and pagination. These improvements allow the application to retrieve more specific information without requiring clients to process the entire dataset. I also implemented pagination metadata through HTTP response headers and used Mongoose's `lean()` method for read-only queries to reduce unnecessary application-level document processing.

I developed an aggregation endpoint using MongoDB's aggregation framework to calculate the total number of trips, average prices, minimum and maximum prices, resort-specific statistics, and price distributions. The aggregation pipeline uses operators such as `$facet`, `$group`, `$project`, `$sort`, and `$bucket` to perform statistical calculations directly within the database. This enhancement demonstrates how database systems can support analytical functionality in addition to traditional data storage and retrieval.

I evaluated database indexing using MongoDB's Explain Plan functionality. During my initial enhancement testing, the indexed query examined one index key and one document, while the query using a collection scan examined all five documents in the collection at the time of testing. Both queries successfully returned the same trip record. This represented an 80% reduction in the number of documents examined. The indexed query took 47 milliseconds, while the collection scan took 39 milliseconds. Although the indexed query did not demonstrate faster execution time in this small dataset, the reduction in document examination demonstrates the potential scalability benefits of indexing as the database grows.

During final regression testing, I repeated the indexed trip code lookup using MongoDB Compass. The query returned one document, examined one document and one index key, and used the `code_1` index through the `EXPRESS_IXSCAN` execution stage. The Compass performance summary reported an execution time of 41 milliseconds, while the individual execution stage reported zero milliseconds. No in-memory sorting was required. These results confirmed that the application continued to benefit from indexed trip code retrieval after the final enhancements. However, the limited dataset and individual timing observations do not establish a general execution speed improvement.

Additionally, I strengthened application security by validating query parameters, escaping regular expression characters, restricting writable fields, enforcing pagination limits, and providing standardized error responses. I verified that unauthorized users could not create or update trip records and that invalid prices, unsupported query parameters, and duplicate trip codes were rejected.

During my security review, I identified a potential stored cross-site scripting vulnerability caused by the customer-facing Handlebars template rendering unescaped HTML descriptions. To address this vulnerability, I implemented HTML sanitization before descriptions are stored in MongoDB and again before they are rendered on the customer-facing website. This defense-in-depth approach preserves legitimate formatting while removing potentially unsafe HTML elements and attributes.

As part of my final enhancement review, I also modernized the database connection module to improve application reliability and resource management. I replaced the previous callback-based shutdown implementation with asynchronous database connection and shutdown operations. I configured connection timeouts, added explicit handling for initial connection failures, and ensured that the database connection closes before normal application termination. These improvements were particularly important because the enhanced application uses a newer version of Mongoose.

I also improved the Express application configuration by implementing startup validation of the required JWT secret, exposing pagination response headers to the Angular administrative application, and returning JSON error responses for invalid API endpoints and application-level API errors. The customer-facing website continues to use HTML error pages, preserving the original user experience.

These enhancements demonstrate my skills in database design, data migration, query optimization, statistical aggregation, application integration, reliability, and secure software development.

## Course Outcomes

The primary course outcomes I originally planned to address through this enhancement were Course Outcomes 3, 4, and 5. As I continued developing, testing, and documenting the artifact, I identified additional ways in which the enhanced application supports Course Outcomes 1 and 2.

**Course Outcome 1: Collaborative Environments**

Course Outcome 1 focuses on employing strategies for building collaborative environments that enable diverse audiences to support organizational decision-making in computer science.

Although this enhancement was completed as an individual academic project, I incorporated practices that support collaborative software development. The application separates database models, API controllers, routing, authentication, and presentation components, allowing developers to work with specific application layers more effectively.

I also created comprehensive README documentation that explains the database schema, indexing strategy, API endpoints, installation requirements, testing procedures, and known limitations. These resources provide future developers and stakeholders with the information necessary to understand, maintain, and evaluate the application.

The statistical reporting endpoint also demonstrates how database information can be organized into meaningful summaries that could support organizational decision-making. While the current application does not include a dedicated analytics dashboard, the aggregation endpoint provides a foundation for future reporting tools.

**Course Outcome 2: Professional Communication**

Course Outcome 2 focuses on designing, developing, and delivering professional-quality oral, written, and visual communications that are coherent, technically sound, and appropriately adapted to specific audiences and contexts.

I demonstrated this outcome through my technical documentation, database schema descriptions, API endpoint reference, code review presentation, and explanation of the enhancement process. I documented both the implemented functionality and the reasoning behind important design decisions.

The final README includes setup instructions, example API requests, security considerations, individual regression test results, and database performance observations. I also documented the limitations of the performance testing rather than presenting unsupported claims about execution speed.

These communication practices allow technical audiences to reproduce and evaluate the application while providing nontechnical stakeholders with an understanding of the purpose and benefits of the enhancements.

**Course Outcome 3: Computing Solutions and Design Trade-Offs**

Course Outcome 3 focuses on designing and evaluating computing solutions using algorithmic principles and computer science practices while managing design trade-offs.

I demonstrated this outcome by implementing database indexes, advanced query operations, pagination, and aggregation pipelines. I evaluated indexed and collection-scan query execution to understand the benefits and limitations of database optimization.

This process required consideration of the trade-offs between query efficiency, index storage requirements, and database write operations. Although indexes can improve document retrieval, maintaining additional indexes introduces storage requirements and overhead during database modifications.

I also considered the limitations of offset-based pagination and case-insensitive regular expression searches. While these approaches provide practical functionality for the current application, larger datasets may benefit from cursor-based pagination and more specialized search indexing.

Another design consideration involved storing prices as numeric values. This change improved numerical filtering and statistical calculations compared with the original string-based storage. However, a production application could benefit from MongoDB's Decimal128 data type or integer-based currency storage to improve monetary precision.

Evaluating these trade-offs helped me understand that database design decisions must consider the requirements, size, and intended use of the application.

**Course Outcome 4: Innovative Techniques, Skills, and Tools**

Course Outcome 4 focuses on using well-founded and innovative techniques, skills, and tools to implement computing solutions that deliver value and accomplish industry-specific goals.

I demonstrated this outcome through my use of MongoDB, Mongoose, MongoDB Compass, Postman, Express, Angular, and database aggregation techniques. The enhanced application provides more flexible data retrieval and statistical reporting capabilities while maintaining compatibility with the original customer-facing and administrative interfaces.

The use of MongoDB aggregation pipelines demonstrates how database systems can support analytical processing without requiring all records to be transferred to the application. Additionally, asynchronous database connection handling and graceful shutdown procedures demonstrate practical approaches to application reliability and resource management.

These techniques are particularly relevant to my professional interests because data engineering, analytics, and machine learning systems depend on efficient access to reliable and structured information.

**Course Outcome 5: Security Mindset**

Course Outcome 5 focuses on developing a security mindset that anticipates potential vulnerabilities, mitigates design flaws, and protects data and resources.

I addressed this outcome by implementing stronger input validation, unique record enforcement, writable field restrictions, query parameter allowlisting, HTML sanitization, and standardized error handling. I also verified the existing JWT authentication protections through authorized and unauthorized database operation testing.

By identifying and mitigating the potential stored cross-site scripting vulnerability, I demonstrated the importance of evaluating security throughout the application rather than focusing exclusively on authentication. Sanitizing descriptions before database storage and again before rendering provides multiple opportunities to prevent unsafe HTML from reaching the customer-facing interface.

The final application configuration also validates that the required JWT secret is present during startup and avoids exposing internal database error details through unexpected API error responses.

During regression testing, I verified that the application rejected invalid prices, unsupported query parameters, unexpected query objects, duplicate trip codes, missing authentication, invalid JWTs, and invalid database updates.

Although these improvements strengthen the application's security, I recognize that authentication alone does not provide role-based authorization. The current application allows authenticated users to perform protected trip operations without distinguishing between different administrative roles. Implementing role-based access control would be an important future security enhancement.

My original course outcome alignment remains appropriate. However, the additional security review, application reliability improvements, final regression testing, and technical documentation expanded the ways in which this artifact demonstrates the five computer science program outcomes.

## Reflection on the Enhancement Process

Completing this enhancement helped me develop a deeper understanding of database management and its relationship to application performance, reliability, and security. Before beginning this project, my experience with MongoDB primarily involved storing and retrieving information through basic database operations. Through this enhancement, I gained additional experience with data migration, indexing, aggregation pipelines, advanced query construction, and database performance analysis.

One challenge I encountered was migrating the existing trip prices from strings to numeric values without disrupting the original application. To address this challenge, I created a separate database for the enhanced artifact and preserved the original database. I inspected the existing records before performing the migration and verified that the converted values were compatible with the enhanced schema and application interfaces.

Another challenge involved implementing a unique index on the trip code field. Although the original database already contained an index on this field, it did not enforce uniqueness. I inspected the existing records for duplicate codes, replaced the original index with a unique index, and verified its effectiveness by attempting to create a duplicate trip through the API. The application successfully rejected the duplicate request.

The performance testing process also taught me that execution time alone does not always provide a complete representation of database efficiency. Although the indexed query did not execute faster during my initial comparison, it examined significantly fewer documents. This reinforced the importance of evaluating multiple performance metrics and acknowledging the limitations of small testing datasets.

The security review was another valuable learning experience. Identifying the potential stored cross-site scripting vulnerability demonstrated how data stored in a database can introduce security risks when it is rendered through an application interface. Implementing HTML sanitization at both the database write and rendering stages allowed me to address this vulnerability without sacrificing the original website's formatting.

During my final source code review, I also identified opportunities to improve the database connection and application configuration. The original database connection module used a delayed connection attempt and callback-based shutdown procedures that were not appropriate for the newer Mongoose version. Updating these operations to use asynchronous connection and shutdown handling strengthened my understanding of dependency compatibility and application resource management.

After completing these changes, I successfully tested the initial database connection, graceful shutdown, and application restart. I also verified that the customer-facing website, travel page, trip API, and statistical reporting endpoint continued to function correctly. An invalid API endpoint returned the expected JSON error response.

To evaluate the completed artifact, I conducted 53 targeted manual regression tests using Postman, MongoDB Compass, browser-based testing, and terminal verification.

| Testing Category | Tests Passed |
|---|---:|
| Preliminary application testing | 8 of 8 |
| Read-only API testing | 9 of 9 |
| Input validation testing | 9 of 9 |
| Authentication testing | 3 of 3 |
| Authenticated database operations | 11 of 11 |
| MongoDB Compass testing | 5 of 5 |
| Angular administrative testing | 8 of 8 |
| **Total** | **53 of 53** |

All 53 planned regression checks passed. These tests verified database connectivity, advanced querying, sorting, pagination, statistical aggregation, input validation, authentication, trip creation, trip modification, duplicate prevention, HTML sanitization, automatic timestamps, database indexing, and frontend integration.

I created a temporary trip record to test authenticated database operations without modifying the original vacation packages. The application successfully normalized the trip code, stored the price as a numeric value, removed unsafe HTML, and generated creation and modification timestamps.

I also verified that duplicate trip codes were rejected and that invalid updates did not overwrite valid stored information. During Angular administrative testing, I modified the temporary trip through the user interface, refreshed the application to confirm that the changes persisted, and retrieved the updated record through the API to verify consistency between the frontend and database. After testing was completed, I removed the temporary record from the enhanced database.

MongoDB Compass verification confirmed that all seven expected indexes were present, including the default document identifier index and the unique trip code index. I also verified that no trip prices remained stored as strings and that the indexed trip code lookup continued to examine only one document.

Completing these tests reinforced the importance of evaluating software across multiple application layers. A successful database operation does not necessarily guarantee that the application interface behaves correctly, and a functional interface does not guarantee that the underlying database is properly validated or secured. Testing the complete application helped me verify that the enhancements worked together as intended.

Although the enhanced application demonstrates significant improvements, opportunities for future development remain. A production application could use MongoDB's Decimal128 data type or integer-based currency storage to improve monetary precision. Role-based authorization could provide more granular control over administrative operations, while testing with larger datasets could provide a more comprehensive evaluation of database performance.

Additional improvements could include automated API integration tests, continuous integration pipelines, cursor-based pagination, advanced search indexing, automated database migration tools, and a dedicated administrative analytics dashboard. The current application does not provide a trip deletion API endpoint, and its CORS configuration is intended for local development.

The successful regression testing demonstrates that the selected functionality operated as expected within my development environment. However, these manual tests do not constitute a comprehensive security audit, production performance benchmark, or verification of every possible application behavior.

This enhancement also helped me recognize opportunities to apply database technologies to artificial intelligence and machine learning. Future versions of Travlr Getaways could incorporate personalized travel recommendations, demand forecasting, customer preference analysis, or anomaly detection. Although these features were not implemented as part of this capstone, the enhanced database provides a stronger foundation for future data-driven development.

Overall, this enhancement strengthened my understanding of how database design influences application functionality, performance, reliability, and security. It also demonstrated the importance of preserving existing functionality while introducing new capabilities and evaluating the effectiveness of technical decisions through testing.

The knowledge I gained will be valuable in my future career, particularly when developing data-driven applications and artificial intelligence or machine learning solutions that depend on reliable, structured, and secure data.

## AI Acknowledgment

I used OpenAI's ChatGPT as a supplemental resource during the enhancement process to assist with implementation planning, code development, troubleshooting, security considerations, testing procedures, source code review, and organization of the technical documentation and narrative.

I implemented and tested the enhancements in my local development environment, reviewed the generated code and written content, and verified the functionality and results presented in this assignment. AI-generated suggestions were evaluated for compatibility with the existing application, relevance to the enhancement requirements, and accuracy based on observed testing results.

The final artifact reflects my implementation decisions, testing experience, technical understanding, and professional development throughout the computer science capstone.