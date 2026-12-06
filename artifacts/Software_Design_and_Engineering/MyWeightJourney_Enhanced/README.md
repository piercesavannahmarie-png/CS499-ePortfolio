
# MyWeightJourney

## Project Information

- **Developer:** Savannah Pierce
- **University:** Southern New Hampshire University
- **Degree:** Bachelor of Science in Computer Science
- **Original Course:** CS 360 – Mobile Architecture and Programming
- **Enhancement Course:** CS 499 – Computer Science Capstone
- **Enhancement Category:** Software Design and Engineering
- **Programming Language:** Java
- **Platform:** Android

## Project Overview

MyWeightJourney is a native Android application designed to help users record, monitor, and evaluate their weight over time. The application provides account registration, authentication, persistent weight tracking, goal management, progress calculations, and optional SMS notifications.

Originally developed for CS 360, the application was selected for enhancement during CS 499 to demonstrate my growth in software design, application security, modular programming, data visualization, and automated testing.

The enhanced application emphasizes maintainability, reliability, usability, and the protection of user information.

## Original Application

The original application provided the following functionality:

- User registration and login.
- Local data storage using SQLite.
- Creation, retrieval, modification, and deletion of weight records.
- A weight history table.
- Goal weight tracking.
- Optional SMS notifications.
- Android runtime permission handling.
- Persistent data storage between application sessions.

The original source code is available in my CS 360 repository:

[Original CS 360 Project](https://github.com/piercesavannahmarie-png/CS360-Mobile-Architect-Programming)

## CS 499 Enhancements

### 1. Modular Software Architecture

The enhanced application separates validation, progress calculations, database operations, visualization, and user interface responsibilities into dedicated Java classes.

This approach reduces unnecessary coupling, improves maintainability, and allows individual components to be tested independently.

### 2. Input Validation

A dedicated WeightValidator class was introduced to provide consistent validation of user-entered weight values.

The validation process rejects:

- Empty or missing input.
- Nonnumeric values.
- Zero and negative weights.
- Nonfinite numeric values.
- Weight values exceeding the application's configured limit.

Date validation also helps prevent malformed dates from affecting progress calculations.

Centralizing validation reduces duplicated logic and improves the reliability of stored information.

### 3. Weight Progress Calculations

The WeightProgressCalculator class processes weight records to determine:

- Starting weight.
- Current weight.
- Total weight change.
- Number of valid weight entries.

The calculation identifies the earliest and latest valid records without requiring the entire collection to be sorted.

This improves efficiency and ensures that progress is calculated according to record dates rather than insertion order.

### 4. Goal Weight Management

The enhanced application improves goal management by allowing users to:

- Establish a goal weight after recording their first weight entry.
- Set or modify their goal weight.
- View their current goal on the dashboard.
- Monitor their progress toward their goal.

Goal information is maintained separately for each user.

### 5. Password Security

The original authentication system was enhanced to improve the protection of stored credentials.

Security improvements include:

- PBKDF2WithHmacSHA256 password hashing.
- 210,000 hashing iterations.
- Randomly generated 16-byte salts.
- 256-bit password hashes.
- Constant-time hash comparison.
- Automatic migration of legacy plaintext passwords after successful authentication.

Passwords are no longer stored as plaintext for newly registered accounts.

Legacy accounts are upgraded when their users successfully authenticate, preserving compatibility with existing accounts without requiring destructive database changes.

### 6. User Data Protection

Database operations were strengthened to reduce the risk of unauthorized access to another user's weight records.

Weight retrieval, modification, and deletion operations are scoped to the associated username.

Parameterized database operations are used to reduce SQL injection risks.

Update and delete operations verify both the record identifier and associated username before modifying stored information.

These enhancements demonstrate a security-conscious approach to local application development.

### 7. Weight Trend Visualization

A custom WeightTrendView class was developed to display historical weight information as a line chart.

The visualization provides:

- Chronologically organized weight records.
- Individual data point markers.
- Weight and date labels.
- Automatic chart scaling.
- Support for empty and single-entry datasets.
- Automatic updates after records are added, edited, or deleted.
- Visualization of the current user's weight history.

The chart was implemented using Android's native drawing capabilities rather than introducing an external charting dependency.

This design decision reduces dependency requirements while providing greater control over the appearance and behavior of the visualization.

## Software Architecture

The application uses a modular, responsibility-based architecture.

| Component | Responsibility |
| --- | --- |
| MainActivity | User authentication and registration |
| WeightTrackerActivity | Dashboard, weight management, and user interaction |
| DatabaseHelper | SQLite database operations and password security |
| WeightValidator | Reusable weight input validation |
| WeightProgressCalculator | Processing weight records and calculating progress |
| WeightTrendView | Custom weight history visualization |
| SmsNotificationsActivity | SMS notification preferences and permission handling |

The separation of these responsibilities improves readability, testability, and maintainability.

## Technologies and Tools

- Java
- Android Studio
- Android SDK
- SQLite
- XML layouts
- Gradle
- JUnit
- AndroidX Test
- Android Canvas and Paint APIs
- PBKDF2 password hashing
- Git and GitHub

## Automated Testing

Automated testing was implemented to evaluate application logic, input validation, authentication, and database security.

### Unit Testing

The local unit tests evaluate:

- Valid and invalid weight input.
- Empty and missing values.
- Numeric boundary conditions.
- Invalid dates.
- Empty weight datasets.
- Single-entry datasets.
- Multiple weight records.
- Chronological progress calculations.
- Duplicate-date handling.
- Invalid record filtering.

### Database Security Testing

Instrumented Android tests evaluate:

- Password hashing.
- Random salt generation.
- Successful and unsuccessful authentication.
- Duplicate account prevention.
- Legacy password migration.
- SQL injection resistance.
- User-specific record retrieval.
- Cross-account modification and deletion prevention.
- Authorized record modification and deletion.

Database security tests use isolated temporary databases to avoid modifying existing application records.

### Final Test Results

| Test Category | Tests Executed | Passed | Failed |
| --- | ---: | ---: | ---: |
| Local Unit Tests | 39 | 39 | 0 |
| Database Security Tests | 20 | 20 | 0 |
| **Total** | **59** | **59** | **0** |

All 59 automated tests passed during final regression testing after the software enhancements were implemented.

Manual application testing was also performed using an Android emulator to verify application functionality and the integration of the weight trend visualization.

These results demonstrate that the tested functionality operates as expected. They do not represent a comprehensive security audit or guarantee the absence of undiscovered vulnerabilities.

## Installation and Execution

### Prerequisites

- Android Studio.
- Required Android SDK components.
- An Android emulator or compatible physical Android device.
- Android API level 34 or higher.

### Running the Application

1. Download or clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronize and download required dependencies.
4. Install any required Android SDK components.
5. Select an Android emulator or compatible physical device.
6. Select the app run configuration.
7. Build and run the application.
8. Register a new account or authenticate using an existing account.

### Running Automated Tests

To execute local unit tests:

1. Open the app module in Android Studio.
2. Locate the src/test directory.
3. Right-click the test directory.
4. Select the option to run all tests.

To execute database security tests:

1. Start an Android emulator or connect a compatible physical device.
2. Locate DatabaseSecurityTest.java in the src/androidTest directory.
3. Right-click the test class.
4. Select Run DatabaseSecurityTest.

## Computer Science Course Outcomes

This artifact demonstrates several competencies developed throughout my computer science degree.

### Professional Communication

Technical documentation, descriptive class names, explanatory comments, and organized project structure communicate the application's purpose and implementation decisions.

### Algorithmic Problem-Solving

Weight progress calculations use efficient record processing to identify starting and current weights while filtering invalid information.

### Software Engineering Practices

Modular architecture, reusable components, automated testing, and regression testing demonstrate established software engineering practices.

### Innovative Computing Solutions

The custom weight trend visualization demonstrates the application of native Android graphics capabilities to improve the usability and value of stored information.

### Security Mindset

Password hashing, random salts, parameterized database operations, user-specific record protection, and security-focused testing demonstrate an awareness of potential vulnerabilities and appropriate mitigation strategies.

## Challenges and Lessons Learned

One of the most important lessons from enhancing this application was understanding how software architecture influences maintainability and reliability.

Separating validation and progress calculations from the user interface made the application easier to test and modify. Automated testing also helped identify edge cases that were not initially addressed by the original implementation.

Enhancing password security required balancing stronger credential protection with compatibility for existing user accounts.

Developing the custom weight trend visualization provided experience with data preparation, chronological ordering, graphical rendering, and the integration of new components into an existing application.

These experiences reinforced the importance of designing software that is functional, maintainable, secure, and adaptable.

## Future Improvements

Potential future enhancements include:

- Machine learning-based weight trend forecasting.
- Personalized progress insights.
- Expanded accessibility features.
- Additional data visualization options.
- Encrypted storage of sensitive local data.
- More comprehensive application security testing.
- Expanded automated user interface testing.
- Secure cloud synchronization.
- Data export functionality.

These features represent potential future development opportunities and are not included in the current implementation.

My interest in artificial intelligence and machine learning engineering makes predictive analytics and personalized insights particularly relevant opportunities for future development.

## AI Assistance Disclosure

OpenAI's ChatGPT was used as a development and learning resource throughout the enhancement process.

AI assistance supported software design discussions, code development, debugging, test case development, security considerations, and technical documentation.

I reviewed, integrated, executed, and tested the resulting implementation within Android Studio. The final application and automated testing results reflect the implementation verified in my development environment.

## Author

**Savannah Pierce**

Bachelor of Science in Computer Science

Southern New Hampshire University

Computer Science Capstone – CS 499

GitHub: [piercesavannahmarie-png](https://github.com/piercesavannahmarie-png)
