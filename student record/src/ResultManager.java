import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the in-memory collection of student results and handles
 * lookup, validation, summary calculations, and CSV persistence.
 */
public class ResultManager {
    public static final String DEFAULT_CSV_FILE = "data/students.csv";

    private final List<Student> students = new ArrayList<Student>();
    private boolean dirty = false;

    public boolean addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (findByRollNumber(student.getRollNumber()) != null) {
            return false;
        }
        students.add(student);
        dirty = true;
        return true;
    }

    public Student findByRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            return null;
        }
        String target = rollNumber.trim();
        for (Student student : students) {
            if (student.getRollNumber().equalsIgnoreCase(target)) {
                return student;
            }
        }
        return null;
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public int getStudentCount() {
        return students.size();
    }

    public boolean isEmpty() {
        return students.isEmpty();
    }

    public boolean hasUnsavedChanges() {
        return dirty;
    }

    public int getPassedCount() {
        int count = 0;
        for (Student student : students) {
            if (student.isPassed()) {
                count++;
            }
        }
        return count;
    }

    public int getFailedCount() {
        return students.size() - getPassedCount();
    }

    public double getClassAveragePercentage() {
        if (students.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Student student : students) {
            sum += student.getPercentage();
        }
        return sum / students.size();
    }

    public Student getTopper() {
        if (students.isEmpty()) {
            return null;
        }
        Student best = students.get(0);
        for (int i = 1; i < students.size(); i++) {
            Student current = students.get(i);
            if (current.getPercentage() > best.getPercentage()) {
                best = current;
            }
        }
        return best;
    }

    public void saveToCsv(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(Student.getCsvHeader());
            writer.newLine();
            for (Student student : students) {
                writer.write(student.toCsvRow());
                writer.newLine();
            }
        }
        dirty = false;
    }

    /**
     * Loads student records from a CSV file.
     *
     * @param filePath path to CSV file
     * @param replaceExisting if true, replaces current records; if false, appends non-duplicate records
     * @return LoadResult describing loaded, skipped duplicate, and malformed rows
     */
    public LoadResult loadFromCsv(String filePath, boolean replaceExisting) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + path.toAbsolutePath());
        }

        List<Student> parsedStudents = new ArrayList<Student>();
        List<String> warnings = new ArrayList<String>();
        int duplicateCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            boolean headerChecked = false;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                // Strip UTF-8 BOM if present on first line.
                if (lineNumber == 1 && trimmed.startsWith("\uFEFF")) {
                    trimmed = trimmed.substring(1).trim();
                }

                if (!headerChecked) {
                    headerChecked = true;
                    if (isHeaderLine(trimmed)) {
                        continue;
                    }
                }

                try {
                    Student student = Student.fromCsvRow(trimmed);
                    boolean existsInBatch = containsRollNumber(parsedStudents, student.getRollNumber());
                    boolean existsInCurrent = !replaceExisting && findByRollNumber(student.getRollNumber()) != null;

                    if (existsInBatch || existsInCurrent) {
                        duplicateCount++;
                        warnings.add("Line " + lineNumber + ": skipped duplicate Roll Number '" + student.getRollNumber() + "'.");
                    } else {
                        parsedStudents.add(student);
                    }
                } catch (IllegalArgumentException e) {
                    warnings.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        }

        if (replaceExisting) {
            students.clear();
            students.addAll(parsedStudents);
            dirty = false;
        } else {
            students.addAll(parsedStudents);
            if (!parsedStudents.isEmpty()) {
                dirty = true;
            }
        }

        return new LoadResult(parsedStudents.size(), duplicateCount, warnings);
    }

    private boolean isHeaderLine(String line) {
        String lower = line.toLowerCase();
        return lower.startsWith("rollnumber,") || lower.startsWith("roll number,") || lower.startsWith("\"rollnumber\",");
    }

    private boolean containsRollNumber(List<Student> list, String rollNumber) {
        for (Student s : list) {
            if (s.getRollNumber().equalsIgnoreCase(rollNumber)) {
                return true;
            }
        }
        return false;
    }

    public static class LoadResult {
        private final int loadedCount;
        private final int duplicateCount;
        private final List<String> warnings;

        public LoadResult(int loadedCount, int duplicateCount, List<String> warnings) {
            this.loadedCount = loadedCount;
            this.duplicateCount = duplicateCount;
            this.warnings = Collections.unmodifiableList(warnings);
        }

        public int getLoadedCount() {
            return loadedCount;
        }

        public int getDuplicateCount() {
            return duplicateCount;
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }
}
