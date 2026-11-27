Student Grade Management System

**CodeAlpha Internship Project — Task 1**

A browser-based student grade management system built with a Java backend and an HTML, CSS, and JavaScript frontend. It helps manage student records, calculate grades, and review class performance from a simple dashboard.

## Features

- Add students with a unique student ID and marks for five subjects.
- Validate marks so each score is a whole number between 0 and 100.
- Calculate each student's total, average, grade, and pass/fail result.
- Assign grades using the required scale: A+ (90–100), A (80–89), B (70–79), C (60–69), D (50–59), and F (below 50).
- Search for students by name or student ID.
- View highest and lowest scores by subject and across the class.
- Display class average and highest- and lowest-performing student averages.
- Save student records locally and load them when the application starts.

## Technologies

- **Java** — backend, calculations, validation, and file storage
- **HTML** — page structure
- **CSS** — responsive dashboard styling
- **JavaScript** — browser interactions and communication with the backend
- **Java `ArrayList`** — in-memory student record management
- **Java file I/O** — persistent storage in `data/students.txt`
- **Java built-in HTTP server** — serves the website and JSON API

## Project structure

```text
Student Grade Tracker/
├── src/
│   ├── Main.java                 # Application entry point
│   ├── Student.java              # Student information and marks
│   ├── StudentManager.java       # Records and file persistence
│   ├── GradeCalculator.java      # Totals, averages, grades, and status
│   ├── StudentWebServer.java     # Web server and JSON API
│   └── Json.java                 # JSON parsing and output
├── web/
│   ├── index.html                # Dashboard and student form
│   ├── style.css                 # Website styles
│   └── app.js                    # Frontend behavior
├── data/                         # Created automatically for saved records
└── README.md
```

## Run in VS Code on macOS

### Requirements

- JDK 17 or newer
- Visual Studio Code
- Microsoft's **Extension Pack for Java** for VS Code

### Start the application

1. Open the project folder in VS Code.
2. Select **Terminal → New Terminal**.
3. Compile the Java source files:

   ```bash
   javac --add-modules jdk.httpserver -d out src/*.java
   ```

4. Start the server:

   ```bash
   java --add-modules jdk.httpserver -cp out Main
   ```

5. Open [http://localhost:8081](http://localhost:8081) in your browser.
6. To stop the server, focus the VS Code terminal and press **Control+C**.

The app saves records automatically to `data/students.txt`. Keep this file to retain student data between runs. The default server port is `8081`. If that port is already in use, stop the other server or choose another port, for example:

```bash
PORT=8082 java --add-modules jdk.httpserver -cp out Main
```

Then open `http://localhost:8082`.

## Grade and pass rules

| Average | Grade | Result |
| --- | --- | --- |
| 90–100 | A+ | Pass |
| 80–89 | A | Pass |
| 70–79 | B | Pass |
| 60–69 | C | Pass |
| 50–59 | D | Pass |
| Below 50 | F | Fail |

Passing requires an average of at least 50.

## Learning outcomes

- Applying object-oriented programming with separate Java classes and encapsulated student data
- Validating input and preventing duplicate student IDs
- Connecting a browser interface to a Java backend through HTTP and JSON
- Persisting and reloading records with file I/O
- Producing clear student and class-level academic summaries
