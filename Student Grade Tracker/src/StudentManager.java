import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Manages the in-memory student list and its on-disk copy. */
public class StudentManager {
    private final ArrayList<Student> students = new ArrayList<>();
    private final Path dataFile;

    public StudentManager(Path dataFile) { this.dataFile = dataFile; }
    public ArrayList<Student> getStudents() { return new ArrayList<>(students); }
    public Student findById(String id) {
        for (Student student : students) if (student.getStudentId().equalsIgnoreCase(id.trim())) return student;
        return null;
    }

    public boolean addStudent(Student student) throws IOException {
        if (findById(student.getStudentId()) != null) return false;
        students.add(student);
        try { save(); } catch (IOException e) { students.remove(student); throw e; }
        return true;
    }

    public void load() throws IOException {
        students.clear();
        if (!Files.exists(dataFile)) return;
        int lineNumber = 0;
        for (String line : Files.readAllLines(dataFile, StandardCharsets.UTF_8)) {
            lineNumber++;
            if (line.trim().isEmpty()) continue;
            try {
                String[] fields = line.split("\\t", -1);
                if (fields.length != 2 + GradeCalculator.SUBJECTS.length) throw new IllegalArgumentException();
                String name = decode(fields[0]);
                String id = decode(fields[1]);
                int[] marks = new int[GradeCalculator.SUBJECTS.length];
                for (int i = 0; i < marks.length; i++) marks[i] = Integer.parseInt(fields[i + 2]);
                if (findById(id) != null) throw new IllegalArgumentException();
                students.add(new Student(name, id, marks));
            } catch (RuntimeException e) {
                System.err.println("Skipping invalid record on line " + lineNumber + " in " + dataFile + ".");
            }
        }
    }

    public void save() throws IOException {
        Path parent = dataFile.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> lines = new ArrayList<>();
        for (Student student : students) {
            StringBuilder line = new StringBuilder(encode(student.getName())).append('\t').append(encode(student.getStudentId()));
            for (int mark : student.getMarks()) line.append('\t').append(mark);
            lines.add(line.toString());
        }
        Files.write(dataFile, lines, StandardCharsets.UTF_8);
    }

    private static String encode(String value) { return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8)); }
    private static String decode(String value) { return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8); }
}
