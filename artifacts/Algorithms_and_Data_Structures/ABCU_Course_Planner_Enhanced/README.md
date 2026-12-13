# ABCU Course Planner

## CS 499 Computer Science Capstone — Algorithms and Data Structures Enhancement

**Developer:** Savannah Pierce  
**University:** Southern New Hampshire University  
**Degree:** Bachelor of Science in Computer Science  
**Original Course:** CS 300 — Data Structures and Algorithms: Analysis and Design  
**Enhancement Course:** CS 499 — Computer Science Capstone  
**Programming Language:** C++  
**Development Environment:** Microsoft Visual Studio  
**Project Status:** Completed and Functionally Tested

---

## Project Overview

The ABCU Course Planner is a C++ console application designed to help academic advisors and students retrieve course information, analyze prerequisite relationships, and determine a valid course completion order.

The original application was developed during CS 300 and used a binary search tree (BST) to store, organize, search, and display academic course information loaded from a CSV file.

For my CS 499 Computer Science Capstone, I enhanced the application by incorporating a directed prerequisite graph, Kahn's topological sorting algorithm, circular dependency detection, improved input validation, and modern C++ memory management techniques.

These enhancements transform the original course catalog into a more comprehensive academic planning tool that demonstrates practical applications of algorithms, data structures, defensive programming, and computational problem-solving.

## Original Application

The original CS 300 application provided the following functionality:

- Load academic course information from a CSV file.
- Store course records using a binary search tree.
- Display courses in alphabetical order by course number.
- Search for individual courses.
- Display course titles and prerequisite information.
- Provide a menu-driven console interface.

Although the original application successfully organized and retrieved course information, it did not analyze prerequisite relationships across the entire course catalog or generate a recommended course completion order.

The original project is available here:

[Original CS 300 Repository](https://github.com/piercesavannahmarie-png/CS300-Analysis-and-Design)

## CS 499 Enhancements

### 1. Enhanced Binary Search Tree

The binary search tree remains the primary data structure for storing and retrieving course information.

Each course record contains:

- Course number.
- Course title.
- A vector containing prerequisite course numbers.

The binary search tree supports course insertion, individual course searches, and alphabetical course listing through an in-order traversal.

The enhanced implementation uses modern C++ smart pointers to manage tree nodes and reduce the risks associated with manual memory allocation and deallocation.

### 2. Directed Prerequisite Graph

A directed graph was introduced to represent prerequisite relationships between courses.

Each course is represented as a vertex, and each prerequisite relationship is represented as a directed edge connecting a prerequisite course to a dependent course.

The graph uses an adjacency list and an in-degree map to organize course relationships and track the number of prerequisites associated with each course.

For example:

- CSCI100 is a prerequisite for CSCI200.
- CSCI200 is a prerequisite for CSCI300.
- MATH201 is also a prerequisite for CSCI300.

These relationships allow the application to determine which courses must be completed before others.

The adjacency list representation was selected because academic prerequisite graphs are generally sparse, meaning that each course depends on a relatively small number of other courses.

### 3. Kahn's Topological Sorting Algorithm

Kahn's algorithm was implemented to generate a valid course completion order based on prerequisite relationships.

The algorithm performs the following operations:

1. Calculate the in-degree of each course.
2. Add courses with no remaining prerequisites to a priority queue.
3. Remove the alphabetically earliest available course from the queue.
4. Add the selected course to the completion order.
5. Reduce the in-degree of each dependent course.
6. Add newly available courses to the priority queue.
7. Repeat until all available courses have been processed.

A minimum-priority queue provides deterministic alphabetical ordering when multiple courses are available simultaneously.

This algorithm ensures that every prerequisite appears before its dependent course in a successfully generated completion order.

The generated order represents one valid academic pathway rather than a complete semester-by-semester schedule.

### 4. Circular Dependency Detection

The application detects circular prerequisite relationships that would prevent students from completing a valid academic pathway.

For example, if Course A requires Course B, Course B requires Course C, and Course C requires Course A, no valid completion order exists.

The application detects this condition by comparing the number of courses processed during topological sorting with the total number of courses in the graph.

If fewer courses are processed than exist in the graph, a circular dependency is present.

When a cycle is detected, the application displays a warning and prevents the generation of an invalid course completion plan.

### 5. Enhanced CSV Input Validation

The application validates course information before replacing the currently loaded dataset.

Validation includes:

- Missing course numbers.
- Missing course titles.
- Duplicate course numbers.
- Duplicate prerequisite entries.
- References to nonexistent prerequisite courses.
- Self-referencing prerequisites.
- Empty input files.
- Missing or inaccessible files.

The application also removes unnecessary whitespace and standardizes course numbers to uppercase.

These improvements support consistent data processing and prevent invalid course records from being introduced into the active data structures.

### 6. Data Preservation and Error Handling

The enhanced application validates incoming course data and constructs temporary data structures before replacing the currently loaded course catalog.

If a file cannot be opened or fails validation, the previously loaded course data remains available.

This approach improves application reliability by preventing unsuccessful imports from destroying previously loaded information.

Circular prerequisite datasets are intentionally accepted for analysis, but the application prevents them from producing invalid course completion plans.

The application also handles invalid menu selections and nonexistent course searches without terminating unexpectedly.

### 7. Modern C++ Memory Management

The enhanced binary search tree uses `std::unique_ptr` to manage node ownership.

This implementation supports Resource Acquisition Is Initialization (RAII), allowing allocated tree nodes to be released automatically when their owning objects are destroyed.

The use of smart pointers reduces reliance on manual memory management and helps mitigate memory-related programming errors.

Move semantics are also used to transfer successfully constructed data structures into the active application state.

## Technologies and Tools

| Technology | Purpose |
|---|---|
| C++ | Primary programming language |
| Microsoft Visual Studio | Development, compilation, and testing |
| Binary Search Tree | Course storage and retrieval |
| Directed Graph | Prerequisite relationship representation |
| Adjacency List | Storage of graph relationships |
| Kahn's Algorithm | Topological sorting and cycle detection |
| Priority Queue | Deterministic selection of available courses |
| STL Map | Course relationships and in-degree tracking |
| STL Vector | Prerequisite and course collection storage |
| STL Set | Duplicate prerequisite validation |
| Smart Pointers | Automatic memory management |
| CSV | Academic course data storage |
| Git and GitHub | Version control and portfolio publication |

## Application Architecture

The application separates course storage, prerequisite analysis, data validation, and user interaction into logical components.

| Component | Responsibility |
|---|---|
| `Course` | Stores course numbers, titles, and prerequisite information |
| `Node` | Represents an individual binary search tree node |
| `BinarySearchTree` | Manages course insertion, searching, and alphabetical traversal |
| `PrerequisiteGraph` | Builds prerequisite relationships, performs topological sorting, and detects cycles |
| `loadCourses()` | Reads, validates, and loads course information |
| `printCourse()` | Retrieves and displays individual course information |
| `analyzePrerequisites()` | Displays graph statistics and identifies circular dependencies |
| `generateCoursePlan()` | Generates a prerequisite-aware course completion order |
| `main()` | Controls the menu and application workflow |

This separation of responsibilities improves readability, maintainability, and the potential for future enhancements.

## Algorithm Complexity Analysis

The following complexity analysis uses:

- **n:** Number of courses stored in the binary search tree.
- **h:** Height of the binary search tree.
- **V:** Number of vertices or courses in the prerequisite graph.
- **E:** Number of directed prerequisite relationships.

Course identifiers are treated as bounded-length strings for this analysis.

### Binary Search Tree

| Operation | Time Complexity |
|---|---|
| Insert course | O(h) |
| Search for course | O(h) |
| In-order traversal | O(n) |
| Build tree, approximately balanced | O(n log n) |
| Build tree, worst case | O(n²) |

When the tree is approximately balanced, insertion and search operations require O(log n) time.

However, the current implementation is not self-balancing. If courses are inserted in sorted or otherwise unfavorable order, the tree may become skewed, resulting in O(n) insertion and search operations.

The tree requires O(n) node storage, excluding variable-length course information. Recursive tree operations also require up to O(h) auxiliary call stack space.

### Directed Prerequisite Graph

The adjacency list and in-degree map require O(V + E) storage.

Graph construction involves creating course vertices, inserting prerequisite relationships, and sorting adjacency lists. Ordered map operations and adjacency list sorting introduce additional computational costs compared with a basic array-based graph implementation.

### Topological Sorting

A conventional implementation of Kahn's algorithm using a standard queue can achieve O(V + E) time complexity.

My implementation uses ordered maps and a minimum-priority queue to provide consistent alphabetical course selection. These operations introduce logarithmic overhead.

| Operation | Complexity |
|---|---|
| Topological sorting | O((V + E) log V) |
| Circular dependency detection | O((V + E) log V) |
| Additional sorting workspace | O(V) |
| Graph storage | O(V + E) |

The additional logarithmic overhead is an intentional trade-off that provides predictable and reproducible course completion orders.

### Course Plan Generation

After performing topological sorting, the application searches the binary search tree to retrieve the title of each course in the generated order.

The overall time complexity of course plan generation is therefore:

**O((V + E) log V + Vh)**

This includes both graph processing and binary search tree lookups.

For an approximately balanced tree, the lookup component is O(V log V). For a severely skewed tree, the lookup component may require O(V²) time.

These complexity estimates are based on the implemented algorithms and data structures. They represent theoretical analysis rather than measured performance benchmarks.

## Design Decisions and Trade-Offs

| Design Decision | Benefit | Trade-Off |
|---|---|---|
| Binary search tree | Supports ordered traversal and course retrieval | May become unbalanced |
| Adjacency list | Efficient storage for sparse prerequisite graphs | Relationship management requires additional structures |
| Kahn's algorithm | Produces prerequisite-aware ordering and detects cycles | Cannot produce a complete ordering when cycles exist |
| Minimum-priority queue | Provides deterministic alphabetical ordering | Adds logarithmic processing overhead |
| Ordered maps | Provides organized and predictable course indexing | Lookup operations require logarithmic time |
| Smart pointers | Supports automatic resource management | Requires understanding of ownership and move semantics |
| Temporary data structures | Preserves existing data after unsuccessful imports | Temporarily requires additional memory |
| CSV storage | Simple, portable, and easy to inspect | Limited support for complex structured data |

These decisions demonstrate the importance of balancing computational efficiency, reliability, maintainability, and application requirements.

## Build and Execution Instructions

### Prerequisites

- Microsoft Visual Studio with the Desktop Development with C++ workload installed.
- A compiler supporting C++14 or later.
- The included C++ source code.
- The original `ABCU.csv` dataset.
- The included `TestData` directory for regression testing.

### Running the Application

1. Download or clone the enhanced project.
2. Open the included Visual Studio solution or project.
3. Select **Build Solution** or press `Ctrl + Shift + B`.
4. Run the application using `Ctrl + F5`.
5. Select menu option `1` to load course information.
6. Enter `ABCU.csv` or the full path to the dataset.
7. Select the desired menu option.

If the CSV file cannot be located using a relative path, provide its full file path.

## Application Menu

```text
Welcome to the enhanced ABCU course planner.

1. Load Data Structure
2. Print Course List
3. Print Course
4. Analyze Prerequisites
5. Generate Course Plan
9. Exit
```

| Option | Function |
|---|---|
| 1 | Load and validate course information from a CSV file |
| 2 | Display courses in alphabetical order |
| 3 | Search for an individual course and display its prerequisites |
| 4 | Analyze prerequisite relationships and detect circular dependencies |
| 5 | Generate a valid course completion order |
| 9 | Exit the application |

## Example Output

### Prerequisite Graph Analysis

Using the original ABCU dataset:

```text
Prerequisite Graph Analysis
Total courses: 8
Total prerequisite relationships: 8
No circular prerequisites detected.
The course dependency graph is valid.
```

### Suggested Course Completion Order

```text
1. CSCI100 - Introduction to Computer Science
2. CSCI101 - Introduction to Programming in C++
3. CSCI200 - Data Structures
4. CSCI301 - Advanced Programming in C++
5. MATH201 - Discrete Mathematics
6. CSCI300 - Introduction to Algorithms
7. CSCI350 - Operating Systems
8. CSCI400 - Large Software Development

All prerequisites appear before their dependent courses.
Note: This is one valid ordering, not a semester-by-semester schedule.
```

### Circular Dependency Detection

```text
Prerequisite Graph Analysis
Total courses: 3
Total prerequisite relationships: 3
WARNING: A circular prerequisite dependency was detected.
A valid course ordering cannot be generated until the cycle is resolved.
```

When course plan generation is attempted using this dataset:

```text
Cannot generate course plan.
Circular prerequisite dependencies were detected.
```

## Testing and Validation

The enhanced application underwent manual functional and regression testing using the original ABCU dataset and additional controlled CSV datasets.

Testing focused on algorithm correctness, input validation, application reliability, and error handling.

### Final Testing Summary

| Testing Metric | Result |
|---|---|
| Planned regression tests | 19 |
| Tests passed | 19 |
| Tests failed | 0 |
| Success rate | 100% |
| Additional dataset restoration verification | Passed |

### Regression Test Results

| Test ID | Test Description | Result |
|---|---|---|
| T01 | Application launches successfully | PASS |
| T02 | Original ABCU dataset loads all eight courses | PASS |
| T03 | Courses are displayed in alphabetical order | PASS |
| T04 | Original prerequisite graph analysis produces expected results | PASS |
| T05 | Original course completion order is generated | PASS |
| T06 | Existing course search retrieves course information | PASS |
| T07 | Lowercase course search produces the correct result | PASS |
| T08 | Nonexistent course search displays an appropriate message | PASS |
| T09 | Controlled dataset generates the expected prerequisite ordering | PASS |
| T10 | Circular dependencies are detected and invalid planning is prevented | PASS |
| T11 | Missing prerequisite references are rejected | PASS |
| T12 | Duplicate course numbers are rejected | PASS |
| T13 | Duplicate prerequisite entries are rejected | PASS |
| T14 | Self-referencing prerequisites are rejected | PASS |
| T15 | Missing course titles are rejected | PASS |
| T16 | Empty files are rejected | PASS |
| T17 | Nonexistent files produce an appropriate error message | PASS |
| T18 | Previously loaded data is preserved after unsuccessful imports | PASS |
| T19 | Invalid numeric and nonnumeric menu selections are handled | PASS |
| Bonus | Original valid dataset successfully replaces a circular dataset | PASS |

### Reusable Testing Datasets

The `TestData` directory contains controlled datasets that allow developers and reviewers to reproduce the application tests.

| Filename | Testing Purpose |
|---|---|
| `ValidPrerequisites.csv` | Verify topological sorting using courses entered out of prerequisite order |
| `ABCU_Cycle_Test.csv` | Verify circular dependency detection |
| `MissingPrerequisite.csv` | Verify rejection of nonexistent prerequisite references |
| `DuplicateCourse.csv` | Verify duplicate course number validation |
| `DuplicatePrerequisite.csv` | Verify duplicate prerequisite validation |
| `SelfReference.csv` | Verify rejection of self-referencing courses |
| `MissingTitle.csv` | Verify required course field validation |
| `Empty.csv` | Verify empty file handling |

### Testing Conclusions

All 19 planned regression tests and the additional dataset restoration verification produced the expected results.

The controlled valid dataset demonstrated that the application could generate a correct completion order even when courses were not initially listed in prerequisite order.

The circular dependency dataset demonstrated that the application could identify invalid prerequisite relationships and prevent the generation of an impossible course completion plan.

The invalid CSV datasets demonstrated that the application could reject malformed input while preserving previously loaded course information.

These results support the correctness and reliability of the implemented functionality within the tested scenarios. Testing was conducted manually and does not represent exhaustive verification, automated unit testing, or large-scale performance benchmarking.

## Security and Reliability Considerations

Although the ABCU Course Planner does not process sensitive student records or provide network-based services, defensive programming remains an important aspect of its design.

The enhanced application incorporates several practices that improve security and reliability:

- Validation of external file input before processing.
- Rejection of malformed or inconsistent course records.
- Prevention of duplicate and invalid prerequisite relationships.
- Detection of circular dependencies.
- Automatic memory management through smart pointers.
- Preservation of previously loaded data after failed imports.
- Graceful handling of invalid menu selections and missing files.

These practices reduce the likelihood of unexpected application behavior and demonstrate the importance of anticipating invalid input and potential design weaknesses.

The application has not undergone a comprehensive security audit. Additional protections would be necessary if it were extended to process sensitive student information or operate as a network-accessible service.

## Known Limitations

The current application successfully demonstrates prerequisite analysis and academic course planning, but several limitations remain:

- The binary search tree is not self-balancing.
- CSV parsing supports simple comma-separated fields but does not fully support quoted fields containing embedded commas.
- Course completion orders do not account for semester availability, credit limits, or scheduling conflicts.
- Circular dependency detection identifies the presence of a cycle but does not display its complete dependency path.
- The application uses a console-based interface rather than a graphical user interface.
- Large-scale performance and resource consumption have not been benchmarked.
- Testing is currently manual rather than integrated into an automated testing framework.

Recognizing these limitations provides opportunities for continued improvement and demonstrates awareness of the trade-offs associated with the current implementation.

## Future Enhancements

Potential future improvements include:

- Replacing the standard binary search tree with an AVL tree or another self-balancing data structure.
- Introducing automated C++ unit and integration tests.
- Implementing a more comprehensive CSV parser.
- Displaying the specific courses involved in circular dependencies.
- Developing an interactive graphical prerequisite visualization.
- Incorporating semester availability and credit-hour restrictions.
- Adding database-backed course catalog storage.
- Conducting performance benchmarks using larger academic datasets.
- Exploring constraint-based optimization for personalized academic scheduling.
- Investigating machine learning techniques for personalized course recommendations.

The current application uses deterministic algorithms rather than artificial intelligence or machine learning. Future intelligent recommendation features would require additional data, model development, evaluation, and appropriate privacy safeguards.

## CS 499 Course Outcome Alignment

### Outcome 1 — Collaborative Environments

The application supports collaborative development through organized source code, technical documentation, reusable testing datasets, and version control.

Although this enhancement was completed individually, these practices make the project easier for other developers, academic advisors, and stakeholders to review, understand, and extend.

### Outcome 2 — Professional Communication

The project demonstrates professional technical communication through structured documentation, descriptive application messages, algorithm explanations, testing records, and clearly defined limitations.

The documentation is intended to communicate both the application's technical implementation and its practical value to technical and nontechnical audiences.

### Outcome 3 — Algorithmic Problem-Solving

The implementation demonstrates algorithmic problem-solving through the combined use of binary search trees, directed graphs, adjacency lists, priority queues, and topological sorting.

The complexity analysis evaluates the trade-offs associated with these data structures and algorithms, including the additional overhead required to produce deterministic course ordering.

### Outcome 4 — Innovative Computing Techniques

The enhancement applies established computing techniques to transform a basic course catalog into a prerequisite-aware academic planning application.

The integration of graph-based analysis, circular dependency detection, modern C++ memory management, and reliable data loading demonstrates how computing techniques can be combined to address practical organizational requirements.

### Outcome 5 — Security Mindset

The application demonstrates a security-conscious development approach through defensive input validation, resource management, error handling, and protection against invalid application states.

The implementation anticipates malformed external data and prevents unsuccessful imports from corrupting previously loaded information.

## Professional Growth and Reflection

Enhancing the ABCU Course Planner strengthened my understanding of how different data structures and algorithms can work together to solve practical problems.

The original project focused primarily on organizing and retrieving course information. The enhanced project required me to consider relationships between records, dependency constraints, algorithm efficiency, and the reliability of application behavior.

Implementing a directed graph and topological sorting algorithm helped me better understand how dependency-based problems can be represented and solved computationally. These concepts are applicable to academic scheduling, software dependency management, workflow automation, and data processing pipelines.

The testing process also reinforced the importance of evaluating more than successful application behavior. Testing malformed files, circular dependencies, duplicate records, and unsuccessful imports helped me recognize the importance of defensive programming and reliable state management.

This enhancement contributes to my professional goal of pursuing artificial intelligence and machine learning engineering by strengthening my foundation in algorithmic reasoning, computational efficiency, data organization, and systematic problem-solving.

## ePortfolio

This project represents the Algorithms and Data Structures category of my CS 499 Computer Science Capstone ePortfolio.

My complete portfolio demonstrates competencies in:

- Software Design and Engineering.
- Algorithms and Data Structures.
- Databases.

[View My CS 499 ePortfolio](https://piercesavannahmarie-png.github.io/CS499-ePortfolio/)

## AI Use Acknowledgment

OpenAI's ChatGPT was used as a supplemental learning and development resource throughout the enhancement process.

AI assistance supported algorithm explanations, implementation guidance, code review, troubleshooting, testing scenario development, and technical documentation.

I reviewed the suggested implementations, compiled and executed the application, conducted functional and regression testing, and evaluated the results to ensure that the enhanced project met the intended requirements.

The final implementation and its documented functionality reflect my understanding of the project's algorithms, data structures, design decisions, and limitations.

## Author

**Savannah Pierce**

Bachelor of Science in Computer Science  
Southern New Hampshire University

Professional interests include artificial intelligence, machine learning engineering, software development, algorithms, and data-driven computing solutions.

[GitHub Profile](https://github.com/piercesavannahmarie-png)