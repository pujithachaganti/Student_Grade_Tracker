/** Centralizes grade and score calculations for student records. */
public final class GradeCalculator {
    public static final String[] SUBJECTS = {"Java", "DBMS", "Python", "Mathematics", "Computer Networks"};
    private GradeCalculator() { }

    public static int total(Student student) {
        int total = 0;
        for (int mark : student.getMarks()) total += mark;
        return total;
    }

    public static double average(Student student) { return (double) total(student) / SUBJECTS.length; }

    public static String grade(double average) {
        if (average >= 90) return "A+";
        if (average >= 80) return "A";
        if (average >= 70) return "B";
        if (average >= 60) return "C";
        if (average >= 50) return "D";
        return "F";
    }

    public static String status(double average) { return average >= 50 ? "Pass" : "Fail"; }
}
