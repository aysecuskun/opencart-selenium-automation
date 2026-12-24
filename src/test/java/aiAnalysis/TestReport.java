package aiAnalysis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TestReport {

    private final int suiteCount;
    private final int declaredTests;
    private final int declaredFailures;
    private final int declaredErrors;
    private final int declaredSkipped;
    private final int parsedTests;
    private final int parsedFailures;
    private final int parsedErrors;
    private final int parsedSkipped;
    private final List<FailureEvidence> failures;
    private final List<String> parsingErrors;

    public TestReport(int suiteCount, int declaredTests, int declaredFailures,
                      int declaredErrors, int declaredSkipped, int parsedTests,
                      int parsedFailures, int parsedErrors, int parsedSkipped,
                      List<FailureEvidence> failures, List<String> parsingErrors) {
        this.suiteCount = suiteCount;
        this.declaredTests = declaredTests;
        this.declaredFailures = declaredFailures;
        this.declaredErrors = declaredErrors;
        this.declaredSkipped = declaredSkipped;
        this.parsedTests = parsedTests;
        this.parsedFailures = parsedFailures;
        this.parsedErrors = parsedErrors;
        this.parsedSkipped = parsedSkipped;
        this.failures = Collections.unmodifiableList(new ArrayList<>(failures));
        this.parsingErrors = Collections.unmodifiableList(new ArrayList<>(parsingErrors));
    }

    public int getSuiteCount() { return suiteCount; }
    public int getDeclaredTests() { return declaredTests; }
    public int getDeclaredFailures() { return declaredFailures; }
    public int getDeclaredErrors() { return declaredErrors; }
    public int getDeclaredSkipped() { return declaredSkipped; }
    public int getParsedTests() { return parsedTests; }
    public int getParsedFailures() { return parsedFailures; }
    public int getParsedErrors() { return parsedErrors; }
    public int getParsedSkipped() { return parsedSkipped; }
    public List<FailureEvidence> getFailures() { return failures; }
    public List<String> getParsingErrors() { return parsingErrors; }

    public static class FailureEvidence {
        private final String className;
        private final String testName;
        private final String outcome;
        private final String message;
        private final String stackTrace;

        public FailureEvidence(String className, String testName, String outcome,
                               String message, String stackTrace) {
            this.className = className;
            this.testName = testName;
            this.outcome = outcome;
            this.message = message;
            this.stackTrace = stackTrace;
        }

        public String getClassName() { return className; }
        public String getTestName() { return testName; }
        public String getOutcome() { return outcome; }
        public String getMessage() { return message; }
        public String getStackTrace() { return stackTrace; }
    }
}
