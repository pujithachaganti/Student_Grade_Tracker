import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Serves the website and JSON API using Java's built-in lightweight HTTP server. */
public class StudentWebServer {
    private final StudentManager manager;
    public StudentWebServer(StudentManager manager) { this.manager = manager; }
    public void start() throws IOException {
        manager.load();
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8081"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", this::api);
        server.createContext("/", this::staticFile);
        server.setExecutor(null);
        server.start();
        System.out.println("Student Grade Manager is running at http://localhost:" + port);
        System.out.println("Press Ctrl+C to stop the server.");
    }
    private void api(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if (path.equals("/api/students") && method.equals("GET")) { sendJson(exchange, 200, studentList()); return; }
            if (path.equals("/api/students") && method.equals("POST")) { addStudent(exchange); return; }
            if (path.startsWith("/api/students/") && method.equals("GET")) {
                String id = URLDecoder.decode(path.substring("/api/students/".length()), "UTF-8");
                Student student = manager.findById(id);
                if (student == null) { sendError(exchange, 404, "Student not found."); return; }
                sendJson(exchange, 200, studentData(student)); return;
            }
            if (path.equals("/api/report") && method.equals("GET")) { sendJson(exchange, 200, reportData()); return; }
            sendError(exchange, 404, "Endpoint not found.");
        } catch (IllegalArgumentException e) { sendError(exchange, 400, e.getMessage()); }
        catch (Exception e) { sendError(exchange, 500, "Server error: " + e.getMessage()); }
    }
    @SuppressWarnings("unchecked")
    private void addStudent(HttpExchange exchange) throws IOException {
        Object parsed = Json.parse(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        if (!(parsed instanceof Map)) throw new IllegalArgumentException("Request must contain student details.");
        Map<String,Object> body = (Map<String,Object>) parsed;
        Object nameValue = body.get("name"), idValue = body.get("studentId"), marksValue = body.get("marks");
        if (!(nameValue instanceof String) || !(idValue instanceof String) || !(marksValue instanceof List)) throw new IllegalArgumentException("Name, student ID, and five marks are required.");
        List<?> values = (List<?>) marksValue;
        if (values.size() != GradeCalculator.SUBJECTS.length) throw new IllegalArgumentException("Enter marks for all five subjects.");
        int[] marks = new int[values.size()];
        for (int i = 0; i < marks.length; i++) {
            Object value = values.get(i);
            if (!(value instanceof Number) || ((Number)value).doubleValue() % 1 != 0) throw new IllegalArgumentException("Marks must be whole numbers from 0 to 100.");
            marks[i] = ((Number)value).intValue();
        }
        Student student = new Student((String) nameValue, (String) idValue, marks);
        if (!manager.addStudent(student)) { sendError(exchange, 409, "That student ID already exists."); return; }
        sendJson(exchange, 201, studentData(student));
    }
    private List<Object> studentList() { List<Object> result = new ArrayList<>(); for (Student s : manager.getStudents()) result.add(studentData(s)); return result; }
    private Map<String,Object> studentData(Student s) {
        Map<String,Object> item = new LinkedHashMap<>(); item.put("studentId", s.getStudentId()); item.put("name", s.getName());
        Map<String,Integer> marks = new LinkedHashMap<>(); for (int i = 0; i < GradeCalculator.SUBJECTS.length; i++) marks.put(GradeCalculator.SUBJECTS[i], s.getMark(i));
        double average = GradeCalculator.average(s); item.put("marks", marks); item.put("total", GradeCalculator.total(s)); item.put("average", average); item.put("grade", GradeCalculator.grade(average)); item.put("status", GradeCalculator.status(average)); return item;
    }
    private Map<String,Object> reportData() {
        List<Student> students = manager.getStudents(); Map<String,Object> report = new LinkedHashMap<>(); report.put("students", studentList()); report.put("count", students.size());
        if (students.isEmpty()) { report.put("classAverage", 0); report.put("highestAverage", null); report.put("lowestAverage", null); report.put("highestScore", null); report.put("lowestScore", null); report.put("subjects", new ArrayList<>()); return report; }
        Student high = students.get(0), low = students.get(0); double sum = 0; int top = Integer.MIN_VALUE, bottom = Integer.MAX_VALUE;
        List<Object> subjects = new ArrayList<>();
        for (Student student : students) { double avg = GradeCalculator.average(student); sum += avg; if (avg > GradeCalculator.average(high)) high = student; if (avg < GradeCalculator.average(low)) low = student; for (int mark : student.getMarks()) { top = Math.max(top, mark); bottom = Math.min(bottom, mark); } }
        report.put("classAverage", sum / students.size()); report.put("highestAverage", studentData(high)); report.put("lowestAverage", studentData(low)); report.put("highestScore", top); report.put("lowestScore", bottom);
        for (int i = 0; i < GradeCalculator.SUBJECTS.length; i++) { int hi = 0, lo = 100; for (Student student : students) { hi = Math.max(hi, student.getMark(i)); lo = Math.min(lo, student.getMark(i)); } Map<String,Object> stat = new LinkedHashMap<>(); stat.put("subject", GradeCalculator.SUBJECTS[i]); stat.put("highest", hi); stat.put("lowest", lo); subjects.add(stat); }
        report.put("subjects", subjects); return report;
    }
    private void staticFile(HttpExchange exchange) throws IOException {
        String requested = exchange.getRequestURI().getPath(); if (requested.equals("/")) requested = "/index.html";
        Path root = Paths.get("web").toAbsolutePath().normalize(); Path file = root.resolve(requested.substring(1)).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) { byte[] missing = "Not found".getBytes(StandardCharsets.UTF_8); exchange.sendResponseHeaders(404, missing.length); exchange.getResponseBody().write(missing); exchange.close(); return; }
        String name = file.getFileName().toString(); String type = name.endsWith(".css") ? "text/css; charset=UTF-8" : name.endsWith(".js") ? "application/javascript; charset=UTF-8" : "text/html; charset=UTF-8";
        byte[] bytes = Files.readAllBytes(file); exchange.getResponseHeaders().set("Content-Type", type); exchange.sendResponseHeaders(200, bytes.length); exchange.getResponseBody().write(bytes); exchange.close();
    }
    private void sendError(HttpExchange exchange, int status, String message) throws IOException { Map<String,Object> error = new LinkedHashMap<>(); error.put("error", message); sendJson(exchange, status, error); }
    private void sendJson(HttpExchange exchange, int status, Object body) throws IOException { byte[] bytes = Json.stringify(body).getBytes(StandardCharsets.UTF_8); exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8"); exchange.getResponseHeaders().set("Cache-Control", "no-store"); exchange.sendResponseHeaders(status, bytes.length); exchange.getResponseBody().write(bytes); exchange.close(); }
}
