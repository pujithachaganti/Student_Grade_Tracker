import java.util.Arrays;

/** Stores one student's identity and marks in the fixed subject order. */
public class Student {
    private final String name;
    private final String studentId;
    private final int[] marks;

    public Student(String name, String studentId, int[] marks) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        if (studentId == null || studentId.trim().isEmpty()) throw new IllegalArgumentException("Student ID cannot be empty.");
        if (marks == null || marks.length != GradeCalculator.SUBJECTS.length) throw new IllegalArgumentException("Enter a mark for every subject.");
        for (int mark : marks) if (mark < 0 || mark > 100) throw new IllegalArgumentException("Marks must be between 0 and 100.");
        this.name = name.trim();
        this.studentId = studentId.trim();
        this.marks = Arrays.copyOf(marks, marks.length);
    }

    public String getName() { return name; }
    public String getStudentId() { return studentId; }
    public int[] getMarks() { return Arrays.copyOf(marks, marks.length); }
    public int getMark(int subjectIndex) { return marks[subjectIndex]; }
}
