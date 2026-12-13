
#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>
#include <algorithm>
#include <cctype>
#include <memory>
#include <set>
#include <map>
#include <queue>
#include <utility>

using namespace std;

// CS 499 - Algorithms and Data Structures Enhancement
// ABCU Course Planner
// Enhanced BST, prerequisite graph, cycle detection,
// and topological sorting.

struct Course {
    string courseNumber;
    string courseTitle;
    vector<string> prerequisites;
};

// Remove extra whitespace from input.
string trim(const string& value) {
    size_t first = value.find_first_not_of(" \t\r\n");

    if (first == string::npos) {
        return "";
    }

    size_t last = value.find_last_not_of(" \t\r\n");
    return value.substr(first, last - first + 1);
}

// Standardize course numbers for consistent searching.
string toUpperCase(string value) {
    transform(value.begin(), value.end(), value.begin(),
        [](unsigned char ch) {
            return static_cast<char>(toupper(ch));
        });

    return value;
}

// Split CSV fields, including empty prerequisite columns.
vector<string> splitLine(const string& line) {
    vector<string> tokens;
    string token;
    stringstream stream(line);

    while (getline(stream, token, ',')) {
        tokens.push_back(trim(token));
    }

    return tokens;
}

// -------------------- BINARY SEARCH TREE --------------------

struct Node {
    Course course;
    unique_ptr<Node> left;
    unique_ptr<Node> right;

    explicit Node(const Course& newCourse)
        : course(newCourse) {
    }
};

class BinarySearchTree {
private:
    unique_ptr<Node> root;

    static bool insertNode(unique_ptr<Node>& node,
        const Course& course) {
        if (!node) {
            node = make_unique<Node>(course);
            return true;
        }

        if (course.courseNumber == node->course.courseNumber) {
            return false;
        }

        if (course.courseNumber < node->course.courseNumber) {
            return insertNode(node->left, course);
        }

        return insertNode(node->right, course);
    }

    static void inOrder(const Node* node) {
        if (!node) {
            return;
        }

        inOrder(node->left.get());

        cout << node->course.courseNumber << ", "
            << node->course.courseTitle << endl;

        inOrder(node->right.get());
    }

    static const Course* searchNode(
        const Node* node,
        const string& courseNumber) {

        if (!node) {
            return nullptr;
        }

        if (courseNumber == node->course.courseNumber) {
            return &node->course;
        }

        if (courseNumber < node->course.courseNumber) {
            return searchNode(node->left.get(), courseNumber);
        }

        return searchNode(node->right.get(), courseNumber);
    }

public:
    BinarySearchTree() = default;

    BinarySearchTree(BinarySearchTree&&) = default;
    BinarySearchTree& operator=(BinarySearchTree&&) = default;

    BinarySearchTree(const BinarySearchTree&) = delete;
    BinarySearchTree& operator=(const BinarySearchTree&) = delete;

    bool insert(const Course& course) {
        return insertNode(root, course);
    }

    void printCourseList() const {
        inOrder(root.get());
    }

    const Course* search(const string& courseNumber) const {
        return searchNode(root.get(), courseNumber);
    }
};

// -------------------- PREREQUISITE GRAPH --------------------

class PrerequisiteGraph {
private:
    // Each course points to the courses that depend on it.
    map<string, vector<string>> adjacencyList;

    // Number of prerequisites each course has.
    map<string, int> inDegree;

public:
    void buildGraph(const vector<Course>& courses) {
        adjacencyList.clear();
        inDegree.clear();

        // Create a graph vertex for every course.
        for (const Course& course : courses) {
            adjacencyList[course.courseNumber] = {};
            inDegree[course.courseNumber] = 0;
        }

        // Create edges: prerequisite -> dependent course.
        for (const Course& course : courses) {
            for (const string& prerequisite :
                course.prerequisites) {

                adjacencyList[prerequisite].push_back(
                    course.courseNumber);

                ++inDegree[course.courseNumber];
            }
        }

        // Keep traversal order predictable.
        for (auto& entry : adjacencyList) {
            sort(entry.second.begin(), entry.second.end());
        }
    }

    // Kahn's algorithm performs topological sorting.
    // A complete ordering exists only if the graph is acyclic.
    bool topologicalSort(vector<string>& result) const {
        result.clear();

        map<string, int> remainingDegree = inDegree;

        // Alphabetical tie-breaking for available courses.
        priority_queue<
            string,
            vector<string>,
            greater<string>
        > availableCourses;

        for (const auto& entry : remainingDegree) {
            if (entry.second == 0) {
                availableCourses.push(entry.first);
            }
        }

        while (!availableCourses.empty()) {
            string current = availableCourses.top();
            availableCourses.pop();

            result.push_back(current);

            auto found = adjacencyList.find(current);

            if (found == adjacencyList.end()) {
                continue;
            }

            for (const string& dependent : found->second) {
                --remainingDegree[dependent];

                if (remainingDegree[dependent] == 0) {
                    availableCourses.push(dependent);
                }
            }
        }

        // Unprocessed vertices indicate a dependency cycle.
        return result.size() == inDegree.size();
    }

    bool hasCycle() const {
        vector<string> ordering;
        return !topologicalSort(ordering);
    }

    size_t courseCount() const {
        return inDegree.size();
    }

    size_t dependencyCount() const {
        size_t count = 0;

        for (const auto& entry : adjacencyList) {
            count += entry.second.size();
        }

        return count;
    }
};

// -------------------- CSV FILE LOADING --------------------

bool loadCourses(const string& fileName,
    BinarySearchTree& courseTree,
    PrerequisiteGraph& graph) {

    ifstream file(fileName);

    if (!file.is_open()) {
        cout << "Error: Could not open file: "
            << fileName << endl;
        return false;
    }

    vector<Course> courses;
    set<string> courseNumbers;

    string line;
    int lineNumber = 0;

    while (getline(file, line)) {
        ++lineNumber;

        if (trim(line).empty()) {
            continue;
        }

        vector<string> tokens = splitLine(line);

        if (tokens.size() < 2 ||
            tokens[0].empty() ||
            tokens[1].empty()) {

            cout << "Error on line " << lineNumber
                << ": Missing course number or title."
                << endl;
            return false;
        }

        Course course;
        course.courseNumber = toUpperCase(tokens[0]);
        course.courseTitle = tokens[1];

        if (!courseNumbers.insert(course.courseNumber).second) {
            cout << "Error on line " << lineNumber
                << ": Duplicate course number "
                << course.courseNumber << endl;
            return false;
        }

        set<string> uniquePrerequisites;

        for (size_t i = 2; i < tokens.size(); ++i) {
            string prerequisite = toUpperCase(tokens[i]);

            // Empty columns are valid in the original ABCU CSV.
            if (prerequisite.empty()) {
                continue;
            }

            if (prerequisite == course.courseNumber) {
                cout << "Error: " << course.courseNumber
                    << " cannot require itself." << endl;
                return false;
            }

            if (!uniquePrerequisites.insert(prerequisite).second) {
                cout << "Error: Duplicate prerequisite "
                    << prerequisite << " for "
                    << course.courseNumber << endl;
                return false;
            }

            course.prerequisites.push_back(prerequisite);
        }

        courses.push_back(course);
    }

    if (file.bad()) {
        cout << "Error while reading course file." << endl;
        return false;
    }

    if (courses.empty()) {
        cout << "Error: Course file is empty." << endl;
        return false;
    }

    // Confirm all prerequisite course numbers exist.
    for (const Course& course : courses) {
        for (const string& prerequisite :
            course.prerequisites) {

            if (courseNumbers.count(prerequisite) == 0) {
                cout << "Error: " << course.courseNumber
                    << " references missing prerequisite "
                    << prerequisite << endl;
                return false;
            }
        }
    }

    // Build both structures using validated course records.
    BinarySearchTree newTree;
    PrerequisiteGraph newGraph;

    for (const Course& course : courses) {
        newTree.insert(course);
    }

    newGraph.buildGraph(courses);

    // Replace the old data only after successful validation.
    courseTree = std::move(newTree);
    graph = std::move(newGraph);

    cout << courses.size()
        << " courses loaded successfully." << endl;

    return true;
}

// -------------------- DISPLAY FUNCTIONS --------------------

void printCourse(const Course* course) {
    if (!course) {
        cout << "Course not found." << endl;
        return;
    }

    cout << course->courseNumber << ", "
        << course->courseTitle << endl;

    cout << "Prerequisites: ";

    if (course->prerequisites.empty()) {
        cout << "None";
    }
    else {
        for (size_t i = 0;
            i < course->prerequisites.size(); ++i) {

            if (i > 0) {
                cout << ", ";
            }

            cout << course->prerequisites[i];
        }
    }

    cout << endl;
}

void analyzePrerequisites(const PrerequisiteGraph& graph) {
    cout << "\nPrerequisite Graph Analysis\n";

    cout << "Total courses: "
        << graph.courseCount() << endl;

    cout << "Total prerequisite relationships: "
        << graph.dependencyCount() << endl;

    if (graph.hasCycle()) {
        cout << "WARNING: A circular prerequisite "
            << "dependency was detected." << endl;

        cout << "A valid course ordering cannot be "
            << "generated until the cycle is resolved."
            << endl;
    }
    else {
        cout << "No circular prerequisites detected."
            << endl;

        cout << "The course dependency graph is valid."
            << endl;
    }
}

void generateCoursePlan(
    const BinarySearchTree& courseTree,
    const PrerequisiteGraph& graph) {

    vector<string> courseOrder;

    if (!graph.topologicalSort(courseOrder)) {
        cout << "\nCannot generate course plan."
            << endl;

        cout << "Circular prerequisite dependencies "
            << "were detected." << endl;
        return;
    }

    cout << "\nSuggested Course Completion Order:\n";

    int position = 1;

    for (const string& courseNumber : courseOrder) {
        const Course* course = courseTree.search(courseNumber);

        if (course != nullptr) {
            cout << position << ". "
                << course->courseNumber << " - "
                << course->courseTitle << endl;

            ++position;
        }
    }

    cout << "\nAll prerequisites appear before "
        << "their dependent courses." << endl;

    cout << "Note: This is one valid ordering, "
        << "not a semester-by-semester schedule."
        << endl;
}

// -------------------- MAIN MENU --------------------

int main() {
    BinarySearchTree courseTree;
    PrerequisiteGraph graph;

    bool dataLoaded = false;
    string input;

    cout << "Welcome to the enhanced ABCU course planner."
        << endl;

    while (true) {
        cout << "\n1. Load Data Structure"
            << "\n2. Print Course List"
            << "\n3. Print Course"
            << "\n4. Analyze Prerequisites"
            << "\n5. Generate Course Plan"
            << "\n9. Exit"
            << "\n\nWhat would you like to do? ";

        if (!getline(cin, input)) {
            break;
        }

        input = trim(input);

        if (input == "1") {
            cout << "Enter the file name: ";

            string fileName;

            if (!getline(cin, fileName)) {
                break;
            }

            fileName = trim(fileName);

            // Allow Windows "Copy as path" quoted paths.
            if (fileName.size() >= 2 &&
                fileName.front() == '"' &&
                fileName.back() == '"') {

                fileName = fileName.substr(
                    1, fileName.size() - 2);
            }

            if (loadCourses(fileName, courseTree, graph)) {
                dataLoaded = true;
            }
        }
        else if (input == "2") {
            if (!dataLoaded) {
                cout << "Please load the course data first."
                    << endl;
            }
            else {
                cout << "\nCourse List:\n";
                courseTree.printCourseList();
            }
        }
        else if (input == "3") {
            if (!dataLoaded) {
                cout << "Please load the course data first."
                    << endl;
            }
            else {
                cout << "Enter the course number: ";

                string courseNumber;

                if (!getline(cin, courseNumber)) {
                    break;
                }

                courseNumber = toUpperCase(trim(courseNumber));

                printCourse(courseTree.search(courseNumber));
            }
        }
        else if (input == "4") {
            if (!dataLoaded) {
                cout << "Please load the course data first."
                    << endl;
            }
            else {
                analyzePrerequisites(graph);
            }
        }
        else if (input == "5") {
            if (!dataLoaded) {
                cout << "Please load the course data first."
                    << endl;
            }
            else {
                generateCoursePlan(courseTree, graph);
            }
        }
        else if (input == "9") {
            cout << "Thank you for using the course planner!"
                << endl;
            break;
        }
        else {
            cout << "Invalid menu option." << endl;
        }
    }

    return 0;
}
