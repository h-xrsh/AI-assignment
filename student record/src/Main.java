// "C:\Users\hplap\OneDrive\Desktop\antigravity folder\student-result-management-system\src\Main.java"
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based menu-driven interface for the Student Result Management System.
 */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final ResultManager MANAGER = new ResultManager();

    public static void main(String[] args) {
        printBanner();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readMenuChoice(1, 6);
            System.out.println();

            switch (choice) {
                case 1:
                    handleAddStudent();
                    break;
                case 2:
                    handleViewAllStudents();
                    break;
                case 3:
                    handleSearchReportCard();
                    break;
                case 4:
                    handleSaveRecords();
                    break;
                case 5:
                    handleLoadRecords();
                    break;
                case 6:
                    running = !handleExit();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }

        SCANNER.close();
        System.out.println("Thank you for using Student Result Management System. Goodbye!");
    }

    private static void printBanner() {
        System.out.println("=========================================================================");
        System.out.println("               STUDENT RESULT MANAGEMENT SYSTEM (JAVA)                   ");
        System.out.println("=========================================================================");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("+--------------------------------------------------+");
        System.out.println("|                    MAIN MENU                     |");
        System.out.println("+--------------------------------------------------+");
        System.out.println("|  1. Add a new student result                     |");
        System.out.println("|  2. View all student records (table)             |");
        System.out.println("|  3. Search student report card by Roll Number    |");
        System.out.println("|  4. Save records to CSV file                     |");
        System.out.println("|  5. Load records from CSV file                   |");
        System.out.println("|  6. Exit                                         |");
        System.out.println("+--------------------------------------------------+");
        System.out.print("Enter your choice (1-6): ");
    }

    private static int readMenuChoice(int min, int max) {
        while (true) {
            String input = readLineSafe().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Handled by message below.
            }
            System.out.print("Please enter a valid number between " + min + " and " + max + ": ");
        }
    }

    private static void handleAddStudent() {
        boolean addAnother = true;
        while (addAnother) {
            System.out.println("--- Add New Student Result ---");

            String rollNumber;
            while (true) {
                rollNumber = readNonEmptyLine("Enter Roll Number: ");
                if (MANAGER.findByRollNumber(rollNumber) != null) {
                    System.out.println("A student with Roll Number '" + rollNumber + "' already exists. Please use a unique Roll Number.");
                } else {
                    break;
                }
            }

            String name = readNonEmptyLine("Enter Student Name: ");
            double[] marks = new double[Student.SUBJECT_COUNT];

            System.out.println("Enter marks (0 to 100) for each subject:");
            for (int i = 0; i < Student.SUBJECT_COUNT; i++) {
                marks[i] = readValidMark(Student.SUBJECTS[i]);
            }

            Student student = new Student(rollNumber, name, marks);
            MANAGER.addStudent(student);

            System.out.println();
            System.out.println("Student record added successfully!");
            System.out.printf(
                "Summary -> Total: %s/%.0f | Percentage: %.2f%% | Grade: %s | Status: %s%n",
                Student.formatMark(student.getTotalMarks()),
                Student.MAX_TOTAL_MARKS,
                student.getPercentage(),
                student.getGrade(),
                student.getStatus()
            );

            addAnother = readYesNo("Add another student? (y/n): ");
            System.out.println();
        }
    }

    private static void handleViewAllStudents() {
        if (MANAGER.isEmpty()) {
            System.out.println("No student records found. Add students or load from a CSV file first.");
            return;
        }

        List<Student> list = MANAGER.getAllStudents();
        String divider = "+------------+----------------------+-------+-------+-------+-------+-------+-------+--------+-------+--------+";

        System.out.println("ALL STUDENT RECORDS");
        System.out.println(divider);
        System.out.printf(
            "| %-10s | %-20s | %5s | %5s | %5s | %5s | %5s | %5s | %6s | %-5s | %-6s |%n",
            "Roll No", "Name", "Eng", "Math", "Sci", "Comp", "S.St", "Total", "Pct(%)", "Grade", "Status"
        );
        System.out.println(divider);

        for (Student s : list) {
            double[] m = s.getMarks();
            System.out.printf(
                "| %-10s | %-20s | %5s | %5s | %5s | %5s | %5s | %5s | %6.2f | %-5s | %-6s |%n",
                truncate(s.getRollNumber(), 10),
                truncate(s.getName(), 20),
                Student.formatMark(m[0]),
                Student.formatMark(m[1]),
                Student.formatMark(m[2]),
                Student.formatMark(m[3]),
                Student.formatMark(m[4]),
                Student.formatMark(s.getTotalMarks()),
                s.getPercentage(),
                s.getGrade(),
                s.getStatus()
            );
        }

        System.out.println(divider);

        Student topper = MANAGER.getTopper();
        System.out.printf(
            "Total Students: %d | Passed: %d | Failed: %d | Class Average: %.2f%%",
            MANAGER.getStudentCount(),
            MANAGER.getPassedCount(),
            MANAGER.getFailedCount(),
            MANAGER.getClassAveragePercentage()
        );
        if (topper != null) {
            System.out.printf(" | Topper: %s (%s, %.2f%%)", topper.getName(), topper.getRollNumber(), topper.getPercentage());
        }
        System.out.println();
    }

    private static void handleSearchReportCard() {
        if (MANAGER.isEmpty()) {
            System.out.println("No student records available to search. Add students or load a CSV file first.");
            return;
        }

        String rollNumber = readNonEmptyLine("Enter Roll Number to search: ");
        Student student = MANAGER.findByRollNumber(rollNumber);

        if (student == null) {
            System.out.println("No student found with Roll Number '" + rollNumber + "'.");
            return;
        }

        printReportCard(student);
    }

    private static void printReportCard(Student s) {
        String border = "+----------------------------------------------------+";
        System.out.println();
        System.out.println(border);
        System.out.println("|                STUDENT REPORT CARD                 |");
        System.out.println(border);
        System.out.printf("| Roll Number : %-36s |%n", truncate(s.getRollNumber(), 36));
        System.out.printf("| Name        : %-36s |%n", truncate(s.getName(), 36));
        System.out.println(border);
        System.out.printf("| %-20s | %12s | %-12s |%n", "Subject", "Marks (/100)", "Result");
        System.out.println("+----------------------+--------------+--------------+");

        double[] marks = s.getMarks();
        for (int i = 0; i < Student.SUBJECT_COUNT; i++) {
            String subjectResult = marks[i] >= Student.SUBJECT_PASS_MARK ? "PASS" : "FAIL";
            System.out.printf(
                "| %-20s | %12s | %-12s |%n",
                Student.SUBJECTS[i],
                Student.formatMark(marks[i]),
                subjectResult
            );
        }

        System.out.println("+----------------------+--------------+--------------+");
        String totalSummary = String.format(
            "%s / %.0f",
            Student.formatMark(s.getTotalMarks()),
            Student.MAX_TOTAL_MARKS
        );
        System.out.printf("| Total Marks : %-36s |%n", totalSummary);
        System.out.printf("| Percentage  : %-36s |%n", String.format("%.2f%%", s.getPercentage()));
        System.out.printf("| Grade       : %-36s |%n", s.getGrade());
        System.out.printf("| Status      : %-36s |%n", s.getStatus());

        List<String> failedSubjects = s.getFailedSubjects();
        String remark;
        if (!failedSubjects.isEmpty()) {
            remark = "Below 33 in: " + String.join(", ", failedSubjects);
        } else if (!s.isPassed()) {
            remark = "Overall percentage below 50%";
        } else if ("A+".equals(s.getGrade())) {
            remark = "Outstanding performance!";
        } else if ("A".equals(s.getGrade())) {
            remark = "Excellent performance!";
        } else if ("B".equals(s.getGrade())) {
            remark = "Good job, keep it up!";
        } else if ("C".equals(s.getGrade())) {
            remark = "Satisfactory, room to improve.";
        } else {
            remark = "Passed, needs more practice.";
        }

        System.out.printf("| Remarks     : %-36s |%n", truncate(remark, 36));
        System.out.println(border);
    }

    private static void handleSaveRecords() {
        String path = readOptionalPath("Enter CSV file path to save", ResultManager.DEFAULT_CSV_FILE);
        try {
            MANAGER.saveToCsv(path);
            System.out.println("Saved " + MANAGER.getStudentCount() + " record(s) to '" + path + "'.");
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private static void handleLoadRecords() {
        String path = readOptionalPath("Enter CSV file path to load", ResultManager.DEFAULT_CSV_FILE);
        boolean replaceExisting = true;
        if (!MANAGER.isEmpty()) {
            replaceExisting = readYesNo("Replace current in-memory records? (y = replace, n = append): ");
        }

        try {
            ResultManager.LoadResult result = MANAGER.loadFromCsv(path, replaceExisting);
            System.out.println(
                "Loaded " + result.getLoadedCount() + " record(s) from '" + path + "'"
                + (result.getDuplicateCount() > 0 ? " (skipped " + result.getDuplicateCount() + " duplicate(s))" : "")
                + "."
            );
            for (String warning : result.getWarnings()) {
                System.out.println("  [Warning] " + warning);
            }
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

    private static boolean handleExit() {
        if (MANAGER.hasUnsavedChanges()) {
            if (readYesNo("You have unsaved changes. Save before exiting? (y/n): ")) {
                handleSaveRecords();
            }
        }
        return true;
    }

    private static String readNonEmptyLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafe().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static double readValidMark(String subjectName) {
        while (true) {
            System.out.print("  " + subjectName + " (0-100): ");
            String input = readLineSafe().trim();
            try {
                double mark = Double.parseDouble(input);
                Student.validateMark(subjectName, mark);
                return mark;
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Please enter a numeric value between 0 and 100.");
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafe().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }

    private static String readOptionalPath(String prompt, String defaultPath) {
        System.out.print(prompt + " [default: " + defaultPath + "]: ");
        String input = readLineSafe().trim();
        return input.isEmpty() ? defaultPath : input;
    }

    private static String readLineSafe() {
        if (!SCANNER.hasNextLine()) {
            System.out.println("\nEnd of input reached. Exiting.");
            System.exit(0);
        }
        return SCANNER.nextLine();
    }

    private static String truncate(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }
}
