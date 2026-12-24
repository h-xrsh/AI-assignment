import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Represents a student record and automatically computes total marks,
 * percentage, pass/fail status, and letter grade across 5 fixed subjects.
 */
public class Student {
    public static final String[] SUBJECTS = {
        "English",
        "Maths",
        "Science",
        "Computer",
        "Social Studies"
    };

    public static final int SUBJECT_COUNT = SUBJECTS.length;
    public static final double MIN_MARK = 0.0;
    public static final double MAX_MARK = 100.0;
    public static final double MAX_TOTAL_MARKS = SUBJECT_COUNT * MAX_MARK;
    public static final double SUBJECT_PASS_MARK = 33.0;
    public static final double OVERALL_PASS_PERCENTAGE = 50.0;

    private final String rollNumber;
    private final String name;
    private final double[] marks;

    private double totalMarks;
    private double percentage;
    private String grade;
    private boolean passed;

    public Student(String rollNumber, String name, double[] marks) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll Number cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (marks == null || marks.length != SUBJECT_COUNT) {
            throw new IllegalArgumentException(
                "Exactly " + SUBJECT_COUNT + " subject marks are required."
            );
        }

        this.rollNumber = rollNumber.trim();
        this.name = name.trim();
        this.marks = new double[SUBJECT_COUNT];

        for (int i = 0; i < SUBJECT_COUNT; i++) {
            validateMark(SUBJECTS[i], marks[i]);
            this.marks[i] = marks[i];
        }

        calculateResults();
    }

    public static void validateMark(String subjectName, double mark) {
        if (Double.isNaN(mark) || Double.isInfinite(mark)) {
            throw new IllegalArgumentException(
                "Invalid mark for " + subjectName + ": must be a finite number."
            );
        }
        if (mark < MIN_MARK || mark > MAX_MARK) {
            throw new IllegalArgumentException(
                String.format(
                    "Invalid mark for %s (%.2f): must be between %.0f and %.0f.",
                    subjectName, mark, MIN_MARK, MAX_MARK
                )
            );
        }
    }

    private void calculateResults() {
        double sum = 0.0;
        boolean failedAnySubject = false;

        for (double mark : marks) {
            sum += mark;
            if (mark < SUBJECT_PASS_MARK) {
                failedAnySubject = true;
            }
        }

        this.totalMarks = sum;
        this.percentage = (sum / MAX_TOTAL_MARKS) * 100.0;

        if (failedAnySubject || this.percentage < OVERALL_PASS_PERCENTAGE) {
            this.grade = "F";
            this.passed = false;
        } else if (this.percentage >= 90.0) {
            this.grade = "A+";
            this.passed = true;
        } else if (this.percentage >= 80.0) {
            this.grade = "A";
            this.passed = true;
        } else if (this.percentage >= 70.0) {
            this.grade = "B";
            this.passed = true;
        } else if (this.percentage >= 60.0) {
            this.grade = "C";
            this.passed = true;
        } else {
            this.grade = "D";
            this.passed = true;
        }
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getName() {
        return name;
    }

    public double[] getMarks() {
        return Arrays.copyOf(marks, marks.length);
    }

    public double getMark(int index) {
        return marks[index];
    }

    public double getTotalMarks() {
        return totalMarks;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getGrade() {
        return grade;
    }

    public boolean isPassed() {
        return passed;
    }

    public String getStatus() {
        return passed ? "PASS" : "FAIL";
    }

    public List<String> getFailedSubjects() {
        List<String> failed = new ArrayList<String>();
        for (int i = 0; i < SUBJECT_COUNT; i++) {
            if (marks[i] < SUBJECT_PASS_MARK) {
                failed.add(SUBJECTS[i]);
            }
        }
        return Collections.unmodifiableList(failed);
    }

    public static String formatMark(double value) {
        if (Math.abs(value - Math.rint(value)) < 1e-9) {
            return String.format("%d", Math.round(value));
        }
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        return rounded.toPlainString();
    }

    public static String getCsvHeader() {
        StringBuilder sb = new StringBuilder();
        sb.append("RollNumber,Name");
        for (String subject : SUBJECTS) {
            sb.append(',').append(subject);
        }
        sb.append(",Total,Percentage,Grade,Status");
        return sb.toString();
    }

    public String toCsvRow() {
        StringBuilder sb = new StringBuilder();
        sb.append(escapeCsv(rollNumber)).append(',').append(escapeCsv(name));
        for (double mark : marks) {
            sb.append(',').append(formatMark(mark));
        }
        sb.append(',').append(formatMark(totalMarks));
        sb.append(',').append(String.format("%.2f", percentage));
        sb.append(',').append(grade);
        sb.append(',').append(getStatus());
        return sb.toString();
    }

    public static Student fromCsvRow(String line) {
        List<String> fields = parseCsvLine(line);
        int minRequiredFields = 2 + SUBJECT_COUNT;
        if (fields.size() < minRequiredFields) {
            throw new IllegalArgumentException(
                "Expected at least " + minRequiredFields + " columns, found " + fields.size() + "."
            );
        }

        String roll = fields.get(0);
        String name = fields.get(1);
        double[] marks = new double[SUBJECT_COUNT];

        for (int i = 0; i < SUBJECT_COUNT; i++) {
            String raw = fields.get(2 + i).trim();
            try {
                marks[i] = Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                    "Invalid numeric mark '" + raw + "' for " + SUBJECTS[i] + "."
                );
            }
        }

        // Constructor validates marks and recalculates total, percentage, grade, and status.
        return new Student(roll, name, marks);
    }

    private static String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    result.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Malformed CSV line: unclosed quote.");
        }

        result.add(current.toString());
        return result;
    }
}
