# Student Grade Manager

A small web application with an HTML/CSS/JavaScript interface and a Java backend. Java serves the website and JSON API, calculates grades, validates student records, and saves them locally in `data/students.txt`.

## Project structure

```text
Student Grade Tracker/
├── src/                 Java backend and grade calculations
├── web/                 Website (HTML, CSS, JavaScript)
├── data/                Created automatically for saved students
└── README.md
```

The five subjects are Java, DBMS, Python, Mathematics, and Computer Networks. Marks are whole numbers from 0 to 100. The average must be 50 or higher to pass.

## Run on macOS using VS Code

1. Install a JDK (17 or newer) and Visual Studio Code. Install Microsoft's **Extension Pack for Java** in VS Code.
2. Open this project folder in VS Code.
3. Select **Terminal → New Terminal**.
4. In the terminal, compile the Java backend:

   ```bash
   javac --add-modules jdk.httpserver -d out src/*.java
   ```

5. Start the server:

   ```bash
   java --add-modules jdk.httpserver -cp out Main
   ```

6. Open [http://localhost:8081](http://localhost:8081) in your browser.
7. To stop the server, click the terminal and press **Control+C**.

Add records with the **Add student** button. Student records save automatically and appear the next time you start the app. Keep `data/students.txt` to retain your records. The server uses port 8081 by default so it can run alongside other local apps. To choose another port, set the `PORT` environment variable before running Java.
