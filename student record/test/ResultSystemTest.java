import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Automated verification suite for Student and ResultManager.
 * Runs without external testing frameworks.
 */
public class ResultSystemTest {
    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("Running Student Result Management System verification tests...");
        System.out.println("--------------------------------------------------------------");

        testGradeBoundaries();
        testSingleSubjectFailureRule();
        testInputValidation();
        testDuplicateAndCaseInsensitiveLookup();
        testCsvSaveLoadRoundTripAndMalformedRows();
        testSummaryStatistics();

        System.out.println("--------------------------------------------------------------");
        System.out.printf("Results: %d passed, %d failed.%n", passedTests, failedTests);

        if (failedTests > 0) {
            System.exit(1);
        }
    }

    private static void testGradeBoundaries() {
        assertGrade("Perfect 100%", new double[]{100, 100, 100, 100, 100}, 500.0, 100.0, "A+", true);
        assertGrade("Exact 90%", new double[]{90, 90, 90, 90, 90}, 450.0, 90.0, "A+", true);
        assertGrade("Boundary 89.9%", new double[]{90, 90, 90, 90, 89.5}, 449.5, 89.9, "A", true);
        assertGrade("Exact 80%", new double[]{80, 80, 80, 80, 80}, 400.0, 80.0, "A", true);
        assertGrade("Boundary 79.9%", new double[]{80, 80, 80, 80, 79.5}, 399.5, 79.9, "B", true);
        assertGrade("Exact 70%", new double[]{70, 70, 70, 70, 70}, 350.0, 70.0, "B", true);
        assertGrade("Boundary 69.9%", new double[]{70, 70, 70, 70, 69.5}, 349.5, 69.9, "C", true);
        assertGrade("Exact 60%", new double[]{60, 60, 60, 60, 60}, 300.0, 60.0, "C", true);
        assertGrade("Boundary 59.9%", new double[]{60, 60, 60, 60, 59.5}, 299.5, 59.9, "D", true);
        assertGrade("Exact 50%", new double[]{50, 50, 50, 50, 50}, 250.0, 50.0, "D", true);
        assertGrade("Boundary 49.9%", new double[]{50, 50, 50, 50, 49.5}, 249.5, 49.9, "F", false);
        assertGrade("All zeros 0%", new double[]{0, 0, 0, 0, 0}, 0.0, 0.0, "F", false);
    }

    private static void testSingleSubjectFailureRule() {
        // High overall percentage (86.4%) but Maths is 32 (< 33) -> must be F (FAIL)
        Student failedOne = new Student("S101", "Edge Fail", new double[]{100, 32, 100, 100, 100});
        assertEquals("High pct with 32 in Maths -> total", 432.0, failedOne.getTotalMarks());
        assertEquals("High pct with 32 in Maths -> percentage", 86.4, failedOne.getPercentage());
        assertEquals("High pct with 32 in Maths -> grade", "F", failedOne.getGrade());
        assertEquals("High pct with 32 in Maths -> passed", false, failedOne.isPassed());
        assertEquals("Failed subject detected", "Maths", failedOne.getFailedSubjects().get(0));

        // Decimal boundary 32.9 -> must fail
        Student failedDecimal = new Student("S102", "Decimal Fail", new double[]{90, 90, 32.9, 90, 90});
        assertEquals("32.9 in Science -> grade F", "F", failedDecimal.getGrade());
        assertEquals("32.9 in Science -> failed", false, failedDecimal.isPassed());

        // Exact subject pass boundary 33 with overall >= 50% -> must PASS
        Student passedBoundary = new Student("S103", "Boundary Pass", new double[]{60, 60, 33, 60, 60});
        assertEquals("33 in Science with 54.6% -> grade D", "D", passedBoundary.getGrade());
        assertEquals("33 in Science with 54.6% -> passed", true, passedBoundary.isPassed());
    }

    private static void testInputValidation() {
        assertThrows("Negative mark rejected", () -> new Student("V1", "Neg", new double[]{-1, 50, 50, 50, 50}));
        assertThrows("Mark above 100 rejected", () -> new Student("V2", "Over", new double[]{50, 100.1, 50, 50, 50}));
        assertThrows("NaN mark rejected", () -> new Student("V3", "NaN", new double[]{Double.NaN, 50, 50, 50, 50}));
        assertThrows("Empty roll number rejected", () -> new Student("   ", "Name", new double[]{50, 50, 50, 50, 50}));
        assertThrows("Empty name rejected", () -> new Student("V4", "", new double[]{50, 50, 50, 50, 50}));
        assertThrows("Wrong subject count rejected", () -> new Student("V5", "Short", new double[]{50, 50, 50}));
    }

    private static void testDuplicateAndCaseInsensitiveLookup() {
        ResultManager manager = new ResultManager();
        assertEquals("First insert succeeds", true, manager.addStudent(new Student("R001", "Aarav", new double[]{90, 91, 92, 93, 94})));
        assertEquals("Duplicate insert rejected (case-insensitive)", false, manager.addStudent(new Student("r001", "Clone", new double[]{50, 50, 50, 50, 50})));
        assertEquals("Count remains 1", 1, manager.getStudentCount());
        assertEquals("Case-insensitive lookup works", "Aarav", manager.findByRollNumber("r001").getName());
        assertEquals("Missing lookup returns null", true, manager.findByRollNumber("R999") == null);
    }

    private static void testCsvSaveLoadRoundTripAndMalformedRows() throws IOException {
        Path tempCsv = Files.createTempFile("srms_test_", ".csv");
        try {
            ResultManager writer = new ResultManager();
            writer.addStudent(new Student("R10", "Sharma, Priya", new double[]{95, 92.5, 88, 91, 90}));
            writer.addStudent(new Student("R11", "O'Brien \"Max\"", new double[]{60, 32, 75, 80, 70}));
            writer.saveToCsv(tempCsv.toString());

            assertEquals("Unsaved flag cleared after save", false, writer.hasUnsavedChanges());

            ResultManager reader = new ResultManager();
            ResultManager.LoadResult result = reader.loadFromCsv(tempCsv.toString(), true);
            assertEquals("Round-trip loaded count", 2, result.getLoadedCount());
            assertEquals("Round-trip no warnings", 0, result.getWarnings().size());
            assertEquals("Quoted name with comma preserved", "Sharma, Priya", reader.findByRollNumber("R10").getName());
            assertEquals("Quoted name with quotes preserved", "O'Brien \"Max\"", reader.findByRollNumber("R11").getName());
            assertEquals("Loaded decimal mark preserved", 92.5, reader.findByRollNumber("R10").getMark(1));
            assertEquals("Loaded fail grade recomputed", "F", reader.findByRollNumber("R11").getGrade());

            // Test malformed and duplicate rows
            String mixedCsv =
                "RollNumber,Name,English,Maths,Science,Computer,Social Studies\n"
                + "R20,Valid Student,80,85,90,75,70\n"
                + "R20,Duplicate Student,60,60,60,60,60\n"
                + "R21,Out Of Range,105,80,80,80,80\n"
                + "R22,Bad Number,abc,80,80,80,80\n"
                + "R23,Too Few Cols,80,90\n";
            Files.write(tempCsv, mixedCsv.getBytes(StandardCharsets.UTF_8));

            ResultManager mixedManager = new ResultManager();
            ResultManager.LoadResult mixedResult = mixedManager.loadFromCsv(tempCsv.toString(), true);
            assertEquals("Mixed CSV loads only valid row", 1, mixedResult.getLoadedCount());
            assertEquals("Mixed CSV counts 1 duplicate", 1, mixedResult.getDuplicateCount());
            assertEquals("Mixed CSV reports 4 warnings", 4, mixedResult.getWarnings().size());
        } finally {
            Files.deleteIfExists(tempCsv);
        }
    }

    private static void testSummaryStatistics() {
        ResultManager manager = new ResultManager();
        manager.addStudent(new Student("S1", "Topper", new double[]{95, 95, 95, 95, 95}));
        manager.addStudent(new Student("S2", "Mid", new double[]{65, 65, 65, 65, 65}));
        manager.addStudent(new Student("S3", "Failer", new double[]{80, 20, 80, 80, 80}));

        assertEquals("Passed count", 2, manager.getPassedCount());
        assertEquals("Failed count", 1, manager.getFailedCount());
        assertEquals("Class average", (95.0 + 65.0 + 68.0) / 3.0, manager.getClassAveragePercentage());
        assertEquals("Topper roll number", "S1", manager.getTopper().getRollNumber());
    }

    private static void assertGrade(String label, double[] marks, double expectedTotal, double expectedPct, String expectedGrade, boolean expectedPass) {
        Student s = new Student("T", label, marks);
        assertEquals(label + " total", expectedTotal, s.getTotalMarks());
        assertEquals(label + " pct", expectedPct, s.getPercentage());
        assertEquals(label + " grade", expectedGrade, s.getGrade());
        assertEquals(label + " pass", expectedPass, s.isPassed());
    }

    private static void assertEquals(String name, double expected, double actual) {
        if (Math.abs(expected - actual) < 1e-6) {
            pass(name);
        } else {
            fail(name + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            pass(name);
        } else {
            fail(name + " (expected '" + expected + "', got '" + actual + "')");
        }
    }

    private static void assertThrows(String name, Runnable action) {
        try {
            action.run();
            fail(name + " (expected IllegalArgumentException, none thrown)");
        } catch (IllegalArgumentException expected) {
            pass(name);
        }
    }

    private static void pass(String name) {
        passedTests++;
        System.out.println("[PASS] " + name);
    }

    private static void fail(String name) {
        failedTests++;
        System.out.println("[FAIL] " + name);
    }
}
