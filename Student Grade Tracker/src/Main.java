import java.nio.file.Paths;

/** Starts the web application. */
public class Main {
    public static void main(String[] args) {
        try {
            new StudentWebServer(new StudentManager(Paths.get("data", "students.txt"))).start();
        } catch (Exception e) {
            System.err.println("Could not start the web server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
