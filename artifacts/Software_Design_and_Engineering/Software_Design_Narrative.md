# CS 499 Final Enhancement Narrative: Software Design and Engineering

**Artifact: MyWeightJourney Android Application**

## Artifact Description

The artifact I selected for my software design and engineering enhancement is MyWeightJourney, an Android mobile application I originally developed for CS 360: Mobile Architecture and Programming at Southern New Hampshire University. The application was created using Java and Android Studio and allows users to create accounts, log in, record their weight, view previous entries, and manage SMS notifications related to their weight goals.

I chose to enhance this application because it provided a good foundation for demonstrating how my software development skills have grown throughout the Computer Science program. Although the original application included the main features needed for tracking weight, I recognized opportunities to improve its organization, functionality, user experience, reliability, and security.

The final enhanced application incorporates a more modular software architecture, improved input validation, expanded progress tracking, stronger password security, automated testing, and a custom weight trend visualization. These improvements demonstrate my ability to evaluate an existing software solution, identify areas that need improvement, and implement enhancements that provide additional value while preserving existing functionality.

## Justification for Artifact Selection

I selected MyWeightJourney because it demonstrates several important areas of software development, including object-oriented programming, mobile application design, database management, data processing, and user interface development. I also wanted to demonstrate my ability to improve an existing application rather than build something completely new. Maintaining and enhancing existing software is an important part of professional software engineering.

One of the main improvements I made was separating different responsibilities into reusable components. I created a `WeightValidator` class to handle input validation and a `WeightProgressCalculator` class to calculate changes in weight over time. This helped reduce the amount of logic handled directly by the application's user interface and made the code easier to organize, maintain, and test independently.

The validation component was designed to reject invalid input, including empty values, nonnumeric values, negative numbers, nonfinite numbers, and values exceeding the application's configured weight limit. The progress calculation component also filters invalid records and uses recorded dates to determine starting and current weights. Rather than sorting the entire collection of records, the calculator identifies the earliest and latest valid entries through a single pass. This approach improves efficiency while maintaining accurate progress calculations.

I also expanded the application's functionality by adding progress summaries that display a user's starting weight, current weight, total weight change, and number of valid recorded entries. Additionally, I introduced improved goal-weight management that allows users to establish a goal after recording their first weight entry, edit their desired weight, and see how their current weight compares with that goal. The saved goal is also synchronized with the application's existing SMS notification settings.

Another significant enhancement was the development of a custom weight trend visualization. I created a `WeightTrendView` class that displays historical weight records in a line chart. The visualization organizes records chronologically, adjusts its scale according to the recorded values, and updates automatically whenever a user adds, edits, or deletes a weight entry. It also accommodates situations where users have no recorded entries or only a single entry.

I chose to implement the chart using Android's native Canvas and Paint capabilities instead of introducing an external charting library. This decision allowed me to maintain greater control over the visualization while avoiding unnecessary dependencies. It also provided an opportunity to apply programming, data processing, and graphical rendering concepts within an existing application.

Another important improvement involved application security. I modified the database operations so that updating or deleting a weight entry requires both the record ID and the associated username. I also improved password storage by implementing PBKDF2 hashing with SHA-256, 210,000 iterations, and a unique randomly generated salt for each account. Existing accounts can continue using their original credentials, and their passwords are upgraded to the new storage format after a successful login.

To further improve the application's reliability, I developed automated tests for input validation, progress calculations, authentication, and database security. The database security tests use isolated temporary databases so that testing does not interfere with existing application records. During final regression testing, all 39 local unit tests and 20 instrumented database security tests passed, resulting in a total of 59 successful automated tests.

Together, these enhancements demonstrate my ability to improve software architecture, implement additional functionality, process and visualize data, evaluate software reliability, and consider security throughout the development process.

## Course Outcomes

My enhancement primarily demonstrates progress toward Course Outcome 4, which focuses on using well-founded and innovative computing techniques, skills, and tools to develop solutions that provide value and accomplish industry-specific goals. By improving the structure of MyWeightJourney and introducing reusable components, I demonstrated my ability to enhance an existing software application while preserving its original functionality. The addition of a custom weight trend visualization further demonstrates my ability to apply native Android development tools to create a practical solution that improves the user experience.

I also made significant progress toward Course Outcome 5, which focuses on developing a security mindset and identifying and addressing potential vulnerabilities. During the enhancement process, I recognized that the original application stored passwords in plaintext and that database updates and deletions could be more restrictive. Implementing password hashing, random salts, parameterized database operations, and username-based record protection helped address these concerns and strengthened my understanding of secure software development.

The automated database security tests further support this outcome by evaluating authentication, password storage, legacy password migration, SQL injection resistance, and record isolation between accounts. Although these tests do not represent a comprehensive security audit, they provide evidence that the implemented protections function as intended within the tested scenarios.

Course Outcome 3 is demonstrated through the progress calculation and weight trend visualization functionality. I separated calculation logic from the user interface and used recorded dates to determine starting and current weights. This required considering how data should be validated, organized, and processed to produce accurate results. The progress calculator uses a single-pass approach to identify the earliest and latest valid records, while the visualization organizes records chronologically to display meaningful trends. These different approaches demonstrate my understanding that algorithmic decisions should reflect the specific requirements of a computing problem.

Course Outcome 2 is supported through the application's updated progress summaries, visual presentation of weight information, and technical documentation. Presenting weight information in an understandable format helps users interpret their progress without needing to analyze individual records manually. The project's README and accompanying enhancement narrative also communicate the application's architecture, technical decisions, security improvements, and testing results to technical and nontechnical audiences.

This artifact also contributes to Course Outcome 1 through the organization and documentation of the enhanced codebase. Separating responsibilities into clearly defined classes and documenting the purpose of each component makes it easier for future developers to understand, maintain, and contribute to the application. Although this was an individual project, these practices support collaborative software development by making technical decisions and implementation details more accessible to others.

My overall course outcome plan remains consistent with the enhancement plan I developed in Module One. However, I strengthened the application's contribution to several outcomes by expanding its security improvements, introducing automated testing, and implementing a custom data visualization beyond the original functionality.

## Reflection on the Enhancement Process

Enhancing MyWeightJourney helped me better understand the difference between writing code that works and designing software that is organized, maintainable, reliable, and secure. When I originally created the application, my main focus was implementing the required features and making sure users could interact with them. During this enhancement, I paid more attention to how the application's components worked together and how changes could affect existing functionality.

One of the challenges I faced was adding new features without breaking parts of the application that already worked. For example, implementing goal-weight management required coordinating the weight tracker with the existing SMS notification settings. I needed to make sure the goal was saved correctly and that changing it on one screen would not cause it to disappear or become outdated on another screen.

Another challenge involved improving password security while preserving existing user accounts. I learned that changing how passwords are stored requires careful consideration of backward compatibility. Rather than requiring users to recreate their accounts, I implemented a process that allows existing passwords to be upgraded after a successful login. This helped me understand that security improvements must consider both technical requirements and the experience of existing users.

I also gained a better understanding of the importance of separating responsibilities within an application. Moving validation and progress calculations into their own classes made the code easier to understand and allowed me to develop focused automated tests. This reinforced the value of modular programming because individual components could be evaluated without requiring interaction with the entire application.

Developing the automated tests was one of the most valuable parts of the enhancement process. During testing, I discovered that some invalid records were not being handled as expected by the progress calculator. Specifically, additional test cases identified issues involving weight values exceeding the configured limit and dates containing unexpected trailing characters. I refined the implementation to address these issues and reran the tests to confirm that the corrections were successful.

This experience helped me understand that an application can appear to function correctly during normal use while still containing problems that become apparent under less common conditions. Automated testing provided a more structured approach to identifying these issues and verifying that the implemented changes produced the expected results.

The database security testing also provided valuable experience with evaluating software from a security perspective. Instead of only confirming that authorized users could access and modify their own information, I tested whether database operations would reject attempts to modify or delete records associated with another account. I also evaluated password hashing, authentication failures, and legacy password migration. These tests helped reinforce the importance of considering both expected user behavior and potentially unauthorized interactions.

Developing the weight trend visualization presented another opportunity to expand my technical skills. I needed to consider how historical records should be organized, how the chart should respond to different weight ranges, and how it should behave when there was limited data available. I also needed to integrate the visualization with the existing dashboard so that it would update automatically after changes to weight records.

Implementing the visualization using native Android drawing tools gave me experience with graphical rendering and data presentation. It also helped me recognize that the value of stored information depends partly on how effectively it is communicated to users. A numerical summary provides useful information, but a visual representation can make patterns and changes easier to understand.

Throughout the enhancement process, I worked incrementally and tested the application after major changes. This approach helped me identify issues earlier and gave me more confidence that the improvements were functioning as intended. I successfully built and tested the enhanced application in Android Studio, including its login functionality, weight tracking, goal management, database operations, and weight trend visualization.

After completing the final enhancements, I performed regression testing to verify that the newly introduced functionality had not caused failures in the existing automated test suites. All 59 automated tests passed, including 39 local unit tests and 20 instrumented database security tests. Completing this testing process reinforced the importance of verifying software throughout development rather than relying solely on a successful application build.

Although the planned enhancements are complete, there are still opportunities for future development. Potential improvements include encrypted local data storage, expanded accessibility features, additional automated user interface testing, and machine learning-based weight trend forecasting. These improvements could further strengthen the application's security, usability, and analytical capabilities.

Overall, this experience helped me become more comfortable working with an existing codebase and thinking through the consequences of software design decisions. It also reinforced the importance of reliable data processing, maintainable code, automated testing, and security, which are especially relevant to my career goal of pursuing artificial intelligence and machine learning engineering.

Machine learning systems depend on accurate data, reliable processing, and well-designed software components. Although MyWeightJourney does not currently implement machine learning, the skills I developed through this enhancement provide a foundation for building more advanced data-driven applications in the future. I believe this artifact demonstrates both my growth throughout the Computer Science program and my ability to continue developing the technical skills necessary for my intended career.

## AI Use Acknowledgment

I used OpenAI's ChatGPT to assist with reviewing existing code, understanding software engineering concepts, developing and refining implementation approaches, creating automated test cases, troubleshooting errors, and organizing technical documentation and the written narrative.

I reviewed and integrated the suggested changes, executed the application in Android Studio, and performed manual and automated testing to verify its functionality. I am responsible for understanding the implemented enhancements and for the final content included in my ePortfolio.
